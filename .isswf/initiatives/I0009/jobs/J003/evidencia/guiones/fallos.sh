# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
F=/data/data/$P/files
romper(){ sh_ "rm -rf $F/numeros_silenciados; mkdir $F/numeros_silenciados; touch $F/numeros_silenciados/x; chmod 755 $F/numeros_silenciados"; }
arreglar(){ sh_ "rm -rf $F/numeros_silenciados"; }
det(){ sh_ am force-stop $P; abrir 3; toca "Número desconocido, $1" 3; }
ajustes(){ sh_ am force-stop $P; abrir 3; toca Ajustes 3; }
echo "== preparar: silenciar 600 000 000"; det '600 000 000'; busca 'Silenciar este número'; toca 'Silenciar este número' 3
echo "== fallo en la lista de silenciados"; ajustes; busca 'Dejar de silenciar'; sleep 2; romper; marca; toca 'Dejar de silenciar' 4; oido; textos | grep 'No se ha podido'; arreglar
echo "== otra vez el mismo fallo"; romper; marca; toca 'Dejar de silenciar' 4; oido; arreglar
echo "== fallo al silenciar en el detalle"; det '612 345 678'; busca 'Silenciar este número'; sleep 2; romper; marca; toca 'Silenciar este número' 4; oido; textos | grep 'No se ha podido'; arreglar
echo "== fallo al guardar quién era"; det '612 345 678'; busca 'Alguien que conozco'; sleep 2; q "create trigger prueba before insert on etiqueta_usuario begin select raise(abort,'x'); end"; marca; toca 'Alguien que conozco' 4; oido; textos | grep 'No se ha podido'; q "drop trigger prueba"
echo "== fallo al cambiar el modo"; ajustes; q "create trigger prueba before insert on ajustes begin select raise(abort,'x'); end"; sleep 1; marca; toca Colgarlas 4; oido; textos | grep 'No se ha podido'; q "drop trigger prueba"
