# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
A=$1
a uninstall $P >/dev/null; a install $S/apk/f1-release.apk | tail -1; permisos; llamar 600000009 4
a uninstall $P >/dev/null; a install $S/apk/f1-release.apk | tail -1; permisos
probar 400123456; probar 612345678 c; probar 600000000
abrir 4; busca Continuar; toca Continuar 3; textos | head -12; toca Ajustes 3; toca Colgarlas 2; busca 'Avisarme también de ellos'; toca 'Avisarme también de ellos' 2
VOLCAR="sqlite3 $DB 'pragma user_version' 'select id, numero_original, numero_nacional, tipo_numero, direccion, instante_ms, timbre_ms, resultado, modo_aplicado, puntuacion, categoria, motivos from evento_llamada order by id' 'select * from ajustes order by clave'"
a shell "$VOLCAR" > $S/antes$A.txt; cat $S/antes$A.txt
a install -r $S/apk/f2-release.apk | tail -1
probar 400123456
a shell "$VOLCAR" > $S/despues$A.txt; diff $S/antes$A.txt $S/despues$A.txt
sh_ am force-stop $P; abrir 6; echo "-- primera apertura tras actualizar"; textos | head -20
toca Ajustes 3; echo "-- Ajustes"; textos; toca Publicidad 3; volcado; python3 -I -c "
import xml.etree.ElementTree as E
ns=list(E.parse('$S/p.xml').getroot().iter('node'))
for n in ns:
    if n.get('checked')=='true': print('marcado:', ' '.join(m.get('text') for m in n.iter('node') if m.get('text')))"
sh_ input keyevent BACK; sleep 2; toca Desconocidos 3; volcado; grep -o 'checkable="true" checked="[a-z]*"' $S/p.xml
