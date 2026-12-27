# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/i0009-j011/guiones/emu.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
pulsa(){ detalle $1 3; busca "$2"; toca "$2" 2; }
ver(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
echo "== C12 silenciar un desconocido no contestado"
limpia; h=122910002026.00; hora $h >/dev/null; probar 600000000; sh_ am force-stop $P; entrar
detalle $(id 600000000) 3; busca 'Más opciones'; toca 'Más opciones' 2; busca 'Silenciar este número'; toca 'Silenciar este número' 2; textos | grep -iE 'silenci'
sh_ input keyevent HOME; sh_ am kill $P
probar 600000000; probar 600000001; ver; filas
echo "== C13 no era publicidad"
limpia; probar 400123456; entrar; pulsa $(id 400123456) 'No era publicidad'; textos | grep -iE 'gracias|volveremos'
sh_ input keyevent HOME; sh_ am kill $P
probar 400123456; probar 400000000; ver; filas; q "select numero_nacional,respuesta,solo_local from etiqueta_usuario"
for resp in PUBLICIDAD ESTAFA; do
  n=612345678; [ $resp = ESTAFA ] && n=687654321
  texto=Publicidad; [ $resp = ESTAFA ] && texto=Estafa
  echo "== C10 marcado como $resp ($n)"
  limpia; probar $n c 8; sh_ am force-stop $P; entrar; i=$(id $n)
  detalle $i 3; textos > $S/det.txt; grep -E 'Hablaste|Puedes responder|^Publicidad|^Estafa|La conozco|No lo sé' $S/det.txt
  busca "$texto"; toca "$texto" 2; textos; baja; textos | tail -6
  sh_ input keyevent HOME; sh_ am kill $P
  probar $n; ver; filas; sh_ am force-stop $P; abrir 3; textos | grep -E "$(echo $n | sed -E 's/(...)(...)(...)/\1 \2 \3/')"
  pulsa $i 'Dejar de silenciar'; textos | grep -iE 'sonar|silenci'
  sh_ input keyevent HOME; sh_ am kill $P
  probar $n; probar $n c 8; probar $n; ver; q "select numero_nacional,origen,activo from numero_silenciado"; sh_ cat /data/data/$P/files/numeros_silenciados; echo
done
