# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: componer.sh <api>: una imagen de 360 px por pantalla y aspecto, con sus páginas una debajo de otra.
W=$HOME/Work/adios-llamadas-molestas-worktrees/i0009-j011/.isswf/initiatives/I0009/jobs/J011/capturas
mkdir -p $W; cd $HOME/.cache/i0009-j011/capturas/a$1 || exit 1
for f in *.png; do [[ $f =~ -[0-9]\.png$ ]] && continue; n=${f%.png}
  p=($n.png); for i in 2 3 4 5 6 7 8; do [ -f $n-$i.png ] && p+=($n-$i.png); done
  [[ $n == silenciados-* ]] && p=(${p[@]:0:2})
  magick ${p[@]} -append -strip -colors 64 PNG8:$W/a$1-$n.png
done
