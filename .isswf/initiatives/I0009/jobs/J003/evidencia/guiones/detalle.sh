# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: detalle.sh <avd> <apk release> <letra>...  Confirmaciones del detalle a 360 x 640 dp, con la opción pulsada arriba del todo.
export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk} ANDROID_SERIAL=emulator-5554
source ~/.cache/j003-trabajo/emu.sh
W=~/Work/adios-llamadas-molestas-worktrees/i0009-j003/.isswf/initiatives/I0009/jobs/J003/evidencia/sonda
avd=$1; apk=$2; shift 2
pgrep -x qemu-system-x86 >/dev/null || arrancar $avd
a install -r -t $apk | tail -1
sh_ dumpsys accessibility | grep -q 'label=Sonda' || bash $W/construir.sh | tail -1
sh_ wm size 720x1280; sh_ wm density 320
# sube la opción hasta debajo de la barra de estado y la pulsa
arriba(){ busca "$1" || { echo "NO ESTÁ $1"; return 1; }; read x y < <(python3 -I $S/ui.py centro $S/p.xml "$1"); [ $y -gt 200 ] && { sh_ input swipe 680 $y 680 150 1800; sleep 1; }; volcado; read x y < <(python3 -I $S/ui.py centro $S/p.xml "$1"); echo "   pulso «$1» en $x,$y"; marca; sh_ input tap $x $y; sleep 4; oido | grep ANUNCIADO | cut -c1-110 || true; textos > $S/ahora.txt; }
mira(){ grep -q "$1" $S/ahora.txt && echo "   «$1» está a la vista" || echo "   «$1» NO está a la vista"; }
for letra in "$@"; do
  sh_ settings put system font_scale 1.0; limpia; probar 612345678 c 8; entrar; sh_ settings put system font_scale $letra; sleep 1
  i=$(q "select id from evento_llamada limit 1"); sh_ am force-stop $P
  echo "== letra $letra, responder"; detalle $i 3; arriba 'No lo sé'; mira 'De acuerdo'
  echo "== letra $letra, devolución"; sh_ am force-stop $P; detalle $i 3; busca 'Le devolví la llamada'; toca 'Le devolví la llamada' 2
  for i2 in 1 2 3 4; do volcado; python3 -I $S/ui.py textos $S/p.xml | grep -q 'No daba señal\|no daba\|tono' && break; baja; done
  opcion=$(sed -n 's/.*name="devolucion_sin_tono">\(.*\)<.*/\1/p' ~/Work/adios-llamadas-molestas-worktrees/i0009-j003/androidApp/src/main/res/values/strings.xml)
  arriba "$opcion"; mira "$(sed -n 's/.*name="devolucion_anotada">\(.*\)<.*/\1/p' ~/Work/adios-llamadas-molestas-worktrees/i0009-j003/androidApp/src/main/res/values/strings.xml)"
done
sh_ settings put system font_scale 1.0; sh_ wm size reset; sh_ wm density reset; sh_ settings delete secure enabled_accessibility_services >/dev/null
