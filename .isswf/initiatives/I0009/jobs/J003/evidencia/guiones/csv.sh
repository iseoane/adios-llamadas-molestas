# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/capturar.sh
inicio; toca Ajustes 3; busca 'Guardar o compartir mis llamadas'; toca 'Guardar o compartir mis llamadas' 3
: > $S/b; textos; busca 'Para una hoja de cálculo (CSV)'; toca 'Para una hoja de cálculo (CSV)' 2; busca Compartir; toca Compartir 5
sh_ dumpsys activity activities | grep mResumedActivity
sh_ ls /data/data/$P/cache/exportaciones
f=$(sh_ ls /data/data/$P/cache/exportaciones | tr -d '\r' | grep csv | tail -1); a exec-out cat /data/data/$P/cache/exportaciones/$f > $S/$1.csv
sh_ input keyevent BACK
head -c 3 $S/$1.csv | xxd; cat $S/$1.csv
