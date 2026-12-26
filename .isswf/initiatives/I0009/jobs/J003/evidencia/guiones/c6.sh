# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
h(){ hora "$1" >/dev/null; }
echo "== C6 «Publicidad» desde la notificación, con la app muerta"
limpia; probar 612345678 c 7; ver; sh_ input keyevent HOME; sh_ am kill $P; echo "pid=$(sh_ pidof $P)"
sh_ cmd statusbar expand-notifications; sleep 3
volcado; python3 -I $S/ui.py centro $S/p.xml PUBLICIDAD >/dev/null || desplegar '¿Quién te ha llamado?'
toca PUBLICIDAD 1; ver; echo "delante: $(sh_ dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' | head -1 | grep -oE '[a-z0-9.]+/[^ ]+')"
sleep 6; echo "-- a los 6 s"; ver; q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"; sh_ cmd statusbar collapse; probar 612345678
