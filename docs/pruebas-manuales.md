# Pruebas manuales

Esta guía tiene dos partes:

- [En el emulador](#en-el-emulador): cómo repetir las pruebas de las fases 1 y 2 en Android 10 y en Android 17. Los criterios de la fase 2 están en [Criterios de la fase 2](#criterios-de-la-fase-2).
- [En tu móvil](#en-tu-móvil): cómo instalar la app, usarla dos semanas y comprobar lo que el emulador no puede demostrar.

## En el emulador

El 24/12/2026 se recorrieron las pruebas de la fase 1 en los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17), con imágenes sin servicios de Google (`default`). El rol y los permisos se conceden en la bienvenida; para las pruebas de llamadas es más rápido hacerlo con `adb`.

> **Solo en el emulador.** Las órdenes `adb` de esta parte borran la app, conceden permisos, cambian la base y la hora del sistema y algunas necesitan `root`. No las ejecutes en un móvil con datos reales.

Las órdenes usan `adb` de `$ANDROID_HOME/platform-tools`. Para arrancar un emulador sin ventana y sin guardar cambios:

```bash
$ANDROID_HOME/emulator/emulator -avd alm_api29 -no-window -no-audio -no-boot-anim -read-only -no-snapshot
```

Espera a que termine de arrancar (`adb shell getprop sys.boot_completed` devuelve `1`). Una llamada lanzada nada más arrancar puede no llegar a la app. Usa un solo emulador cada vez.

Con `-read-only`, el emulador escribe en la carpeta temporal. Si `/tmp` es pequeño o tiene cuota y se llena, Android se reinicia solo en mitad de las pruebas; para evitarlo, arráncalo con `ANDROID_TMP` apuntando a una carpeta del disco. Si Android 17 enseña «Phone isn't responding», pulsa «Wait», espera un minuto y empieza la prueba de nuevo.

### Actualizar desde la fase 1

La fase 2 cambia la base de datos. Para comprobar que actualizar no pierde nada, hace falta el APK `release` de la fase 1, compilado desde `main` en el mismo ordenador (con otra firma, `adb install -r` lo rechaza). Hazlo en las dos versiones de Android.

1. Desinstala la app, instala el APK de la fase 1 y dale el rol y los permisos (ver «Preparación de las llamadas»).
2. Haz unas llamadas: una de `400123456` sin contestar, una de `612345678` contestada y otra de `600000000` sin contestar.
3. Abre la app, pulsa «Continuar» (es la bienvenida de la fase 1) y en «Ajustes» elige «Colgarlas» y activa «Avisarme también de ellos».
4. Guarda lo que hay:

    ```bash
    B=/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db
    adb shell "sqlite3 $B 'pragma user_version' 'select id, numero_original, numero_nacional, tipo_numero, direccion, instante_ms, timbre_ms, resultado, modo_aplicado, puntuacion, categoria, motivos from evento_llamada order by id' 'select * from ajustes order by clave'"
    ```

5. Instala encima la versión de la fase 2 con `adb install -r androidApp/build/outputs/apk/release/androidApp-release.apk`, sin abrirla, y llama desde `400123456`.
6. Repite la orden del paso 4.

Resultado: la llamada del paso 5 no suena, `user_version` pasa de 1 a 3, las filas y los ajustes de antes no cambian (salvo el formato interno de `seguimiento_llamada`) y solo se añade la fila de esa llamada. Al abrir la app salen todas las llamadas y el modo elegido.

### Criterios de la fase 2

Cada prueba empieza con la app limpia: `adb shell pm clear io.github.iseoane.adiosllamadas` y las órdenes del rol y los permisos de «Preparación de las llamadas», sin reinstalar. Los avisos de números sospechosos dependen de la hora, así que fija antes un día de diario en horario de trabajo:

```bash
adb root      # sin root no se puede cambiar la hora
adb shell settings put global auto_time 0
adb shell date 122810002026.00      # lunes 28/12/2026 a las 10:00
# al acabar: adb shell settings put global auto_time 1
```

Usa la versión `release` y haz una llamada de calentamiento nada más arrancar el emulador. «Sin contestar» es `adb emu gsm call <número>`, unos segundos y `adb emu gsm cancel <número>`.

| Criterio | Pasos | Resultado |
| --- | --- | --- |
| Móvil tras un 400 | `400123456` y, media hora después, `612345678`, sin contestar | La segunda suena y avisa «Sospechosa», con motivos. Sin la llamada 400, o con `612345678` en la agenda, no hay aviso |
| Fijo tras un 400 | `400123456` y, media hora después, `912345678` | Suena y avisa «Sospechosa» |
| Fijo con muchas señales | `912345678`; al día siguiente, `400123456`, `400000000`, `687654321` y `912345678` | El último suma más de 60 puntos y sigue en «Sospechosa», nunca «Muy sospechosa» |
| Fijo sin otra señal | `400123456` y, dos horas después, `912345678` | Suena sin aviso |
| Móvil en rojo | `400123456`, `400000000`, `687654321` y `612345678`, seguidas | La última suena y avisa «Muy sospechosa» |
| Nada sobre la norma de un fijo | Contestar 7 s a `912345678` y responder «Publicidad» en su detalle | No sale nada sobre lo que las empresas pueden hacer |
| La pregunta y su caducidad | Contestar 7 s a un desconocido y no tocar la app durante 31 minutos de reloj (cambiar la hora no vale) | A los 29 minutos la pregunta sigue; a los 31, ya no. No la pares ni reinstales entretanto: se borran los avisos |
| «Publicidad» desde la notificación | Ver «¿Quién te ha llamado?». Los botones salen en mayúsculas y, en Android 17, puede que haya que desplegar el aviso | Se guarda sin abrir la app y la siguiente llamada no suena |
| Sin contestar | Detalle de una llamada sin contestar | Solo «La conozco» |
| Plazo de 24 h | Contestar 7 s, adelantar la hora 23 h y abrir el detalle; adelantarla 2 h más y volver a abrirlo | Primero las opciones; después, «Ya no se puede responder» |
| Conocido | En el detalle de un número con aviso, «La conozco»; activar «Avisarme si llaman» (en «Ajustes», «Desconocidos») y volver a llamar después de un 400 | Suena sin ningún aviso, tampoco el de número desconocido, y al contestar no pregunta |
| Publicidad y estafa | Ver «Respuestas del usuario». Tras «Dejar de silenciar», llamar tres veces, una contestada | No suena mientras está marcado; después suena siempre |
| Silenciar un no contestado | Ver «Números silenciados» | La siguiente llamada no suena; otro número, sí |
| «No era publicidad» | `400123456`, pulsarlo en su detalle y volver a llamar | Suena. `400000000` sigue sin sonar |
| CSV | Ver «Guardar o compartir las llamadas» | Columnas y tildes correctas |
| Ayuda según la marca | Ver «Ayuda según la marca» | Sale una vez |
| Bloqueos ajenos | Ver «Bienvenida» | El mismo texto, en la bienvenida y en «Ajustes», «¿No te avisa?» |
| Tema oscuro y letra grande | Ver «Letra grande, pantalla pequeña y lectura en voz alta» | Todo se lee. TalkBack se prueba en un móvil |
| Permisos | `$ANDROID_HOME/build-tools/<versión>/aapt2 dump permissions androidApp/build/outputs/apk/release/androidApp-release.apk` | Solo `READ_CONTACTS`, `READ_PHONE_STATE`, `POST_NOTIFICATIONS`, `INTERNET`, los tres de WorkManager (`ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED` y `WAKE_LOCK`) y el permiso interno de AndroidX |

`timeout=PT2H` y `timeout=PT30M` salen así en `dumpsys notification` de Android 17. En `alm_api29` (Android 10) sale la misma duración escrita como una hora de 1970: `timeout=1970-01-01 00:30:00` son 30 minutos, y `02:00:00`, dos horas.

Si haces varias pruebas seguidas y cambias la hora hacia atrás, `adb logcat -c` puede dejar líneas antiguas: compara lo nuevo con lo que había antes de la llamada.

### Pruebas de pantalla

Una orden compila la app y sus pruebas, arranca el emulador que le digas sin ventana, instala la app limpia y con sus permisos, ejecuta las pruebas y para el emulador:

```bash
herramientas/pruebas-de-pantalla.sh todos       # las dos versiones, una tras otra
herramientas/pruebas-de-pantalla.sh alm_api29   # solo Android 10
herramientas/pruebas-de-pantalla.sh alm_api37   # solo Android 17
```

Para ejecutar una sola clase, o una sola prueba con `clase#prueba`, añade el nombre completo:

```bash
herramientas/pruebas-de-pantalla.sh alm_api29 io.github.iseoane.adiosllamadas.ui.ajustes.AlSalirTest
```

No arranques tú el emulador: el guion usa siempre uno propio, que no guarda cambios, y no toca los móviles ni los emuladores que ya estén conectados. Necesita `ANDROID_HOME`, Java y 4500 MB de memoria libre. La tanda completa tarda unos 8 minutos en `alm_api29` y unos 16 en `alm_api37`.

Al final dice cómo ha ido y sale con uno de estos códigos:

| Código | Qué significa | Qué hacer |
| --- | --- | --- |
| 0 | Pasan todas | Nada |
| 1 | Falla alguna, y dice cuáles | Mirar la salida completa de las pruebas |
| 2 | No se ha podido medir, y dice por qué | Corregir la causa y repetir. No vale como prueba superada |

La salida completa de las pruebas y el registro del emulador quedan en `build/pruebas-de-pantalla/`. Si el emulador se cierra o no termina de arrancar, el guion lo intenta hasta tres veces. Las pruebas tienen un límite de 1800 segundos; para cambiarlo, usa `PANTALLA_LIMITE_S`.

#### En un móvil real

El guion no toca los móviles. El 29/12/2026 se pasaron a mano las 187 pruebas en un vivo X300 Pro con OriginOS 7 (Android 17). Para repetirlo sin perder los datos de la app instalada:

- Compila la versión de depuración con otro identificador (`applicationIdSuffix`), instálala aparte y desinstálala al acabar. No le des el rol: se lo quitaría a la app de uso diario, y las pruebas no lo necesitan.
- OriginOS congela la app a los pocos segundos si no tiene nada en pantalla y no la deja abrir pantallas desde segundo plano. Activa «Ventanas emergentes en segundo plano» en «Ver todos los permisos» de la copia y ábrela justo después de lanzar las pruebas.
- Lanza `am instrument` dentro del móvil con `nohup`: si el cable falla, las pruebas siguen.
- La primera prueba de pantalla puede chocar con la bienvenida de la copia. Repite sola la que falle antes de darla por mala.

### Bienvenida

Desde una instalación limpia (`adb uninstall io.github.iseoane.adiosllamadas` y `./gradlew :androidApp:installDebug`), en las dos versiones.

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Primera vez | Abrir la app | Paso 1 de 5, «Activar», sin «Ahora no» |
| Conceder | En cada paso, su botón, y aceptar | Se pasa solo al siguiente paso sin conceder. En Android 17, el rol concede también los avisos y su paso se salta; en Android 10 los avisos ya están concedidos |
| Rechazar una vez | Rechazar un permiso o el rol | Sigue en el paso, con el mismo botón |
| Cerrar sin contestar (Android 17) | «Atrás» en el primer diálogo de un permiso. En Android 10 el diálogo no se cierra así | El botón sigue igual y vuelve a preguntar. Al segundo cierre seguido, «Abrir ajustes» |
| Rechazar dos veces | Rechazar otra vez | «Abrir ajustes». El botón abre los ajustes |
| No volver a preguntar en el rol | En el segundo diálogo, marcar la casilla y confirmar. En Android 17 hay que elegir antes «None»; en Android 10 no existe esa opción | «Abrir ajustes» |
| Conceder en los ajustes | Concederlo allí y volver | Se pasa solo al siguiente paso, sin reiniciar la app |
| Avisos desactivados (Android 10) | Desactivarlos en los ajustes de la app antes de llegar a su paso | El paso de los avisos, con «Abrir ajustes» |
| «Ahora no» y «Atrás» | «Ahora no» en un paso y luego «Atrás» | Vuelve a ese paso. «Atrás» no vuelve a los ya concedidos; sin ninguno antes, sale de la app |
| Dos pulsaciones seguidas | Pulsar dos veces deprisa «Ahora no» | Avanza un solo paso |
| Girar | Girar el móvil en el paso 2 o posterior | El mismo paso |
| Bloqueos ajenos | Leer el paso «Revisa otros bloqueos» y «¿No te avisa?», en «Ajustes» | El mismo texto en los dos: quién puede bloquear, qué pasa con los 400, dónde revisarlo y qué pasa al desactivarlo. No dice que haya un bloqueo activo |
| Terminar solo con el rol | Conceder el rol, «Ahora no» en el resto, «Empezar», «Ahora no», cerrar y abrir la app | Se abre «Mis llamadas» |
| Perder el rol | `adb shell cmd role remove-role-holder android.app.role.CALL_SCREENING io.github.iseoane.adiosllamadas` y volver a abrir la app | Paso 1. Al conceder el rol, el primer paso sin conceder |

### Ayuda según la marca

El emulador se identifica como Google, así que enseña los pasos generales. Los de cada marca se prueban en `PantallaAyudaTest`. En las dos versiones:

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Primera vez | Instalación limpia: conceder el rol, «Ahora no» en el resto y «Empezar» | «Evitar que el móvil pare la app», con «Ahora no» al final |
| Se cierra la app | Con la ayuda delante, `adb shell am force-stop io.github.iseoane.adiosllamadas` y abrirla | Vuelve a salir |
| Saltar | «Ahora no» (o «Atrás»), cerrar y abrir la app | «Mis llamadas», sin la ayuda |
| Perder el rol | Como en «Bienvenida», conceder el rol y «Empezar» | «Mis llamadas», sin la ayuda |
| Actualizar | Instalar encima de una versión sin la ayuda, con la bienvenida ya terminada | No sale sola |
| Desde Ajustes | «¿No te avisa?» y «Evitar que el móvil pare la app» | La misma ayuda, con «Volver» y sin «Ahora no» |
| Botón | «Abrir esta app en los ajustes del móvil» y «Atrás», sin cambiar nada | Los ajustes de la app en el sistema; al volver, «No podemos comprobarlo en todos los móviles» y, tras la bienvenida, «Continuar» en vez de «Ahora no» |
| Sin restricciones | Lo mismo, pero marcando «Sin restricciones» en «Batería» antes de volver | «Listo: la batería ya no limita esta app». Si se quita el ajuste y se vuelve, deja de salir |

### Preparación de las llamadas

Usa la versión que se usa a diario, `installRelease`. La de depuración responde más despacio (ver «Tiempo de respuesta»).

```bash
./gradlew :androidApp:installRelease
adb shell cmd role add-role-holder android.app.role.CALL_SCREENING io.github.iseoane.adiosllamadas
adb shell pm grant io.github.iseoane.adiosllamadas android.permission.READ_CONTACTS
adb shell pm grant io.github.iseoane.adiosllamadas android.permission.READ_PHONE_STATE
adb shell pm grant io.github.iseoane.adiosllamadas android.permission.POST_NOTIFICATIONS   # solo Android 13+
adb root
```

Para las llamadas no hace falta abrir la app. Para ver las pantallas, termina la bienvenida la primera vez («Ahora no» en cada paso y «Empezar»), y «Ahora no» en la ayuda que sale después.

### Llamar y comprobar

```bash
adb logcat -c
adb emu gsm call 400123456      # espera unos segundos
adb emu gsm cancel 400123456

adb logcat -d -s AdiosLlamadas  # respuesta y tiempo que tardó
adb shell dumpsys telecom       # START_RINGER (suena), SKIP_RINGING (silenciada), REQUEST_REJECT (colgada)
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db 'select * from evento_llamada'"
```

La app nunca escribe números en el registro del sistema.

### Elegir el modo

En «Mis llamadas», botón «Ajustes» y apartado «Publicidad». Sin abrir la app, con la base ya creada por una primera llamada, hay que cambiarlo en la base y borrar la copia que lee el filtro. Si no se borra, sigue valiendo el modo anterior:

```bash
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db \
  \"insert or replace into ajustes values('modo_400','RECHAZAR')\""   # SILENCIAR, RECHAZAR o AVISAR
adb shell am kill io.github.iseoane.adiosllamadas
adb shell rm -f /data/data/io.github.iseoane.adiosllamadas/files/modo_400
```

### Contacto ficticio

```bash
adb shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n:
adb shell content query --uri content://com.android.contacts/raw_contacts --projection _id   # anota el <id>
adb shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:<id> --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678
```

#### En el perfil de trabajo

```bash
adb shell pm create-user --profileOf 0 --managed Trabajo   # anota el <perfil>
adb shell am start-user -w <perfil>
```

Repite las tres órdenes del contacto ficticio con `--user <perfil>` y el número `611111111`. En Android 10, la consulta del `<id>` no devuelve nada en el perfil; léelo así:

```bash
adb shell "sqlite3 /data/user/<perfil>/com.android.providers.contacts/databases/contacts2.db 'select _id from raw_contacts'"
```

Para comprobar que el contacto se guardó, `adb shell content query --user <perfil> --uri content://com.android.contacts/phone_lookup/611111111 --projection _id`. Al acabar, `adb shell pm remove-user <perfil>`.

Si el administrador oculta esos contactos o el perfil está en pausa, la app puede no encontrarlos y tratarlos como desconocidos.

### Casos de llamada

| Caso | Preparación | Llamada | Estado en Telecom | Respuesta | Fila nueva |
| --- | --- | --- | --- | --- | --- |
| Silenciar (por defecto) | — | `400123456` | `SKIP_RINGING` | `SILENCIAR` | `SILENCIADA`, `SILENCIAR` |
| Colgar | Modo `RECHAZAR` | `400123456` | `REQUEST_REJECT`, sin sonar | `COLGAR` | `RECHAZADA`, `RECHAZAR` |
| Solo avisar | Modo `AVISAR` | `400123456` | `START_RINGER` | `PERMITIR` | `AVISAR`; `PERDIDA` si nadie coge |
| Móvil desconocido | Cualquier modo | `600000000` | `START_RINGER` | `PERMITIR` | `NINGUNO`, categoría `NINGUNA` |
| Contacto, con permiso | Contacto ficticio | `612345678` | `START_RINGER` | `PERMITIR` | Ninguna |
| Contacto solo del perfil de trabajo | Contacto en ese perfil | `611111111` | `START_RINGER` | `PERMITIR` | Ninguna |
| Contacto, sin permiso | `adb shell pm revoke io.github.iseoane.adiosllamadas android.permission.READ_CONTACTS` | `612345678` | `START_RINGER` | `PERMITIR` en Android 10; en Android 17 la llamada no llega a la app | Ninguna |
| Desconocido, sin permiso | Permiso retirado | `600000001` | `START_RINGER` | `PERMITIR` | Ninguna |
| 400 sin permiso | Permiso retirado, modo `SILENCIAR` | `400123456` | `SKIP_RINGING` | `SILENCIAR` | `SILENCIADA`, `SILENCIAR` |
| Sin número | — | `'#'` | `START_RINGER` | `PERMITIR` | Android 10 entrega un número nulo: ninguna. Android 17 entrega el texto `#`, que se guarda como desconocido |

### Números silenciados

Con el emulador preparado como en «Preparación de las llamadas». Haz una llamada desde `612345678` sin contestar, abre la app, entra en su detalle, abre «Más opciones» y pulsa «Silenciar este número»; para deshacerlo, «Dejar de silenciar». Después sal de la app y comprueba la copia:

```bash
adb shell cat /data/data/io.github.iseoane.adiosllamadas/files/numeros_silenciados   # {"marcas":{"612345678":"SILENCIADO_A_MANO"}} o {"marcas":{}}
adb shell input keyevent HOME
adb shell am kill io.github.iseoane.adiosllamadas
```

Llama con `adb emu gsm call` y comprueba como en «Llamar y comprobar».

El estado sigue igual al girar el móvil y al cerrar la app (`adb shell am force-stop io.github.iseoane.adiosllamadas`) y volver a abrirla, y es el mismo en el detalle de las demás llamadas del número. El botón no sale en el detalle de un 400 ni en el de un número sin número nacional.

| Caso | Llamada | Estado en Telecom | Fila nueva |
| --- | --- | --- | --- |
| Silenciado, también con la app recién muerta | `612345678` | `SKIP_RINGING` | `SILENCIADA`, `SILENCIAR`, categoría `NINGUNA`, motivo «Silenciaste este número» |
| Sin silenciar | `600000000` | `START_RINGER` | `NINGUNO` |
| Silenciado y en la agenda | `612345678`, con el contacto ficticio | `START_RINGER` | Ninguna |
| Dejado de silenciar | `612345678` | `START_RINGER` | `NINGUNO` |
| Sin copia legible y con la base que falla | `612345678` | `START_RINGER` | Ninguna |

El aviso de una llamada silenciada dice «Llamada silenciada», «612 345 678 · Silenciaste este número», y el detalle, «Silenciaste este número: tu móvil no sonó.».

En «Ajustes», «Silenciados»:

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Sin ninguno | Abrir «Silenciados» sin haber silenciado | «No silencias ningún número.» y dónde se silencian |
| Varios | Silenciar `600000000` y `612345678` desde su detalle | Los dos, el último arriba, cada uno con «Silenciaste este número.» y «Dejar de silenciar» |
| Dejar uno | «Dejar de silenciar» en `600000000` y llamar con los dos | Sale de la lista y en «Más opciones» de su detalle está «Silenciar este número»; `600000000` suena y `612345678` no |
| Dos pulsaciones seguidas | Con dos o más silenciados, pulsar dos veces seguidas el botón del primero | Solo sale el primero y se lee «El … volverá a sonar cuando llame.» |
| No se puede guardar | `adb shell am force-stop …`, `adb shell "run-as io.github.iseoane.adiosllamadas sh -c 'rm -f files/numeros_silenciados; mkdir files/numeros_silenciados; touch files/numeros_silenciados/x'"` (con la versión de depuración), abrir «Silenciados» y «Dejar de silenciar» (al acabar, borrar el directorio) | «No se ha podido guardar el cambio.» bajo el número, que sigue en la lista |

### Guardar o compartir las llamadas

Con algunas llamadas guardadas, en «Ajustes» pulsa «Más» y «Guardar o compartir mis llamadas».

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Sin llamadas | Con la app recién instalada, «Compartir» | «No hay llamadas que guardar en esos días. No se ha creado ningún fichero.» |
| PDF | «Para leer o imprimir (PDF)», «Compartir» y, en el selector, «Print» | La vista previa enseña la tabla, «Dónde reclamar» y el número de página |
| CSV | «Para una hoja de cálculo (CSV)» y «Compartir» | Sale el selector o, si solo hay una app que lo admita (en Android 10, el correo), esa app. El fichero queda creado |
| Muchas llamadas | Insertarlas como en «Avisos de llamadas sospechosas», elegir «Todas» y compartir | «Preparando el fichero…» y después el selector; en el PDF, la cabecera se repite y ninguna fila se corta |
| Girar mientras prepara | Girar el móvil antes de que salga el selector | El selector sale igual |

Para comprobar los ficheros, con la versión de depuración (con `release` y `adb root`, se leen de `/data/data/$P/cache/exportaciones`):

```bash
P=io.github.iseoane.adiosllamadas
adb shell run-as $P ls -l cache/exportaciones
adb exec-out run-as $P cat cache/exportaciones/<fichero> > llamadas.csv   # o llamadas.pdf
soffice --headless --infilter="CSV:59,34,76,1,,3082" --convert-to ods llamadas.csv
pdftoppm -r 90 -png llamadas.pdf pagina
# Sin el permiso que se da al compartir, falla con «Permission Denial»:
adb unroot
adb shell content read --uri content://$P.exportaciones/exportaciones/<fichero>
```

Esa orden de `soffice` fija el separador. Para ver si lo reconoce solo, pon `CSV:DETECT,34,76,1,,3082` y convierte a PDF. En la ventana de LibreOffice, en español, elige «Separado por punto y coma» y el juego de caracteres UTF-8.

Mientras la app elegida lo tiene abierto, `adb shell dumpsys activity permissions` enseña un permiso `mode=0x1` (solo lectura) sobre ese fichero.

### Respuestas del usuario

#### Desde el detalle

Con el emulador preparado como en «Preparación de las llamadas» y en el modo «Silenciarlas». Llama desde `612345678` y contesta más de 5 s; después, desde `912345678`, igual; y desde `400123456`, sin contestar:

```bash
adb emu gsm call 612345678; sleep 3; adb emu gsm accept 612345678; sleep 7; adb emu gsm cancel 612345678
```

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Pregunta | Abrir el detalle del móvil | El número, «Hoy a las …. Hablaste N segundos.», las cuatro opciones sin desplazar la pantalla y «Puedes responder hasta mañana a las ….»; «Por qué es sospechosa», si la llamada lleva aviso, y «Más opciones», plegados |
| Publicidad en un móvil | «Publicidad» y volver a llamar | «Gracias», «Ya no sonará cuando llame.», lo que las empresas no pueden hacer desde un móvil y, debajo, «Silenciado»; el título queda a la vista; la llamada no suena y su detalle dice «Lo marcaste como publicidad: tu móvil no sonó.» |
| Cambiar | «Cambiar respuesta» y elegir cada una de las demás | «Estafa»: el aviso del 017 y silenciado, y la siguiente llamada no suena. «La conozco»: «Entendido», sin silencio, y la siguiente suena. «No lo sé»: «De acuerdo» |
| Publicidad en un fijo | «Publicidad» en el detalle de `912345678` | «Gracias» y «Ya no sonará cuando llame.», sin nada sobre la norma |
| Sin contestar | Llamar sin contestar y abrir el detalle | «No contestaste.», solo «La conozco» y «Solo puedes marcar publicidad o estafa si contestaste.» |
| Muy corta | Contestar y colgar a los 2 s | «Hablaste N segundos.», «Solo puedes marcar publicidad o estafa si hablaste un poco más.» y solo «La conozco» |
| Sin medir | Quitar `duracion_ms` a una llamada contestada | «La app no pudo medir si hablaste…» y solo «La conozco» |
| Doble pulsación | Pulsar dos veces seguidas «La conozco», y después «Cambiar respuesta» | Solo cuenta la primera: el número no queda silenciado ni cambia la respuesta |
| Ya silenciado | «Publicidad», «Cambiar respuesta» y «No lo sé» | «Está silenciado: tu móvil no sonará cuando llame.» |
| Extranjero | Llamar desde `+33123456789`, contestar más de 5 s y responder «Publicidad» | «Gracias», sin prometer silencio, sin la norma y sin «Silenciar este número» en «Más opciones» |
| Plazo que vence con la pantalla abierta | Atrasar `instante_ms` a 23 h y 59 min, abrir el detalle y esperar | La pregunta pasa sola a «Ya no se puede responder» |
| Plazo vencido | Atrasar `instante_ms` de una llamada respondida y de otra sin responder más de 24 h, y volver a abrir la app | La primera conserva la respuesta sin «Cambiar respuesta»; la segunda dice «Ya no se puede responder» |
| 400 | «No era publicidad» y volver a llamar | «Gracias», «No volveremos a silenciar este número.»; la llamada suena |
| Girar y volver a abrir | Girar el móvil en cada estado; `adb shell am force-stop …` y abrir el detalle | El mismo estado. Lo que se está cambiando y aún no se ha elegido se conserva al girar |
| Ajustes | Con un número de cada marca, «Silenciados» | «Silenciaste este número.», «Lo marcaste como publicidad.» y «Lo marcaste como posible estafa.» |

#### Con la base preparada a mano

Para probar el filtro sin pasar por la pantalla. Con el emulador preparado como en «Preparación de las llamadas» y en el modo «Silenciarlas», llama sin contestar desde `612345678`, `600000000`, `400123456` y `611111111`, y anota el `id` de cada llamada:

```bash
B=/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db
F=/data/data/io.github.iseoane.adiosllamadas/files
adb shell "sqlite3 $B 'select id, numero_nacional from evento_llamada'"
# Móvil marcado como publicidad (o ESTAFA): la respuesta y su silencio
adb shell "sqlite3 $B \"insert into etiqueta_usuario(evento_id,numero_nacional,respuesta,instante_llamada_ms,instante_respuesta_ms,solo_local) values(<id>,'612345678','PUBLICIDAD',0,0,0); insert or replace into numero_silenciado select '612345678','MARCADO',id,0,1 from etiqueta_usuario where evento_id=<id>\""
# 400 que no era publicidad, y un móvil conocido
adb shell "sqlite3 $B \"insert into etiqueta_usuario(evento_id,numero_nacional,respuesta,instante_llamada_ms,instante_respuesta_ms,solo_local) values(<id>,'400123456','CONOCIDO',0,0,1)\""
adb shell "sqlite3 $B \"insert into etiqueta_usuario(evento_id,numero_nacional,respuesta,instante_llamada_ms,instante_respuesta_ms,solo_local) values(<id>,'611111111','CONOCIDO',0,0,1); insert or replace into ajustes values('avisar_desconocidos','true')\""
# Lo cambiado a mano no actualiza la copia: hay que borrarla y parar la app
adb shell rm -f $F/numeros_silenciados
adb shell am force-stop io.github.iseoane.adiosllamadas
```

La primera llamada después lee la base y vuelve a escribir la copia; las siguientes, también con la app recién muerta (`am kill`), usan la copia.

| Llamada | Estado en Telecom | Fila nueva | Aviso |
| --- | --- | --- | --- |
| `612345678` | `SKIP_RINGING` | `SILENCIADA`, motivo «Lo marcaste como publicidad» (o «como posible estafa») | «Llamada silenciada», con ese motivo |
| `612345678`, tras cambiar su respuesta a `NO_LO_SE` | `SKIP_RINGING` | motivo «Silenciaste este número» | «… · Silenciaste este número» |
| `400123456` | `START_RINGER` | categoría `NINGUNA`, modo `NINGUNO` | Ninguno |
| `400000000` | `SKIP_RINGING` | `SILENCIADA`, categoría `COMERCIAL` | El de publicidad silenciada |
| `611111111` (conocido) | `START_RINGER` | `NINGUNO` | Ninguno |
| `+33123456789`, con su llamada respondida como `CONOCIDO` y `numero_nacional` nulo | `START_RINGER` | `NINGUNO` | Ninguno |
| `622222222` | `START_RINGER` | `NINGUNO` | «Número desconocido» |

Con la base estropeada (ver «Base que falla») y la copia en su sitio, el marcado sigue sin sonar, el 400 que no era publicidad sigue sonando y los demás 400 siguen su modo.

Recorrido el 25/12/2026 en `alm_api29` y `alm_api37`.

### Llamada devuelta

Con la app preparada y en un día laborable, para que el aviso llegue a verse:

```bash
adb shell settings put global auto_time 0
adb shell date 122810002026.00      # lunes 28/12/2026 a las 10:00
```

1. Llama desde `400123456` y cuelga sin contestar.
2. A las 10:30 (`adb shell date 122810302026.00`) llama desde `612345678` y cuelga sin contestar. En la lista y en el aviso sale como «Sospechosa».
3. En su detalle, abre «Más opciones» y pulsa «Le devolví la llamada» y «No dio tono o se cortó». Gira el móvil y cierra la app: la respuesta sigue.
4. Al día siguiente, llama desde `400123456` a las 10:00 y desde `612345678` a las 10:20. Sale como «Muy sospechosa», con el motivo «Cuando devolviste la llamada a este número, no dio tono o se cortó».
5. En el detalle de la primera llamada de `612345678`, pulsa «Cambiar lo que pasó» y «Hablamos más de un minuto». Repite las dos llamadas un día después, a las 10:00 y a las 10:40. La de `612345678` sale sin aviso.
6. Devuelve la hora automática: `adb shell settings put global auto_time 1`.

No sale el botón en una llamada sin aviso, silenciada o colgada, en un 400 ni en un número marcado como publicidad, estafa o conocido.

### Avisos

```bash
adb shell cmd statusbar expand-notifications
adb shell dumpsys notification --noredact | grep -A40 'NotificationRecord.*adiosllamadas'   # textos; mSound y mVibration nulos
adb shell "sqlite3 /data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db \
  \"insert or replace into ajustes values('avisar_desconocidos','true')\""   # true o false
adb logcat -s AdiosLlamadas   # al tocar un aviso: «Abierta desde el aviso de la llamada <id>»
```

| Caso | Aviso |
| --- | --- |
| `400123456`, modo `SILENCIAR` | «Llamada de publicidad silenciada», «400 123 456 · Tu móvil no sonó» |
| `400123456`, modo `RECHAZAR` | «Llamada de publicidad colgada», «400 123 456 · La app colgó por ti» |
| `400123456`, modo `AVISAR`, o con la base que falla y sin copia del modo | «Llamada de publicidad», «400 123 456 · Puedes no cogerla», mientras suena |
| `612345678` fuera de la agenda, con `avisar_desconocidos` | «Número desconocido», «612 345 678 · No está en tus contactos», mientras suena |
| `612345678` sin `avisar_desconocidos`, o contacto | Ninguno |
| Dos llamadas seguidas | Dos avisos; cada uno abre su llamada |

Para probar sin avisos, en Android 17 usa `adb shell pm revoke io.github.iseoane.adiosllamadas android.permission.POST_NOTIFICATIONS`; en Android 10, desactiva los avisos de la app en los ajustes del sistema. La llamada se filtra y se registra igual, sin aviso.

`am force-stop` borra los avisos pendientes de la app. Para tocar un aviso con la app cerrada usa `am kill`. Si los avisos salen agrupados, despliega antes el grupo.

### «¿Quién te ha llamado?»

Con el emulador preparado como en «Preparación de las llamadas» y la bienvenida terminada. Para probar con la app muerta, `adb shell am kill` antes de colgar y antes de tocar la notificación. Los botones se pulsan en la sombra de notificaciones (`adb shell cmd statusbar expand-notifications`).

```bash
adb emu gsm call 612345678; sleep 2; adb emu gsm accept 612345678; sleep 7; adb emu gsm cancel 612345678
adb shell dumpsys notification --noredact | grep -E 'tag=adiosllamadas|timeout=|android.title'
```

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Pregunta | Contestar 7 s a un desconocido | «¿Quién te ha llamado?», «612 345 678 · hablaste 7 segundos», tres botones y `timeout=PT30M` |
| Sin pregunta | Colgar sin contestar, contestar 2 s, un contacto, un 400 o un número ya respondido | Ninguna pregunta |
| Publicidad | «Publicidad», dos veces seguidas | «Gracias. Lo hemos silenciado.», que se va a los 4 s; una sola respuesta guardada |
| Conocido | «Conocido» | «Gracias», sin abrir la app |
| Letra grande | `adb shell settings put system font_scale 1.3`, y 2.0 (Android 17) | Al 1.3, «Publicidad» y «Conocido» enteros; al 2.0, solo «Responder», que abre el detalle |
| Con otro aviso | Con «Avisarme si llaman» activado y un aviso de otra llamada en la sombra, contestar 7 s a un desconocido | El aviso «Número desconocido» de esa llamada se va al salir la pregunta, que enseña sus botones sin desplegarla |
| Insiste | Contestar dos veces 7 s al mismo número | Una sola pregunta, la de la última llamada |
| Respondida en la app | Con una pregunta en la sombra, abrir la app desde su icono y responder en el detalle | La pregunta se va |
| No se puede guardar | El directorio en lugar de `numeros_silenciados` de «No se puede guardar», en «Silenciados», y «Publicidad» en la notificación | «No se ha podido guardar el cambio.», sin gracias |
| Fuera de plazo | Atrasar `instante_ms` más de 24 h con la pregunta en la sombra, y «Publicidad» | Dice que ya no se puede responder, sin gracias |
| Otro | «Otro», y en otra llamada tocar la notificación | El detalle de esa llamada; la notificación desaparece |

### Avisos de llamadas silenciadas

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Varios | Tres llamadas de 400 distintos | Agrupados, con «3 llamadas de publicidad silenciadas»; cada uno con `timeout=PT2H` |
| Mezclados | Un 400 y un número silenciado | El resumen cuenta solo el 400 |
| Colgadas | Dos llamadas de 400 con «Colgarlas» | «Avisos de llamadas»; cada uno con `timeout=PT2H` |
| Abrir uno | Desplegar el grupo y pulsar «Ver llamada» | El resumen baja la cuenta |
| Letra al 200 % | Desplegar el grupo y después cada aviso | El motivo se lee entero |

### Avisos de llamadas sospechosas

Con el emulador preparado como en «Preparación de las llamadas» y el modo «Silenciarlas». Los avisos salen en un día de diario y en horario de trabajo con los niveles de la tabla; si no, la puntuación cambia. Para fijar la hora, `adb shell settings put global auto_time 0` y `adb shell date 122211002026.00` (mes, día, hora, minuto, año y segundos); al acabar, `auto_time 1`. Entre caso y caso, `adb shell pm clear io.github.iseoane.adiosllamadas` y vuelve a preparar.

| Caso | Llamadas, sin contestar y seguidas | Última llamada | Aviso | Fila |
| --- | --- | --- | --- | --- |
| Móvil tras un 400 | `400123456` | `612345678`, suena | «Sospechosa», con el motivo del 400 | `AMARILLO` |
| Fijo tras un 400 | `400123456` | `912345678`, suena | «Sospechosa», nunca «Muy sospechosa» | `AMARILLO` |
| Fijo solo cercano | `400123456`, y dos horas después | `912345678`, suena | Ninguno | `NINGUNO` |
| Móvil en rojo | `400123456`, `400000000` y `687654321` | `612345678`, suena | «Muy sospechosa» | `ROJO` |

Repite el primer caso con la app recién muerta (`adb shell am kill`) antes de la última llamada. El caso del fijo solo cercano necesita que la segunda llamada llegue en otra franja: cambia la hora entre las dos.

Los avisos comparten grupo y caducidad (`timeout=PT2H`) con los de llamadas silenciadas. Al tocar uno se abre su detalle, con «Por qué es sospechosa» plegado. Contestar la llamada más de 5 s cambia el aviso por «¿Quién te ha llamado?».

Para medir la respuesta con un historial largo, inserta miles de llamadas antiguas y llama desde un número desconocido; el tiempo sale en `adb logcat -s AdiosLlamadas`:

```bash
B=/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db
A=$(adb shell date +%s)000
adb shell "sqlite3 $B \"with recursive n(i) as (select 1 union all select i+1 from n where i<5000) insert into evento_llamada(numero_original,numero_nacional,tipo_numero,direccion,instante_ms,resultado,modo_aplicado,puntuacion,categoria,motivos) select '6'||(10000000+i), '6'||(10000000+i), 'MOVIL', 'ENTRANTE', $A-i*400000, 'PERDIDA', 'NINGUNO', 0, 'NINGUNA', '[]' from n\""
```

### Tiempo de respuesta

Con un emulador en marcha y ningún móvil conectado:

```bash
herramientas/probar-llamadas-400.sh
```

Instala la versión que se usa a diario, encima de la que haya, y hace 30 llamadas desde `400123456`, con la app parada antes de cada una y los avisos permitidos. Tarda entre uno y dos minutos, sin contar la compilación. Termina con error si alguna suena, si alguna respuesta tarda 500 ms o más, si falta alguna respuesta o si Android no confirma qué pasó con cada llamada. Si en «Ajustes» está elegido «Solo avisarme», falla siempre, porque entonces los 400 suenan.

Con `--sin-instalar` mide la versión que ya esté instalada.

El resultado depende de lo ocupado que esté el ordenador, y por eso el guion muestra su carga y el tiempo de cada llamada. Si falla, anota el resultado completo, cierra lo que esté usando el procesador y repite con una carga parecida a la de las tandas sin fallos de la tabla. Que la segunda salga bien no borra la primera: el fallo es intermitente. Si alguna vuelve a sonar, o a tardar 500 ms o más sin que el ordenador esté cargado, trátalo como un fallo de la app.

Medido el 25/12/2026 en un equipo de 4 núcleos, con el guion. «Antes» es la app sin la copia del modo y «Ahora», con ella. Con carga, las dos versiones se midieron en tandas alternas de 30 llamadas:

| Versión | Emulador | Carga | Llamadas | Sonaron | Respuesta más lenta |
| --- | --- | --- | --- | --- | --- |
| Ahora | Android 17 | Sin añadir | 30 | 0 | 164 ms |
| Ahora | Android 10 | Sin añadir | 30 | 0 | 108 ms |
| Antes | Android 17 | Ordenador muy cargado, de 6 a 18 | 180 | 0 | 361 ms |
| Ahora | Android 17 | Ordenador muy cargado, de 6 a 18 | 180 | 0 | 466 ms |
| Antes | Android 10 | Ordenador muy cargado, de 8 a 17 | 120 | 0 | 374 ms |
| Ahora | Android 10 | Ordenador muy cargado, de 8 a 17 | 120 | 0 | 352 ms |
| Antes | Android 17 | Procesador del emulador ocupado | 60 | 4 | 850 ms |
| Ahora | Android 17 | Procesador del emulador ocupado | 60 | 0 | 1150 ms |
| Antes | Android 10 | Procesador del emulador ocupado | 60 | 1 | 565 ms |
| Ahora | Android 10 | Procesador del emulador ocupado | 60 | 0 | 343 ms |
| Antes, depuración | Android 17 | Ordenador muy cargado, de 9 a 18 | 30 | 1 | 897 ms |
| Ahora, depuración | Android 17 | Ordenador muy cargado, de 9 a 18 | 30 | 0 | 559 ms |
| Antes, depuración | Android 10 | Ordenador muy cargado, de 9 a 18 | 30 | 0 | 424 ms |
| Ahora, depuración | Android 10 | Ordenador muy cargado, de 9 a 18 | 30 | 0 | 258 ms |

Cargar el ordenador no siempre provoca el fallo: ese mismo día, la versión de antes dejó sonar 4 de 60 y 2 de 60 llamadas en otras tandas de Android 17. Lo provoca mejor ocupar el procesador del emulador, que es lo que le pasa a un móvil atareado. Para repetirlo, ejecuta esto en otra terminal y pasa el guion con `--sin-instalar` mientras tanto. Se para solo a los 170 segundos:

```bash
adb shell 'for i in 1 2 3 4 5 6 7 8; do timeout 170 sh -c "while :; do :; done" & done; wait'
```

La app lee qué quieres hacer con los 400 de una copia en un fichero pequeño, sin esperar a la base de datos, y por eso ya no depende de lo que tarde en abrirla. Solo si no hay copia, como en la primera llamada después de instalar, espera a la base hasta 500 ms y, si no llega, la llamada suena.

Una respuesta de 500 ms o más no quiere decir que la llamada sonara: la app también espera hasta 500 ms a saber si el número está en la agenda y, con el procesador ocupado, puede tardar algo más. Con el procesador del emulador de Android 17 ocupado, tardaron 500 ms o más 23 de las 60 respuestas de ahora y 16 de las 60 de antes, y una de ahora llegó a 1150 ms, más del segundo que se busca, aunque tampoco sonó. En esos casos, un 400 que tengas en la agenda puede silenciarse o colgarse. Falta medirlo en un móvil real, que también puede estar ocupado.

### Historial y detalle

Con llamadas de la tabla anterior guardadas. Para probar en otros días, adelanta o atrasa `instante_ms` de una fila con `sqlite3` y vuelve a abrir la app (`adb shell am force-stop io.github.iseoane.adiosllamadas`): los cambios hechos desde fuera no actualizan la pantalla.

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Sin llamadas | Abrir la app recién instalada | «Protección activada», «Aún no hay llamadas de números desconocidos.» y lo de los contactos |
| Sin un permiso | Quitar uno (`adb shell pm revoke io.github.iseoane.adiosllamadas android.permission.READ_CONTACTS`), abrir la app y tocar la tarjeta | Dice «Falta algún permiso», no «Protección activada», y lleva a «Ajustes» |
| ¿Quién era? | Contestar 7 s a `612345678`, abrir la app, tocar «¿Quién era?» y responder | Abre su detalle; al volver ya no sale, tampoco por otra llamada anterior de ese número. Si vuelve a llamar, solo sale si se respondió «No lo sé». Sin contestar, o con menos de 5 s, no sale |
| Llega una llamada | Con «Mis llamadas» abierta, llamar | Aparece sola, arriba; con un 400, la primera tarjeta cuenta una más |
| Detalle | Abrir una fila | Número, momento, qué hizo la app si hizo algo más que dejarla sonar y, en los 400, «Por qué es publicidad» plegado |
| Medianoche | Con la lista arriba del todo, `adb shell settings put global auto_time 0` y `adb shell date 122423592026.40` (mes, día, hora, minuto, año y segundos); esperar 30 s. Al acabar, `auto_time 1` | Lo de «Hoy» pasa a «Ayer» |
| Volver | Bajar, abrir una llamada y pulsar «Volver» | La misma posición |
| Girar | Girar en el historial y en el detalle | La misma pantalla y posición |
| Aviso | Tocarlo con la app cerrada (`am kill`), en el historial, en Ajustes y en otro detalle | El detalle de esa llamada; «Volver» lleva al historial |

El aviso sin identificador válido se simula así, con la app cerrada y abierta; también sin el `--el`, con `--el id_llamada 0` o con `--es id_llamada siete`. Siempre se abre el historial:

```bash
adb shell am start -n io.github.iseoane.adiosllamadas/.ActividadPrincipal -d adiosllamadas://llamada/1 --el id_llamada 9999
```

En Android 10, al abrir la app con el proceso parado, las barras del sistema se ven desde el primer momento con los colores del tema del móvil: claras con iconos oscuros, u oscuras con iconos claros.

### Ajustes y «Acerca de la app»

| Caso | Pasos | Resultado |
| --- | --- | --- |
| Cambiar de modo | Elegir cada modo y llamar desde un 400 | La llamada se trata con el modo elegido, también tras `adb shell am force-stop` |
| Lista | Abrir «Ajustes» con todos los permisos, a 360 × 640 dp y letra normal | Cinco apartados en una pantalla, cada uno con lo elegido debajo (menos «¿No te avisa?» y «Más») |
| Idas y vueltas | Abrir cada apartado, exportar, la ayuda y «Acerca de la app»; volver con «Volver» y con «Atrás», y pulsar dos veces seguidas una fila y «Volver» | Se vuelve a la pantalla desde la que se abrió, sin saltar ninguna |
| Valor al volver | Cambiar el modo, el interruptor y dejar de silenciar un número, y volver | La lista dice lo nuevo |
| Avisos de desconocidos | Activar «Avisarme si llaman», en «Desconocidos», y llamar desde `612345678` sin ese contacto | Aviso «Número desconocido» |
| Quitar un permiso | Con la app en segundo plano, `adb shell pm revoke` de cada permiso, o desactivar los avisos en los ajustes del sistema (Android 10); volver y abrir Ajustes | «Falta algún permiso», con su efecto, encima de los apartados |
| Bloquear solo el canal | Tras un primer aviso, apagar «Llamadas comerciales» en los ajustes de avisos de la app y volver | Falta «Avisos», con «Abrir ajustes», que lleva a ese canal; al activarlo, deja de salir |
| Bloquear solo el canal de sospechosas | Con «Avisarme si llaman» activado, apagar «Avisos de llamadas» en los ajustes de avisos de la app y volver | Falta «Avisos»: «No verás todos los avisos de la app.». El apartado «Desconocidos» no dice que falten los avisos. «Abrir ajustes» lleva a ese canal |
| Conceder | «Permitir»; rechazar dos veces; «Abrir ajustes», concederlo y volver | La fila desaparece sin reiniciar la app |
| Perder el rol | Como en «Bienvenida» | Bienvenida |
| No se puede guardar | `adb shell "sqlite3 <base> \"create trigger prueba before insert on ajustes begin select raise(abort,'x'); end\""` y cambiar de modo (al acabar, `drop trigger prueba`) | «No se ha podido guardar el cambio.» y sigue marcado el modo anterior |
| No se puede leer | «Base que falla» | «Publicidad» y «Desconocidos» dicen «No se han podido leer tus ajustes. …», sin modos ni interruptor; la lista sale sin sus valores |
| Acerca, sin red | `adb shell svc wifi disable; adb shell svc data disable` y abrir «Acerca de la app», en «Más» | Versión, GPLv3, repositorio y avisos legales |
| Enlace | «Ver el código en internet» | Se abre el navegador |

`<base>` es `/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db`.

### Resultado, tiempo de timbre y duración

Con `READ_PHONE_STATE` concedido, el resultado y el timbre se completan al contestar o al terminar la llamada, y la duración (`duracion_ms`), al terminar una contestada. Para comprobar que sobrevive a la muerte del proceso, mátalo con `adb shell am kill` unos segundos después de `gsm call`, mientras suena, o después de `gsm accept`, mientras se habla, y comprueba con `pidof` que no queda. `adb emu gsm accept <numero>` contesta y `adb emu gsm cancel <numero>` termina la llamada.

| Caso | `resultado` | `timbre_ms` | `duracion_ms` |
| --- | --- | --- | --- |
| Desconocida que nadie coge | `PERDIDA` | Lo que sonó | Nulo |
| Desconocida contestada | `CONTESTADA` | Hasta que se contesta | Lo que se habló, al colgar |
| 400 silenciada que nadie coge | `SILENCIADA` | Lo que duró | Nulo |
| 400 silenciada y contestada | `CONTESTADA` | Hasta que se contesta | Lo que se habló, al colgar |
| 400 colgada (modo `RECHAZAR`) | `RECHAZADA` | Nulo | Nulo |
| Contacto justo después de una desconocida | La fila de la desconocida no cambia y no hay fila del contacto | | |
| Llamada que entra mientras se habla (solo Android 10: el emulador de Android 17 no la entrega) | `DESCONOCIDO` | Nulo | Nulo, también en la primera |
| Una de 70 s | `PERDIDA` | Unos 70 000 | Nulo |
| Sin `READ_PHONE_STATE` | `DESCONOCIDO` o `SILENCIADA`, como al responder | Nulo | Nulo |

El receptor solo atiende al sistema. Sin `root` (`adb unroot`), esta orden debe fallar con `SecurityException`:

```bash
adb shell am broadcast -a android.intent.action.PHONE_STATE -n io.github.iseoane.adiosllamadas/.filtrado.ReceptorEstadoLlamada --es state OFFHOOK
```

En Android 17 el tiempo de timbre puede pasarse en más de 2 s (ver `docs/notas-estados-llamada.md`).

### Proceso en frío

```bash
adb shell am kill io.github.iseoane.adiosllamadas
adb shell pidof io.github.iseoane.adiosllamadas   # no debe devolver nada
```

`am kill` no mata la app si tiene una pantalla a la vista: vuelve antes al inicio, o usa `am force-stop`.

### Base que falla

Con un directorio en el lugar de la base, la app no debe cerrarse y debe responder en menos de 1 segundo:

- Un 400 se trata con el modo elegido, porque se lee de la copia. No se guarda en el historial.
- Sin la copia (`adb shell rm -f /data/data/io.github.iseoane.adiosllamadas/files/modo_400`), un 400 suena.
- Un número silenciado cuya copia se puede leer no suena.
- Un 400 que no era publicidad, según la copia, suena.
- Las demás llamadas suenan.

Para probar sin la copia de los silenciados, bórrala: `adb shell rm -f /data/data/io.github.iseoane.adiosllamadas/files/numeros_silenciados`.

```bash
B=/data/data/io.github.iseoane.adiosllamadas/databases/adios-llamadas.db
adb shell am force-stop io.github.iseoane.adiosllamadas
adb shell "mv $B $B.bien; mkdir $B"
# llamar y comprobar como arriba; después, abrir las pantallas
adb shell am force-stop io.github.iseoane.adiosllamadas
adb shell "rmdir $B; mv $B.bien $B"
```

| Pantalla | Cómo abrirla | Resultado |
| --- | --- | --- |
| Historial | Abrir la app | «No se han podido leer tus llamadas. Cierra la app y vuelve a abrirla.» en lugar de la lista |
| Detalle | `adb shell am force-stop …` y la orden `am start` del aviso, con `--el id_llamada 1` | El mismo mensaje, bajo «Volver» |
| Ajustes | Abrir la app, pulsar «Ajustes» y «Publicidad» | «No se han podido leer tus ajustes. …» |

### Letra grande, pantalla pequeña y lectura en voz alta

Recorre todas las pantallas (bienvenida, ayuda según la marca, historial, cada clase de detalle, ajustes, exportar, «Acerca de la app» y los avisos) en claro, en oscuro (`adb shell cmd uimode night yes`; en Android 10, tras `adb root`) y con la letra al 200 %, con una pantalla de 360 × 640 dp:

```bash
adb shell settings put system font_scale 2.0
adb shell wm size 720x1280
adb shell wm density 320
# al acabar
adb shell settings put system font_scale 1.0
adb shell wm size reset
adb shell wm density reset
adb shell cmd uimode night no
```

Con la letra al 200 %, el reloj del sistema es más alto que su barra y tapa un poco lo que queda recortado debajo al desplazar.

Las pantallas se desplazan, no se corta ningún texto ni se parte ninguna palabra y todos los botones miden al menos 56 dp.

Las imágenes `default` no traen TalkBack. Para ver qué elementos y textos encontraría un lector de pantalla:

```bash
adb shell uiautomator dump /sdcard/pantalla.xml && adb exec-out cat /sdcard/pantalla.xml
```

El volcado no dice cómo suena, ni los encabezados, ni los avisos que se leen solos. Eso se prueba en un móvil. Que «El … volverá a sonar cuando llame.» y «No se ha podido guardar el cambio.» se anuncian se puede comprobar sin TalkBack con una sonda: un servicio de accesibilidad sin voz que anota cada cambio de una región anunciada. `uiautomator` y las pruebas de pantalla no sirven para esto, porque sin un servicio activo la app no emite los sucesos. Solo para el emulador:

1. Instálala y actívala con `.isswf/initiatives/I0009/jobs/J003/evidencia/sonda/construir.sh`. Necesita `ANDROID_HOME`, el JDK y la clave de depuración del equipo.
2. Antes de pulsar, mira cuántas líneas hay con `adb logcat -d -s SONDA`; después de pulsar, vuelve a mirarlas.
3. Control: en el detalle de un número desconocido, «Silenciar este número» deja una línea «ANUNCIADO … Silenciado / Dejar de silenciar».
4. Con la pantalla a 360 × 640 dp, cuatro números silenciados y «Silenciados» desplazado hasta el final de la lista, «Dejar de silenciar» en el último deja «ANUNCIADO … El … volverá a sonar cuando llame.» y el mensaje queda a la vista. Repítelo con la letra al 200 %. Con una pantalla más alta la prueba no vale: ahí cabe todo.
5. Con «No se puede guardar» (ver «Números silenciados»; con `release`, haz las mismas órdenes tras `adb root`, sin `run-as`), cada botón que falla deja «ANUNCIADO … No se ha podido guardar el cambio.». Si vuelve a fallar con el mensaje ya en pantalla, no hay línea nueva.
6. Desactívala: `adb shell settings delete secure enabled_accessibility_services` y `adb uninstall ejemplo.sonda`.

## En tu móvil

**Instala la app desde `main`**, que ya lleva la fase 2. Cambia la base de datos: volver después a la fase 1 obliga a desinstalar la app y perder el historial.

Aquí pruebas la app con llamadas de verdad. Ninguna de estas órdenes borra datos ni necesita `root`. Después haz también las [comprobaciones de la fase 2](#comprobaciones-de-la-fase-2-en-el-móvil).

### Instalar la app

Necesitas un ordenador con este repositorio, el JDK 17 o posterior y el Android SDK (ver «Compilar» en el [README](../README.md)), y un cable USB.

1. En el móvil, entra en Ajustes → «Información del teléfono» y pulsa siete veces «Número de compilación». Se activan las «Opciones para desarrolladores».
2. En esas opciones, activa «Depuración por USB».
3. Conecta el móvil al ordenador y acepta el mensaje que sale en el móvil.
4. En el ordenador, ejecuta `./gradlew :androidApp:installRelease`. No uses `installDebug` en el móvil: esa versión es para desarrollar y va más lenta. Si ya la tenías, instala esta encima: no se pierde el historial.
5. Puedes desactivar «Depuración por USB» si no vas a medir nada.

Instálala siempre desde el mismo ordenador. Desde otro, Android la rechaza y habría que desinstalarla, con lo que se borra el historial. Lo mismo pasará el día que se publique una versión oficial, porque llevará otra firma.

Los nombres de los menús cambian de un móvil a otro.

### Dar cada permiso

Abre «Adiós Llamadas» y pulsa cada botón de la bienvenida. Es la de la fase 1, que enseña los cuatro pasos en una pantalla:

| Paso | Botón | Qué hacer | Para qué |
| --- | --- | --- | --- |
| 1. Filtrar llamadas | «Activar» | Elige «Adiós Llamadas Molestas» y confirma | Obligatorio: sin él la app no ve las llamadas |
| 2. Contactos | «Permitir» | Permitir | Para reconocer a tus contactos y no apuntar sus llamadas |
| 3. Avisos | «Permitir» (puede salir ya «Hecho») | Permitir | Para saber qué ha frenado |
| 4. Llamadas contestadas | «Permitir» | Permitir | Para saber si contestaste y cuánto sonó |

Si un paso dice «Abrir ajustes», púlsalo y concede allí el permiso. Cuando el primero ponga «Hecho», pulsa «Continuar».

Además:

- No bloquees los números 400 en el móvil, en tu operadora ni con otra app: la app no los vería. Si desactivas un bloqueo que ya tenías, pueden volver a sonar otras llamadas que frenaba.
- Algunos fabricantes paran las apps para ahorrar batería. En «Ajustes», «¿No te avisa?», «Evitar que el móvil pare la app» explica los pasos de tu marca (la fase 1 no lo tiene: si en los ajustes de la app hay una opción de batería, elige «Sin restricciones»).
- Si ya usas otra app de identificación de llamadas y spam, al activar esta deja de funcionar la otra.

### Qué mirar durante dos semanas

Usa el móvil como siempre. Cada par de días abre la app y mira:

- ¿Las llamadas que empiezan por 400 no sonaron, se colgaron o te avisaron, según lo que elegiste en «Ajustes»?
- ¿Ha sonado siempre quien está en tus contactos, y no aparece en «Mis llamadas»? La única excepción puede ser un contacto con un número 400, si el móvil estaba muy ocupado.
- ¿Falta alguna llamada de un número desconocido?
- ¿«Contestaste» y «No contestaste» coinciden con lo que hiciste?
- ¿Sigue saliendo «Protección activada»? En la fase 1 está en «Ajustes»; en la fase 2, en «Mis llamadas».
- ¿Se ha cerrado la app sola alguna vez?

### Cómo anotarlo

Apunta cada fallo en una nota de tu móvil o en papel: día, hora aproximada, qué esperabas y qué pasó.

El repositorio es público. **No subas números reales, nombres ni capturas con datos de llamadas.** Si abres una incidencia en GitHub, escribe `400 XXX XXX` o `6XX XXX XXX` en lugar del número, y tapa los números de las capturas.

### Comprobaciones en el móvil

Son cosas que el emulador no puede demostrar o que conviene repetir en un móvil real. Haz las que puedas y apunta el resultado.

Las tres primeras miden cuánto tarda la app en responder. Para ellas necesitas el móvil conectado con «Depuración por USB» y estas dos órdenes, que solo leen. `adb` está en la carpeta del Android SDK; si no tienes definida `ANDROID_HOME`, escribe esa carpeta en su lugar:

```bash
# ¿Está parada la app? Si no devuelve nada, lo está. Si devuelve un número, sigue en marcha
$ANDROID_HOME/platform-tools/adb shell pidof io.github.iseoane.adiosllamadas

# ¿Cuánto tardó? Una línea por llamada, con la hora: «Respuesta PERMITIR en N ms»
$ANDROID_HOME/platform-tools/adb logcat -d -v time -s AdiosLlamadas
```

Lee los tiempos cuanto antes: el móvil borra las líneas antiguas a medida que escribe otras.

| Comprobación | Pasos | Qué esperar |
| --- | --- | --- |
| Tiempo de respuesta en frío | Cierra la app desde las recientes y deja el móvil un rato sin usar. Comprueba con la primera orden que está parada; si no lo está, espera más. Llama desde un número que no tengas guardado y ejecuta la segunda orden. Repítelo tres veces en días distintos | «Respuesta PERMITIR en N ms». Anota N: la app decide con un plazo de 500 ms y debe responder antes de 1000 |
| Lo mismo con perfil de trabajo | Solo si tu móvil lo tiene: lo mismo, con el perfil activado | Igual; anota N |
| Dos 400 seguidos, con avisos activos | No se puede provocar. Si te ocurre, mira si alguno sonó y qué dice cada aviso. En cuanto puedas, conecta el móvil y ejecuta la segunda orden | Con «Silenciarlas», ninguno suena y cada uno tiene su aviso. Anota la respuesta y N de las dos llamadas: «SILENCIAR» y menos de 1000 ms. «PERMITIR» quiere decir que la app no pudo leer a tiempo lo que elegiste |
| Nombre bajo el icono | Mira la pantalla de inicio | «Adiós Llamadas» se lee entero |
| Avisos con el móvil bloqueado | Con el móvil bloqueado, llama desde un número no guardado con «Avisarme si llaman» activado (en la fase 1, «Avisarme también de ellos») | Llega el aviso, según lo que permitas ver en la pantalla de bloqueo |
| Contestar y no contestar | Desde un número no guardado, llama una vez y contesta; llama otra y no contestes | «Contestaste» y «No contestaste», y en el detalle «Cuánto sonó» parecido al real |
| Rechazar a mano | Cuelga tú una llamada de un número no guardado | Anota qué dice la fila: no se ha medido |
| Contacto | Que te llame un contacto | Suena y no aparece en «Mis llamadas» |
| Número oculto | Que alguien te llame ocultando su número | Suena y no aparece en «Mis llamadas» |
| Segunda llamada mientras hablas | Que te llamen desde un número no guardado durante otra llamada | La llamada en curso no cambia; anota si aparece la segunda |
| Después de reiniciar | Reinicia el móvil, desbloquéalo una vez, no abras la app y haz que te llamen desde un número no guardado. Hasta ese primer desbloqueo, Android puede no arrancar la app: las llamadas sonarían, también las de los 400, y no se apuntarían | La llamada aparece igual en «Mis llamadas» |
| TalkBack | Actívalo (Ajustes → Accesibilidad) y recorre la bienvenida, el historial, un detalle, Ajustes con sus apartados y «Acerca de la app» | Se llega a todos los botones; cada fila se lee como una frase; los títulos, como encabezados; la bienvenida dice «Paso 1 de 5» y, al cambiar de paso, empieza por el título; el interruptor dice si está activado |
| TalkBack y un fallo al guardar | No se puede provocar. Si alguna vez ves «No se ha podido guardar el cambio.», fíjate en si TalkBack lo lee | Lo lee solo |
| Ayuda según la marca | Abre «Evitar que el móvil pare la app», en «Ajustes», «¿No te avisa?», y sigue los pasos | Los menús existen y se llaman así. Anota la marca, el modelo, la versión y lo que no coincida |
| Letra muy grande | Pon la letra del móvil al máximo y recorre las pantallas | Nada cortado y todos los botones se pueden pulsar |

### Comprobaciones de la fase 2 en el móvil

Si tienes la fase 1, instala la 2 encima, desde el mismo ordenador: se conserva el historial. No se puede volver a la fase 1 sin desinstalar y perderlo.

Para las que necesitan una llamada, pide a alguien que te llame desde un número que no tengas guardado.

| Comprobación | Pasos | Qué esperar |
| --- | --- | --- |
| Actualizar | Antes de instalar, apunta cuántas llamadas hay y qué tienes elegido en «Ajustes» | Las mismas llamadas y los mismos ajustes; el siguiente 400 no suena |
| Timbre y conversación reales | Que te llamen y deja sonar unos 10 segundos sin coger; que vuelvan a llamar, coge y habla 20 segundos | «Cuánto sonó» y «Hablaste …» se parecen a lo real |
| La pregunta | Contesta una llamada de más de 5 segundos | Sale «¿Quién te ha llamado?» y, si no la tocas, se va a los 30 minutos |
| Avisos con la pantalla bloqueada | Lo mismo, con el móvil bloqueado. Pulsa «Conocido» sin desbloquear, si tu móvil lo permite | Sale el aviso según lo que permitas ver en la pantalla bloqueada; anota si pide desbloquear y si la respuesta queda guardada |
| Devolver una llamada sospechosa | Solo si te llega un aviso: en su detalle, «Más opciones», «Le devolví la llamada» y lo que pasó. No devuelvas una llamada solo para probar | La respuesta sigue al volver a abrir la app |
| Silenciar | En el detalle de la persona que te ayuda, «Más opciones», «Silenciar este número», que te llame, y «Dejar de silenciar» | No suena y, después, vuelve a sonar |
| TalkBack | Actívalo y recorre la ayuda, el historial, un detalle con «¿Quién era?», Ajustes con sus apartados y «Guardar o compartir mis llamadas». Silencia un número y deja de silenciarlo desde «Ajustes», «Silenciados» | Se llega a todos los botones; al quitarlo de la lista se oye «El … volverá a sonar cuando llame.» sin tocar nada |
| TalkBack y un fallo al guardar | No se puede provocar | Si sale «No se ha podido guardar el cambio.», se oye solo |
| Ayuda de tu marca | «Ajustes» → «¿No te avisa?» → «Evitar que el móvil pare la app» y sigue los pasos | Los menús existen y se llaman así. Anota marca, modelo, versión y lo que no coincida |
| Bloqueos de tu operadora | Mira en la app o la atención al cliente de tu operadora, en la app Teléfono y en otras apps si hay un filtro de publicidad o spam | Anota qué hay. Si lo desactivas, pueden volver a sonar otras llamadas que frenaba |
| Guardar las llamadas | Comparte el PDF y el CSV contigo y ábrelos | Se leen; el CSV también en Excel, si lo usas. Excel no se ha probado |
| Tema oscuro y letra muy grande | Pon el móvil en oscuro y con la letra al máximo, y recorre las pantallas | Nada cortado y todos los botones se pueden pulsar |
