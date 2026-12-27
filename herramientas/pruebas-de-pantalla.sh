#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Arranca un emulador, ejecuta en él las pruebas de pantalla y lo para.
# Uso: herramientas/pruebas-de-pantalla.sh <emulador> [clase]
#
#   <emulador>  nombre del emulador, como lo enseña `emulator -list-avds`
#   [clase]     nombre completo de una clase de pruebas (o clase#prueba); sin él, todas
#
# Sale con:
#   0  pasan todas
#   1  falla alguna, y dice cuáles
#   2  no se ha podido medir
#
# PANTALLA_LIMITE_S cambia los segundos que puede durar la tanda (por defecto, 1800).
set -Eeuo pipefail

readonly APP=io.github.iseoane.adiosllamadas
readonly EJECUTOR=$APP.test/androidx.test.runner.AndroidJUnitRunner
readonly LIMITE_TANDA_S=${PANTALLA_LIMITE_S:-1800}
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

# shellcheck disable=SC2329 # Se llama desde la trampa de salida.
limpiar() {
  trap '' INT TERM HUP QUIT
  trap - ERR
  set +e
  [[ -n $en_curso ]] && kill "$en_curso" 2>/dev/null && wait "$en_curso" 2>/dev/null
  parar_emulador
  [[ -n $temporal ]] && rm -rf "$temporal"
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

preparar_app() {
  local apk version permiso permisos=(READ_CONTACTS READ_PHONE_STATE)
  for apk in "${APKS[@]}"; do
    en_emulador install -r -t "$apk" >/dev/null || return
  done
  en_emulador shell pm clear "$APP" >/dev/null || return
  en_emulador shell cmd role add-role-holder android.app.role.CALL_SCREENING "$APP" || return
  version=$(timeout 60 "$ADB" -s "$serie" shell getprop ro.build.version.sdk) || return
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
  local fallidas total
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
  echo "BIEN: pasan las $total pruebas. Salida completa en $salida"
}

cd "$(dirname "$0")/.."
(($# == 1 || $# == 2)) || no_se_puede "uso: herramientas/pruebas-de-pantalla.sh <emulador> [clase]"
readonly avd=$1 clase=${2:-}
[[ $LIMITE_TANDA_S =~ ^[1-9][0-9]*$ ]] || no_se_puede "PANTALLA_LIMITE_S tiene que ser un número de segundos"
[[ -x $ADB && -x $EMULADOR ]] ||
  no_se_puede "no encuentro adb o el emulador. ANDROID_HOME debe ser la carpeta del Android SDK"
# El nombre de la clase pasa por la consola del emulador, que interpretaría otros caracteres.
[[ $clase =~ ^[A-Za-z0-9_.#]*$ ]] || no_se_puede "nombre de clase no válido: $clase"
avds=$(timeout 60 "$EMULADOR" -list-avds) || no_se_puede "no se puede saber qué emuladores hay"
grep -Fxq -- "$avd" <<<"$avds" || no_se_puede "no existe el emulador «$avd». Hay: ${avds//$'\n'/, }"

# Una orden que falla no puede confundirse con una prueba que falla.
trap 'no_se_puede "ha fallado una orden, en la línea $LINENO"' ERR
trap limpiar EXIT
trap 'no_se_puede "se ha interrumpido"' INT TERM HUP QUIT

readonly carpeta=build/pruebas-de-pantalla
mkdir -p "$carpeta"
salida=$carpeta/$avd-$(date +%Y%m%d-%H%M%S).txt
registro_emulador=${salida%.txt}-emulador.log
readonly salida registro_emulador

echo "Compilando…"
# Sin procesos residentes de Gradle ni de Kotlin, que quitarían memoria al emulador.
acotada "$LIMITE_COMPILAR_S" ./gradlew --no-daemon -q --console=plain -Pkotlin.compiler.execution.strategy=in-process \
  :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest ||
  no_se_puede "la compilación ha fallado o ha pasado de $LIMITE_COMPILAR_S s"

libre=$(awk '/^MemAvailable:/ { print int($2 / 1024) }' /proc/meminfo)
((libre >= MEMORIA_MB)) ||
  no_se_puede "hay $libre MB de memoria libres y el emulador necesita $MEMORIA_MB"

temporal=$(mktemp -d "$PWD/$carpeta/temporal.XXXXXX")
acotada 60 "$ADB" start-server >/dev/null 2>&1 || no_se_puede "adb no arranca"
arrancar_y_preparar

echo "Ejecutando las pruebas en $serie. La salida va a $salida"
opciones=()
[[ -z $clase ]] || opciones=(-e class "$clase")
inicio=$SECONDS
codigo=0
acotada "$LIMITE_TANDA_S" "$ADB" -s "$serie" shell am instrument -w -r \
  ${opciones[@]+"${opciones[@]}"} "$EJECUTOR" >"$salida" 2>&1 || codigo=$?
echo "Las pruebas han durado $((SECONDS - inicio)) s."
((codigo != 124 && codigo != 137)) ||
  no_se_puede "las pruebas han agotado el límite de $LIMITE_TANDA_S s. Salida a medias en $salida"
((codigo == 0)) || no_se_puede "adb ha fallado mientras se ejecutaban las pruebas. Salida en $salida"
juzgar
