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
echo "== C13 no era publicidad"
limpia; h 122910002026.00; probar 400123456; entrar; detalle $(id 400123456) 4; busca '¿No era publicidad? Avísanos'; toca '¿No era publicidad? Avísanos' 3; textos | grep -i gracias
sh_ input keyevent HOME; sh_ am kill $P; probar 400123456; probar 400000000; ver; filas; q "select numero_nacional,respuesta,solo_local from etiqueta_usuario"
echo "== C6 «Publicidad» desde la notificación, con la app muerta"
limpia; probar 612345678 c 7; ver; sh_ input keyevent HOME; sh_ am kill $P; echo "pid=$(sh_ pidof $P)"
sh_ cmd statusbar expand-notifications; sleep 3
volcado; python3 -I $S/ui.py centro $S/p.xml PUBLICIDAD >/dev/null || desplegar '¿Quién te ha llamado?'
toca PUBLICIDAD 1; ver; echo "delante: $(sh_ dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' | head -1 | grep -oE '[a-z0-9.]+/[^ ]+')"
sleep 6; echo "-- a los 6 s"; ver; q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"; sh_ cmd statusbar collapse; probar 612345678
