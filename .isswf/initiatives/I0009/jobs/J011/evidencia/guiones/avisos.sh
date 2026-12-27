# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
caso(){ echo "== $1"; limpia; }
ver(){ sh_ dumpsys notification --noredact | grep -E "android.title=|android.text=|timeout=" | grep -v '=null' | tr -s ' '; }
fin(){ echo "-- filas"; q "select numero_nacional,resultado,modo_aplicado,nivel_aviso,puntuacion,motivos from evento_llamada order by id"; echo "-- avisos"; ver_app; }
ver_app(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
h(){ hora "$1" >/dev/null; }

caso "C1 móvil tras 400 en la misma franja"; h 122810002026.00; probar 400123456; h 122810302026.00; probar 612345678; fin
caso "C1- móvil sin 400 previo"; h 122810302026.00; probar 612345678; fin
caso "C1- contacto tras 400"; a shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n: >/dev/null
ID=$(a shell content query --uri content://com.android.contacts/raw_contacts --projection _id | tail -1 | grep -oE '_id=[0-9]+' | cut -d= -f2)
a shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:$ID --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678 >/dev/null
h 122810002026.00; probar 400123456; h 122810302026.00; probar 612345678; fin
a shell content delete --uri "content://com.android.contacts/raw_contacts/$ID?caller_is_syncadapter=true" >/dev/null
caso "C2 fijo tras 400"; h 122810002026.00; probar 400123456; h 122810302026.00; probar 912345678; fin
caso "C2 fijo con el máximo de señales"; h 122810002026.00; probar 912345678; h 122910002026.00; probar 400123456; h 122910102026.00; probar 400000000; h 122910202026.00; probar 687654321; h 122910302026.00; probar 912345678; fin
caso "C3 fijo dos horas después, sin otra señal"; h 122810002026.00; probar 400123456; h 122812002026.00; probar 912345678; fin
caso "C11 móvil en rojo"; h 122810002026.00; probar 400123456; probar 400000000; probar 687654321; probar 612345678; fin
