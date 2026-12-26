# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
CAP=~/Work/adios-llamadas-molestas-worktrees/i0009-j003/.isswf/initiatives/I0009/jobs/J003/capturas
mkdir -p $CAP $S/arbol
variante(){ # claro|oscuro|grande
  case $1 in
    oscuro) sh_ cmd uimode night yes >/dev/null; sh_ settings put system font_scale 1.0;;
    claro) sh_ cmd uimode night no >/dev/null; sh_ settings put system font_scale 1.0;;
    grande) sh_ cmd uimode night no >/dev/null; sh_ settings put system font_scale 2.0;;
  esac; sleep 2; }
pantalla(){ sh_ wm size 720x1280; sh_ wm density 320; sleep 2; }
foto(){ # fichero: la página visible, a 360 px
  a exec-out screencap -p > $S/f.png; magick $S/f.png -resize 360x -strip -colors 128 PNG8:$1; }
# toda la pantalla, desplazando: una sola imagen de 360 px; el árbol de cada página, aparte
pagina(){ # nombre
  local i=0 antes='' ahora; rm -f $S/pg-*.png; : > $S/arbol/$1.txt
  while [ $i -lt 14 ]; do
    volcado; ahora=$(python3 -I $S/ui.py textos $S/p.xml)
    [ "$ahora" = "$antes" ] && break; antes=$ahora
    python3 -I $S/arbol.py $S/p.xml >> $S/arbol/$1.txt
    foto $S/pg-$(printf %02d $i).png; i=$((i+1)); baja
  done
  magick $S/pg-*.png -append -strip -colors 128 PNG8:$CAP/$1.png; echo "$1: $i páginas"; }
inicio(){ sh_ am start -f 0x10008000 -n $P/.ActividadPrincipal >/dev/null; sleep 3; }
ficha(){ sh_ am start -f 0x10008000 -n $P/.ActividadPrincipal -d adiosllamadas://llamada/$1 --el id_llamada $1 >/dev/null; sleep 3; }
