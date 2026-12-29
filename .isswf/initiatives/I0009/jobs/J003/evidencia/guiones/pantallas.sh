# SPDX-License-Identifier: GPL-3.0-or-later
source ~/.cache/j003-trabajo/emu.sh
a install -r -t $S/apk/${APK:-f2}-debug.apk | tail -1; a install -r -t $S/apk/${APK:-f2}-test.apk | tail -1; limpia
sh_ settings put global auto_time 1
timeout 1500 $ADB shell am instrument -w -r $P.test/androidx.test.runner.AndroidJUnitRunner > $S/instr-$1.log 2>&1
grep -E '^OK|^Tests run|^FAILURES|Time:' $S/instr-$1.log
grep -c 'INSTRUMENTATION_STATUS_CODE: 0' $S/instr-$1.log; grep -cE 'INSTRUMENTATION_STATUS_CODE: -[12]' $S/instr-$1.log
