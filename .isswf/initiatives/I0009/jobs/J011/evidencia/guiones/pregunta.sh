# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
echo "== C5 pregunta y C6 Publicidad desde la notificación, app muerta"
limpia; probar 612345678 c 7; ver
sh_ dumpsys notification --noredact | grep -B2 -A40 'NotificationRecord.*adiosll' | grep -E 'timeout=|actions=|\[[0-9]\] ' | head
sh_ input keyevent HOME; sh_ am kill $P; echo "pid=$(sh_ pidof $P)"
sh_ cmd statusbar expand-notifications; sleep 2; textos | grep -E 'Quién|612|Publicidad|Conocido|Otro|Responder'; a exec-out screencap -p > $S/29-pregunta.png
volcado; python3 -I $S/ui.py centro $S/p.xml PUBLICIDAD >/dev/null || python3 -I $S/ui.py centro $S/p.xml Publicidad >/dev/null || { echo '(plegado: se despliega)'; desplegar '¿Quién te ha llamado?'; }; volcado; if python3 -I $S/ui.py centro $S/p.xml PUBLICIDAD >/dev/null; then toca PUBLICIDAD 1; else toca Publicidad 1; fi; ver; textos | grep -i gracias
echo "actividad: $(sh_ dumpsys activity activities | grep -E "ResumedActivity" | head -2)"
sleep 6; echo "-- a los 6 s"; ver
q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"
sh_ cmd statusbar collapse; probar 612345678
echo "== C5- número ya respondido como conocido: sin pregunta"
q "update etiqueta_usuario set respuesta='CONOCIDO'; delete from numero_silenciado"; sh_ rm -f /data/data/$P/files/numeros_silenciados; sh_ am force-stop $P
probar 612345678 c 7; ver
