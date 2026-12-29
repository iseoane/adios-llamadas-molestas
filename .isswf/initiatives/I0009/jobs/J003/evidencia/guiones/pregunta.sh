# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
echo "== C5- sin pregunta: sin contestar, 2 s y 400 contestado"
limpia; probar 600000000; probar 600000001 c 2; probar 400123456 c 7; ver
echo "== C5- sin pregunta: contacto contestado"
limpia; a shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n: >/dev/null
ID=$(a shell content query --uri content://com.android.contacts/raw_contacts --projection _id | tail -1 | grep -oE '_id=[0-9]+' | cut -d= -f2)
a shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:$ID --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678 >/dev/null
probar 612345678 c 7; ver; filas
a shell content delete --uri "content://com.android.contacts/raw_contacts/$ID?caller_is_syncadapter=true" >/dev/null
echo "== C5 pregunta y C6 Publicidad desde la notificación, app muerta"
limpia; probar 612345678 c 7; ver
sh_ dumpsys notification --noredact | grep -B2 -A40 'NotificationRecord.*adiosll' | grep -E 'timeout=|actions=|\[[0-9]\] ' | head
sh_ input keyevent HOME; sh_ am kill $P; echo "pid=$(sh_ pidof $P)"
sh_ cmd statusbar expand-notifications; sleep 2; textos | grep -E 'Quién|612|Publicidad|Conocido|Otro|Responder'; a exec-out screencap -p > $S/29-pregunta.png
toca Publicidad 1; ver; textos | grep -i gracias
echo "actividad: $(sh_ dumpsys activity activities | grep -E 'mResumedActivity' | head -2)"
sleep 6; echo "-- a los 6 s"; ver
q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"
sh_ cmd statusbar collapse; probar 612345678
echo "== C5- número ya respondido como conocido: sin pregunta"
q "update etiqueta_usuario set respuesta='CONOCIDO'; delete from numero_silenciado"; sh_ rm -f /data/data/$P/files/numeros_silenciados; sh_ am force-stop $P
probar 612345678 c 7; ver
