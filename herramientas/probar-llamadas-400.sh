#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Comprueba en un emulador que ningún 400 suena por llegar tarde.
# Uso: herramientas/probar-llamadas-400.sh [--sin-instalar]
#
# Instala la versión de uso diario, hace 30 llamadas con la app parada y sale con:
#   0  ninguna sonó y todas se respondieron en menos de 500 ms
#   1  alguna sonó, tardó 500 ms o más o se quedó sin respuesta
#   2  no se ha podido medir
#
# Con --sin-instalar mide la versión que ya esté instalada.
set -Eeuo pipefail

readonly LLAMADAS=30
readonly LIMITE_MS=500 # El plazo de FiltroLlamadas para la agenda y la base.
readonly NUMERO=400123456
readonly APP=io.github.iseoane.adiosllamadas
readonly DECISION='START_RINGER|SKIP_RINGING|REQUEST_REJECT' # Sucesos de Telecom: suena, no suena o se cuelga.
readonly APK=androidApp/build/outputs/apk/release/androidApp-release.apk
readonly ADB="${ANDROID_HOME:-}/platform-tools/adb"

no_se_puede() {
  echo "No se puede medir: $1" >&2
  exit 2
}

# Una orden que falla no puede confundirse con una llamada que sonó.
trap 'no_se_puede "ha fallado una orden, en la línea $LINENO"' ERR

# Desde aquí, todas las órdenes van a ese emulador, aunque después se conecte un móvil.
exigir_un_emulador() {
  local dispositivos
  dispositivos=$("$ADB" devices | awk 'NR > 1 && NF { print $1 }')
  [[ $dispositivos =~ ^emulator-[0-9]+$ ]] ||
    no_se_puede "tiene que haber un solo dispositivo conectado, y ser un emulador. Hay: ${dispositivos:-ninguno}"
  [[ $("$ADB" shell getprop sys.boot_completed) == 1 ]] || no_se_puede "el emulador no ha terminado de arrancar"
  export ANDROID_SERIAL="$dispositivos"
}

preparar_app() {
  local permisos=(READ_CONTACTS READ_PHONE_STATE) permiso
  (($("$ADB" shell getprop ro.build.version.sdk) < 33)) || permisos+=(POST_NOTIFICATIONS)
  "$ADB" shell cmd role add-role-holder android.app.role.CALL_SCREENING "$APP" || return
  for permiso in "${permisos[@]}"; do
    "$ADB" shell pm grant "$APP" "android.permission.$permiso" || return
  done
}

parar_app() {
  # Justo después de una llamada, Android puede tardar un momento en dejar que se pare.
  "$ADB" shell "for i in 1 2 3 4 5 6 7 8 9 10; do am kill $APP; pidof $APP >/dev/null || exit 0; sleep 0.2; done; exit 1" ||
    no_se_puede "la app no se para. Si está abierta, vuelve a la pantalla de inicio"
}

llamar() {
  local antes
  antes=$("$ADB" shell "date '+%m-%d %H:%M:%S.%N'")
  "$ADB" emu gsm call "$NUMERO" >/dev/null
  sleep 1
  # Con el equipo cargado, Telecom puede tardar en decidir. Si no decide, se sabrá al contar.
  "$ADB" shell "for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15; do logcat -d -T '${antes%??????}' -s Telecom | grep -qE '$DECISION' && exit 0; sleep 0.3; done; exit 0"
  "$ADB" emu gsm cancel "$NUMERO" >/dev/null
  sleep 0.5
}

carga_equipo() { uptime | sed 's/.*load average[s]*: *//'; }

cd "$(dirname "$0")/.."
case "${1:-}" in
  "" | --sin-instalar) ;;
  *) no_se_puede "opción desconocida: $1" ;;
esac
[[ -x $ADB ]] || no_se_puede "no encuentro adb. ANDROID_HOME debe ser la carpeta del Android SDK"
exigir_un_emulador
if [[ ${1:-} != --sin-instalar ]]; then
  # `installRelease` instalaría en todos los dispositivos conectados.
  ./gradlew -q :androidApp:assembleRelease || no_se_puede "la compilación ha fallado"
  "$ADB" install -r "$APK" >/dev/null || no_se_puede "la instalación ha fallado"
fi
preparar_app || no_se_puede "no se han podido conceder el rol y los permisos"

"$ADB" logcat -G 4M
"$ADB" logcat -c
echo "Haciendo $LLAMADAS llamadas… Carga del equipo al empezar: $(carga_equipo)"
for ((i = 0; i < LLAMADAS; i++)); do
  parar_app
  llamar
done
sleep 1
echo "Carga del equipo al acabar: $(carga_equipo)"

# La app dice qué respondió; Telecom, si el teléfono llegó a sonar.
registro=$("$ADB" logcat -d -s AdiosLlamadas Telecom)
awk -v llamadas="$LLAMADAS" -v limite="$LIMITE_MS" -v decision="$DECISION" '
  /AdiosLlamadas: Respuesta / {
    respuestas++
    ms = $(NF - 1) + 0
    if (ms > maximo) maximo = ms
    tiempos = tiempos " " ms (/Respuesta PERMITIR/ ? "(sonó)" : "")
    if (ms >= limite) lentas++
    if (/Respuesta PERMITIR/) permitidas++
  }
  $0 ~ decision && match($0, /TC@[0-9]+/) {
    llamada = substr($0, RSTART, RLENGTH)
    if (!(llamada in vistas)) confirmadas++
    vistas[llamada]
    if (/START_RINGER/) timbres++
  }
  END {
    sonaron = permitidas > timbres ? permitidas : timbres
    printf "Telecom confirma %d llamadas: %d sonaron.\n", confirmadas, timbres
    printf "Llamadas: %d. Respondidas: %d. Sonaron: %d. Respuesta más lenta: %d ms.\n", llamadas, respuestas, sonaron, maximo
    print "Tiempos en ms, por orden:" tiempos
    if (sonaron) print "FALLO: han sonado llamadas. Comprueba que en Ajustes no esté elegido «Solo avisarme»."
    if (lentas) printf "FALLO: han tardado %d ms o más: %d.\n", limite, lentas
    if (respuestas != llamadas) print "FALLO: el número de respuestas no coincide con el de llamadas."
    if (sonaron || lentas || respuestas != llamadas) exit 1
    if (confirmadas != llamadas) exit 2
    print "BIEN"
  }' <<<"$registro" || {
  (($? == 2)) && no_se_puede "Telecom no dice qué pasó con todas las llamadas"
  exit 1
}
