# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/capturar.sh
id(){ q "select id from evento_llamada where numero_nacional='$1' order by id limit 1"; }
ficha1(){ ficha $(id $1); busca "$2"; toca "$2" 2; }
variante claro; limpia; hora 122910002026.00
probar 400123456; probar 400000000; probar 687654321; probar 612345678; probar 600000000 c 8; probar 600000001; probar 622222222 c 8
q "insert or replace into ajustes values('avisar_desconocidos','true')"
inicio; busca Continuar; toca Continuar 3; busca 'Ahora no'; toca 'Ahora no' 2
[ $(sh_ getprop ro.build.version.sdk | tr -d '\r') -ge 33 ] || true
ficha1 600000000 'Intento de estafa'
ficha1 622222222 'Alguien que conozco'
ficha1 600000001 'Silenciar este número'
ficha1 612345678 'Le devolví la llamada'; busca 'No dio tono o se cortó'; toca 'No dio tono o se cortó' 2
filas; q "select numero_nacional,respuesta from etiqueta_usuario"; q "select numero_nacional,origen,activo from numero_silenciado"; q "select numero_nacional,resultado_saliente from evento_llamada where resultado_saliente is not null"
