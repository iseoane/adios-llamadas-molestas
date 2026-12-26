# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
limpia; probar 600000000; probar 612345678; sh_ wm size 720x5000; entrar
echo "== control: silenciar en el detalle"; toca 'Número desconocido, 612 345 678' 3; marca; toca 'Silenciar este número' 4; oido
sh_ input keyevent BACK; sleep 2; toca 'Número desconocido, 600 000 000' 3; toca 'Silenciar este número' 3; sh_ input keyevent BACK; sleep 2; toca Ajustes 3
echo "== volverá a sonar, primera vez"; marca; toca 'Dejar de silenciar' 4; oido; textos | grep volverá
echo "== volverá a sonar, segunda vez"; sleep 2; marca; toca 'Dejar de silenciar' 4; oido; textos | grep volverá
