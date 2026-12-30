# SPDX-License-Identifier: GPL-3.0-or-later
# shellcheck shell=bash
#
# Lo común de los guiones que arrancan su propio emulador: se carga con `source`, desde la raíz del
# proyecto. Quien lo carga fija `avd`, `temporal`, `registro_emulador` y `salida`, y pone sus trampas.

readonly APP=io.github.iseoane.adiosllamadas
readonly EJECUTOR=$APP.test/androidx.test.runner.AndroidJUnitRunner
readonly LIMITE_COMPILAR_S=1800
readonly LIMITE_ARRANQUE_S=300
readonly LIMITE_ORDEN_S=180
readonly INTENTOS=3
readonly MEMORIA_MB=4500 # Lo que hace falta libre para el emulador sin ahogar el equipo.
readonly APKS=(
  androidApp/build/outputs/apk/debug/androidApp-debug.apk
  androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
)
readonly ADB="${ANDROID_HOME:-}/platform-tools/adb"
readonly EMULADOR="${ANDROID_HOME:-}/emulator/emulator"

en_curso=   # La orden larga que se está esperando.
emulador=   # El proceso del emulador que ha arrancado este guion, que encabeza su grupo.
temporal=   # La carpeta temporal de ese emulador.
serie=      # Su número de serie: todas las órdenes de adb van a él.

# La salida de errores del guion. Las trampas heredan las redirecciones de la orden que interrumpen,
# y el mensaje acabaría en el fichero de esa orden. Se cierra en los procesos que se arrancan.
exec 9>&2

no_se_puede() {
  echo "No se puede medir: $1" >&9
  exit 2
}

# `wait` deja que Ctrl+C se atienda al momento, sin esperar a que la orden termine.
acotada() {
  local limite=$1 codigo=0
  shift
  timeout -k 10 "$limite" "$@" </dev/null 9>&- &
  en_curso=$!
  wait "$en_curso" || codigo=$?
  en_curso=
  return "$codigo"
}

en_emulador() {
  acotada "$LIMITE_ORDEN_S" "$ADB" -s "$serie" "$@"
}

vivo() {
  [[ -n $emulador ]] && kill -0 "$emulador" 2>/dev/null
}

parar_emulador() {
  [[ -n $emulador ]] || return 0
  # Recién lanzado aún no tiene grupo propio: entonces se para el proceso.
  kill -TERM -- "-$emulador" 2>/dev/null || kill -TERM "$emulador" 2>/dev/null || true
  local i
  for ((i = 0; i < 60; i++)); do
    kill -0 -- "-$emulador" 2>/dev/null || break
    sleep 0.5
  done
  kill -KILL -- "-$emulador" 2>/dev/null || kill -KILL "$emulador" 2>/dev/null || true
  wait "$emulador" 2>/dev/null || true
  emulador=
}

parar_orden_en_curso() {
  [[ -n $en_curso ]] && kill "$en_curso" 2>/dev/null && wait "$en_curso" 2>/dev/null
}

escucha() {
  (exec 3<>"/dev/tcp/127.0.0.1/$1") 2>/dev/null
}

# Si otro emulador hubiera ocupado el puerto, las órdenes irían a él: solo vale si quien escucha en
# el puerto es el proceso que ha arrancado este guion.
es_el_nuestro() {
  local puerto inodo abiertos
  puerto=$(printf '%04X' "$1")
  # `ls` falla si se cierra un descriptor mientras los lista, y no importa.
  abiertos=$(ls -l "/proc/$emulador/fd" 2>/dev/null) || true
  # En /proc/net/tcp, el estado 0A es «escuchando» y la columna 10, el inodo del zócalo.
  for inodo in $(awk -v puerto=":$puerto\$" '$4 == "0A" && $2 ~ puerto { print $10 }' /proc/net/tcp /proc/net/tcp6); do
    grep -Fq "socket:[$inodo]" <<<"$abiertos" && return 0
  done
  return 1
}

# adb solo encuentra por sí mismo los emuladores de estos puertos.
puerto_libre() {
  local conectados puerto
  conectados=$(timeout 60 "$ADB" devices) || return
  for ((puerto = 5554; puerto <= 5584; puerto += 2)); do
    grep -q "^emulator-$puerto[[:space:]]" <<<"$conectados" && continue
    escucha "$puerto" || escucha $((puerto + 1)) && continue
    echo "$puerto"
    return
  done
  return 1
}

# Devuelve 1 si no termina de arrancar y 3 si el puerto es de otro proceso.
arrancar() {
  local puerto fin
  puerto=$(puerto_libre) || no_se_puede "no hay ningún puerto libre para el emulador"
  serie=emulator-$puerto
  # `setsid` le da un grupo propio: Ctrl+C no le llega y se para entero desde aquí.
  ANDROID_TMP=$temporal setsid "$EMULADOR" -avd "$avd" -port "$puerto" \
    -gpu swiftshader_indirect -no-window -no-audio -no-boot-anim -read-only -no-snapshot \
    </dev/null >>"$registro_emulador" 2>&1 9>&- &
  emulador=$!
  fin=$((SECONDS + LIMITE_ARRANQUE_S))
  while vivo && ((SECONDS < fin)); do
    if [[ $(timeout 10 "$ADB" -s "$serie" shell getprop sys.boot_completed 2>/dev/null) == 1* ]]; then
      es_el_nuestro "$puerto" || return 3
      return 0
    fi
    sleep 2
  done
  return 1
}

# Espera a que Android vuelva a estar en marcha.
reiniciar() {
  local fin=$((SECONDS + LIMITE_ARRANQUE_S))
  en_emulador reboot || return
  en_emulador wait-for-device || return
  while ((SECONDS < fin)); do
    sleep 2
    [[ $(timeout 10 "$ADB" -s "$serie" shell getprop sys.boot_completed 2>/dev/null) == 1* ]] && return 0
  done
  return 1
}

preparar_app() {
  local apk version instalada= permiso permisos=(READ_CONTACTS READ_PHONE_STATE)
  # La imagen del emulador puede traer guardada una instalación anterior.
  ! en_emulador shell pm path "$APP" >/dev/null || instalada=si
  for apk in "${APKS[@]}"; do
    en_emulador install -r -t "$apk" >/dev/null || return
  done
  version=$(timeout 60 "$ADB" -s "$serie" shell getprop ro.build.version.sdk) || return
  # Android 10 no da acceso a internet a una actualización que estrena ese permiso hasta que se reinicia.
  if [[ -n $instalada ]] && ((${version%%[^0-9]*} < 30)); then
    reiniciar || return
  fi
  en_emulador shell pm clear "$APP" >/dev/null || return
  en_emulador shell cmd role add-role-holder android.app.role.CALL_SCREENING "$APP" || return
  ((${version%%[^0-9]*} < 33)) || permisos+=(POST_NOTIFICATIONS)
  for permiso in "${permisos[@]}"; do
    en_emulador shell pm grant "$APP" "android.permission.$permiso" || return
  done
}

arrancar_y_preparar() {
  local intento estado
  for ((intento = 1; intento <= INTENTOS; intento++)); do
    echo "Arrancando $avd (intento $intento de $INTENTOS)…"
    estado=0
    arrancar || estado=$?
    if ((estado == 0)); then
      preparar_app && return 0
      # Si sigue en marcha, el fallo no es del emulador y repetirlo no lo arregla.
      sleep 2
      vivo && no_se_puede "no se ha podido instalar la app o darle el rol y los permisos"
      echo "El emulador se ha cerrado mientras se preparaba la app." >&2
    elif ((estado == 3)); then
      echo "El puerto de $serie es de otro proceso." >&2
    elif vivo; then
      echo "El emulador no ha terminado de arrancar en $LIMITE_ARRANQUE_S s." >&2
    else
      echo "El emulador se ha cerrado al arrancar." >&2
    fi
    parar_emulador
  done
  no_se_puede "el emulador no ha arrancado en $INTENTOS intentos. Mira $registro_emulador"
}

# `am instrument` sale con 0 aunque fallen pruebas: el resultado está en lo que escribe.
juzgar() {
  local fallidas total anuladas saltadas pasan resumen
  fallidas=$(awk '
    /^INSTRUMENTATION_STATUS: class=/ { clase = substr($0, index($0, "=") + 1) }
    /^INSTRUMENTATION_STATUS: test=/ { prueba = substr($0, index($0, "=") + 1) }
    /^INSTRUMENTATION_STATUS_CODE: -[12]/ { print "  " clase "#" prueba }
  ' "$salida" | sort -u)

  grep -q 'RuntimeException: Failed loading specified test class' "$salida" &&
    no_se_puede "no se han encontrado las pruebas pedidas. Comprueba el nombre completo de la clase. Salida en $salida"
  if grep -q '^INSTRUMENTATION_FAILED\|^INSTRUMENTATION_RESULT: shortMsg=' "$salida" ||
    ! grep -q '^INSTRUMENTATION_CODE: -1' "$salida"; then
    [[ -z $fallidas ]] || printf 'Antes de romperse habían fallado:\n%s\n' "$fallidas" >&2
    no_se_puede "el proceso de las pruebas se ha roto antes de acabar. Salida en $salida"
  fi
  if [[ -n $fallidas ]] || grep -q '^FAILURES!!!' "$salida"; then
    printf 'FALLO. Pruebas que fallan:\n%s\nSalida completa en %s\n' "${fallidas:-  (mira la salida)}" "$salida"
    exit 1
  fi
  total=$(sed -n 's/^OK (\([0-9][0-9]*\) tests\{0,1\}).*/\1/p' "$salida")
  [[ $total =~ ^[1-9][0-9]*$ ]] || no_se_puede "no se ha ejecutado ninguna prueba. Salida en $salida"
  # -3 es una prueba anulada, que «OK (N tests)» no cuenta; -4, una que se salta a sí misma, que sí cuenta.
  anuladas=$(awk '/^INSTRUMENTATION_STATUS_CODE: -3/ { n++ } END { print n + 0 }' "$salida")
  saltadas=$(awk '/^INSTRUMENTATION_STATUS_CODE: -4/ { n++ } END { print n + 0 }' "$salida")
  [[ $anuladas =~ ^[0-9]+$ && $saltadas =~ ^[0-9]+$ ]] || no_se_puede "no se pueden contar las pruebas saltadas"
  pasan=$((total - saltadas))
  ((pasan > 0)) || no_se_puede "no se ha ejecutado ninguna prueba: se han saltado todas. Salida en $salida"
  ((anuladas + saltadas == 0)) || resumen=" Pruebas saltadas, que no cuentan: $((anuladas + saltadas))."
  echo "BIEN: pasan las $pasan pruebas.${resumen:-} Salida completa en $salida"
}

# Sale con 2 si falta el SDK o no existe el emulador pedido.
comprobar_emulador() {
  local avds
  [[ -x $ADB && -x $EMULADOR ]] ||
    no_se_puede "no encuentro adb o el emulador. ANDROID_HOME debe ser la carpeta del Android SDK"
  avds=$(timeout 60 "$EMULADOR" -list-avds) || no_se_puede "no se puede saber qué emuladores hay"
  grep -Fxq -- "$avd" <<<"$avds" || no_se_puede "no existe el emulador «$avd». Hay: ${avds//$'\n'/, }"
}

comprobar_memoria() {
  local libre
  libre=$(awk '/^MemAvailable:/ { print int($2 / 1024) }' /proc/meminfo)
  ((libre >= MEMORIA_MB)) ||
    no_se_puede "hay $libre MB de memoria libres y el emulador necesita $MEMORIA_MB"
}
