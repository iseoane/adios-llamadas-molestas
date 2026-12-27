# SPDX-License-Identifier: GPL-3.0-or-later
# Lee todos los avisos del móvil antes y después de los 30 minutos: si salen los de otras apps, la lectura funcionó.
A=$HOME/Android/Sdk/platform-tools/adb; o=$HOME/.cache/i0009-j011/sal/testigo-api29.txt; : > $o
for h in 18:15:20 18:17:40; do while [ $(date +%H%M%S) -lt ${h//:/} ]; do sleep 2; done
 for i in 1 2 3; do timeout 30 $A shell dumpsys notification --noredact > /tmp/t29.txt && [ $(wc -l < /tmp/t29.txt) -gt 50 ] && break; done
 { echo "== $(date +%T), líneas leídas: $(wc -l < /tmp/t29.txt)"; awk '/^ *mArchive|Notification attention state/{exit} 1' /tmp/t29.txt | grep -oE 'NotificationRecord\(.*pkg=[^ ]+ .*channel=[^ ,)]+|android.title=.*' | grep -oE 'pkg=[^ ]+|channel=[^ ,)]+|android.title=.*' | paste -sd' ' | sed 's/pkg=/\n pkg=/g'; echo; echo "preguntas vivas: $(awk '/^ *mArchive|Notification attention state/{exit} 1' /tmp/t29.txt | grep -c 'android.title=.*Quién te ha llamado')"; } >> $o
done
