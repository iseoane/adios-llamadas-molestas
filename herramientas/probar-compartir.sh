#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Recorre lo de compartir en un emulador contra el servidor del ordenador: alta, envío, corrección, retirada,
# lista, servidor parado y borrado sin red. Después comprueba los registros y que la app compilada sin
# dirección no se conecta ni deja tareas. Todo con una base nueva en una carpeta temporal y números de ejemplo.
# Uso: mise exec -- herramientas/probar-compartir.sh <emulador>
#
# Necesita las herramientas del servidor (`npm ci --prefix backend --ignore-scripts`).
#
# Sale con:
#   0  todo va bien
#   1  algo falla, y dice qué
#   2  no se ha podido medir
set -Eeuo pipefail

cd "$(dirname "$0")/.."
# shellcheck source=herramientas/emulador.sh
source herramientas/emulador.sh

readonly PRUEBA=io.github.iseoane.adiosllamadas.envio.RecorridoCompartirTest
readonly DIRECCION=127.0.0.1:8787 # La que lleva la app; `adb reverse` la trae al puerto del servidor.
readonly CODIGO=K7QM2XPA          # El mismo que usa la prueba.
readonly MARCADO=912345678
readonly OTROS=5 # Los dispositivos que hacen falta para que un número entre en la lista.
# Con y sin los espacios con los que la app los escribe.
readonly NUMEROS='612 ?345 ?678|600 ?000 ?001|912 ?345 ?678'
# La dirección, seguida de su puerto como sale en una dirección web o en un error de conexión de Android,
# «/127.0.0.1 (port 8787)». Sin el puerto, coincidiría con lo que Android escribe por su cuenta.
readonly DIRECCION_REGISTRADA='127\.0\.0\.1(:| \(port )8787'
readonly TAREA="^ *JOB .*$APP/" # Android 10 y 17 no la escriben igual.
readonly WRANGLER=backend/node_modules/.bin/wrangler

servidor= # El proceso del servidor, que encabeza su grupo.
puerto_servidor=

parar_servidor() {
  [[ -n $servidor ]] || return 0
  kill -TERM -- "-$servidor" 2>/dev/null || kill -TERM "$servidor" 2>/dev/null || true
  local i
  for ((i = 0; i < 40; i++)); do
    kill -0 -- "-$servidor" 2>/dev/null || break
    sleep 0.25
  done
  kill -KILL -- "-$servidor" 2>/dev/null || true
  wait "$servidor" 2>/dev/null || true
  servidor=
}

# shellcheck disable=SC2329 # Se llama desde la trampa de salida.
limpiar() {
  trap '' INT TERM HUP QUIT
  trap - ERR
  set +e
  parar_orden_en_curso
  # Para saber qué pasó si se sale antes de mirar los registros.
  [[ -z $serie || -s $registros ]] || timeout 30 "$ADB" -s "$serie" logcat -d >"$registros" 2>/dev/null
  parar_emulador
  parar_servidor
  [[ -n $temporal ]] && rm -rf "$temporal"
}

fallo() {
  echo "FALLO: $1. Registros en $carpeta" >&9
  exit 1
}

wrangler() {
  acotada "$LIMITE_ORDEN_S" "$WRANGLER" "$@" --local --persist-to "$temporal/base" --config backend/wrangler.jsonc
}

puerto_sin_usar() {
  local puerto
  for ((puerto = $1; puerto < $1 + 50; puerto++)); do
    escucha "$puerto" || {
      echo "$puerto"
      return
    }
  done
  return 1
}

arrancar_servidor() {
  local puerto_inspector fin
  puerto_inspector=$(puerto_sin_usar 9330) || no_se_puede "no hay puertos libres"
  setsid "$WRANGLER" dev --local --persist-to "$temporal/base" --config backend/wrangler.jsonc --test-scheduled \
    --ip 127.0.0.1 --port "$puerto_servidor" --inspector-port "$puerto_inspector" \
    --show-interactive-dev-session=false </dev/null >>"$registro_servidor" 2>&1 9>&- &
  servidor=$!
  fin=$((SECONDS + 90))
  while kill -0 "$servidor" 2>/dev/null && ((SECONDS < fin)); do
    curl -sf -o /dev/null --max-time 5 "http://127.0.0.1:$puerto_servidor/v1/lista" && return 0
    sleep 1
  done
  no_se_puede "el servidor no arranca. Mira $registro_servidor"
}

# Las filas de una consulta, una por línea y con las columnas separadas por «|».
consultar() {
  local respuesta
  respuesta=$(wrangler d1 execute BASE --json --command "$1") || no_se_puede "no se puede consultar la base"
  node -e 'const [{results}] = JSON.parse(require("fs").readFileSync(0, "utf8"));
    for (const fila of results) console.log(Object.values(fila).join("|"));' <<<"$respuesta"
}

# $1: qué se comprueba; $2: la consulta; $3: lo que tiene que dar.
guarda() {
  local obtenido
  obtenido=$(consultar "$2")
  [[ $obtenido == "$3" ]] || fallo "$1: el servidor tiene «$obtenido» y se esperaba «$3»"
  echo "  servidor: $1"
}

resumen() {
  printf '%s' "$1" | sha256sum | cut -d' ' -f1
}

fase() {
  echo "Fase «$1»…"
  salida=$carpeta/fase-$1.txt
  acotada 600 "$ADB" -s "$serie" shell am instrument -w -r -e recorrido si -e class "$PRUEBA#$1" "$EJECUTOR" \
    >"$salida" 2>&1 || no_se_puede "adb ha fallado en la fase $1. Salida en $salida"
  ! grep -q '^INSTRUMENTATION_STATUS_CODE: -[34]' "$salida" || no_se_puede "la fase $1 se ha saltado"
  local juicio estado=0
  juicio=$(trap - ERR EXIT; juzgar) || estado=$?
  ((estado == 0)) && return
  echo "$juicio" >&9
  exit "$estado"
}

# Cinco móviles inventados marcan el mismo número.
simular_otros_moviles() {
  local i secreto hora estado cuerpo
  hora=$(date -u +%Y-%m-%dT%H)
  for ((i = 1; i <= OTROS; i++)); do
    secreto=$(printf 'c%063d' "$i")
    estado=$(curl -s -o /dev/null -w '%{http_code}' --max-time 20 -H "Authorization: Bearer $secreto" \
      -d "{\"codigo\":\"SIMUL00$i\"}" "http://127.0.0.1:$puerto_servidor/v1/alta")
    [[ $estado == 204 ]] || no_se_puede "el móvil simulado $i no se puede dar de alta ($estado)"
    cuerpo="{\"llamadas\":[{\"id\":\"$(printf '%032d' "$i")\",\"numero\":\"$MARCADO\",\"hora\":\"$hora\",\"orden\":1,"
    cuerpo+='"resultado":"CONTESTADA","conversacion":"CORTA","respuesta":"PUBLICIDAD","senales":[]}],"bajas":[]}'
    estado=$(curl -s --max-time 20 -H "Authorization: Bearer $secreto" -d "$cuerpo" \
      "http://127.0.0.1:$puerto_servidor/v1/llamadas")
    [[ $estado == '{"rechazadas":[]}' ]] || no_se_puede "el servidor no acepta la llamada simulada $i: $estado"
  done
  curl -sf -o /dev/null --max-time 60 "http://127.0.0.1:$puerto_servidor/__scheduled" ||
    no_se_puede "la tarea programada del servidor falla"
}

# $1: los registros. `grep` sale con 1 si no encuentra nada, y con 2 si no ha podido buscar.
sin_patrones() {
  local patron estado
  for patron in "$CODIGO" "$DIRECCION_REGISTRADA" '/v1/' "$NUMEROS"; do
    estado=0
    grep -Eq -- "$patron" "$1" || estado=$?
    ((estado != 0)) || fallo "los registros contienen «$patron»"
    ((estado == 1)) || no_se_puede "no se han podido revisar los registros"
  done
}

comprobar_registros() {
  en_emulador logcat -d >"$registros"
  grep -q 'TestRunner.*borrarSinRed' "$registros" && grep -q 'TestRunner.*compartir(' "$registros" ||
    no_se_puede "los registros del emulador no cubren todo el recorrido"
  sin_patrones "$registros"
  # El secreto no se conoce: se busca cualquier cadena cuyo resumen sea el que guardó el servidor.
  node -e 'const fs = require("fs"), {createHash} = require("crypto");
    const texto = fs.readFileSync(process.argv[1], "utf8");
    const resumen = (s) => createHash("sha256").update(s).digest("hex");
    process.exit((texto.match(/[0-9a-f]{64}/g) ?? []).some((s) => resumen(s) === process.argv[2]) ? 1 : 0);' \
    "$registros" "$1" || fallo "los registros contienen el secreto"
  echo "  registros: sin el secreto, el código, la dirección ni ningún número"
}

red() {
  en_emulador shell svc wifi "$1"
  en_emulador shell svc data "$1"
}

tareas() {
  en_emulador shell dumpsys jobscheduler >"$carpeta/tareas.txt" || no_se_puede "no se pueden mirar las tareas"
  # `dumpsys` sale con 0 aunque el servicio no conteste: sin esta línea no se ha leído la lista.
  grep -q '^Registered [0-9]* jobs:' "$carpeta/tareas.txt" || no_se_puede "no se pueden leer las tareas"
  grep -c "$TAREA" "$carpeta/tareas.txt" || true
}

esperar_tareas() { # $1: «alguna» o «ninguna»
  local fin=$((SECONDS + 90)) cuantas
  while ((SECONDS < fin)); do
    # Quien llama usa `||`, que desactiva `set -e` aquí dentro: un fallo al mirar tiene que salir a mano.
    cuantas=$(tareas) || exit 2
    [[ $cuantas =~ ^[0-9]+$ ]] || no_se_puede "no se pueden contar las tareas"
    if [[ $1 == ninguna ]]; then
      ((cuantas > 0)) || return 0
    else
      ((cuantas == 0)) || return 0
    fi
    sleep 2
  done
  return 1
}

peticiones() {
  grep -cE '(GET|POST) /v1/' "$registro_servidor" || true
}

abrir_app() {
  en_emulador shell am start -W -n "$APP/.ActividadPrincipal" >/dev/null
}

instalar() {
  en_emulador install -r -t "$1" >/dev/null || no_se_puede "no se puede instalar $1"
}

# La app sin dirección, instalada encima de la que tenía su tarea. $1: «sin abrirla» o «al abrirla».
comprobar_sin_direccion() {
  instalar "${APKS[0]}"
  red disable
  abrir_app
  esperar_tareas alguna || no_se_puede "la app con dirección no deja ninguna tarea"
  en_emulador shell input keyevent HOME
  instalar "$temporal/sin-direccion.apk"
  local antes
  antes=$(peticiones)
  ((antes > 0)) || no_se_puede "el registro del servidor no anota las peticiones"
  if [[ $1 == "al abrirla" ]]; then
    abrir_app
    esperar_tareas ninguna || fallo "sin dirección, al abrir la app quedan tareas programadas"
  fi
  red enable
  esperar_tareas ninguna || fallo "sin dirección, quedan tareas programadas ($1)"
  sleep 5
  [[ $(peticiones) == "$antes" ]] || fallo "sin dirección, la app ha hecho peticiones ($1)"
  echo "  sin dirección, $1: ni tareas ni peticiones"
}

(($# == 1)) || no_se_puede "uso: herramientas/probar-compartir.sh <emulador>"
readonly avd=$1
comprobar_emulador
[[ -x $WRANGLER ]] || no_se_puede "faltan las herramientas del servidor: npm ci --prefix backend --ignore-scripts"
command -v node >/dev/null && command -v curl >/dev/null || no_se_puede "faltan node o curl"

# Una orden que falla no puede confundirse con una prueba que falla.
trap 'no_se_puede "ha fallado una orden, en la línea $LINENO"' ERR
trap limpiar EXIT
trap 'no_se_puede "se ha interrumpido"' INT TERM HUP QUIT

readonly carpeta=build/probar-compartir/$avd-$(date +%Y%m%d-%H%M%S)
mkdir -p "$carpeta"
readonly registro_emulador=$carpeta/emulador.log registro_servidor=$carpeta/servidor.log registros=$carpeta/logcat.txt
temporal=$(mktemp -d "$PWD/$carpeta/temporal.XXXXXX")
# Sin preguntas, sin estadísticas y sin escribir fuera de la carpeta temporal.
export CI=true WRANGLER_SEND_METRICS=false WRANGLER_LOG_PATH="$temporal/wrangler.log"

compilar() {
  acotada "$LIMITE_COMPILAR_S" ./gradlew --no-daemon --max-workers=2 -q --console=plain \
    -Pkotlin.compiler.execution.strategy=in-process "$@" || no_se_puede "la compilación ha fallado"
}

echo "Compilando sin dirección y con ella…"
compilar -PdireccionServidor= :androidApp:assembleDebug
cp "${APKS[0]}" "$temporal/sin-direccion.apk"
compilar "-PdireccionServidor=http://$DIRECCION" :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest

echo "Preparando la base y el servidor…"
wrangler d1 migrations apply BASE >>"$registro_servidor" 2>&1 || no_se_puede "las migraciones fallan"
invitaciones="('$(resumen "$CODIGO")')"
for ((i = 1; i <= OTROS; i++)); do invitaciones+=",('$(resumen "SIMUL00$i")')"; done
consultar "INSERT INTO invitacion (resumen_codigo) VALUES $invitaciones" >/dev/null
puerto_servidor=$(puerto_sin_usar 8790) || no_se_puede "no hay puertos libres"
arrancar_servidor

comprobar_memoria
acotada 60 "$ADB" start-server >/dev/null 2>&1 || no_se_puede "adb no arranca"
arrancar_y_preparar
en_emulador reverse tcp:8787 "tcp:$puerto_servidor" >/dev/null
en_emulador logcat -G 16M
en_emulador logcat -c

fase compartir
guarda "un dispositivo, el de la app" "SELECT count(*) FROM dispositivo" 1
secreto_guardado=$(consultar "SELECT resumen_secreto FROM dispositivo")
[[ $secreto_guardado =~ ^[0-9a-f]{64}$ ]] || no_se_puede "no se puede leer el resumen del secreto"
guarda "la llamada compartida" "SELECT numero, respuesta, conversacion FROM llamada" "612345678|PUBLICIDAD|CORTA"
fase corregir
guarda "la corrección" "SELECT numero, respuesta, conversacion FROM llamada" "612345678|ESTAFA|CORTA"
fase retirar
guarda "la llamada retirada" "SELECT count(*) FROM llamada" 0

simular_otros_moviles
guarda "el número marcado por $OTROS, en la lista" \
  "SELECT publicado FROM reputacion_numero WHERE numero = '$MARCADO'" AVISAR
fase bajarLista

parar_servidor
! escucha "$puerto_servidor" || no_se_puede "el servidor sigue en marcha"
fase sinServidor
guarda "nada nuevo con el servidor parado" "SELECT count(*) FROM llamada WHERE numero = '600000001'" 0
arrancar_servidor
fase seguirConServidor
guarda "la llamada que esperaba" "SELECT respuesta FROM llamada WHERE numero = '600000001'" PUBLICIDAD

fase borrarSinRed
guarda "sin el dispositivo de la app" "SELECT count(*) FROM dispositivo" "$OTROS"
guarda "sin sus llamadas" "SELECT count(*), count(*) FILTER (WHERE numero = '$MARCADO') FROM llamada" "$OTROS|$OTROS"

comprobar_registros "$secreto_guardado"
comprobar_sin_direccion "sin abrirla"
comprobar_sin_direccion "al abrirla"

echo "BIEN: el recorrido entero. Registros en $carpeta"
