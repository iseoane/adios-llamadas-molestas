# SPDX-License-Identifier: GPL-3.0-or-later
# Lo que faltó en alm_api29: la pregunta que se va a los 30 minutos (espera real), casos sin permisos y con fallos al guardar, y los demás aspectos.
C=$HOME/.cache/i0009-j011; G=$C/guiones; S=$C/sal
export ANDROID_HOME=$HOME/Android/Sdk PYTHONPATH=$G; A=$ANDROID_HOME/platform-tools/adb; cd $C
paso(){ echo "== $1 $(date +%T) carga=$(cut -d' ' -f1 /proc/loadavg)"; }
avisa(){ echo "== $1 $(date +%T)"; timeout 30 $A shell dumpsys notification --noredact | python3 -I $G/avisos.py; }
bash $G/espera-mem.sh 4500 120 || exit 9; bash $G/arrancar.sh alm_api29 || exit 8
timeout 30 $A root; sleep 3; timeout 60 $A wait-for-device; timeout 120 $A install -r -t $C/apk/androidApp-release.apk || exit 7
paso datos; timeout 300 python3 -u $G/recorrido.py datos 29 > $S/datos2-api29.txt 2>&1 || exit 6
(cd $G; python3 -c "
import sys; sys.argv=['x','x','29']
from recorrido import *
llama('622222222', contesta=8)"); T=$SECONDS; avisa inicio > $S/espera-api29.txt; grep -m1 '622 222 222' $S/espera-api29.txt || { echo 'sin pregunta'; }
( while [ $((SECONDS-T)) -lt 1740 ]; do sleep 5; done; avisa "+$((SECONDS-T)) s"; while [ $((SECONDS-T)) -lt 1865 ]; do sleep 5; done; avisa "+$((SECONDS-T)) s" ) >> $S/espera-api29.txt 2>&1 &
E=$!
paso dificiles; timeout 900 python3 -u $G/recorrido.py dificiles 29 > $S/dificiles-api29.txt 2>&1; echo "salida $?"
paso pantallas; SOLO='oscuro claro-200' timeout 1500 python3 -u $G/recorrido.py pantallas 29 > $S/pantallas3-api29.txt 2>&1; echo "salida $?"
paso espera; wait $E
paso fijo; timeout 200 python3 -u $G/fijo.py 29 > $S/fijo-api29.txt 2>&1; echo "salida $?"
paso bienvenida; SOLO='claro oscuro claro-200' timeout 600 python3 -u $G/recorrido.py bienvenida 29 > $S/recorrido-bienvenida2-api29.txt 2>&1; echo "salida $?"
$A emu kill >/dev/null 2>&1; timeout 60 tail --pid=$(cat $C/alm_api29.pid) -f /dev/null; paso FIN
