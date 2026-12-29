# I0009/J011: resultado de cada criterio de la fase 2 con las pantallas nuevas

Comprobado el 27/12/2026 en los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17), sin ningún móvil real. Todos los APK salen del commit `fc923a3674983cb8d32b1faa765606c798489888`; los commits posteriores del trabajo solo cambian documentos y registros. `release` (SHA-256 `6d38d603…f3909`) se usa en las llamadas, los avisos, los datos, los recorridos y las capturas; `debug` y el de pruebas, en las pruebas de pantalla. El APK de la fase 1 es el `release` de la carpeta de la fase 1, en `main` `ed7dd80` (SHA-256 `88a35841…4272`). Las salidas citadas están en esta carpeta y los guiones, en `guiones/`.

Las pruebas de puntuación se hicieron con la hora del emulador en un día de diario a las 10:00 y la app limpia en cada caso. Los nombres de los ficheros acaban en `api29` o `api37`.

## Criterios de `docs/04-fase2-especificacion.md`

| Criterio | Cómo se ha probado | Android | Resultado | Evidencia | Caso negativo |
| --- | --- | --- | --- | --- | --- |
| 1. Móvil tras un 400: aviso con motivos y suena | Llamadas simuladas | 10 y 17 | Probado: «Sospechosa», 55 puntos, `START_RINGER` | `avisos-*`, C1 | Sin 400 previo y contacto: sin aviso |
| 2. Fijo tras un 400: amarillo, nunca rojo, y suena | Tres señales y cinco señales (72 puntos) | 10 y 17 | Probado: `AMARILLO` con 55 y con 72 puntos | `avisos-*`, C2 | Un móvil con los mismos 72 puntos y motivos, en cuatro llamadas seguidas, llega a `ROJO` (C11) |
| 3. Fijo dos horas después, sin otra señal | Llamadas simuladas | 10 y 17 | Probado: suena, sin aviso, 38 puntos | `avisos-*`, C3 | — |
| 4. Ningún texto dice que un fijo incumple | Lectura de `strings.xml`: la frase sobre lo que las empresas no pueden hacer solo sale con un móvil; pruebas de pantalla del detalle | 10 y 17 | Probado: un fijo contestado y marcado como publicidad, en el detalle, no dice nada de lo que las empresas pueden hacer | `fijo-*`; `PantallaDetalleTest`, dentro de `instrumentadas-*` | Un móvil marcado sí lo dice (`pantallas*`, «detalle-publicidad») |
| 5. «¿Quién te ha llamado?» y se va a los 30 minutos | 7 u 8 s contestados; espera real en los dos | 10 y 17 | Probado. En 10: dos preguntas a los 28 min 40 s y ninguna a los 31, con los demás avisos en la misma lectura. En 17: la pregunta sigue a los 29 minutos y a los 31 la lista sale vacía; esa lectura no enseña otro aviso que demuestre que funcionó, pero las dos preguntas hechas antes ya faltaban a los 29, con la lectura funcionando | `pregunta-*`, `espera-*`, `testigo-api29.txt` | Sin contestar, 2 s, contacto, 400 y conocido: sin pregunta (`pregunta_neg-*`, `pregunta-*`) |
| 6. «Publicidad» guarda sin abrir la app | App muerta y pulsación en la sombra | 10 y 17 | Probado: respuesta y silencio guardados; el lanzador sigue delante | `pregunta-*` | — |
| 7. Sin contestar, solo «La conozco» | Detalle | 10 y 17 | Probado | `plazo-*`, C8 | La contestada ofrece las cuatro |
| 8. Pasadas 24 h, «Ya no se puede responder» | Hora del emulador a +23 h y +25 h | 10 y 17 | Probado | `plazo-*`, C8 | A las 23 h siguen las opciones |
| 9. Un conocido no vuelve a dar aviso | Con «Avisarme si llaman» activado, sin contestar y contestada | 10 y 17 | Probado: ni aviso de sospecha, ni de desconocido, ni pregunta | `c9-*` | Otro número, en la misma tanda, avisa como «Sospechosa» |
| 10. Marcado no suena; tras dejar de silenciar, suena y no se vuelve a silenciar | Publicidad y estafa, tres llamadas después | 10 y 17 | Probado: `activo=0` y copia vacía | `silencio-*`, C10 | — |
| 11. Móvil en rojo sin marcar suena | Llamadas simuladas | 10 y 17 | Probado: `ROJO`, `START_RINGER` | `avisos-*`, C11 | — |
| 12. Silenciar un no contestado | «Más opciones» del detalle | 10 y 17 | Probado | `silencio-*`, C12 | Otro número suena |
| 13. «No era publicidad» | Botón del detalle | 10 y 17 | Probado | `silencio-*`, C13 | Otro 400 sigue sin sonar |
| 14. El CSV se abre en una hoja de cálculo en español | Compartido desde la app con todas las llamadas y abierto con LibreOffice en español, sin ventana | 10 y 17 | Probado: siete columnas, todas las filas, tildes y horas reconocidas; el internacional lleva apóstrofo. Excel y la ventana de importación, sin probar | `llamadas-api*.csv`, `csv-*`, `hoja-de-calculo.txt` | — |
| 15. Ayuda según la marca | Instalación limpia, cerrar la app, «Ahora no», Ajustes y el botón | 10 y 17 | Probado con los pasos generales; los de cada marca, solo en `PantallaAyudaTest` | `plazo-*`, C15 | Al volver a abrir no sale |
| 16. Bienvenida y Ajustes explican los bloqueos ajenos | Lectura de las dos pantallas | 10 y 17 | Probado | `plazo-*`, C16; capturas | — |
| 17. Se lee en tema oscuro y con TalkBack | Capturas en oscuro | 10 y 17 | **TalkBack no probado, pendiente del autor**: las imágenes no lo traen. La casilla queda sin marcar | `../capturas/` | — |
| 18. Sin `INTERNET` | `aapt2 dump permissions` del `release` | — | Probado | `permisos.txt` | — |

## Criterios del encargo

| Criterio | Resultado |
| --- | --- |
| Recorrido con letra normal y al 200 %, en claro y en oscuro, con datos difíciles | Probado en 10 y 17, en claro y en oscuro, con letra normal y al 200 %: bienvenida, ayuda, portada, detalles, Ajustes y sus apartados, exportar, «Acerca de», sin permisos y con fallos al guardar. Sin textos cortados ni botones tapados en lo mirado: a ojo, los montajes, no todas las imágenes (`../capturas/`, `pantallas*`, `recorrido-bienvenida*`, `dificiles-*`) |
| Actualizar desde la fase 1 | Probado en 10 y 17: `user_version` de 1 a 3; filas y ajustes iguales (cambia solo el formato interno de `seguimiento_llamada`); el primer 400 después no suena (`actualizacion-*`) |
| 30 llamadas 400 | 10: 0 sonaron, máximo 140 ms, carga de 4,1 a 5,2. 17: 0 sonaron, máximo 279 ms, carga de 4,2 a 5,8 (`400-*`) |
| Con «Publicidad», «Desconocidos» y «Silenciados» abiertos, tocar un aviso y quitar el rol | Probado en 10 y 17 (`aviso-*`), sin caídas. Tocar el aviso abre su detalle y «Atrás» lleva a «Mis llamadas». Al quitar el rol, la bienvenida sale al volver a la app, no en el momento: en 10 el apartado sigue delante hasta entonces, y en 17 es Android quien cierra el proceso y enseña el lanzador |
| Manifiesto | `release`: `READ_CONTACTS`, `READ_PHONE_STATE`, `POST_NOTIFICATIONS` y el permiso interno de AndroidX |
| Guía manual y documentos | Corregidos los textos antiguos de `docs/pruebas-manuales.md`, `docs/01-diseno-general.md`, `docs/02-fase1-especificacion.md` y `docs/lienzo/README.md`. De la guía se han seguido en el emulador la actualización, las llamadas, los avisos, la pregunta, los silenciados, la exportación a CSV, la ayuda y los bloqueos; no se ha seguido entera (quedan, por ejemplo, el PDF, el perfil de trabajo y la base que falla). La parte del móvil del autor solo se ha leído |
| Textos sin usar | Ninguno: los 281 textos de `strings.xml` se usan en el código o en los recursos (`textos-sin-usar.txt`; Android Lint en `./gradlew build`) |
| Pruebas de pantalla | 180 de 180 en Android 10 y en Android 17 (`instrumentadas-*`) |

## Observaciones

- Al quitar el rol con `adb`, Android 10 deja viva la app: el apartado sigue delante hasta que se vuelve a la app, y entonces pasa a la bienvenida (la salida de golpe, con la app real). Android 17 cierra el proceso (`permissions revoked`, en `observaciones-api37.txt`) y la app vuelve a abrir en la bienvenida. En ninguno hay caídas.
- Al desplazar la portada, el volcado de accesibilidad da el botón «Ajustes» con 40 dp de alto, porque el área táctil ampliada de la fila que asoma le recorta la franja baja. El worker de A001 tocó esa franja en Android 17 y se abrió Ajustes, pero no guardó la salida. Al repetirlo, con otra posición de la lista, el botón medía 56 dp también desplazada (`observaciones-api37.txt`): no hay prueba guardada del toque en la franja recortada.
- En las capturas de datos difíciles, el historial tiene 611 llamadas, con número internacional, número oculto, tres llamadas del mismo número y 15 silenciados. El historial largo, el oculto y los silenciados de relleno se insertaron con `sqlite3`.
- La llamada de 687 654 321 se pasó con `sqlite3` a contestada de 9 s para poder marcarla como estafa.
- De `sin-permisos-portada`, `fallo-silenciados` y `dejado-silenciados` se guarda solo la primera página.
- «(ninguno)» es también lo que escribe `avisos.py` si no recibe nada: en `pregunta_neg-*`, el contacto contestado no tiene otro aviso vivo que demuestre la lectura.
- Huellas de los APK: `apk-sha256.txt`.
- De «Silenciados» se guardan las dos primeras páginas de ocho: las demás solo repiten filas. «Acerca de» se recorre en dos páginas, y `a37-sin-permisos-ajustes-oscuro-200` acaba antes de «Más», que sale en `a37-ajustes-oscuro-200`.
- «Menores de 56 dp» en `pantallas*` solo señala, en la portada ya desplazada, la fila que asoma a medias por debajo de la cabecera y el botón «Ajustes» del punto anterior. Las mismas filas enteras miden 56 dp o más.
- `a29-devolucion-claro-200` y `a29-detalle-repetido-silenciado-claro-200` acaban en su cuarta página, el tope del guion. El final de la primera sale entero en `a29-devolucion-dicha-claro-200`.
- El toque en y = 318 de `observaciones-api37.txt` cae justo en el borde inferior del botón y no abrió Ajustes: no demuestra nada sobre la franja recortada.
