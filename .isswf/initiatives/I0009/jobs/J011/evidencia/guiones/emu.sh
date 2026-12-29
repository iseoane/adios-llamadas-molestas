# SPDX-License-Identifier: GPL-3.0-or-later
# helpers (bash)
export ADB=$ANDROID_HOME/platform-tools/adb
S=~/.cache/i0009-j011/guiones; export ANDROID_HOME=${ANDROID_HOME:-$HOME/Android/Sdk}
P=io.github.iseoane.adiosllamadas
DB=/data/data/$P/databases/adios-llamadas.db
a(){ timeout 60 $ADB "$@"; }
sh_(){ a shell "$@"; }
q(){ a shell "sqlite3 $DB \"$1\""; }
arrancar(){ # avd
  ANDROID_TMP=$S/emutmp nohup $ANDROID_HOME/emulator/emulator -avd $1 -no-window -no-audio -no-boot-anim -read-only -no-snapshot > $S/emu-$1.log 2>&1 &
  echo $! > $S/emu.pid
  for i in $(seq 1 90); do [ "$(timeout 5 $ADB shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break; sleep 2; done
  sleep 10; a root >/dev/null; sleep 3; a wait-for-device
  echo "arrancado $1 sdk=$(sh_ getprop ro.build.version.sdk) carga=$(cut -d' ' -f1 /proc/loadavg)"
}
parar(){ a emu kill >/dev/null 2>&1; for i in $(seq 1 30); do kill -0 $(cat $S/emu.pid) 2>/dev/null || break; sleep 1; done; echo parado; }
permisos(){
  sh_ cmd role add-role-holder android.app.role.CALL_SCREENING $P
  sh_ pm grant $P android.permission.READ_CONTACTS; sh_ pm grant $P android.permission.READ_PHONE_STATE
  [ $(sh_ getprop ro.build.version.sdk | tr -d '\r') -ge 33 ] && sh_ pm grant $P android.permission.POST_NOTIFICATIONS
  return 0
}
limpia(){ sh_ pm clear $P >/dev/null; permisos; }
hora(){ sh_ settings put global auto_time 0; sh_ date "$1" >/dev/null; sh_ date "+%F-%H:%M"; }  # MMDDhhmmAAAA.ss
# llamada sin contestar: llamar N [segundos]
llamar(){ a emu gsm call "$1" >/dev/null; sleep ${2:-4}; a emu gsm cancel "$1" >/dev/null; sleep 2; }
contestada(){ a emu gsm call "$1" >/dev/null; sleep 3; a emu gsm accept "$1" >/dev/null; sleep ${2:-7}; a emu gsm cancel "$1" >/dev/null; sleep 2; }
# llama y dice qué hizo telecom y la app: solo las líneas nuevas del registro
registro(){ sh_ logcat -d -v time -s Telecom AdiosLlamadas | grep -E 'START_RINGER|SKIP_RINGING|REQUEST_REJECT|Respuesta ' ; }
probar(){ registro > $S/reg0; if [ "$2" = c ]; then contestada $1 ${3:-7}; else llamar $1 ${3:-4}; fi
  registro | grep -vxF -f $S/reg0 > $S/reg1
  echo "$1 telecom=$(grep -oE 'START_RINGER|SKIP_RINGING|REQUEST_REJECT' $S/reg1 | sort -u | tr '\n' ' ') app=$(grep -oE 'Respuesta [A-Z]+ en [0-9]+' $S/reg1 | tr '\n' ' ')"; }
filas(){ q "select id,numero_nacional,resultado,modo_aplicado,categoria,nivel_aviso,puntuacion,duracion_ms,motivos from evento_llamada order by id"; }
avisos(){ sh_ dumpsys notification --noredact | awk '/NotificationRecord.*pkg=io.github.iseoane/{p=1} /^ *mArchive|Notification attention state/{p=0} p' | grep -E 'NotificationRecord|android.title=|android.text=|timeout=' | sed -E 's/.*(tag=[^ ]+|id=[0-9]+).*NotificationRecord.*/\0/' ; }
abrir(){ sh_ am start -n $P/.ActividadPrincipal >/dev/null; sleep ${1:-2}; }
detalle(){ sh_ am start -n $P/.ActividadPrincipal -d adiosllamadas://llamada/$1 --el id_llamada $1 >/dev/null; sleep ${2:-2}; }
# reintenta si la pantalla no estaba quieta; nunca deja una lectura anterior
volcado(){ local i; for i in 1 2 3 4 5; do sh_ rm -f /sdcard/p.xml; sh_ uiautomator dump /sdcard/p.xml >/dev/null 2>&1; a exec-out cat /sdcard/p.xml > $S/p.xml 2>/dev/null; grep -q '<node' $S/p.xml && return 0; sleep 1; done; echo '<hierarchy/>' > $S/p.xml; echo 'SIN LECTURA DE PANTALLA'; return 1; }
textos(){ volcado; python3 -I $S/ui.py textos $S/p.xml; }
toca(){ volcado; xy=$(python3 -I $S/ui.py centro $S/p.xml "$1") || { echo "NO ESTÁ: $1"; return 1; }; sh_ input tap $xy; sleep ${2:-2}; }
baja(){ read w h < <(sh_ wm size | tail -1 | sed 's/.*: //' | tr 'x\r' '  '); sh_ input swipe $((w/2)) $((h*3/4)) $((w/2)) $((h/4)) 400; sleep 1.5; }
# toca bajando hasta encontrarlo
busca(){ for i in $(seq 1 18); do volcado; python3 -I $S/ui.py centro $S/p.xml "$1" >/dev/null && return 0; baja; done; return 1; }
# pasa la bienvenida (con el rol y los permisos dados solo queda «Empezar») y la ayuda
entrar(){ local i; sh_ am force-stop $P; abrir 5; for i in 1 2 3 4 5 6; do textos > $S/e.txt; grep -qx 'Mis llamadas' $S/e.txt && return 0
  if grep -qx 'Empezar' $S/e.txt; then toca Empezar 3; elif grep -qx 'Ahora no' $S/e.txt; then toca 'Ahora no' 3; else baja; fi; done; echo 'NO HA ENTRADO'; cat $S/e.txt; exit 1; }
# líneas nuevas de la sonda desde la última llamada a `marca`
marca(){ sh_ logcat -d -v time -s SONDA > $S/m0; }
oido(){ sh_ logcat -d -v time -s SONDA | grep -vxF -f $S/m0 | grep -v '^---' | sed 's/.*SONDA *([^)]*): //' | sort | uniq -c; }
# En Android 17 el aviso sale plegado: despliega la tarjeta que lleva ese título
desplegar(){ volcado; xy=$(python3 -I -c "
import re,sys,xml.etree.ElementTree as E
ns=list(E.parse('$S/p.xml').getroot().iter('node'))
def c(n): return list(map(int,re.findall(r'\d+',n.get('bounds'))))
t=next((c(n) for n in ns if n.get('text')=='$1'),None)
for n in ns:
    if t and n.get('content-desc')=='Expand':
        x1,y1,x2,y2=c(n)
        if y1-20<=t[1]<=y2: print((x1+x2)//2,(y1+y2)//2); break
"); [ -n "$xy" ] && sh_ input tap $(echo $xy); sleep 2; }
