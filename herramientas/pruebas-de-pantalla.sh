#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Arranca un emulador, ejecuta en él las pruebas de pantalla y lo para.
# Uso: herramientas/pruebas-de-pantalla.sh <emulador>|todos [clase]
#
#   <emulador>  nombre del emulador, como lo enseña `emulator -list-avds`
#   todos       alm_api29 y alm_api37, uno tras otro, aunque falle el primero
#   [clase]     nombre completo de una clase de pruebas (o clase#prueba); sin él, todas
#
# Sale con:
#   0  pasan todas las que se ejecutan; dice cuántas se han saltado
#   1  falla alguna, y dice cuáles
#   2  no se ha podido medir
# Con «todos», 1 si falla alguna en cualquiera de los dos; si no, 2 si alguno no se ha podido medir.
#
# PANTALLA_LIMITE_S cambia los segundos que puede durar la tanda (por defecto, 1800).
set -Eeuo pipefail

cd "$(dirname "$0")/.."
# shellcheck source=herramientas/emulador.sh
source herramientas/emulador.sh
readonly EMULADORES=(alm_api29 alm_api37)
readonly LIMITE_TANDA_S=${PANTALLA_LIMITE_S:-1800}

# shellcheck disable=SC2329 # Se llama desde la trampa de salida.
limpiar() {
  trap '' INT TERM HUP QUIT
  trap - ERR
  set +e
  parar_orden_en_curso
  parar_emulador
  [[ -n $temporal ]] && rm -rf "$temporal"
}

# Se llama a sí mismo una vez por emulador. Sin `acotada`: su `timeout` mataría a los 10 segundos de
# interrumpir a quien aún está parando el emulador.
pasar_todos() {
  local uno codigo peor=0 resumen=()
  for uno in "${EMULADORES[@]}"; do
    echo "== $uno =="
    codigo=0
    herramientas/pruebas-de-pantalla.sh "$uno" ${clase:+"$clase"} </dev/null 9>&- &
    en_curso=$!
    wait "$en_curso" || codigo=$?
    en_curso=
    case $codigo in
      0) resumen+=("$uno: pasan") ;;
      1) resumen+=("$uno: falla alguna") peor=1 ;;
      *)
        resumen+=("$uno: no se ha podido medir")
        ((peor == 1)) || peor=2
        ;;
    esac
  done
  echo "== Resumen =="
  printf '%s\n' "${resumen[@]}"
  exit "$peor"
}

(($# == 1 || $# == 2)) || no_se_puede "uso: herramientas/pruebas-de-pantalla.sh <emulador>|todos [clase]"
readonly avd=$1 clase=${2:-}
[[ $LIMITE_TANDA_S =~ ^[1-9][0-9]*$ ]] || no_se_puede "PANTALLA_LIMITE_S tiene que ser un número de segundos"
# El nombre de la clase pasa por la consola del emulador, que interpretaría otros caracteres.
[[ $clase =~ ^[A-Za-z0-9_.#]*$ ]] || no_se_puede "nombre de clase no válido: $clase"
[[ $avd == todos ]] || comprobar_emulador

# Una orden que falla no puede confundirse con una prueba que falla.
trap 'no_se_puede "ha fallado una orden, en la línea $LINENO"' ERR
trap limpiar EXIT
trap 'no_se_puede "se ha interrumpido"' INT TERM HUP QUIT

[[ $avd != todos ]] || pasar_todos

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

comprobar_memoria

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
