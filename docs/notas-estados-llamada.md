# Qué puede observar la app de cada llamada

Mediciones del 24/12/2026 en los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17), con una app de prueba desechable que no forma parte del repositorio. Sirven para decidir los permisos, los datos y los textos del filtrado y de las pantallas de la fase 1.

## Conclusiones

| Pregunta | Emulador de Android 10 | Emulador de Android 17 |
| --- | --- | --- |
| Sin `READ_CONTACTS`, ¿llega a la app la llamada de un contacto? | **Sí llega** (10 de 10), al contrario de lo que dice la documentación | No llega y suena (0 de 5 llegan) |
| Con `READ_CONTACTS` | Llega y `PhoneLookup` la reconoce (5 de 5) | Llega y `PhoneLookup` la reconoce (5 de 5) |
| ¿Llega una llamada con número oculto? | Sí, con número nulo, por una vía de prueba | Sí, con número nulo, por una vía de prueba |
| ¿`setSilenceCall(true)` deja la llamada sin sonar? | **Sí** | Sí |
| Escucha registrada desde el servicio: ¿vive el proceso hasta el final? | Sí en lo medido, sin garantía | **No**: el sistema lo congela unos 10 s después de dejarlo en caché |
| Con esa escucha, ¿son fiables `timbre_ms` y `resultado`? | Sí mientras el proceso viva | **No** |
| Receptor `PHONE_STATE` del manifiesto: ¿es fiable `resultado`? | Sí (10 de 10) | Sí (10 de 10) |
| Con ese receptor, ¿es fiable `timbre_ms`? | Sí: el exceso observado no pasó de 0,5 s | Solo aproximado: se ha observado un exceso de más de 2,3 s (ver [Medición con la app](#medición-con-la-app)) |
| Al colgar la llamada (rechazar), ¿llega el estado de fin? | No | No |
| Sin `READ_PHONE_STATE` | La escucha funciona; el receptor no recibe nada | No hay estados: la escucha lanza `SecurityException` y el receptor no recibe nada |

## Decisiones abiertas y recomendación

| Decisión | Recomendación | Por qué |
| --- | --- | --- |
| `setSilenceCall` en Android 10 | Silenciar también en Android 10, sin caso especial | Silenció en todas las llamadas medidas |
| `READ_CONTACTS` | Pedirlo en la bienvenida, en todas las versiones | La especificación ya preveía este caso. En Android 11 a 16 no se ha medido; pedirlo siempre evita registrar contactos |
| Si el usuario rechaza `READ_CONTACTS` | Registrar y avisar solo de las llamadas 400 | En Android 10 llegan los contactos, y el proyecto prohíbe registrarlos. El aviso «No está en tus contactos» podría ser falso |
| `READ_PHONE_STATE` en la bienvenida | Mantenerlo, como opcional | Sin él, el receptor no recibe nada: no se sabe cuánto sonó ni si se contestó. Que la app silenció o colgó se sabe igual |
| Cómo medir `timbre_ms` | Sustituir la escucha por un receptor `PHONE_STATE` declarado en el manifiesto | Es lo único que funcionó en las dos versiones: Android entrega los estados aunque el proceso haya muerto. No usa `READ_CALL_LOG` |
| Número oculto | Tratar el número nulo como `OCULTO`: suena y no se registra | Es lo que ya pide la especificación, sin suponer que Android no lo entrega |

Valores recomendados si se acepta el receptor:

| Situación | `resultado` | `timbre_ms` |
| --- | --- | --- |
| La app la cuelga | `RECHAZADA` | nulo: no llega ningún estado |
| Llega `OFFHOOK` | `CONTESTADA` | `OFFHOOK` menos `RINGING` |
| Llega `IDLE` sin `OFFHOOK`, llamada silenciada | `SILENCIADA` | `IDLE` menos `RINGING` |
| Llega `IDLE` sin `OFFHOOK`, resto | `PERDIDA` | `IDLE` menos `RINGING` |
| No llega `RINGING` o no llega ningún estado final | `SILENCIADA` si se silenció; si no, `DESCONOCIDO` | nulo |

`PERDIDA` puede incluir las llamadas que la persona rechaza a mano: los estados no las distinguen y no se ha medido.

Si no se acepta el receptor, se aplica lo que dice la especificación para una medición no fiable: `timbre_ms` nulo y `resultado` `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO`.

Condiciones para el filtrado, si se aceptan las recomendaciones:

- `PhoneLookup` es entrada y salida: se hace fuera del hilo principal, con un límite de tiempo, antes de `respondToCall`. Tardó entre 4 y 23 ms en Android 10 y entre 7 y 123 ms en Android 17.
- El receptor recibe los estados de todas las llamadas, también de las de contactos. Solo debe actuar si hay un evento propio pendiente.
- El inicio del timbre es la hora en que llega `RINGING`. `Call.Details.creationTimeMillis` marca la entrada de la llamada, antes de que la app la filtre y antes de que suene: en Android 17 fue hasta 2,3 s anterior a `RINGING`, y en una llamada la app la recibió 4,6 s después de crearse.
- El proceso puede morir entre dos estados. El evento pendiente y la hora de `RINGING` se guardan en el móvil, y el receptor los lee de ahí. En la prueba se unieron a partir de los registros.
- `timbre_ms` es aproximado en Android 17: se han observado excesos de entre 0,6 y 2,6 s sobre el tiempo entre órdenes, sin que eso sea un máximo. Una regla que compare tiempos de timbre, como la de la fase 2, debe contar con ello.

## Contactos

Contacto ficticio `612345678` con nombre; control, `600000000`, que no está en la agenda. Proceso muerto antes de cada llamada.

| Caso | Android 10: llega a la app | Android 17: llega a la app |
| --- | --- | --- |
| Contacto sin `READ_CONTACTS` | 10 de 10 (5 sin nombre y 5 con nombre) | 0 de 5 |
| Control sin `READ_CONTACTS` | 10 de 10 | 5 de 5 |
| Contacto con `READ_CONTACTS` | 5 de 5, `enAgenda=true` | 5 de 5, `enAgenda=true` |
| Control con `READ_CONTACTS` | 5 de 5, `enAgenda=false` | 5 de 5, `enAgenda=false` |

Todas las llamadas sonaron (`START_RINGER`). Con el contacto con nombre, el registro de llamadas o la notificación del sistema lo mostraron en las dos versiones, así que Android lo reconocía. En las 5 llamadas de Android 10 con el contacto sin nombre no hay esa señal. La app de prueba sin permiso ni siquiera lo declaraba en el manifiesto.

La [documentación de `onScreenCall`](https://developer.android.com/reference/android/telecom/CallScreeningService#onScreenCall(android.telecom.Call.Details)) dice que solo se entregan las llamadas que no son de contactos, salvo con `READ_CONTACTS` (o `MANAGE_CONTACTS` en las versiones más nuevas). El emulador de Android 17 lo cumplió; el de Android 10, no.

Para repetirlo: crear el contacto (ver [Preparación](#preparación)), llamar con `adb emu gsm call 612345678` y buscar `onScreenCall` en logcat.

## Número oculto

La documentación dice que las llamadas con presentación `RESTRICTED`, `UNKNOWN`, `UNAVAILABLE` o `PAYPHONE` no se entregan. `UNAVAILABLE` no se midió. La consola del emulador no sabe marcar una llamada como oculta, así que se usó una segunda app de prueba con una cuenta de llamadas propia, que añade la llamada directamente a Telecom.

| Presentación | Android 10: llega / número | Android 17: llega / número |
| --- | --- | --- |
| Permitida (control) | 4 de 4 / `400123450` | 3 de 3 / `400123450` |
| `RESTRICTED` | 4 de 4 / nulo | 3 de 3 / nulo |
| `UNKNOWN` | 4 de 4 / nulo | 3 de 3 / nulo |
| `PAYPHONE` | 4 de 4 / nulo | 3 de 3 / nulo |

Todas sonaron. Además, en Android 10 `adb emu gsm call '#'` entregó una llamada con número nulo y presentación permitida: la app puede recibir un número nulo también sin que sea oculto.

Límite: la vía de prueba no pasa por la radio ni por la app de telefonía del sistema. No demuestra qué ocurre con una llamada oculta real; sí que la app no puede dar por hecho que nunca llegará.

Para repetirlo: ver [Cuenta de llamadas de prueba](#cuenta-de-llamadas-de-prueba).

## Silenciar

Llamadas a `400123451` (silenciar) intercaladas con `400123450` (permitir, control), con el proceso muerto antes de cada una.

| Señal | Silenciada (5 en cada versión) | Control (5 en cada versión) |
| --- | --- | --- |
| `dumpsys telecom` | `SKIP_RINGING`; en Android 10, `(Silent ringing requested)` | `START_RINGER` |
| `dumpsys audio`: reproductor `USAGE_NOTIFICATION_RINGTONE` en `started` | 0 | 1 |
| Estados | 1 y 0 | 1 y 0 |
| Registro de llamadas | Perdida (tipo 3) | Perdida (tipo 3) |

En Android 10, `dumpsys audio` muestra el foco de audio del tono tomado también al silenciar: el foco no sirve como prueba, el reproductor y Telecom sí. Las llamadas silenciadas generan la notificación de llamada perdida del sistema.

Límite: el emulador no tiene altavoz real en estas pruebas (`-no-audio`) ni vibrador en Android 10. La prueba es el estado del sistema.

Para repetirlo: `adb emu gsm call 400123451` y, mientras suena, `adb shell dumpsys telecom` y `adb shell dumpsys audio`.

## Colgar

Llamadas a `400123452` con `setDisallowCall(true)`, `setRejectCall(true)`, `setSkipCallLog(false)` y `setSkipNotification(false)`, 5 en cada versión.

- Registro de llamadas: aparece como bloqueada (tipo 6, `block_reason=1`).
- Notificación del sistema: **no aparece**, aunque `setSkipNotification` es `false`. Medido con el marcador de AOSP.
- Estados: no llega ningún fin. Si la escucha se registra durante el filtrado con el proceso recién creado, llega el estado 1 (sonando) y nunca el 0, aunque `telephony.registry` ya está en 0 a los 4 s. Con el receptor del manifiesto no llega nada.

Por eso, al colgar no hay que esperar estados: el `resultado` se conoce al responder.

Para repetirlo: `adb emu gsm call 400123452` y consultar el registro (ver [Preparación](#preparación)).

## Estados de la llamada con la escucha registrada desde el servicio

La app de prueba registraba `PhoneStateListener` (Android 10) o `TelephonyCallback` (Android 17) en `onScreenCall`. `timbre_ms` se calculó como primer estado 2 o 0 menos `onScreenCall`, y se comparó con el tiempo entre las órdenes `adb`, medido con el reloj del dispositivo. Cada tanda son 10 llamadas, 5 perdidas y 5 contestadas, con timbres de 4 a 70 s y una conversación de 70 s.

«En frío» significa proceso muerto antes de cada llamada y app nunca abierta. «En segundo plano», app abierta y enviada al inicio.

| Versión y caso | Llamadas con estado final | Error de `timbre_ms` en las medibles |
| --- | --- | --- |
| Android 10, en frío | 10 de 10 | entre −0,2 y 0,0 s |
| Android 10, en segundo plano | 10 de 10 | entre 0,0 y 0,1 s |
| Android 17, en frío | 2 de 10 (otras 3 contestadas con estado 2 y sin fin) | entre −5,9 y 1,1 s |
| Android 17, en segundo plano | 8 de 10: faltan las dos de 70 s | entre −1,6 y 1,3 s |

El error de −5,9 s fue la primera llamada tras arrancar, en la que la app recibió la llamada 4,6 s tarde.

Causa más probable en Android 17: el registro de eventos anota `am_freeze` del proceso unos 10 s después de quedar en caché. Congelado, no ejecuta la escucha. En una sola comprobación dirigida, el estado 0 llegó 16 s tarde, cuando la llamada siguiente descongeló el proceso; si el sistema lo mata antes, se pierde. No se repitió con la congelación desactivada, que sería el control. En segundo plano la app aguanta más como proceso anterior (`prev`) y se congela al pasar a `cch`.

En Android 10 el proceso quedó en caché (`cch-empty`) y siguió vivo. No está garantizado: al matarlo con `am kill` mientras sonaba, se perdieron los estados de contestar y colgar (3 de 3).

Sin `READ_PHONE_STATE`: en Android 10 la escucha recibió todos los estados (5 de 5); en Android 17 el registro lanzó `SecurityException` (5 de 5), que hay que capturar.

Para repetirlo, por cada llamada:

```bash
# En frío: matar el proceso antes. En segundo plano: abrir la app una vez y pulsar inicio.
adb shell am kill io.github.iseoane.pruebaestados
adb shell am start -W -n io.github.iseoane.pruebaestados/p.Inicio && adb shell input keyevent HOME

adb shell date +%s%3N           # hora de la orden, con el reloj del dispositivo
adb emu gsm call 400123450      # esperar el tiempo de timbre
adb shell date +%s%3N
adb emu gsm accept 400123450    # solo en las contestadas; esperar la conversación
adb shell date +%s%3N
adb emu gsm cancel 400123450
adb logcat -d -s ALMPRUEBA:I    # hora de onScreenCall y de cada estado

adb shell pm revoke io.github.iseoane.pruebaestados android.permission.READ_PHONE_STATE   # caso sin permiso
```

## Estados de la llamada con un receptor del manifiesto

La especificación no contempla esta vía. Se midió porque la anterior falló en Android 17. Un `BroadcastReceiver` declarado para `android.intent.action.PHONE_STATE` registró cada estado. 10 llamadas por versión, desde una instalación nueva y nunca abierta, con timbres de 5 a 70 s y conversaciones de hasta 70 s. El proceso se mató antes de cada llamada y, en las 5 perdidas, otra vez mientras sonaba.

| Versión | Secuencia completa | De la creación a `RINGING` | De la respuesta de la app a `RINGING` | Exceso de `timbre_ms` |
| --- | --- | --- | --- | --- |
| Android 10 | 10 de 10 | 0,10 a 0,39 s | 0,01 a 0,06 s | 0,02 a 0,54 s |
| Android 17 | 10 de 10 | 0,32 a 2,29 s | 0,06 a 0,50 s | 0,13 a 2,29 s |

`timbre_ms` es la hora de `OFFHOOK` o `IDLE` menos la de `RINGING`. En las 20 llamadas, `RINGING` llegó después de que la app respondiera.

El exceso es lo que va desde la orden `adb` de contestar o colgar hasta que el receptor recibe el estado. Incluye el retardo de la propia orden, que no se midió por separado. Solo mide el final del timbre, así que no es un máximo del error de `timbre_ms`. Calculado desde `creationTimeMillis`, al exceso se suma la columna «De la creación a `RINGING`».

La duración de la conversación, de `OFFHOOK` a `IDLE`, tuvo un error de menos de 0,1 s en Android 10 y de hasta 1,5 s en Android 17.

La hora de `RINGING` frente a la del tono se comparó después, con la app (ver [Medición con la app](#medición-con-la-app)).

- Sin `READ_CALL_LOG`, el aviso no trae el número (`incoming_number` ausente): hay que asociarlo con la llamada filtrada por el momento.
- Con `READ_CALL_LOG` además de `READ_PHONE_STATE`, Android envía cada estado dos veces ([documentación de `ACTION_PHONE_STATE_CHANGED`](https://developer.android.com/reference/android/telephony/TelephonyManager#ACTION_PHONE_STATE_CHANGED); no medido). La app trata un `OFFHOOK` repetido como otra llamada y deja la duración nula: si llega a pedir ese permiso, antes hay que descartar la copia repetida.
- Al silenciar llegan `RINGING` e `IDLE` (3 de 3 en cada versión).
- Al colgar, con el permiso concedido, no llega nada (3 de 3 en cada versión).
- Sin `READ_PHONE_STATE`, en una llamada que suena, no llega nada (3 de 3 en cada versión).

Para repetirlo: las mismas órdenes que en la escucha, con el receptor añadido al manifiesto. En las perdidas, un segundo `adb shell am kill` 3 s después de la llamada; en esas 5, `pidof` confirmó que el proceso había muerto. En las contestadas no se mató mientras sonaban.

## Medición con la app

Con el receptor de la app, el 24/12/2026, en los mismos emuladores.

`RINGING` frente al tono (`START_RINGER` de `dumpsys telecom`) en la misma llamada, 6 llamadas por versión:

| Versión | `RINGING` respecto de `START_RINGER` |
| --- | --- |
| Android 10 | Entre 21 y 142 ms antes |
| Android 17 | De 25 a 46 ms antes en 5 llamadas y 27 ms después en 1 |

Así, el inicio del timbre coincide con el tono con un error de décimas. El exceso sale sobre todo del final. Diferencia entre `timbre_ms` y el tiempo entre las órdenes `adb` de llamar y de contestar o colgar, en 5 llamadas por versión con el proceso muerto mientras sonaba:

| Versión | `timbre_ms` menos el tiempo entre órdenes |
| --- | --- |
| Android 10 | Entre −0,01 y 0,21 s |
| Android 17 | Entre 0,65 y 2,62 s |

`RINGING` llega después de la primera orden, así que el exceso real es algo mayor que esa diferencia. La app toma la hora al recibir cada estado, porque el aviso no la trae: la causa probable del exceso en Android 17 es lo que tarda en arrancar el proceso para el estado final, pero no se ha aislado.

Además:

- Una llamada que entra mientras el teléfono está descolgado genera sus propios `RINGING` y `OFFHOOK`. Por eso la app no sigue las llamadas que llegan con otra en curso.
- Una segunda llamada mientras otra suena sin contestar (`adb emu gsm call` dos veces) no generó un segundo `RINGING` ni llegó a la app. Si llegara, la app no seguiría ninguna de las dos. Si no llega, no puede saber que existe: la respuesta o el fin de la segunda se anotarían en la primera.
- Desde `adb shell`, sin `root`, el sistema rechaza el envío de `PHONE_STATE` con `SecurityException`.

## Duración de la conversación

Con la versión `release` de la app, el 25/12/2026, en los mismos emuladores. `duracion_ms` es la hora de `IDLE` menos la de `OFFHOOK`, y se compara con el tiempo entre las órdenes `adb` de contestar y colgar, medido con el reloj del dispositivo. En las conversaciones «con el proceso muerto», se mató con `am kill` después de contestar.

| Android 10: órdenes / guardado | Android 17: órdenes / guardado | Proceso muerto mientras se habla |
| --- | --- | --- |
| 3,06 / 3,07 s | 3,06 / 3,32 s | No |
| 5,06 / 5,04 s | 5,07 / 5,13 s | No |
| 7,68 / 7,79 s | 7,76 / 7,87 s | Sí |
| 12,04 / 12,06 s | 12,04 / 12,03 s | No |
| 19,61 / 19,72 s | 19,89 / 20,27 s | Sí |
| — | 6,02 / 6,91 s | Sí |

- La diferencia quedó entre −0,02 y 0,12 s en Android 10 y entre −0,01 y 0,89 s en Android 17. Con la app de prueba, en Android 17 llegó a 1,5 s (ver [Estados de la llamada con un receptor del manifiesto](#estados-de-la-llamada-con-un-receptor-del-manifiesto)), y ninguna de las dos cifras es un máximo.
- Las llamadas perdidas (2 en cada versión) y una contestada sin `READ_PHONE_STATE` dejaron `duracion_ms` nulo.
- Segunda llamada durante la conversación: en Android 10 las dos quedaron sin duración. El emulador de Android 17 no la crea (no sale en `adb emu gsm list` ni en `dumpsys telecom`), así que la primera guarda lo que duró; allí el caso no se ha podido medir.
- Efecto en el umbral de 5 s: el error observado es casi siempre de más. En Android 17, una conversación de unos 3,5 s puede guardarse como de 5 s o más. Por debajo, la mayor diferencia observada fue de 0,02 s, así que una conversación de 5 s o más apenas puede quedarse fuera.

## Lo que falta por saber

El emulador no lo demuestra:

- El ahorro de energía de los fabricantes, que puede matar procesos o impedir que un receptor despierte la app.
- Lo que envía una operadora real: números ocultos, VoLTE, verificación del número que llama.
- Los móviles con marcador, notificaciones o filtros propios del fabricante.
- Un móvil real con Android 10 puede cumplir la documentación y no entregar las llamadas de contactos. Solo se midió una imagen.

Se puede medir en un emulador, pero no se hizo:

- Android 11 a 16.
- Una llamada rechazada por el usuario.
- Contestar una de dos llamadas que suenan a la vez, una llamada saliente simultánea, dos SIM y el modo No molestar. Los estados son del teléfono, no de una llamada concreta. Si una segunda llamada no diera ningún estado ni llegara a la app, la duración de la primera seguiría hasta el `IDLE`, con la segunda dentro.
- La app tras «forzar detención» o tras reiniciar el móvil sin abrirla.

## Preparación

Imágenes sin servicios de Google (`default`, `x86_64`): `system-images/android-29` y `system-images/android-37.2`, con la versión 37.3.10 del emulador. Con `adb` y `emulator` de `$ANDROID_HOME`:

```bash
emulator -avd alm_api29 -no-window -no-audio -no-boot-anim -read-only -no-snapshot
adb install --no-incremental prueba.apk
adb shell cmd role add-role-holder android.app.role.CALL_SCREENING io.github.iseoane.pruebaestados
adb shell pm grant io.github.iseoane.pruebaestados android.permission.READ_PHONE_STATE
adb logcat -s ALMPRUEBA:I

adb emu gsm call 400123450      # suena
adb emu gsm accept 400123450    # contestar
adb emu gsm cancel 400123450    # colgar quien llama
adb shell am kill io.github.iseoane.pruebaestados   # proceso en frío

adb shell dumpsys telecom                           # START_RINGER, SKIP_RINGING
adb shell dumpsys audio                             # reproductor del tono
adb logcat -b events -d | grep -E 'am_(un)?freeze'  # congelado

# El registro de llamadas no se puede leer como shell: hace falta adb root (solo en el emulador).
adb root
adb shell content query --uri content://call_log/calls --projection number:type:block_reason

# Contacto ficticio; <id> es el _id del raw_contact recién creado.
adb shell content insert --uri content://com.android.contacts/raw_contacts --bind account_type:n: --bind account_name:n:
adb shell content query --uri content://com.android.contacts/raw_contacts --projection _id
adb shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:<id> --bind mimetype:s:vnd.android.cursor.item/phone_v2 --bind data1:s:612345678
adb shell content insert --uri content://com.android.contacts/data --bind raw_contact_id:i:<id> --bind mimetype:s:vnd.android.cursor.item/name --bind data1:s:ContactoFicticio
```

`adb install` sin `--no-incremental` no terminó en el emulador de Android 10 cuando junto al APK había una firma `.idsig`.

### App de prueba

`minSdk` 29 y `targetSdk` 37, compilada con `javac`, `d8`, `aapt2` y `apksigner`. Declara `READ_PHONE_STATE`; `READ_CONTACTS` solo en la variante que lo concede. El número decide la respuesta: acabado en `1` silencia, en `2` cuelga.

```xml
<receiver android:name="p.Emisora" android:exported="true">
  <intent-filter><action android:name="android.intent.action.PHONE_STATE"/></intent-filter>
</receiver>
<service android:name="p.Filtro" android:exported="true" android:permission="android.permission.BIND_SCREENING_SERVICE">
  <intent-filter><action android:name="android.telecom.CallScreeningService"/></intent-filter>
</service>
```

El receptor solo se añadió para su medición; las tandas de la escucha se hicieron sin él, porque despierta el proceso.

```java
// Filtro.onScreenCall: cada dato se escribe en logcat con System.currentTimeMillis() y el PID.
CallResponse.Builder r = new CallResponse.Builder();
if (numero != null && numero.startsWith("400") && numero.endsWith("1")) {
  r.setSilenceCall(true);
} else if (numero != null && numero.startsWith("400") && numero.endsWith("2")) {
  r.setDisallowCall(true).setRejectCall(true).setSkipCallLog(false).setSkipNotification(false);
}
respondToCall(details, r.build());

// Escucha: se registra una vez por proceso y se guarda en un campo estático.
if (Build.VERSION.SDK_INT >= 31) {
  telephonyManager.registerTelephonyCallback(context.getMainExecutor(), escucha31);
} else {
  telephonyManager.listen(escucha29, PhoneStateListener.LISTEN_CALL_STATE);
}

// Agenda, solo con READ_CONTACTS.
Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(numero));
try (Cursor c = getContentResolver().query(uri, new String[] {ContactsContract.PhoneLookup._ID}, null, null, null)) {
  boolean enAgenda = c != null && c.moveToFirst();
}

// Emisora.onReceive: anota la hora y el estado.
long hora = System.currentTimeMillis();
String estado = intent.getStringExtra("state");
```

### Cuenta de llamadas de prueba

Otra app, `io.github.iseoane.pruebacuenta`, con un `ConnectionService` (permiso `BIND_TELECOM_CONNECTION_SERVICE`) y una actividad que hace esto:

```java
PhoneAccountHandle h = new PhoneAccountHandle(new ComponentName(this, Cuenta.class), "cuenta1");
telecomManager.registerPhoneAccount(PhoneAccount.builder(h, "PruebaCuenta")
    .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER).addSupportedUriScheme("tel").build());
telecomManager.addNewIncomingCall(h, extras);  // extras indica la presentación pedida

// En Cuenta.onCreateIncomingConnection: número solo en el control.
conexion.setAddress(presentacion == TelecomManager.PRESENTATION_ALLOWED
    ? Uri.fromParts("tel", "400123450", null) : null, presentacion);
conexion.setRinging();
```

La actividad lee la presentación de `--ei presentacion`: 1 permitida, 2 restringida, 3 desconocida y 4 cabina.

```bash
adb shell am start -n io.github.iseoane.pruebacuenta/c.Llamar                       # registra la cuenta
adb shell am start -n io.github.iseoane.pruebacuenta/c.Llamar --ei presentacion 2   # añade la llamada
```

La cuenta se activa con `adb shell telecom set-phone-account-enabled io.github.iseoane.pruebacuenta/c.Cuenta cuenta1 0`.
