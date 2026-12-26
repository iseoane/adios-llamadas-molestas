# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
h(){ hora "$1" >/dev/null; }
echo "== C9 conocido: sin avisos, tampoco el de desconocido, ni pregunta"
limpia; h 122810002026.00; probar 400123456; h 122810302026.00; probar 612345678; echo "-- antes"; ver
entrar; detalle $(id 612345678) 4; busca 'Alguien que conozco'; toca 'Alguien que conozco' 3; textos | grep 'No te avisaremos'
q "insert or replace into ajustes values('avisar_desconocidos','true')"; sh_ input keyevent HOME; sh_ am force-stop $P
h 122910002026.00; probar 400123456; probar 612345678; probar 687654322; echo "-- después"; ver; filas | tail -3
probar 612345678 c 7; echo "-- contestada"; ver; q "select numero_nacional,respuesta from etiqueta_usuario"
