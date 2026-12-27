# Lienzo de pantallas

Copia del lienzo de diseño «Adiós Llamadas Molestas — Pantallas» del autor, en su versión del 23/12/2026. **Sus textos prevalecen** sobre los bocetos de `docs/03-pantallas-fase1.md`.

Desde la fase 2 hay dos textos distintos, porque las llamadas se pueden compartir en un fichero: «Nada sale de tu móvil.» pasa a «La app no envía nada por su cuenta.», y «Tu respuesta se queda solo en tu móvil.», a «La app no envía tu respuesta a nadie.».

`Bienvenida.dc.html`, `Main.dc.html`, `Detalle.dc.html`, `DetalleDesconocido.dc.html`, `Ajustes.dc.html` y los textos de la bienvenida, de «Mis llamadas», del detalle y de Ajustes de más abajo son los de antes del rediseño: en la fase 2 esas pantallas siguen a `docs/03-pantallas-fase1.md`.

Los ficheros `.dc.html` son la fuente del lienzo: contienen medidas, colores, textos y estados. Dependen de un visor que no está en el repositorio, así que no se ven completos al abrirlos en el navegador; se leen como referencia. Los colores que aparecen como `{{t.…}}` corresponden a los tokens de la paleta de `docs/03-pantallas-fase1.md`.

| Fichero | Pantalla | Fase |
| --- | --- | --- |
| `Bienvenida.dc.html` | Bienvenida y permisos | 1 |
| `Main.dc.html` | Historial («Mis llamadas») | 1 |
| `Detalle.dc.html` | Detalle de una llamada 400 | 1; el botón «¿No era publicidad? Avísanos» es de la 2 (hoy, «No era publicidad») |
| `Ajustes.dc.html` | Ajustes | 1; «Ayudar a otras personas» es de la 3 |
| `Notificacion.dc.html` | Notificación de llamada silenciada | 1 |
| `DetalleDesconocido.dc.html` | Detalle de un desconocido, «¿Quién era?» | 2 |
| `NotificacionPregunta.dc.html` | Notificación «¿Quién te ha llamado?» | 2 |
| `BienvenidaColaborar.dc.html` | Bienvenida, último paso: ayudar | 3 |

## Textos de la fase 1

**Bienvenida.** Desde la fase 2 pide una cosa en cada pantalla y sus textos son los de `docs/03-pantallas-fase1.md`; lo que sigue es el de la fase 1. Título: «Te protegemos de las llamadas de publicidad». Entrada: «Esta app reconoce las llamadas de publicidad y las silencia por ti.» Pie: «Nada sale de tu móvil.» Botón final: «Continuar».

| Paso | Título | Explicación | Botón | Concedido |
| --- | --- | --- | --- | --- |
| 1 | Filtrar llamadas | Para revisar cada llamada. | Activar | Hecho |
| 2 | Contactos | Para reconocer a tus contactos. | Permitir | Hecho |
| 3 | Avisos | Para contarte lo que ha frenado. | Permitir | Hecho |
| 4 | Llamadas contestadas | Para saber si contestaste. La app nunca llama por ti. | Permitir | Hecho |

El paso 4 no está en el lienzo. Bajo los pasos: «Solo el primer paso es obligatorio.» y, desde la fase 2, la tarjeta «Si otro bloquea la publicidad» (ver `docs/04-fase2-especificacion.md`), que sustituye al aviso de la fase 1. Un permiso que Android ya no deja preguntar: «Permítelo en los ajustes del móvil.», con el botón «Abrir ajustes». Un móvil sin filtrado de llamadas: «Tu móvil no permite filtrar llamadas.».

**Mis llamadas.** Botón: «Ajustes». Resumen: «Esta semana», «5 llamadas de publicidad frenadas», «No ha sonado ninguna.» Grupos: «Hoy», «Ayer». Filas: «Publicidad» con «400 123 456 · No sonó»; «Número desconocido» con «612 345 678 · Contestaste». Pie: «Las llamadas de tus contactos suenan y no aparecen aquí. La única excepción puede ser un número 400.» Historial vacío: «Aún no hay llamadas de números desconocidos.» Sin poder leer la base: «No se han podido leer tus llamadas. Cierra la app y vuelve a abrirla.»

Resumen según los 400 de la semana:

| Caso | Primera línea | Segunda línea |
| --- | --- | --- |
| Ninguno | Ninguna llamada de publicidad | — |
| Todos frenados | 1 llamada de publicidad frenada / 5 llamadas de publicidad frenadas | No ha sonado ninguna. |
| Frenados y sonados | 5 llamadas de publicidad frenadas | 1 sonó. / 2 sonaron. |
| Ninguno frenado | Ninguna llamada de publicidad frenada | 1 sonó. / 2 sonaron. |

Resultado de cada fila: «No sonó», «La app colgó», «Contestaste», «No contestaste» o «Sonó» (sin dato).

**Detalle.** Botón: «Volver». Título: «Publicidad». Texto: «La app silenció esta llamada: tu móvil no sonó.» Apartados: «Número»; «Cuándo», con «Hoy, 20 de diciembre, a las 10:14»; «Por qué es publicidad», con «Empieza por 400. Desde el 17 de octubre de 2026, las grandes empresas y las de servicios como luz, teléfono o bancos tienen que usar números 400 para llamar con publicidad.» (texto aprobado por el autor el 26/12/2026; sustituye al que conserva `Detalle.dc.html`); y «Este número ha llamado 3 veces», con filas como «Ayer, 17:02 · No sonó».

| Qué pasó | Texto del detalle |
| --- | --- |
| Silenciada | La app silenció esta llamada: **tu móvil no sonó**. |
| Colgada | La app colgó esta llamada: **tu móvil no sonó**. |
| «Solo avisarme» | La app dejó sonar esta llamada, como elegiste. |
| 400 que la app no pudo frenar | La app no pudo frenar esta llamada: **tu móvil sonó**. |
| Desconocido | Este número no estaba en tus contactos. La app dejó sonar la llamada. |

«Cuánto sonó»: «Unos 27 segundos», «Alrededor de 1 segundo» o «No disponible». Sin otras llamadas: «No hay más llamadas de este número en la app.».

**Ajustes.** Es el de la fase 1; desde la fase 2 son apartados. Botón: «Volver». Pregunta: «¿Qué hago con las llamadas de publicidad?»

| Modo | Título | Explicación |
| --- | --- | --- |
| `SILENCIAR` | Silenciarlas | Recomendado. El móvil no suena. |
| `RECHAZAR` | Colgarlas | Se cortan al momento. |
| `AVISAR` | Solo avisarme | Suenan con un aviso. |

Después: «Números desconocidos», con el interruptor «Avisarme también de ellos»; «Protección activada», con «Todos los permisos están bien.»; «Nada sale de tu móvil.»; y el botón «Acerca de la app», que no está en el lienzo.

| Caso | Texto en Ajustes |
| --- | --- |
| Sin el rol | «Protección desactivada», «La app no puede frenar llamadas.», botón «Activar» |
| Falta un permiso | «Falta algún permiso», con «Contactos»: «Solo se guardan las llamadas 400.»; «Avisos»: «No verás todos los avisos de la app.»; «Llamadas contestadas»: «No sabrás si contestaste.» |
| Permiso que Android ya no deja preguntar | «Permítelo en los ajustes del móvil.», botón «Abrir ajustes» |
| Avisos de desconocidos imposibles | «No te avisará: falta el permiso de contactos.», «No te avisará: faltan los avisos.» o «No te avisará: faltan los avisos y el permiso de contactos.» |
| No se pueden leer los ajustes | «No se han podido leer tus ajustes. Cierra la app y vuelve a abrirla.» |
| No se puede guardar un cambio | «No se ha podido guardar el cambio.» |

**Acerca de la app.** No está en el lienzo. Botón «Volver», título «Acerca de la app», «Adiós Llamadas Molestas», «Versión 0.1.0», «Es software libre, con la licencia GPLv3 o posterior.», la dirección del repositorio, botón «Ver el código en internet» (sin navegador: «No hay ningún navegador en este móvil.»), «Dibujos del icono» con el aviso de Fluent Emoji, «Dibujos de los botones» con el de Feather, «Cálculo de fechas» con el de ThreeTen, «Programas de otros autores» con la licencia Apache 2.0 y «Licencia de esta app» con la GPLv3. Los avisos legales van en inglés.

**Notificación (modo silenciar).** Título: «Llamada de publicidad silenciada». Texto: «400 123 456 · Tu móvil no sonó». Acción: «Ver llamada».

## Diferencias con el lienzo y huecos

- La fila «Número oculto» de «Mis llamadas» no se implementa: esas llamadas suenan y no se registran (ver `docs/02-fase1-especificacion.md`).
- El lienzo solo dibuja la notificación del modo «Silenciarlas». Las de «Colgarlas», «Solo avisarme» y «Avisarme también de ellos» (desde la fase 2, «Avisarme si llaman»), con el mismo botón «Ver llamada», están en `docs/02-fase1-especificacion.md`, «Notificaciones».
- La forma de la notificación (colores del fondo, esquinas y botón) la pone Android: la app solo da el icono, el color `acento`, los textos y la acción.
- El lienzo no tiene: el cuarto paso de la bienvenida ni sus permisos denegados, el estado de un permiso denegado en Ajustes (incluida la explicación sin permiso de contactos), el historial vacío ni «Acerca de la app».
