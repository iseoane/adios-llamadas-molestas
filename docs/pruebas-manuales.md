# Pruebas manuales

Cómo repetir en el emulador las pruebas de la fase 1. El rol y los permisos se conceden en la bienvenida; para las pruebas de llamadas es más rápido hacerlo con `adb`.

Para el tiempo de timbre y el resultado hace falta además `adb shell pm grant io.github.iseoane.adiosllamadas android.permission.READ_PHONE_STATE`.

Las órdenes usan `adb` de `$ANDROID_HOME/platform-tools` y un emulador sin servicios de Google (imagen `default`), que permite `adb root`. No las ejecutes en un móvil con datos reales.

## Bienvenida

Las pruebas de pantalla necesitan un emulador conectado y desinstalan la app al terminar:

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

El resto se hace a mano, desde una instalación limpia (`adb uninstall io.github.iseoane.adiosllamadas` y `./gradlew :androidApp:installDebug`), en Android 10 y en la última versión.

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Primera vez | Abrir la app | Bienvenida. «Continuar» desactivado. En Android 10, «Avisos» ya está «Hecho» |
| Conceder | Cada botón, y aceptar | El paso pasa a «Hecho». Con el rol, «Continuar» se activa |
| Rechazar una vez | Rechazar un permiso o el rol | El botón sigue igual |
| Cerrar sin contestar (Android 17) | «Atrás» en el primer diálogo de un permiso. En Android 10 el diálogo no se cierra así | El botón sigue igual y vuelve a preguntar. Al segundo cierre seguido, «Abrir ajustes» |
| Rechazar dos veces | Rechazar otra vez | «Abrir ajustes». El botón abre los ajustes |
| No volver a preguntar en el rol | En el segundo diálogo, marcar la casilla y confirmar «None» | «Abrir ajustes» |
| Conceder en los ajustes | Concederlo allí y volver | «Hecho» sin reiniciar la app |
| Avisos desactivados (Android 10) | Desactivarlos en los ajustes de la app y volver | «Avisos» muestra «Abrir ajustes» |
| Terminar | «Continuar», cerrar y abrir la app | Se abre «Mis llamadas» |
| Perder el rol | `adb shell cmd role remove-role-holder android.app.role.CALL_SCREENING io.github.iseoane.adiosllamadas` y volver a la app | Bienvenida |
| Letra grande | `adb shell settings put system font_scale 2.0` (al acabar, `1.0`) | La pantalla se desplaza y no se corta ningún texto |

## Preparación

Espera a que el emulador termine de arrancar. Una llamada lanzada nada más arrancar puede no llegar a la app.

```bash
./gradlew :androidApp:installDebug
adb shell cmd role add-role-holder android.app.role.CALL_SCREENING io.github.iseoane.adiosllamadas
adb shell pm grant io.github.iseoane.adiosllamadas android.permission.READ_CONTACTS
adb shell pm grant io.github.iseoane.adiosllamadas android.permission.POST_NOTIFICATIONS   # Android 13+
adb root
```

No hace falta abrir la app.

## Llamar y comprobar

```bash
adb logcat -c
adb emu gsm call 400123456      # espera unos segundos
adb emu gsm cancel 400123456

adb logcat -d -s AdiosLlamadas  # respuesta y tiempo que tardó
adb shell dumpsys telecom       # START_RINGER (suena), SKIP_RINGING (silenciada)
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db 'select * from evento_llamada'"
```

La app nunca escribe números en el registro del sistema.

## Elegir el modo

En «Mis llamadas», botón «Ajustes». Sin abrir la app, con la base ya creada por una primera llamada:

```bash
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db \
  \"insert or replace into ajustes values('modo_400','RECHAZAR')\""   # SILENCIAR, RECHAZAR o AVISAR
```

## Contacto ficticio

```bash
adb shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n:
adb shell content query --uri content://com.android.contacts/raw_contacts --projection _id   # anota el <id>
adb shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:<id> --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678
```

### En el perfil de trabajo

```bash
adb shell pm create-user --profileOf 0 --managed Trabajo   # anota el <perfil>
adb shell am start-user -w <perfil>
```

Repite las tres órdenes del contacto ficticio con `--user <perfil>` y otro número. Al acabar, `adb shell pm remove-user <perfil>`.

Si el administrador oculta esos contactos o el perfil está en pausa, la app puede no encontrarlos y tratarlos como desconocidos.

## Casos

| Caso | Preparación | Llamada | Estado en Telecom | Respuesta | Fila nueva |
| --- | --- | --- | --- | --- | --- |
| Silenciar (por defecto) | — | `400123456` | `SKIP_RINGING` | `SILENCIAR` | `SILENCIADA`, `SILENCIAR` |
| Colgar | Modo `RECHAZAR` | `400123456` | Desconectada como `REJECTED`, sin sonar | `COLGAR` | `RECHAZADA`, `RECHAZAR` |
| Solo avisar | Modo `AVISAR` | `400123456` | `START_RINGER` | `PERMITIR` | `DESCONOCIDO`, `AVISAR` |
| Móvil desconocido | Cualquier modo | `600000000` | `START_RINGER` | `PERMITIR` | `DESCONOCIDO`, `NINGUNO`, categoría `NINGUNA` |
| Contacto, con permiso | Contacto ficticio | `612345678` | `START_RINGER` | `PERMITIR` | Ninguna |
| Contacto solo del perfil de trabajo | Contacto en ese perfil | `611111111` | `START_RINGER` | `PERMITIR` | Ninguna |
| Contacto, sin permiso | `adb shell pm revoke io.github.iseoane.adiosllamadas android.permission.READ_CONTACTS` | `612345678` | `START_RINGER` | `PERMITIR` en Android 10; en Android 17 la llamada no llega a la app | Ninguna |
| 400 sin permiso | Permiso retirado, modo `SILENCIAR` | `400123456` | `SKIP_RINGING` | `SILENCIAR` | `SILENCIADA`, `SILENCIAR` |

## Avisos

```bash
adb shell cmd statusbar expand-notifications
adb shell dumpsys notification --noredact | grep -A40 'NotificationRecord.*adiosllamadas'   # textos; mSound y mVibration nulos
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db \
  \"insert or replace into ajustes values('avisar_desconocidos','true')\""   # true o false
adb logcat -s AdiosLlamadas   # al tocar un aviso: «Abierta desde el aviso de la llamada <id>»
```

Si mides el tiempo de respuesta con el proceso en frío, espera medio minuto entre llamadas. Con avisos y 5 segundos entre llamadas, el emulador de Android 17 responde más despacio y algún 400 llega a sonar; no se ha demostrado la causa. Con la app en marcha no pasa: 130 ms como máximo en 24 llamadas.

| Caso | Aviso |
| --- | --- |
| `400123456`, modo `SILENCIAR` | «Llamada de publicidad silenciada», «400 123 456 · Tu móvil no sonó» |
| `400123456`, modo `RECHAZAR` | «Llamada de publicidad colgada», «400 123 456 · La app colgó por ti» |
| `400123456`, modo `AVISAR` o con la base que falla | «Llamada de publicidad», «400 123 456 · Puedes no cogerla», mientras suena |
| `612345678` fuera de la agenda, con `avisar_desconocidos` | «Número desconocido», «612 345 678 · No está en tus contactos», mientras suena |
| `612345678` sin `avisar_desconocidos`, o contacto | Ninguno |
| Dos llamadas seguidas | Dos avisos; cada uno abre su llamada |

Para probar sin permiso, en Android 13+ usa `adb shell pm revoke io.github.iseoane.adiosllamadas android.permission.POST_NOTIFICATIONS`; en Android 10, desactiva los avisos de la app en los ajustes del sistema. La llamada se filtra y se registra igual, sin aviso.

## Historial y detalle

Con llamadas de la tabla anterior guardadas. Para probar en otros días, adelanta o atrasa `instante_ms` de una fila con `sqlite3` y vuelve a abrir la app (`adb shell am force-stop …`): los cambios hechos desde fuera no actualizan la pantalla.

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Sin llamadas | Abrir la app recién instalada | «Aún no hay llamadas de números desconocidos.» |
| Llega una llamada | Con «Mis llamadas» abierta, llamar | Aparece sola, arriba, y el resumen cambia |
| Medianoche | `adb shell settings put global auto_time 0` y `adb shell date 122423592026.40` (mes, día, hora, minuto, año y segundos); esperar 30 s. Al acabar, `auto_time 1` | Lo de «Hoy» pasa a «Ayer» |
| Volver | Bajar, abrir una llamada y pulsar «Volver» | La misma posición |
| Girar | Girar en el historial y en el detalle | La misma pantalla y posición |
| Letra grande | `font_scale 2.0` en historial y detalle | Se desplaza y no se corta ningún texto |
| Aviso | Tocarlo con la app cerrada (`am kill`), en el historial y en otro detalle | El detalle de esa llamada; «Volver» lleva al historial |

El aviso sin identificador válido se simula así, con la app cerrada y abierta; también sin el `--el`, con `--el id_llamada 0` o con `--es id_llamada siete`. Siempre se abre el historial:

```bash
adb shell am start -n io.github.iseoane.adiosllamadas/.ActividadPrincipal -d adiosllamadas://llamada/1 --el id_llamada 9999
```

En Android 10, al abrir la app con el proceso parado, las barras del sistema se ven claras y con iconos oscuros desde el primer momento.

## Ajustes y «Acerca de la app»

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Cambiar de modo | Elegir cada modo y llamar desde un 400 | La llamada se trata con el modo elegido, también tras `adb shell am force-stop` |
| Avisos de desconocidos | Activar «Avisarme también de ellos» y llamar desde `612345678` | Aviso «Número desconocido» |
| Quitar un permiso | Con la app en segundo plano, `adb shell pm revoke … ` cada permiso, o desactivar los avisos en los ajustes del sistema (Android 10); volver y abrir Ajustes | «Falta algún permiso» con su efecto; no sale «Protección activada» |
| Bloquear solo el canal | Tras un primer aviso, apagar «Llamadas comerciales» en los ajustes de avisos de la app y volver | Falta «Avisos», con «Abrir ajustes», que lleva a ese canal; no sale «Protección activada» |
| Conceder | «Permitir»; rechazar dos veces; «Abrir ajustes», concederlo y volver | La fila desaparece sin reiniciar la app |
| Perder el rol | Como en «Bienvenida» | Bienvenida |
| No se puede guardar | `sqlite3 … "create trigger prueba before insert on ajustes begin select raise(abort,'x'); end"` y cambiar de modo (al acabar, `drop trigger prueba`) | «No se ha podido guardar el cambio.» y sigue marcado el modo anterior |
| No se puede leer | «Base que falla» y abrir Ajustes | «No se han podido leer tus ajustes. …», sin modos ni «Protección activada» |
| Acerca, sin red | `adb shell svc wifi disable; adb shell svc data disable` y abrir «Acerca de la app» | Versión, GPLv3, repositorio y avisos legales |
| Enlace | «Ver el código en internet» | Se abre el navegador |
| Letra grande | `font_scale 2.0` en Ajustes y en «Acerca de la app» | Se desplaza y no se corta ningún texto |

El aviso de una llamada se toca también con la app en Ajustes: se abre el detalle y «Volver» lleva al historial.

## Resultado y tiempo de timbre

Con `READ_PHONE_STATE` concedido, la fila se completa al contestar o al terminar la llamada. Para comprobar que sobrevive a la muerte del proceso, mátalo con `adb shell am kill` unos segundos después de `gsm call`, mientras suena, y comprueba con `pidof` que no queda. `adb emu gsm accept <numero>` contesta y `adb emu gsm cancel <numero>` termina la llamada. Deja medio minuto entre llamadas.

| Caso | `resultado` | `timbre_ms` |
| --- | --- | --- |
| Desconocida que nadie coge | `PERDIDA` | Lo que sonó |
| Desconocida contestada | `CONTESTADA` | Hasta que se contesta |
| 400 silenciada que nadie coge | `SILENCIADA` | Lo que duró |
| 400 silenciada y contestada | `CONTESTADA` | Hasta que se contesta |
| 400 colgada (modo `RECHAZAR`) | `RECHAZADA` | Nulo |
| Contacto justo después de una desconocida | La fila de la desconocida no cambia y no hay fila del contacto | |
| Llamada que entra mientras se habla | `DESCONOCIDO` | Nulo |
| Una de 70 s | `PERDIDA` | Unos 70 000 |
| Sin `READ_PHONE_STATE` | `DESCONOCIDO` o `SILENCIADA`, como al responder | Nulo |

El receptor solo atiende al sistema. Sin `root` (`adb unroot`), esta orden debe fallar con `SecurityException`:

```bash
adb shell am broadcast -a android.intent.action.PHONE_STATE -n io.github.iseoane.adiosllamadas/.filtrado.ReceptorEstadoLlamada --es state OFFHOOK
```

En Android 17 el tiempo de timbre puede pasarse en más de 2 s (ver `docs/notas-estados-llamada.md`).

## Proceso en frío

```bash
adb shell am kill io.github.iseoane.adiosllamadas
adb shell pidof io.github.iseoane.adiosllamadas   # no debe devolver nada
```

## Base que falla

Con un directorio en el lugar de la base, cualquier llamada debe sonar, con `PERMITIR` en menos de 1 segundo, y la app no debe cerrarse.

```bash
B=/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db
adb shell am kill io.github.iseoane.adiosllamadas
adb shell "mv $B $B.bien; mkdir $B"
# llamar y comprobar como arriba
adb shell am kill io.github.iseoane.adiosllamadas
adb shell "rmdir $B; mv $B.bien $B"
```
