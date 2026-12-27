# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
echo "== C5- sin pregunta: sin contestar, 2 s y 400 contestado"
limpia; probar 600000000; probar 600000001 c 2; probar 400123456 c 7; ver
echo "== C5- sin pregunta: contacto contestado"
limpia; a shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n: >/dev/null
ID=$(a shell content query --uri content://com.android.contacts/raw_contacts --projection _id | tail -1 | grep -oE '_id=[0-9]+' | cut -d= -f2)
a shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:$ID --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678 >/dev/null
probar 612345678 c 7; ver; filas
a shell content delete --uri "content://com.android.contacts/raw_contacts/$ID?caller_is_syncadapter=true" >/dev/null
