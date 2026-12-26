# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
caso(){ echo "== $1"; limpia; }
ver(){ sh_ dumpsys notification --noredact | grep -E "android.title=|android.text=|timeout=" | grep -v '=null' | tr -s ' '; }
fin(){ echo "-- filas"; q "select numero_nacional,resultado,modo_aplicado,nivel_aviso,puntuacion,motivos from evento_llamada order by id"; echo "-- avisos"; ver_app; }
ver_app(){ sh_ dumpsys notification --noredact | python3 -I $S/avisos.py; }
h(){ hora "$1" >/dev/null; }

caso "C3 fijo dos horas después, sin otra señal"; h 122810002026.00; probar 400123456; h 122812002026.00; probar 912345678; fin
caso "C11 móvil en rojo"; h 122810002026.00; probar 400123456; probar 400000000; probar 687654321; probar 612345678; fin
