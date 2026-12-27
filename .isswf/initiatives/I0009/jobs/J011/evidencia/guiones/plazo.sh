# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
todo(){ textos > $S/t; baja; textos >> $S/t; baja; textos >> $S/t; awk '!v[$0]++' $S/t | grep -E "$1"; }
R='Hablaste|No contestaste|^Publicidad$|^Estafa|La conozco|No lo sé|Solo puedes|Puedes responder|Ya no se puede|Cambiar respuesta|Entendido|Silenciar este|Solo puedes'
echo "== C8 plazo de 24 h"
limpia; hora 122910002026.00; probar 612345678 c 7; probar 600000000; entrar
for h in 123009002026.00 123011002026.00; do hora $h
  for n in 612345678 600000000; do echo "-- $n"; sh_ am force-stop $P; detalle $(id $n) 3; todo "$R"; done
done
echo "== C15 y C16 (instalación limpia)"
sh_ pm clear $P >/dev/null; permisos; sh_ am force-stop $P; abrir 4; echo "-- bienvenida, con rol y permisos dados"; textos
toca Empezar 3; echo "-- tras Empezar"; textos | head -3
echo "-- con la ayuda delante, se cierra la app"; sh_ am force-stop $P; abrir 3; textos | head -2
busca 'Ahora no'; toca 'Ahora no' 2; echo "-- tras Ahora no"; textos | head -3
sh_ am force-stop $P; abrir 3; echo "-- al volver a abrir"; textos | head -3
toca Ajustes 3; toca '¿No te avisa?' 3; echo "-- ¿No te avisa?"; textos; busca 'Evitar que el móvil pare la app'; toca 'Evitar que el móvil pare la app' 3; echo "-- desde Ajustes"; textos | head -4; echo "Ahora no: $(textos | grep -c 'Ahora no')"
busca 'Abrir esta app en los ajustes del móvil'; toca 'Abrir esta app en los ajustes del móvil' 4
sh_ dumpsys activity activities | grep -E 'mResumedActivity|topResumed' | head -1; textos | head -5; sh_ input keyevent BACK; sleep 2; echo "-- atrás"; textos | head -3
