# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: normal.sh <avd> <apk release> <letra>...  Anuncios en una pantalla de 360 x 640 dp.
export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk} ANDROID_SERIAL=emulator-5554
source ~/.cache/j003-trabajo/emu.sh
W=~/Work/adios-llamadas-molestas-worktrees/i0009-j003/.isswf/initiatives/I0009/jobs/J003/evidencia/sonda
avd=$1; apk=$2; shift 2; F=/data/data/$P/files
[ -n "$ENCENDIDO" ] || arrancar $avd
a install -r -t $apk >/dev/null; bash $W/construir.sh | tail -1
sh_ wm size 720x1280; sh_ wm density 320; sh_ wm size; sh_ wm density
# el último botón «Dejar de silenciar» a la vista
ultimo(){ python3 -I - $S/p.xml <<'E'
import re,sys,xml.etree.ElementTree as T
b=[(list(map(int,re.findall(r'\d+',n.get('bounds')))),n.get('content-desc')) for n in T.parse(sys.argv[1]).getroot().iter('node') if 'Dejar de silenciar' in (n.get('content-desc')or'')]
b=[x for x in b if x[0][3]-x[0][1]>60]
if b:
    (x1,y1,x2,y2),d=max(b,key=lambda t:t[0][1]);print((x1+x2)//2,(y1+y2)//2,d.replace('\u00a0',' '))
E
}
if [ -z "$SIN_CRITERIO_9" ]; then
limpia; probar 600000009
echo "== control del criterio 9: un desconocido sin 400 previo, con «Avisarme también de ellos» encendido"
q "insert or replace into ajustes values('avisar_desconocidos','true')"; sh_ am kill $P; probar 600000008
sh_ dumpsys notification --noredact | python3 -I $S/avisos.py
sh_ dumpsys notification --noredact | grep -E '^ *mTimeout|timeout=' | head -3
fi
limpia; llamar 687654321 2
for n in 600000000 600000001 600000002 612345678; do llamar $n 2; done
for letra in "$@"; do
  sh_ settings put system font_scale 1.0; entrar
  for n in '600 000 000' '600 000 001' '600 000 002' '612 345 678'; do
    sh_ am force-stop $P; abrir 2; busca "Número desconocido, $n"; toca "Número desconocido, $n" 2
    busca 'Silenciar este número' && toca 'Silenciar este número' 2
  done
  sh_ settings put system font_scale $letra
  echo "== letra $letra, control: silenciar en el detalle"; sh_ am force-stop $P; abrir 3; busca 'Número desconocido, 687 654 321'; toca 'Número desconocido, 687 654 321' 3
  busca 'Silenciar este número'; marca; toca 'Silenciar este número' 4; oido | grep 'ANUNCIADO.*Silenciado' || echo '   SIN ANUNCIO'
  toca 'Dejar de silenciar' 3
  sh_ am force-stop $P; abrir 3; toca Ajustes 3
  echo "== letra $letra, fallo al guardar con el botón abajo del todo"
  busca 'Dejar de silenciar'; sleep 1; read x y d < <(ultimo); sh_ input swipe 600 $((y)) 600 $((y+1100-y)) 1500; sleep 1; volcado; read x y d < <(ultimo)
  sh_ "rm -rf $F/numeros_silenciados; mkdir $F/numeros_silenciados; touch $F/numeros_silenciados/x; chmod 755 $F/numeros_silenciados"
  echo "   pulso «$d» en $x,$y"; marca; sh_ input tap $x $y; sleep 4; oido | grep ANUNCIADO || echo '   SIN ANUNCIO'
  textos | grep -q 'No se ha podido' && echo '   el mensaje está a la vista' || echo '   el mensaje NO está a la vista'
  sh_ "rm -rf $F/numeros_silenciados"; sh_ am force-stop $P; abrir 3; toca Ajustes 3
  for quedan in 4 3 2 1; do
    busca 'Si otro bloquea' ; read x y d < <(ultimo)
    [ -z "$x" ] && { sh_ input swipe 360 500 360 900 400; sleep 1; volcado; read x y d < <(ultimo); }
    echo "== letra $letra, $quedan silenciados: pulso «$d» en $x,$y"
    marca; sh_ input tap $x $y; sleep 4; oido | grep ANUNCIADO || echo "   SIN ANUNCIO"
    a exec-out screencap -p > $S/n-$avd-$letra-$quedan.png
    textos | grep -q 'volverá a sonar' && echo "   el mensaje está a la vista" || echo "   el mensaje NO está a la vista"
  done
done
sh_ settings put system font_scale 1.0; sh_ wm size reset; sh_ wm density reset
sh_ settings delete secure enabled_accessibility_services >/dev/null
