# I0009/J003: resultado de cada criterio de la fase 2

Recorrido en los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17), sin ningún móvil real. Hay dos compilaciones. La primera es de `0f17edca75d29c687ef001a0e646e7b620759339` y sirvió para todo menos lo que sigue. La segunda es de `ef0e318b0bca2e8b6b25254e83bf833b1df0a403`, el código final de la app, y sirvió para `anuncios-normal-api*.txt`, las capturas `despues-*` y las 134 pruebas de pantalla. Entre las dos, la app solo cambia dónde y cómo se enseñan dos mensajes (`Silenciados.kt`, `TextoDeFallo.kt` y `ALaVista.kt`): lo medido con la primera sobre filtrado, avisos, datos y permisos sigue valiendo. Las capturas y los anuncios usan `release`; las pruebas de pantalla, `debug` y el de pruebas. El APK de la fase 1 es el `release` de la carpeta de la fase 1, en `main` `ed7dd80`, con la misma firma (SHA-256 del APK: `88a35841…4272`). Las llamadas de los criterios 1 a 16 y las 30 de los 400 usan también `release`. Los ficheros citados están en esta carpeta; los guiones, en `guiones/`, menos los de LibreOffice, `aapt2`, la espera de 30 minutos y el fijo marcado, que fueron órdenes sueltas. Los extractos del flujo del despacho de A001 dicen de qué línea salen.

Las pruebas de puntuación se hicieron con la hora del emulador en un día de diario a las 10:00 y la app limpia en cada caso. En los ficheros de Android 17, «date: Max 1 argument» es la orden que solo lee la hora para mostrarla; la hora sí quedó fijada, como dicen los motivos.

## Criterios de `docs/04-fase2-especificacion.md`

| Criterio | Cómo se ha probado | Android | Resultado | Evidencia | Caso negativo |
| --- | --- | --- | --- | --- | --- |
| 1. Móvil tras un 400: aviso con motivos y suena | Llamadas simuladas | 10 y 17 | Demostrado: «Sospechosa», 55 puntos, `START_RINGER` | `avisos-api*.txt`, C1 | Sin 400 previo y contacto: sin aviso |
| 2. Fijo tras un 400: amarillo, nunca rojo, y suena | Tres señales y cinco señales (72 puntos) | 10 y 17 | Demostrado: `AMARILLO` con 55 y con 72 puntos | `avisos-api*.txt`, C2 | El mismo recorrido con un móvil llega a `ROJO` |
| 3. Fijo dos horas después, sin otra señal | Llamadas simuladas | 10 y 17 | Demostrado: suena, sin aviso, 38 puntos | `avisos-api*.txt`, C3 | — |
| 4. Ningún texto dice que un fijo incumple | Búsqueda en `strings.xml`, `shared` y el código; fijo marcado como publicidad en pantalla | Pantalla en 17 | Demostrado: la norma solo sale con `TipoNumero.MOVIL` | `Confirmacion.kt:96`, `fijo-marcado-api37.txt` | Con un fijo marcado no sale «Esto no está permitido» |
| 5. «¿Quién te ha llamado?» y se va a los 30 minutos | 8 s contestados y espera real: presente cerca de los 29 minutos, ausente a los 31 | 10 y 17 | Demostrado | `pregunta-30min.txt`: a los 28 min 55 s y a los 29 min sigue; a los 31, no. `pregunta-api37.txt` enseña `timeout=PT30M`; Android 10 escribe ese plazo como una fecha de 1970 | Sin contestar, 2 s, contacto y 400 (`pregunta-api*.txt`) y conocido (`pregunta-api29.txt`, `conocido-nopubli-api37.txt`): sin pregunta |
| 6. «Publicidad» guarda sin abrir la app | App muerta y pulsación en la sombra | 10 y 17 | Demostrado: respuesta y silencio guardados; el lanzador sigue delante | `pregunta-api29.txt`, `publicidad-aviso-api37.txt` | — |
| 7. Sin contestar, solo «Alguien que conozco» | Detalle | 10 y 17 | Demostrado | `plazo-ayuda-bloqueos-api*.txt`, C8 | La contestada ofrece las cuatro |
| 8. Pasadas 24 h, «Ya no se puede responder» | Hora del emulador a +23 h y +25 h; reloj falso en `shared` (`ValidadorRespuesta`) | 10 y 17 | Demostrado | `plazo-ayuda-bloqueos-api*.txt`, C8 | A las 23 h siguen las opciones |
| 9. Un conocido no vuelve a dar aviso | Con «Avisarme también de ellos» activado, sin contestar y contestada | 10 y 17 | Demostrado: ni aviso de sospecha, ni de desconocido, ni pregunta | `conocido-api29.txt`, `conocido-nopubli-api37.txt` | Otro número, en la misma tanda, sí avisa como «Sospechosa»; un desconocido sin 400 previo avisa como «Número desconocido» (`anuncios-normal-api*.txt`, al principio) |
| 10. Marcado no suena; tras dejar de silenciar, suena y no se vuelve a silenciar | Publicidad y estafa, tres llamadas después | 10 y 17 | Demostrado: `activo=0` y copia vacía | `silencio-api*.txt`, C10 | — |
| 11. Móvil en rojo sin marcar suena | Llamadas simuladas | 10 y 17 | Demostrado: `ROJO`, `START_RINGER` | `avisos-api*.txt`, C11 | — |
| 12. Silenciar un no contestado | Botón del detalle | 10 y 17 | Demostrado | `silencio-api*.txt`, C12 | Otro número suena |
| 13. «¿No era publicidad?» | Botón del detalle | 10 y 17 | Demostrado | `silencio-api29.txt` y `conocido-nopubli-api37.txt`, C13 | Otro 400 sigue sin sonar |
| 14. El CSV se abre en una hoja de cálculo en español | LibreOffice 26.8 sin ventana, región `es-ES`, separador detectado y UTF-8 fijado en la orden | ficheros de 10 y 17 | Demostrado en LibreOffice: siete columnas y tildes. Excel y la ventana de importación, sin probar | `llamadas-api*.csv`, `csv-libreoffice.txt` | — |
| 15. Ayuda según la marca | Instalación limpia, cerrar la app, «Ahora no», Ajustes y el botón | 10 y 17 | Demostrado con los pasos generales; los de cada marca solo en `PantallaAyudaTest` | `plazo-ayuda-bloqueos-api*.txt`, C15 | Al volver a abrir no sale |
| 16. Bienvenida y Ajustes explican los bloqueos ajenos | Lectura de las dos pantallas | 10 y 17 | Demostrado | `plazo-ayuda-bloqueos-api*.txt`, C16; capturas | — |
| 17. Se lee en tema oscuro y con TalkBack | Capturas y árbol en claro, oscuro y 200 % | 10 y 17 | **No probado entero**: las imágenes no traen TalkBack. La casilla queda sin marcar | `../capturas/` | — |
| 18. Sin `INTERNET` | `aapt2 dump permissions` del `release` | — | Demostrado | `permisos-y-firmas.txt` | — |

Notas:

- En Android 17, la primera pulsación de «Publicidad» (criterio 6) y la de «¿No era publicidad?» (criterio 13) no llegaron a hacerse: el aviso salió plegado y la pantalla no había terminado de cargar. `pregunta-api37.txt` y `silencio-api37.txt` lo dicen en su primera línea; cuentan las repeticiones de `publicidad-aviso-api37.txt` y `conocido-nopubli-api37.txt`. El bloque C6 de este último es otro intento fallido del guion (`bad substitution`).

## Criterios del encargo

| Criterio | Resultado |
| --- | --- |
| Actualizar desde la fase 1 | Demostrado en 10 y 17: `user_version` de 1 a 3, filas y ajustes iguales, y el 400 posterior se cuelga sin sonar (`actualizacion-api*.txt`). Solo cambia el formato interno de `seguimiento_llamada` |
| Manifiesto | `release`: `READ_CONTACTS`, `READ_PHONE_STATE`, `POST_NOTIFICATIONS` y el permiso interno de AndroidX (`permisos-y-firmas.txt`) |
| 30 llamadas 400 | 10: 0 sonaron, máximo 240 ms, carga de 2,6 a 4,9. 17: 0 sonaron, máximo 441 ms, carga de 3,2 a 6,0; 28 de las 30 bajaron de 190 ms y las de 299 y 441 ms son dos picos aislados (`400-api*.txt`) |
| «Volverá a sonar» y fallo al guardar se anuncian | No se cumplía y se ha corregido. A 360 × 640 dp, «volverá a sonar» quedaba fuera de la vista y sin anunciar en 8 de 8 pulsaciones en Android 10 y en 3 de 4 en Android 17 (`anuncios-normal-antes-api*.txt`). El fallo al guardar se veía con el botón a la altura 1080 de 1280 px, pero no con el botón pegado a él: lo muestra la prueba `elFalloSeVeAunqueElBotonEsteAbajoDelTodo`, que falla con la versión anterior. Ahora los dos usan `Modifier.anunciado`, que mueve la pantalla hasta el mensaje una vez: a la vista y anunciados siempre, en 10 y en 17, con uno a cuatro números y con la letra normal y al 200 % (`anuncios-normal-api*.txt`). Las dos pruebas nuevas de `PantallaAjustesTest` fallan con la app anterior a cada arreglo (`controles-api29.txt`). `anuncios-fallos-api*.txt` recorre los cuatro sitios del fallo sin fijar el tamaño de pantalla, y `anuncios-volvera-api*.txt` es de una pantalla de 720 × 5000 px, donde cabe todo: no bastan solos. No se ha oído con TalkBack. Un segundo fallo igual, con el mensaje ya en pantalla, no genera otro suceso |
| Confirmaciones del detalle, a 360 × 640 dp | En Android 10, al responder «No lo sé» con la opción casi arriba, la confirmación se anuncia. Con la letra al 200 % su título queda tapado por arriba y se ve el resto (`confirmacion-detalle-api29.txt`). Queda como mejora pendiente. La de «Le devolví la llamada» no se ha medido así |
| Árbol de accesibilidad | 581 lecturas de nodos pulsables, página a página; de las 402 de nodos visibles enteros, ninguna sin nombre o por debajo de 56 dp (`arbol-accesibilidad.txt`). El volcado no dice encabezados ni regiones anunciadas |
| Pantalla de la pregunta al 200 % | En Android 17, solo «Responder» |
| Pruebas de pantalla | Antes del arreglo, 132 de 132 en Android 10 y en Android 17. Con él, 134 de 134 en las dos (`instrumentadas.txt`). `NotificacionPreguntaTest` fallaba en Android 10 en 4 o 5 de cada 10 pasadas, también con el código anterior, porque retiraba tres avisos sin esperar al sistema; con la prueba corregida, 10 de 10 (`controles-api29.txt`). Las pasadas de antes no se guardaron en un fichero |

## Capturas

`../capturas/`, a 360 px: cada una une las páginas de una pantalla desplazada, así que repite la barra del sistema. A002 recortó `a29-avisos-grande`, `a37-avisos-grande` y `a37-avisos-claro`, que acababan con páginas de la pantalla de exportar que estaba detrás de la sombra.

## Incidencias del entorno

- `alm_api29` se reinició dos veces en mitad de una tanda (pánico de `ext4` en el invitado) al llenarse la cuota de `/tmp`, donde el emulador con `-read-only` escribe sus capas. Las tandas afectadas se repitieron. Con `ANDROID_TMP` en el disco no volvió a pasar.
- En `alm_api37` salió una vez «Phone isn't responding»; la actualización se repitió entera.
- No apareció la ventana en negro de `alm_api37`.
