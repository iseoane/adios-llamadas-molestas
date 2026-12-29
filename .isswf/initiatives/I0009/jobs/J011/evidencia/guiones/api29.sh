# SPDX-License-Identifier: GPL-3.0-or-later
# Todo lo de alm_api29 menos las pruebas de pantalla, con el emulador ya arrancado.
C=$HOME/.cache/i0009-j011; G=$C/guiones; S=$C/sal
export ANDROID_HOME=$HOME/Android/Sdk PYTHONPATH=$G
A=$ANDROID_HOME/platform-tools/adb
paso(){ echo "== $1 $(date +%T) carga=$(cut -d' ' -f1 /proc/loadavg)"; }
timeout 30 $A root; sleep 3; timeout 60 $A wait-for-device
timeout 30 $A shell 'getprop ro.build.version.sdk; settings get global auto_time; settings get system font_scale; cmd uimode night'
paso pruebas; timeout 1900 bash $G/pruebas-pantalla.sh $C/apk < /dev/null > $S/instrumentadas-api29.txt 2>&1
grep -E '^OK|^Tests run|^Time:|FAILURES' $S/instrumentadas-api29.txt
timeout 60 $A uninstall io.github.iseoane.adiosllamadas
timeout 30 $A shell 'settings put global auto_time 0; date 122810002026.00'
cd $G
paso actualizar; timeout 400 bash actualizar.sh 29 < /dev/null > $S/actualizacion-api29.txt 2>&1
paso llamadas; (source ./emu.sh; limpia; probar 400123456) < /dev/null > $S/calentamiento-api29.txt 2>&1
(cd ~/Work/adios-llamadas-molestas-worktrees/i0009-j011; timeout 300 bash herramientas/probar-llamadas-400.sh --sin-instalar < /dev/null > $S/400-api29.txt 2>&1; echo "salida $?" >> $S/400-api29.txt)
for s in avisos silencio plazo c9 pregunta_neg pregunta; do paso $s; timeout 500 bash $s.sh < /dev/null > $S/$s-api29.txt 2>&1; done
cd $C
cd $C
paso aviso_y_datos; timeout 300 python3 -u $G/recorrido.py datos 29 < /dev/null > $S/datos-api29.txt 2>&1
paso aviso; timeout 300 python3 -u $G/recorrido.py aviso 29 < /dev/null > $S/aviso-api29.txt 2>&1
paso csv; (cd $G; timeout 150 bash csv.sh llamadas-api29 < /dev/null > $S/csv-api29.txt 2>&1)
paso datos2; timeout 300 python3 -u $G/recorrido.py datos 29 < /dev/null > $S/datos-api29.txt 2>&1
paso pantallas-oscuro200; SOLO=oscuro-200 timeout 600 python3 -u $G/recorrido.py pantallas 29 < /dev/null > $S/pantallas2-api29.txt 2>&1
paso bienvenida; SOLO=oscuro-200 timeout 200 python3 -u $G/recorrido.py bienvenida 29 < /dev/null > $S/recorrido-bienvenida-api29.txt 2>&1
paso pantallas-claro; [ $(date +%H%M) -lt 1736 ] && SOLO=claro timeout 420 python3 -u $G/recorrido.py pantallas 29 < /dev/null > $S/pantallas-api29.txt 2>&1
paso fin
