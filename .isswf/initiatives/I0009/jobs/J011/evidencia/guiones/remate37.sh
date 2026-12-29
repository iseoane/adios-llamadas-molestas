# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: tras acabar Android 10: fijo marcado y observaciones en alm_api37.
C=$HOME/.cache/i0009-j011; G=$C/guiones; S=$C/sal; export ANDROID_HOME=$HOME/Android/Sdk PYTHONPATH=$G; A=$ANDROID_HOME/platform-tools/adb
o=$C/sal/huecos29.log
f=$((SECONDS+4500)); until grep -q '== FIN' $o; do [ $SECONDS -ge $f ] && exit 5; sleep 5; done; cat $o | tail -12
cd $C; bash $G/espera-mem.sh 4500 120 || exit 9; bash $G/arrancar.sh alm_api37 -gpu swiftshader_indirect || exit 8
timeout 30 $A root; sleep 3; timeout 60 $A wait-for-device; timeout 120 $A install -r -t $C/apk/androidApp-release.apk || exit 7
timeout 300 python3 -u $G/recorrido.py datos 37 > $S/datos2-api37.txt 2>&1; echo "datos $?"
timeout 120 python3 -u $G/entra.py 37 || exit 6
timeout 200 python3 -u $G/fijo.py 37 > $S/fijo-api37.txt 2>&1; echo "fijo $?"
timeout 200 python3 -u $G/remate37.py > $S/observaciones-api37.txt 2>&1; echo "remate $?"; cat $S/observaciones-api37.txt
timeout 30 $A shell 'cmd uimode night no; settings put system font_scale 1.0; settings put global auto_time 1'
$A emu kill >/dev/null 2>&1; timeout 60 tail --pid=$(cat $C/alm_api37.pid) -f /dev/null; echo FIN37
