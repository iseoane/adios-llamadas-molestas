# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
todo(){ textos > $S/t; baja; textos >> $S/t; baja; textos >> $S/t; awk '!v[$0]++' $S/t | grep -E "$1"; }
R='te llamó|^Publicidad$|estafa|Alguien que|No lo sé|Puedes responder|Ya no se puede|Cambiar respuesta|Entendido|Silenciar este|Solo puedes'
echo "== C8 plazo de 24 h"
limpia; hora 122910002026.00; probar 612345678 c 7; probar 600000000; entrar
for h in 123009002026.00 123011002026.00; do hora $h
  for n in 612345678 600000000; do echo "-- $n"; sh_ am force-stop $P; detalle $(id $n) 3; todo "$R"; done
done
echo "== C15 y C16"
limpia; sh_ am force-stop $P; abrir 3
: > $S/b; for i in 1 2 3 4; do textos >> $S/b; baja; done; awk '!v[$0]++' $S/b | sed -n '/Si otro bloquea/,$p'
busca Continuar; toca Continuar 3; echo "-- tras Continuar"; textos | head -3; : > $S/b; for i in 1 2 3 4; do textos >> $S/b; baja; done; awk '!v[$0]++' $S/b
echo "-- con la ayuda delante, se cierra la app"; sh_ am force-stop $P; abrir 3; textos | head -2
busca 'Ahora no'; toca 'Ahora no' 2; echo "-- tras Ahora no"; textos | head -3
sh_ am force-stop $P; abrir 3; echo "-- al volver a abrir"; textos | head -3
toca Ajustes 3; busca 'Evitar que el móvil pare la app'; toca 'Evitar que el móvil pare la app' 3; echo "-- desde Ajustes"; textos | head -4; textos | grep -c 'Ahora no'
busca 'Abrir esta app en los ajustes del móvil'; toca 'Abrir esta app en los ajustes del móvil' 4
sh_ dumpsys activity activities | grep mResumedActivity; textos | head -5; sh_ input keyevent BACK; sleep 2; echo "-- atrás"; textos | head -3
sh_ input keyevent BACK; sleep 2; echo "-- Ajustes: bloqueos"; : > $S/b; for i in 1 2 3 4 5; do textos >> $S/b; baja; done; awk '!v[$0]++' $S/b | sed -n '/Si otro bloquea/,$p'
