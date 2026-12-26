# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: repite.sh <prefijo apk> <veces> <clase>  Repite una clase de pruebas en alm_api29, sin nada antes.
export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk} ANDROID_SERIAL=emulator-5554
source ~/.cache/j003-trabajo/emu.sh
arrancar alm_api29
a install -r -t $S/apk/$1-debug.apk | tail -1; a install -r -t $S/apk/$1-test.apk | tail -1; limpia
for i in $(seq $2); do sh_ am instrument -w -r -e class io.github.iseoane.adiosllamadas.$3 $P.test/androidx.test.runner.AndroidJUnitRunner | grep -E '^OK|^Tests run|AssertionError' | sort -u; done
