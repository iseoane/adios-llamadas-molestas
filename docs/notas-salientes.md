# Qué puede saber la app de las llamadas que devuelve el usuario

Mediciones del 26/12/2026 en los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17), con una app de prueba desechable que no forma parte del repositorio. Sirven para decidir, antes de implementar la señal 10, cómo saber si el usuario devolvió la llamada a un número sospechoso y qué pasó. **La decisión es del autor**; la [recomendación](#recomendación) está al final.

Cada afirmación lleva su medición o su enlace. «Medido» es lo visto en los emuladores, no en un móvil real. «Documentado» es lo que dice la fuente oficial y no se ha comprobado aquí.

## Opciones comparadas

| Opción | Cómo se entera la app de la llamada | Cómo sabe qué pasó |
| --- | --- | --- |
| A: redirección | `CallRedirectionService` (rol `ROLE_CALL_REDIRECTION`): recibe el número y deja la llamada como está | Tiempo entre `OFFHOOK` e `IDLE` de `PHONE_STATE` (`READ_PHONE_STATE`) |
| B: registro de llamadas | `PHONE_STATE` con el número (`READ_PHONE_STATE` y `READ_CALL_LOG`) | Duración anotada en el registro de llamadas |
| C: preguntar | No detecta nada | Lo dice el usuario en la app |

C es la referencia de lo que se pierde al no detectar, y no necesita medición.

En una llamada saliente, `OFFHOOK` llega al marcar, no cuando contestan (medido en las dos versiones: `OFFHOOK` entre 0,2 y 4,2 s después de la orden de marcar, con el otro extremo todavía sin contestar).

## Resultados

60 llamadas, tres repeticiones de cada caso. Todas en [Anexo: mediciones](#anexo-mediciones). En 56 el proceso de la app de prueba estaba muerto antes de marcar; las otras 4, al principio de su tanda, lo encontraron vivo. Los avisos llegaron igual.

- **Android 10**: el otro extremo se simuló con la consola del emulador (ver [Cómo repetirlo](#cómo-repetirlo)).
- **Android 17**: el emulador contesta solo las salientes unos 2 s después de marcar. **No se pudo simular que nadie contesta, que está ocupado, que rechazan ni que el destino no existe.** Solo hay tres casos.

### Tiempo que mide la app, de `OFFHOOK` a `IDLE`

| Caso | Android 10, A | Android 10, B | Duración en el registro (B, Android 10) | Android 17, A | Android 17, B | Duración en el registro (B, Android 17) |
| --- | --- | --- | --- | --- | --- | --- |
| Conversación larga (contestan a los 5 s en Android 10; se cuelga a los 70 s) | 69,7 a 70,2 s | 69,8 a 69,9 s | 65 s | 66,6 a 67,7 s | 66,8 a 67,9 s | 64 a 66 s |
| Conversación corta (se cuelga a los 13 s) | 12,8 a 13,0 s | 12,4 a 12,9 s | 8 s | 10,3 a 11,0 s | 10,2 a 11,6 s | 9 s |
| Nadie contesta (se cuelga a los 30 s) | 29,8 a 30,0 s | 29,3 a 29,8 s | 0 s | No simulable | No simulable | No simulable |
| Ocupado (a los 2 s) | 1,5 a 1,7 s | 1,4 a 1,6 s | 0 s | No simulable | No simulable | No simulable |
| Rechazada (a los 12 s) | 11,5 a 11,7 s | 11,4 a 11,6 s | 0 s | No simulable | No simulable | No simulable |
| Colgar antes de 5 s (a los 3 s) | 2,6 a 2,9 s | 2,4 a 2,9 s | 0 s | 1,8 y 2,3 s; en la otra, **ningún aviso de estado** | 1,2 a 1,6 s | 0 s |
| Destino que no existe (se corta solo) | 0,8 a 1,0 s | 0,7 a 0,9 s | 0 s | No simulable | No simulable | No simulable |

- La duración del registro es la de la conversación, sin el timbre. Es 0 s cuando no contestan.
- Ocupado y rechazada se simularon con `gsm busy`; Telecom anota el mismo motivo de corte (`REMOTE`, `NORMAL`) que cuando el otro extremo cuelga (`gsm cancel`). El emulador no distingue ocupado de rechazada.
- En una llamada de Android 17 se colgó antes de que Android empezase a marcarla: llegó `onPlaceCall` y ningún estado. La app no puede dejar una saliente pendiente para siempre.

### Qué número llega y cuándo

| | A | B |
| --- | --- | --- |
| Dónde | `onPlaceCall` | `PHONE_STATE`, en `OFFHOOK` y en `IDLE`; y en la fila del registro |
| Formato medido | Como se marcó | Como se marcó |
| Retraso desde la orden de marcar, Android 10 | 141 a 646 ms | Con `OFFHOOK`, menos de 1,1 s |
| Retraso desde la orden de marcar, Android 17 | 849 a 2600 ms | Con `OFFHOOK`, menos de 4,3 s |
| Fila del registro, desde el primer `IDLE` | — | Android 10: 14 a 302 ms. Android 17: 83 a 2718 ms |

El retraso desde la orden incluye lo que tarda el propio emulador en atenderla. La [documentación de `onPlaceCall`](https://developer.android.com/reference/android/telecom/CallRedirectionService#onPlaceCall(android.net.Uri,%20android.telecom.PhoneAccountHandle,%20boolean)) dice que el número llega en formato E.164 «si es posible»: en un móvil real habría que normalizarlo, como ya se hace con las entrantes.

### Qué `resultado_saliente` se puede saber

| `resultado_saliente` | A: redirección | B: registro | C: preguntar |
| --- | --- | --- | --- |
| `CONVERSACION` | **No** | Sí: duración mayor que 0. Permite saber si pasó de 60 s | Sí, si el usuario contesta «Sí». La duración, no |
| `SIN_RESPUESTA` | **No** | Sí: 0 s y 5 s o más de marcar a colgar. No separa de rechazada ni de un ocupado tardío | Sí, si contesta «No» |
| `SIN_TONO` | En parte: menos de 5 s entre marcar y colgar. También cae aquí quien cuelga enseguida | En parte: 0 s y menos de 5 s. Misma limitación | Sí, si contesta «No había tono» |
| `DESCONOCIDO` | Todo lo que dure 5 s o más | Sin fila en el registro | Sin respuesta del usuario |

- Con A, «nadie contesta durante 30 s» y «hablaron 25 s» dan el mismo dato. La señal 10 quedaría en «suma 10» si duró menos de 5 s y en nada en los demás casos.
- Con B hay que mirar primero el registro: una conversación contestada y colgada en menos de 5 s es `CONVERSACION`, no `SIN_TONO`. La especificación no dice qué regla gana.
- B da por conversación cualquier llamada que la operadora dé por contestada. Un contestador o una locución que descuelguen contarían como conversación. No se ha medido: el emulador no lo simula.

## Opción A: redirección

### Retraso al marcar

Tiempo de Telecom entre `SET_CONNECTING` y `SET_DIALING`, tres llamadas por fila:

| Caso | Android 10 | Android 17 |
| --- | --- | --- |
| Sin rol (referencia) | 72 a 207 ms | 766 a 1614 ms |
| La app responde enseguida | 105 a 275 ms | 1272 a 2376 ms |
| La app tarda 3 s en responder | 3098 a 3145 ms | 3235 a 4590 ms |

Entre enviar la llamada a la app y recibir su respuesta pasaron de 5 a 37 ms en Android 10 y de 18 a 608 ms en Android 17, con el proceso ya vivo o arrancando. El emulador de Android 17 es lento y variable: sus cifras absolutas no valen para un móvil.

### Si la app no responde, la llamada no se hace

Medido con una app que recibe `onPlaceCall` y no contesta: Telecom **cancela la llamada**, 3 de 3 en cada versión, unos 5 s después de enviársela (4,95 a 5,00 s en Android 10; 3,9 a 5,0 s en Android 17, contados desde que Telecom anota el envío). La [documentación](https://developer.android.com/reference/android/telecom/CallRedirectionService#onPlaceCall(android.net.Uri,%20android.telecom.PhoneAccountHandle,%20boolean)) dice lo mismo.

En Android 10 el sistema muestra «Call can't be placed by PruebaSalientes. Try using a different call redirecting app or contacting the developer for help.» ([captura](../.isswf/initiatives/I0008/jobs/J003/capturas/android10-app-no-responde.png)). En Android 17 no se pudo comprobar qué se ve: el emulador no estaba mostrando la pantalla de llamada.

No se ha medido qué pasa si la app se cierra por un error al recibir la llamada o si el fabricante le impide arrancar.

### Otra app con el rol

El rol lo tiene una sola app. Al dárselo a una segunda app de prueba, solo la nueva recibió `onPlaceCall` (3 de 3 en cada versión). Quien use otra app de redirección, por ejemplo para llamar por internet, tendrá que elegir.

### Llamadas de emergencia

El 112, marcado en el marcador del emulador, **no pasó por la app**: sin `onPlaceCall` ni eventos `REDIRECTION_` en Telecom, 3 de 3 en cada versión. La [documentación](https://developer.android.com/reference/android/telecom/CallRedirectionService) dice que no se redirigen las llamadas de emergencia ni las que llevan datos de pasarela. No se ha probado con una red real.

### Qué ve el usuario al activarlo

Un diálogo que pregunta si quiere la app como su «app de redirección de llamadas» predeterminada, con un botón «Set as default» desactivado hasta elegirla. Capturas: [Android 10](../.isswf/initiatives/I0008/jobs/J003/capturas/android10-pide-redireccion.png) y [Android 17](../.isswf/initiatives/I0008/jobs/J003/capturas/android17-pide-redireccion.png), donde además aparecen «None — Current default» y, al pedirlo por segunda vez, «Don't ask again». Las imágenes del emulador salen en inglés: el texto en castellano no se ha visto.

La app recibe el número de **todas** las llamadas salientes, también las de contactos, aunque solo guarde las de números con aviso.

## Opción B: registro de llamadas

### Cada estado llega dos veces

Con `READ_CALL_LOG` y `READ_PHONE_STATE`, cada `RINGING`, `OFFHOOK` e `IDLE` llegó dos veces, una sin número y otra con él, en las 30 llamadas salientes y en las 6 entrantes de B. La segunda copia de `IDLE` llegó a tardar 3,6 s en Android 17. La [documentación de `ACTION_PHONE_STATE_CHANGED`](https://developer.android.com/reference/android/telephony/TelephonyManager#ACTION_PHONE_STATE_CHANGED) lo anuncia, no garantiza el orden y aconseja descartar el aviso que no trae el número (`hasExtra` falso).

Sin `READ_CALL_LOG` (opción A) cada estado llegó una vez.

### Qué texto enseña Android

«Allow PruebaSalientes to access your phone call logs?», con «Allow» y «Deny» en [Android 10](../.isswf/initiatives/I0008/jobs/J003/capturas/android10-pide-registro.png) o «Don't allow» en [Android 17](../.isswf/initiatives/I0008/jobs/J003/capturas/android17-pide-registro.png). En inglés por la imagen del emulador.

### Qué más podría leer la app

El permiso da acceso a **todo el registro**: cada llamada hecha, recibida o perdida, con números, fechas y duraciones, incluidas las de contactos. El registro puede traer además el [nombre guardado y la localidad del número](https://developer.android.com/reference/android/provider/CallLog.Calls). La app solo consultaría las filas de números con aviso, pero el usuario y Google tienen que fiarse de eso. Choca con la prudencia de la regla del proyecto sobre contactos: la app no los registraría, pero podría leerlos.

Es además un permiso [restringido](https://developer.android.com/reference/android/Manifest.permission#READ_CALL_LOG) («hard restricted»): la app no lo puede tener hasta que quien la instaló lo autorice. No se ha comprobado qué pasa al instalarla desde F-Droid o desde un APK descargado en un móvil real; en el emulador se instaló con `adb`.

### Google Play

Según la [política de permisos de SMS y registro de llamadas](https://support.google.com/googleplay/android-developer/answer/10208820), consultada el 26/12/2026:

- El uso previsto es el de la app de teléfono, de SMS o el asistente predeterminados, que esta app no es.
- Hay excepciones temporales «when […] there's currently no alternative method to provide the core functionality». Entre ellas, «Caller ID, spam detection, and/or spam blocking», que admite `READ_CALL_LOG`, sujeta a revisión.
- Hay que declarar el permiso con un formulario en Play Console. Una app que no cumple puede ser retirada.
- La página anuncia una versión actualizada, con un cambio en vigor el 27/01/2027 sobre la verificación de cuentas. Hay que volver a leerla antes de publicar.

Riesgo (es una valoración, no un hecho comprobado): la app filtra sin ese permiso, y devolver llamadas es una señal secundaria. Google puede considerar que no es necesario para la función principal y rechazar la publicación.

### F-Droid

Ni la [política de inclusión](https://f-droid.org/docs/Inclusion_Policy/) ni la lista de [anticaracterísticas](https://f-droid.org/docs/Anti-Features/) mencionan el registro de llamadas. No se ha encontrado nada que impida incluir la app con cualquiera de las dos opciones. La app no declara `INTERNET`, así que no puede enviar esos datos.

## Efecto en la duración de las llamadas entrantes

Dos problemas distintos.

### Estados repetidos: solo B, y se pierde todo el resultado

Con el código actual de la app, una llamada entrante con los estados repetidos **se queda sin resultado, sin timbre y sin duración**. Se comprobó repitiendo las secuencias en `Seguimiento` de `shared` con una prueba temporal:

| Secuencia | Estados únicos | Cada estado dos veces | Dos veces, quitando el repetido seguido |
| --- | --- | --- | --- |
| Contestada | `CONTESTADA`, timbre y duración | Nada | Igual que con estados únicos |
| Perdida | `PERDIDA` y timbre | Nada | Igual que con estados únicos |

El segundo `RINGING` se toma por otra llamada. `docs/notas-estados-llamada.md` y la especificación decían que solo quedaría nula la duración: es más que eso.

**Cómo evitarlo:** con `READ_CALL_LOG` concedido, ignorar en `ReceptorEstadoLlamada` los avisos sin la clave `incoming_number`, como aconseja la documentación. Quitar el estado repetido seguido también funcionó con las secuencias medidas, pero escondería un segundo `RINGING` verdadero. No se ha medido qué traen los dos avisos de una llamada oculta: hay que comprobarlo antes de filtrar por la clave.

### Una saliente durante una entrante: A y B, igual que ahora

Secuencia medida (3 de 3 en cada versión y opción): entra una llamada, se contesta, a los 10 s se marca otra, se habla 20 s, se cuelga la segunda y se cuelga la primera.

- No llega **ningún estado nuevo** mientras dura la saliente: el teléfono sigue en `OFFHOOK` hasta que acaban las dos. La duración que hoy guarda la app incluye la saliente.
- El registro de llamadas tampoco lo arregla: anotó 39 a 41 s para la entrante, **contando el tiempo en espera**.

**Cómo evitarlo:** anular la duración de la entrante si hay una saliente antes del `IDLE`. Con A, `onPlaceCall` llegó durante la conversación (6 de 6). Con B, la fila de la saliente tiene una fecha dentro de la entrante y se puede leer al terminar. Sin A ni B la app no se entera, que es la situación actual.

Contestar una segunda llamada entrante durante la primera no se ha medido aquí.

## Lo que no se ha comprobado

- Ningún móvil real ni red real: tonos, locuciones de la operadora, contestadores, VoLTE, dos SIM.
- Android 11 a 16.
- En Android 17: nadie contesta, ocupado, rechazada y destino inexistente. Su emulador tampoco cuelga desde el otro extremo una saliente. Arrancado con el módem antiguo (`-feature -ModemSimulator`), la llamada no pasaba de «conectando».
- Los fabricantes que paran las apps para ahorrar batería. En la opción A eso podría impedir llamar; no se sabe.
- TalkBack, letra grande y los textos de los diálogos en castellano.
- La app tras «forzar detención» o tras reiniciar el móvil sin abrirla.
- Llamar sin cobertura, en modo avión o por internet.

## Comparación

| | A: redirección | B: registro | C: preguntar |
| --- | --- | --- | --- |
| Permisos | Rol de redirección y `READ_PHONE_STATE` | `READ_PHONE_STATE` y `READ_CALL_LOG` | Ninguno nuevo |
| Qué ve el usuario | Diálogo para hacerla su app de redirección de llamadas | Diálogo para acceder a sus registros de llamadas | Un botón o una pregunta |
| Qué resultados distingue | Solo «menos de 5 s» | Conversación y su duración; sin respuesta; menos de 5 s | Lo que el usuario recuerde y quiera decir |
| Se entera sin preguntar de que ha devuelto la llamada | Sí | Sí | No |
| Fallo peor | **El usuario no puede llamar** si la app no responde | Sin el filtro de repetidos, se pierden los resultados de las entrantes | No se entera de nada |
| Qué más ve la app | El número de todas las salientes | Todo el historial de llamadas | Nada |
| Publicación | Sin política específica en las páginas leídas | Riesgo de rechazo en Google Play | Sin riesgo |
| Coste de mantenerlo | Un servicio más, que no puede fallar ni tardar | Filtrar repetidos, leer el registro y declarar el permiso | Una pantalla |

## Recomendación

**No pedir ninguno de los dos permisos en esta fase y preguntar al usuario (C).** Es una propuesta; decide el autor.

- **Qué vería la persona:** en el detalle de un número con aviso, «¿Le devolviste la llamada?» y, si dice que sí, «¿Te contestaron? Sí / No / No había tono». No se le pide nada más.
- **Qué se gana:** ningún permiso nuevo, ningún riesgo de que no pueda llamar y ningún riesgo añadido para publicar.
- **Qué se pierde:** la app no sabe que devolvió la llamada si no lo dice, así que la señal 10 actuará pocas veces. Es una señal pequeña (entre +10 y −40 puntos).
- **Riesgo de publicación:** ninguno nuevo en Google Play ni en F-Droid.

Si se quiere detectarlo sin preguntar, **la opción B antes que la A**. La A no distingue una conversación de que nadie conteste, y un fallo suyo impide llamar, algo que no conviene arriesgar con personas mayores. La B da los datos que necesita la señal 10, pero antes de usarla hay que: confirmar que Google Play admite el permiso para esta app, descartar los estados repetidos y aceptar que la app podrá leer todo el historial.

## Cómo repetirlo

Imágenes sin servicios de Google (`default`, `x86_64`), emulador 37.3.10, `minSdk` 29 y `targetSdk` 37. La app de prueba y los guiones van en una carpeta fuera del repositorio, con los ficheros de [Anexo: código](#anexo-código) (`p/*.java` en `app/src/p/`, el manifiesto y `compilar.sh` en `app/`, el resto arriba).

```bash
emulator -avd alm_api29 -no-window -no-audio -no-boot-anim -read-only -no-snapshot
app/compilar.sh
adb install --no-incremental -r app/sal/prueba.apk
adb shell pm grant io.github.iseoane.pruebasalientes android.permission.READ_PHONE_STATE
python3 -I consola_falsa.py &        # solo Android 10
./tanda.sh 29                        # variantes A y B, tres repeticiones de cada caso
```

**El otro extremo en Android 10.** El emulador contesta solo, a los 2 s, las llamadas a un número cualquiera. Los números de la forma `1555521XXXX` los toma por otro emulador:

- `consola_falsa.py` se hace pasar por el del puerto 5580: la llamada a `15555215580` se queda sonando y se gobierna con `adb emu gsm accept`, `gsm busy` y `gsm cancel`.
- En el puerto 5584 no hay nadie: la llamada a `5584` se corta sola al segundo (destino que no existe).

**En Android 17** no hace falta la consola: se usa `tanda37.sh`, que sale de estas dos órdenes, y solo tiene tres casos.

```bash
sed 's/orden "gsm accept"; \$A emu gsm accept \$N >\/dev\/null; //' medir.sh > medir37.sh
sed 's|\./medir\.sh \(.\) 3|./medir37.sh \1 3 larga corta antes5|' tanda.sh > tanda37.sh
```

**Las pruebas aparte** son `./extras.sh retraso`, `otra` (necesita un segundo APK con otro nombre de paquete, `app/sal/otra.apk`), `emergencia` y `durante A` o `durante B`. En `durante`, en Android 17 se quitan las órdenes `gsm accept` y `gsm cancel` de la segunda llamada y se cuelga con `adb shell input keyevent ENDCALL`; en `retraso`, además, hay que forzar la detención de la app (`am force-stop`) antes de cambiar de modo. `emergencia` pulsa el botón de llamar en las coordenadas de una pantalla de 1080 × 2400.

Intentos que no valieron y no están en las tablas:

- La primera tanda de Android 10 usó `5590` como destino inexistente: el emulador lo contestó, quedó una llamada abierta y se anularon las siguientes. Se repitió entera.
- En las emergencias de Android 10, la tecla de llamar y la de colgar no funcionaron siempre con el 112; se repitió pulsando el botón y colgando desde la consola.
- En Android 17, la primera tanda de «tarda 3 s» y «no responde» salió en modo normal porque la actividad seguía abierta. Se repitió.
- Una llamada de calentamiento por emulador, sin contar.

## Anexo: mediciones

Horas del 26/12/2026 (hora local). «Marcar» es la hora de la orden; los demás tiempos, segundos desde ella. Los avisos «con número» son la segunda copia de cada estado. «Registro» es la duración anotada y cuándo la leyó la app.

| Android | Variante | Caso y repetición | Marcar | Órdenes (s desde marcar) | Avisos a la app (s desde marcar) | Registro |
| --- | --- | --- | --- | --- | --- | --- |
| 10 | A | larga, 1 | 02:56:13 | gsm accept +5,06; colgar +70,11 | onPlaceCall +0,14; OFFHOOK +0,22; IDLE +70,42 | — |
| 10 | A | corta, 1 | 02:57:34 | gsm accept +5,04; colgar +13,06 | onPlaceCall +0,23; OFFHOOK +0,42; IDLE +13,29 | — |
| 10 | A | nadie contesta, 1 | 02:57:59 | colgar +30,05 | onPlaceCall +0,23; OFFHOOK +0,38; IDLE +30,22 | — |
| 10 | A | ocupado, 1 | 02:58:41 | gsm busy +2,05 | onPlaceCall +0,46; OFFHOOK +0,57; IDLE +2,11 | — |
| 10 | A | rechazada, 1 | 02:58:54 | gsm busy +12,07 | onPlaceCall +0,42; OFFHOOK +0,52; IDLE +12,09 | — |
| 10 | A | colgar antes de 5 s, 1 | 02:59:18 | colgar +3,05 | onPlaceCall +0,35; OFFHOOK +0,61; IDLE +3,25 | — |
| 10 | A | sin destino, 1 | 02:59:33 | — | onPlaceCall +0,65; OFFHOOK +0,77; IDLE +1,76 | — |
| 10 | A | larga, 2 | 02:59:49 | gsm accept +5,06; colgar +70,08 | onPlaceCall +0,33; OFFHOOK +0,63; IDLE +70,38 | — |
| 10 | A | corta, 2 | 03:01:11 | gsm accept +5,04; colgar +13,06 | onPlaceCall +0,26; OFFHOOK +0,39; IDLE +13,41 | — |
| 10 | A | nadie contesta, 2 | 03:01:36 | colgar +30,12 | onPlaceCall +0,22; OFFHOOK +0,34; IDLE +30,30 | — |
| 10 | A | ocupado, 2 | 03:02:17 | gsm busy +2,06 | onPlaceCall +0,24; OFFHOOK +0,34; IDLE +2,08 | — |
| 10 | A | rechazada, 2 | 03:02:31 | gsm busy +12,10 | onPlaceCall +0,31; OFFHOOK +0,45; IDLE +12,12 | — |
| 10 | A | colgar antes de 5 s, 2 | 03:02:54 | colgar +3,05 | onPlaceCall +0,28; OFFHOOK +0,37; IDLE +3,22 | — |
| 10 | A | sin destino, 2 | 03:03:09 | — | onPlaceCall +0,35; OFFHOOK +0,47; IDLE +1,47 | — |
| 10 | A | larga, 3 | 03:03:26 | gsm accept +5,05; colgar +70,07 | onPlaceCall +0,45; OFFHOOK +0,54; IDLE +70,34 | — |
| 10 | A | corta, 3 | 03:04:48 | gsm accept +5,04; colgar +13,07 | onPlaceCall +0,27; OFFHOOK +0,48; IDLE +13,28 | — |
| 10 | A | nadie contesta, 3 | 03:05:12 | colgar +30,05 | onPlaceCall +0,33; OFFHOOK +0,41; IDLE +30,32 | — |
| 10 | A | ocupado, 3 | 03:05:54 | gsm busy +2,06 | onPlaceCall +0,28; OFFHOOK +0,42; IDLE +2,09 | — |
| 10 | A | rechazada, 3 | 03:06:08 | gsm busy +12,05 | onPlaceCall +0,33; OFFHOOK +0,56; IDLE +12,07 | — |
| 10 | A | colgar antes de 5 s, 3 | 03:06:31 | colgar +3,08 | onPlaceCall +0,52; OFFHOOK +0,62; IDLE +3,28 | — |
| 10 | A | sin destino, 3 | 03:06:46 | — | onPlaceCall +0,35; OFFHOOK +0,72; IDLE +1,56 | — |
| 10 | B | larga, 1 | 03:07:04 | gsm accept +5,06; colgar +70,08 | OFFHOOK +0,38; OFFHOOK (con número) +0,39; IDLE +70,32; IDLE (con número) +70,36 | 65 s (leída +70,42) |
| 10 | B | corta, 1 | 03:08:25 | gsm accept +5,05; colgar +13,08 | OFFHOOK +0,60; OFFHOOK (con número) +0,60; IDLE +13,47; IDLE (con número) +13,58 | 8 s (leída +13,56) |
| 10 | B | nadie contesta, 1 | 03:08:51 | colgar +30,05 | OFFHOOK +0,50; OFFHOOK (con número) +0,57; IDLE +30,23; IDLE (con número) +30,25 | 0 s (leída +30,25) |
| 10 | B | ocupado, 1 | 03:09:32 | gsm busy +2,08 | OFFHOOK +0,70; OFFHOOK (con número) +0,71; IDLE +2,14; IDLE (con número) +2,42 | 0 s (leída +2,40) |
| 10 | B | rechazada, 1 | 03:09:46 | gsm busy +12,05 | OFFHOOK +0,55; OFFHOOK (con número) +0,56; IDLE +12,12; IDLE (con número) +12,26 | 0 s (leída +12,21) |
| 10 | B | colgar antes de 5 s, 1 | 03:10:09 | colgar +3,12 | OFFHOOK +0,85; OFFHOOK (con número) +0,86; IDLE +3,44; IDLE (con número) +3,75 | 0 s (leída +3,73) |
| 10 | B | sin destino, 1 | 03:10:24 | — | OFFHOOK +0,69; OFFHOOK (con número) +0,70; IDLE +1,55; IDLE (con número) +1,59 | 0 s (leída +1,58) |
| 10 | B | larga, 2 | 03:10:41 | gsm accept +5,08; colgar +70,10 | OFFHOOK +0,49; OFFHOOK (con número) +0,49; IDLE +70,35; IDLE (con número) +70,65 | 65 s (leída +70,64) |
| 10 | B | corta, 2 | 03:12:03 | gsm accept +5,07; colgar +13,11 | OFFHOOK +1,02; OFFHOOK (con número) +1,02; IDLE +13,46; IDLE (con número) +13,70 | 8 s (leída +13,67) |
| 10 | B | nadie contesta, 2 | 03:12:28 | colgar +30,04 | OFFHOOK +0,88; OFFHOOK (con número) +0,89; IDLE +30,21; IDLE (con número) +30,24 | 0 s (leída +30,23) |
| 10 | B | ocupado, 2 | 03:13:10 | gsm busy +2,04 | OFFHOOK +0,53; OFFHOOK (con número) +0,59; IDLE +2,09; IDLE (con número) +2,22 | 0 s (leída +2,13) |
| 10 | B | rechazada, 2 | 03:13:23 | gsm busy +12,05 | OFFHOOK +0,75; OFFHOOK (con número) +0,75; IDLE +12,10; IDLE (con número) +12,14 | 0 s (leída +12,12) |
| 10 | B | colgar antes de 5 s, 2 | 03:13:47 | colgar +3,05 | OFFHOOK +0,85; OFFHOOK (con número) +0,86; IDLE +3,26; IDLE (con número) +3,53 | 0 s (leída +3,52) |
| 10 | B | sin destino, 2 | 03:14:02 | — | OFFHOOK +0,42; OFFHOOK (con número) +0,44; IDLE +1,26; IDLE (con número) +1,43 | 0 s (leída +1,36) |
| 10 | B | larga, 3 | 03:14:19 | gsm accept +5,06; colgar +70,11 | OFFHOOK +0,72; OFFHOOK (con número) +0,74; IDLE +70,51; IDLE (con número) +70,62 | 65 s (leída +70,59) |
| 10 | B | corta, 3 | 03:15:40 | gsm accept +5,06; colgar +13,08 | OFFHOOK +0,47; OFFHOOK (con número) +0,49; IDLE +13,30; IDLE (con número) +13,38 | 8 s (leída +13,36) |
| 10 | B | nadie contesta, 3 | 03:16:05 | colgar +30,05 | OFFHOOK +0,45; OFFHOOK (con número) +0,45; IDLE +30,24; IDLE (con número) +30,30 | 0 s (leída +30,28) |
| 10 | B | ocupado, 3 | 03:16:47 | gsm busy +2,06 | OFFHOOK +0,68; OFFHOOK (con número) +0,69; IDLE +2,10; IDLE (con número) +2,40 | 0 s (leída +2,36) |
| 10 | B | rechazada, 3 | 03:17:01 | gsm busy +12,07 | OFFHOOK +0,64; OFFHOOK (con número) +0,64; IDLE +12,10; IDLE (con número) +12,42 | 0 s (leída +12,40) |
| 10 | B | colgar antes de 5 s, 3 | 03:17:24 | colgar +3,15 | OFFHOOK +0,37; OFFHOOK (con número) +0,40; IDLE +3,30; IDLE (con número) +3,37 | 0 s (leída +3,36) |
| 10 | B | sin destino, 3 | 03:17:39 | — | OFFHOOK +0,78; OFFHOOK (con número) +0,80; IDLE +1,46; IDLE (con número) +1,73 | 0 s (leída +1,71) |
| 17 | A | larga, 1 | 03:44:37 | colgar +70,07 | onPlaceCall +0,85; OFFHOOK +2,55; IDLE +70,30 | — |
| 17 | A | corta, 1 | 03:45:59 | colgar +13,07 | onPlaceCall +1,04; OFFHOOK +2,53; IDLE +13,22 | — |
| 17 | A | colgar antes de 5 s, 1 | 03:46:23 | colgar +3,42 | onPlaceCall +2,60 | — |
| 17 | A | larga, 2 | 03:46:39 | colgar +70,07 | onPlaceCall +1,70; OFFHOOK +3,63; IDLE +70,25 | — |
| 17 | A | corta, 2 | 03:48:00 | colgar +13,09 | onPlaceCall +2,00; OFFHOOK +4,09; IDLE +14,38 | — |
| 17 | A | colgar antes de 5 s, 2 | 03:48:25 | colgar +3,17 | onPlaceCall +1,77; OFFHOOK +3,17; IDLE +5,02 | — |
| 17 | A | larga, 3 | 03:48:40 | colgar +70,11 | onPlaceCall +1,57; OFFHOOK +3,25; IDLE +70,93 | — |
| 17 | A | corta, 3 | 03:50:01 | colgar +13,16 | onPlaceCall +1,36; OFFHOOK +2,36; IDLE +13,32 | — |
| 17 | A | colgar antes de 5 s, 3 | 03:50:26 | colgar +3,18 | onPlaceCall +1,13; OFFHOOK +1,76; IDLE +4,01 | — |
| 17 | B | larga, 1 | 03:50:47 | colgar +70,52 | OFFHOOK +4,18; OFFHOOK (con número) +4,29; IDLE +70,97; IDLE (con número) +74,56 | 64 s (leída +73,69) |
| 17 | B | corta, 1 | 03:52:09 | colgar +13,08 | OFFHOOK +2,01; OFFHOOK (con número) +2,10; IDLE +13,41; IDLE (con número) +14,81 | 9 s (leída +14,72) |
| 17 | B | colgar antes de 5 s, 1 | 03:52:34 | colgar +3,17 | OFFHOOK +3,03; OFFHOOK (con número) +3,03; IDLE +4,48; IDLE (con número) +4,91 | 0 s (leída +4,89) |
| 17 | B | larga, 2 | 03:52:49 | colgar +70,07 | OFFHOOK +2,51; OFFHOOK (con número) +2,53; IDLE +70,44; IDLE (con número) +73,37 | 66 s (leída +72,47) |
| 17 | B | corta, 2 | 03:54:10 | colgar +13,07 | OFFHOOK +2,07; OFFHOOK (con número) +2,08; IDLE +13,66; IDLE (con número) +15,79 | 9 s (leída +15,48) |
| 17 | B | colgar antes de 5 s, 2 | 03:54:35 | colgar +3,28 | OFFHOOK +3,09; OFFHOOK (con número) +3,10; IDLE +4,71; IDLE (con número) +5,00 | 0 s (leída +4,80) |
| 17 | B | larga, 3 | 03:54:50 | colgar +70,09 | OFFHOOK +2,68; OFFHOOK (con número) +2,81; IDLE +70,31; IDLE (con número) +70,66 | 66 s (leída +70,57) |
| 17 | B | corta, 3 | 03:56:12 | colgar +13,11 | OFFHOOK +3,12; OFFHOOK (con número) +3,13; IDLE +13,28; IDLE (con número) +13,96 | 9 s (leída +13,73) |
| 17 | B | colgar antes de 5 s, 3 | 03:56:37 | colgar +3,51 | OFFHOOK +3,55; OFFHOOK (con número) +3,57; IDLE +4,74; IDLE (con número) +6,30 | 0 s (leída +5,91) |

## Anexo: código

### `app/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="io.github.iseoane.pruebasalientes">
  <uses-permission android:name="android.permission.READ_PHONE_STATE"/>
  <uses-permission android:name="android.permission.READ_CALL_LOG"/>
  <application android:label="PruebaSalientes">
    <activity android:name="p.Inicio" android:exported="true"/>
    <receiver android:name="p.Emisora" android:exported="true">
      <intent-filter><action android:name="android.intent.action.PHONE_STATE"/></intent-filter>
    </receiver>
    <service android:name="p.Redireccion" android:exported="true"
        android:permission="android.permission.BIND_CALL_REDIRECTION_SERVICE">
      <intent-filter><action android:name="android.telecom.CallRedirectionService"/></intent-filter>
    </service>
  </application>
</manifest>
```

### `p/Anota.java`

```java
package p;

import android.os.Process;
import android.util.Log;

final class Anota {
    static void linea(String texto) {
        Log.i("ALMSAL", System.currentTimeMillis() + " pid=" + Process.myPid() + " " + texto);
    }
}
```

### `p/Inicio.java`

```java
package p;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.pm.PackageManager;
import android.os.Bundle;

public class Inicio extends Activity {
    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        String modo = getIntent().getStringExtra("modo");
        if (modo != null) {
            getSharedPreferences("p", MODE_PRIVATE).edit().putString("modo", modo).commit();
        }
        RoleManager roles = getSystemService(RoleManager.class);
        Anota.linea("inicio rol=" + roles.isRoleHeld(RoleManager.ROLE_CALL_REDIRECTION)
                + " registro=" + tiene("android.permission.READ_CALL_LOG")
                + " telefono=" + tiene("android.permission.READ_PHONE_STATE")
                + " modo=" + getSharedPreferences("p", MODE_PRIVATE).getString("modo", "normal"));
        String pedir = getIntent().getStringExtra("pedir");
        if ("rol".equals(pedir)) {
            startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION), 1);
        } else if ("registro".equals(pedir)) {
            requestPermissions(new String[] {"android.permission.READ_CALL_LOG"}, 2);
        }
    }

    private boolean tiene(String permiso) {
        return checkSelfPermission(permiso) == PackageManager.PERMISSION_GRANTED;
    }
}
```

### `p/Redireccion.java`

```java
package p;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.telecom.CallRedirectionService;
import android.telecom.PhoneAccountHandle;

public class Redireccion extends CallRedirectionService {
    @Override
    public void onPlaceCall(Uri numero, PhoneAccountHandle cuenta, boolean interactiva) {
        String modo = getSharedPreferences("p", MODE_PRIVATE).getString("modo", "normal");
        Anota.linea("onPlaceCall numero=" + numero.getSchemeSpecificPart() + " interactiva=" + interactiva
                + " modo=" + modo);
        if (modo.equals("normal")) {
            placeCallUnmodified();
            Anota.linea("placeCallUnmodified");
        } else if (modo.equals("lento")) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                placeCallUnmodified();
                Anota.linea("placeCallUnmodified");
            }, 3000);
        }
    }

    @Override
    public void onRedirectionTimeout() {
        Anota.linea("onRedirectionTimeout");
    }
}
```

### `p/Emisora.java`

```java
package p;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.SystemClock;
import android.provider.CallLog;

public class Emisora extends BroadcastReceiver {
    @Override
    public void onReceive(Context contexto, Intent intent) {
        String estado = intent.getStringExtra("state");
        boolean conNumero = intent.hasExtra("incoming_number");
        Anota.linea("estado=" + estado + " extraNumero=" + conNumero
                + " numero=" + intent.getStringExtra("incoming_number"));
        if (!"IDLE".equals(estado)
                || contexto.checkSelfPermission("android.permission.READ_CALL_LOG")
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        PendingResult pendiente = goAsync();
        new Thread(() -> {
            leerRegistro(contexto);
            pendiente.finish();
        }).start();
    }

    // Anota las filas nuevas del registro y cuánto tardan en aparecer tras el aviso de reposo.
    private static synchronized void leerRegistro(Context contexto) {
        SharedPreferences datos = contexto.getSharedPreferences("p", Context.MODE_PRIVATE);
        long ultima = datos.getLong("fila", 0);
        long principio = SystemClock.elapsedRealtime();
        String[] columnas = {CallLog.Calls._ID, CallLog.Calls.NUMBER, CallLog.Calls.TYPE,
                CallLog.Calls.DURATION, CallLog.Calls.DATE};
        while (SystemClock.elapsedRealtime() - principio < 6000) {
            boolean hay = false;
            try (Cursor c = contexto.getContentResolver().query(CallLog.Calls.CONTENT_URI, columnas,
                    CallLog.Calls._ID + " > " + ultima, null, CallLog.Calls._ID)) {
                while (c != null && c.moveToNext()) {
                    hay = true;
                    ultima = c.getLong(0);
                    Anota.linea("registro id=" + c.getLong(0) + " numero=" + c.getString(1) + " tipo="
                            + c.getInt(2) + " duracion=" + c.getLong(3) + " fecha=" + c.getLong(4)
                            + " espera=" + (SystemClock.elapsedRealtime() - principio));
                }
            }
            if (hay) {
                datos.edit().putLong("fila", ultima).commit();
                return;
            }
            SystemClock.sleep(200);
        }
        Anota.linea("registro sin fila nueva");
    }
}
```

### `app/compilar.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
B=$ANDROID_HOME/build-tools/37.0.0
J=$ANDROID_HOME/platforms/android-37.2/android.jar
rm -rf sal && mkdir -p sal/clases sal/dex
"$B/aapt2" link -o sal/sin-firmar.apk -I "$J" --manifest AndroidManifest.xml --min-sdk-version 29 --target-sdk-version 37
mise exec -- javac --release 11 -classpath "$J" -d sal/clases src/p/*.java
"$B/d8" --min-api 29 --lib "$J" --output sal/dex sal/clases/p/*.class
(cd sal/dex && zip -q ../sin-firmar.apk classes.dex)
"$B/zipalign" -f 4 sal/sin-firmar.apk sal/alineado.apk
"$B/apksigner" sign --ks ~/.android/debug.keystore --ks-pass pass:android --v4-signing-enabled false --out sal/prueba.apk sal/alineado.apk
```

### `consola_falsa.py`

```python
# Se hace pasar por la consola de otro emulador en el puerto 5580: la llamada queda sonando.
import socket, sys, threading, time

def atiende(c):
    c.sendall(b"Android Console: fake\r\nOK\r\n")
    while True:
        datos = c.recv(4096)
        if not datos:
            return
        print(time.time(), datos, flush=True)
        c.sendall(b"OK\r\n")

s = socket.socket()
s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
s.bind(("127.0.0.1", 5580))
s.listen()
while True:
    c, _ = s.accept()
    threading.Thread(target=atiende, args=(c,), daemon=True).start()
```

### `medir.sh`

```bash
#!/usr/bin/env bash
# uso: medir.sh A|B repeticiones [casos...]
set -u
A=$ANDROID_HOME/platform-tools/adb
P=io.github.iseoane.pruebasalientes
N=15555215580
variante=$1; reps=$2; shift 2
casos=${*:-"larga corta sinrespuesta ocupado rechazada antes5 sintono"}

hora() { $A shell date +%s%3N | tr -d '\r'; }
orden() { echo "ORDEN $(hora) $*"; }

for rep in $(seq "$reps"); do
  for caso in $casos; do
    limpia=$($A emu gsm list | tr -d "\r" | grep -c bound); [ "$limpia" != 0 ] && { echo "SUCIO antes de $caso rep=$rep"; exit 1; }
    $A shell input keyevent HOME
    $A shell am kill $P; sleep 2
    echo "CASO $variante $caso rep=$rep vivo=$($A shell pidof $P | tr -d '\r')"
    t0=$(hora); numero=$N; [ $caso = sintono ] && numero=5584
    orden "marcar $numero"
    $A shell am start -a android.intent.action.CALL -d tel:$numero >/dev/null
    case $caso in
      larga)        sleep 5;  orden "gsm accept"; $A emu gsm accept $N >/dev/null; sleep 65; orden colgar; $A shell input keyevent ENDCALL ;;
      corta)        sleep 5;  orden "gsm accept"; $A emu gsm accept $N >/dev/null; sleep 8;  orden colgar; $A shell input keyevent ENDCALL ;;
      sinrespuesta) sleep 30; orden colgar; $A shell input keyevent ENDCALL ;;
      ocupado)      sleep 2;  orden "gsm busy"; $A emu gsm busy $N >/dev/null ;;
      rechazada)    sleep 12; orden "gsm busy"; $A emu gsm busy $N >/dev/null ;;
      antes5)       sleep 3;  orden colgar; $A shell input keyevent ENDCALL ;;
      sintono)      sleep 5 ;;
    esac
    sleep 9
    $A logcat -d -s ALMSAL:I | sed -n 's/.*ALMSAL *: //p' | awk -v t0="$t0" '$1 >= t0 {print "APP " $0}'
    desde=$($A shell date -d @$((t0 / 1000)) +%T | tr -d '\r')
    $A shell dumpsys telecom | tr -d '\r' | grep -E 'SET_DIALING|SET_ACTIVE|SET_DISCONNECTED|REDIRECTION_' \
      | awk -v d="$desde" '$1 >= d {print "TELECOM " $0}' | cut -c1-180
    echo "FIN"
  done
done
```

### `tanda.sh`

```bash
# uso: tanda.sh sufijo. Variante A con el rol y sin registro; variante B al revés.
set -e
cd "$(dirname "$0")"
A=$ANDROID_HOME/platform-tools/adb
P=io.github.iseoane.pruebasalientes
$A shell cmd role add-role-holder android.app.role.CALL_REDIRECTION $P
$A shell pm revoke $P android.permission.READ_CALL_LOG
$A shell am start -W -n $P/p.Inicio >/dev/null
./medir.sh A 3 > A$1.log 2>&1
$A shell cmd role remove-role-holder android.app.role.CALL_REDIRECTION $P
$A shell pm grant $P android.permission.READ_CALL_LOG
$A shell am start -W -n $P/p.Inicio >/dev/null
./medir.sh B 3 > B$1.log 2>&1
echo FIN
```

### `extras.sh`

```bash
# Retraso al marcar, app que no responde, otra app con el rol, emergencia y saliente durante una entrante.
cd "$(dirname "$0")"
A=$ANDROID_HOME/platform-tools/adb
P=io.github.iseoane.pruebasalientes
O=io.github.iseoane.pruebaotra
N=15555215580
hora() { $A shell date +%s%3N | tr -d '\r'; }
orden() { echo "ORDEN $(hora) $*"; }
registro() {
  $A logcat -d -s ALMSAL:I | sed -n 's/.*ALMSAL *: //p' | awk -v t="$1" '$1 >= t {print "APP " $0}'
  d=$($A shell date -d @$(($1 / 1000)) +%T | tr -d '\r')
  $A shell dumpsys telecom | tr -d '\r' \
    | grep -E 'SET_CONNECTING|SET_DIALING|START_OUTGOING|CREATED|SET_SELECT|SET_ACTIVE|SET_DISCONNECTED|SET_ON_HOLD|SET_RINGING|REDIRECTION_' \
    | awk -v d="$d" '$1 >= d {print "TELECOM " $0}' | cut -c1-260
}
colgar_todo() {
  $A emu gsm cancel 112 >/dev/null; sleep 2
  for i in 1 2 3; do $A shell input keyevent ENDCALL; sleep 2; done
  echo "lista final: $($A emu gsm list | tr -d '\r' | tr '\n' ' ')"
}
marcar() { $A shell am kill $P; sleep 2; t0=$(hora); orden "marcar $1"; $A shell am start -a android.intent.action.CALL -d tel:$1 >/dev/null; }
rol() { $A shell cmd role add-role-holder android.app.role.CALL_REDIRECTION $1; }
quitar() { $A shell cmd role remove-role-holder android.app.role.CALL_REDIRECTION $1; }

parte=$1
case $parte in
retraso)
  $A shell pm revoke $P android.permission.READ_CALL_LOG
  for modo in sinrol normal lento mudo; do
    if [ $modo = sinrol ]; then quitar $P; else rol $P; $A shell am start -W -n $P/p.Inicio --es modo $modo >/dev/null; $A shell input keyevent HOME; fi
    for rep in 1 2 3; do
      echo "CASO retraso $modo rep=$rep"
      marcar $N; sleep 9; registro $t0; colgar_todo
    done
  done
  rol $P; $A shell am start -W -n $P/p.Inicio --es modo normal >/dev/null; $A shell input keyevent HOME ;;
otra)
  $A install --no-incremental -r app/sal/otra.apk
  rol $P; rol $O
  for p in $P $O; do $A shell am start -W -n $p/p.Inicio >/dev/null; $A shell input keyevent HOME; done
  sleep 2; $A logcat -d -s ALMSAL:I | grep 'inicio rol' | tail -2
  for rep in 1 2 3; do echo "CASO otra rep=$rep"; marcar $N; sleep 6; registro $t0; colgar_todo; done
  $A uninstall $O; rol $P ;;
emergencia)
  rol $P
  for rep in 1 2 3; do
    echo "CASO emergencia rep=$rep"
    $A shell am kill $P; sleep 2; t0=$(hora); orden "marcar 112 con el marcador"
    $A shell input keyevent WAKEUP; $A shell wm dismiss-keyguard; $A shell am force-stop com.android.dialer; sleep 2
    $A shell am start -a android.intent.action.DIAL -d tel:112 >/dev/null; sleep 4; $A exec-out screencap -p > cap/e-marcador$rep.png; $A shell input tap 540 2157
    sleep 4; $A exec-out screencap -p > cap/e-llamada$rep.png; sleep 3; echo "lista: $($A emu gsm list | tr -d '\r' | tr '\n' ' ')"; registro $t0; colgar_todo
  done ;;
durante)
  # variante: A (rol, sin registro) o B (registro, sin rol)
  if [ $2 = A ]; then rol $P; $A shell pm revoke $P android.permission.READ_CALL_LOG
  else quitar $P; $A shell pm grant $P android.permission.READ_CALL_LOG; fi
  $A shell am start -W -n $P/p.Inicio >/dev/null; $A shell input keyevent HOME
  for rep in 1 2 3; do
    echo "CASO durante $2 rep=$rep"
    $A shell am kill $P; sleep 2; t0=$(hora)
    orden "gsm call 612345678"; $A emu gsm call 612345678 >/dev/null; sleep 4
    orden "gsm accept 612345678"; $A emu gsm accept 612345678 >/dev/null; sleep 10
    orden "marcar $N"; $A shell am start -a android.intent.action.CALL -d tel:$N >/dev/null; sleep 5
    orden "gsm accept $N"; $A emu gsm accept $N >/dev/null; sleep 20
    orden "gsm cancel $N"; $A emu gsm cancel $N >/dev/null; sleep 6
    echo "lista: $($A emu gsm list | tr -d '\r' | tr '\n' ' ')"
    orden "gsm cancel 612345678"; $A emu gsm cancel 612345678 >/dev/null; sleep 9
    registro $t0; colgar_todo
  done ;;
esac
```
