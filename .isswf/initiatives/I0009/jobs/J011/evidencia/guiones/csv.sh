# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: csv.sh <nombre>: comparte el CSV de todas las llamadas desde la app y lo copia.
source ~/.cache/i0009-j011/guiones/emu.sh
sh_ settings put system font_scale 1.0; sh_ cmd uimode night no >/dev/null; sh_ input keyevent HOME; sh_ am force-stop $P
abrir 3; toca Ajustes 3; toca 'Más' 3; toca 'Guardar o compartir mis llamadas' 3
busca Todas; toca Todas 1; busca 'Para una hoja de cálculo (CSV)'; toca 'Para una hoja de cálculo (CSV)' 2; busca Compartir; toca Compartir 6
sh_ dumpsys activity activities | grep -E "topResumedActivity|mResumedActivity" | head -1
f=$(sh_ ls /data/data/$P/cache/exportaciones | tr -d '\r' | grep csv | tail -1); echo $f; a exec-out cat /data/data/$P/cache/exportaciones/$f > $S/../sal/$1.csv
sh_ input keyevent BACK
head -c 3 $S/../sal/$1.csv | xxd; wc -l $S/../sal/$1.csv; head -5 $S/../sal/$1.csv; grep -E '"400|600 000 000|\+33|oculto' $S/../sal/$1.csv | head -5
