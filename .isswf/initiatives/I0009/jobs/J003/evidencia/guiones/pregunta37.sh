# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
echo "== C5 pregunta y C6 Publicidad desde la notificación, app muerta"
limpia; probar 612345678 c 7; ver
sh_ dumpsys notification --noredact | grep -B2 -A40 'NotificationRecord.*adiosll' | grep -E 'timeout=|actions=|\[[0-9]\] ' | head
sh_ input keyevent HOME; sh_ am kill $P; echo "pid=$(sh_ pidof $P)"
sh_ cmd statusbar expand-notifications; sleep 2; textos | grep -iE 'quién|612|publicidad|conocido|otro|responder'; a exec-out screencap -p > $S/29-pregunta.png
toca Publicidad 1; ver; textos | grep -i gracias
echo "actividad: $(sh_ dumpsys activity activities | grep -E 'mResumedActivity' | head -2)"
sleep 6; echo "-- a los 6 s"; ver
q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"
sh_ cmd statusbar collapse; probar 612345678
echo "== C5- número ya respondido como conocido: sin pregunta"
q "update etiqueta_usuario set respuesta='CONOCIDO'; delete from numero_silenciado"; sh_ rm -f /data/data/$P/files/numeros_silenciados; sh_ am force-stop $P; echo '-- tras force-stop no queda ningún aviso'; ver
probar 612345678 c 7; ver; filas | tail -1
