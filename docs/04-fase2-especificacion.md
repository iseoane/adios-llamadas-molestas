# Fase 2 — Especificación: correlación local y respuesta del usuario

Objetivo: que la app avise de los móviles y fijos desconocidos que probablemente pertenecen a la misma campaña que un 400 reciente, que el usuario pueda decir quién le llamó, y que pueda exportar sus llamadas para denunciarlas. Todo sigue ocurriendo en el móvil: **la app sigue sin el permiso `INTERNET`**.

El autor autorizó empezar el 25/12/2026. Se construyó en la rama `fase-2` y pasó a `main` el 29/12/2026, cuando el autor lo autorizó sin completar las dos semanas de uso de la fase 1. Esta fase parte de las conclusiones de `docs/notas-estados-llamada.md`.

Contexto completo: `docs/01-diseno-general.md` (secciones "Motor de puntuación local", "Llamadas salientes del usuario", "Respuesta del usuario", "Plazos y caducidad" y "Antiabuso"). Pantallas: `docs/03-pantallas-fase1.md`, que dice también [qué manda en los textos](03-pantallas-fase1.md#textos-qué-manda).

## Alcance

Incluido:

- Motor de puntuación 400 → móvil (`ReglaCorrelacion400`) y las señales generales, sobre `ContextoRegla`.
- La misma relación con un 400 anterior para los fijos españoles, con aviso amarillo como máximo (ver "Fijos españoles").
- Medición de la duración de la conversación en llamadas entrantes (para saber si se contestó).
- Respuesta del usuario "¿Quién era?" con sus cuatro opciones, sus reglas y sus plazos.
- Botón "No era publicidad" en el detalle de las llamadas 400.
- Silenciar los números que el usuario marcó como publicidad o estafa, con opción de volver a dejarlos sonar.
- Botón "Silenciar este número" en el detalle de cualquier número desconocido, lo haya contestado o no.
- Notificación "¿Quién te ha llamado?" con acciones, y caducidad de todas las notificaciones.
- Preguntar en el detalle si se devolvió la llamada a un número sospechoso y qué pasó (ver "Llamadas salientes").
- Exportación para denunciar: CSV y PDF compartidos con el selector del sistema.
- Tema claro y oscuro según el sistema.
- Ayuda opcional, según la marca del móvil, para que el sistema no pare la app (ver "Ayuda según la marca del móvil").
- Explicación, en la bienvenida y en Ajustes, de qué pasa si el móvil, la operadora u otra app bloquean publicidad o spam (ver "Si otro bloquea la publicidad").

Excluido (fases siguientes):

- Cualquier envío al servidor, el interruptor "Ayudar a otras personas" y el paso de la bienvenida que lo explica (fase 3, con otros textos: `docs/03-pantallas-fase1.md`, «Compartir con otros usuarios»). Colaborar viene siempre desactivado y solo se activa con el sí de la persona o con el interruptor. Lo que tiene que explicar ese paso está anotado en `docs/01-diseno-general.md`, "Privacidad y RGPD". En esta fase solo se crea el ajuste `colaborar` (falso) y la columna `enviada`, para no migrar después.
- Bloquear o silenciar automáticamente números que no sean 400. **La app nunca silencia ni rechaza un móvil ni un fijo por su puntuación: solo avisa.** La única excepción la provoca el usuario: los números que marcó como publicidad o estafa, o que silenció con el botón (ver "Silenciar un número"). Los desconocidos suenan por defecto.
- La señal del buzón, a favor y en contra (señal 6 y «Deja mensaje en el buzón» del diseño general): Android no da a la app ese dato. Decisión del autor del 25/12/2026.
- iOS (fase 5).

## Plazos

Todos los plazos viven en un único objeto de `shared`, para poder ajustarlos sin buscar por el código:

```kotlin
object Plazos {
    val CONTESTADA_MINIMO = 5.seconds          // conectada al menos esto = "contestada"
    val CONVERSACION_REAL = 60.seconds         // señal en contra del motor
    val NOTIFICACION_PREGUNTA = 30.minutes     // "¿Quién te ha llamado?"
    val NOTIFICACION_GRACIAS = 4.seconds       // el "Gracias" tras responder desde la notificación
    val NOTIFICACION_SILENCIADA = 2.hours      // "Llamada de publicidad silenciada"
    val RESPUESTA = 24.hours                   // para responder o cambiar la respuesta
    val VENTANA_CORRELACION = 72.hours         // 400 previo que cuenta para la correlación
    val HISTORIAL_PUNTUACION = 30.days         // lo más antiguo que mira el motor
}
```

Las notificaciones caducan con `NotificationCompat.Builder.setTimeoutAfter()`. El plazo de respuesta se comprueba en `shared` con la hora de la llamada guardada, nunca con la hora en que se abrió la pantalla.

## Módulo `shared`

### Contexto de las reglas

`ContextoRegla` (creado vacío en la fase 1) pasa a dar acceso de solo lectura al historial:

```kotlin
interface ContextoRegla {
    val ahora: Instant
    fun eventosDesde(desde: Instant): List<EventoLlamada>
    fun respuestaPara(llamada: LlamadaEntrante): EtiquetaUsuario?   // la más reciente
}
```

La implementación consulta SQLDelight. `MotorReglas` la recibe ya construida; las reglas no acceden a la base de datos directamente. La respuesta más reciente es la de `instante_respuesta_ms` mayor, aunque sea sobre una llamada anterior. Los números sin `numero_nacional`, como los extranjeros, se buscan por el texto con el que llegaron.

### Reglas nuevas

| Regla | Qué hace |
| --- | --- |
| `ReglaCorrelacion400` | Señales 2, 3, 5, 7 y 8 del diseño general, con sus pesos iniciales. Sin un 400 perdido, silenciado o rechazado en `VENTANA_CORRELACION` no puntúa |
| `ReglaGeneral` | Señales que no dependen de un 400: horario de *call center* (4), repetición a intervalos regulares (9), devoluciones sin tono o sin respuesta (10) y las señales en contra, sin la del buzón |
| `ReglaRespuestaUsuario` | `PUBLICIDAD` o `ESTAFA` del propio usuario: puntuación 100, que ninguna señal en contra rebaja, y motivo "Marcaste este número como …". `CONOCIDO`: descarta el número (puntuación 0, sin aviso) |

- Los pesos son constantes con nombre en un objeto `PesosCorrelacion`; se recalibrarán en la fase 4.
- Umbrales: menos de 30, sin aviso; de 30 a 60, aviso amarillo; más de 60, aviso rojo. El rojo exige al menos tres señales a favor (o, desde la fase 3, confirmación del servidor).
- Un número con el que ya hubo una conversación de más de `CONVERSACION_REAL` (60 s) no pasa de amarillo, aunque la suma pase de 60: además de restar, la señal en contra limita el nivel. Con 60 s justos o menos puede salir en rojo. Vale igual la conversación de más de un minuto que el usuario dice haber tenido al devolver la llamada. Lo que el usuario marcó como publicidad o estafa sigue saliendo en rojo.
- `Categoria` añade `ESTAFA`. Una respuesta `ESTAFA` del usuario da categoría `ESTAFA`; el motor nunca la deduce por sí solo.
- Los motivos se escriben en lenguaje llano y se muestran tal cual: "Recibiste una llamada 400 el día antes de esta llamada", no "Señal 3". Se leen días después, así que se escriben respecto a la llamada, sin "ayer" ni "hoy".

#### Cómo se calculan las señales

`MotorReglas` suma las reglas, limita el total a 0–100 y decide el nivel (`NivelAviso`). Cada señal está en una sola regla: `ReglaCorrelacion400` lleva las que necesitan un 400 anterior (2, 3, 5, 7 y 8) y `ReglaGeneral`, las que no (4, 9, 10 y las que restan). La señal 1 es el requisito de la primera y no cuenta como señal a favor.

- Solo se mira lo anterior a la llamada que se evalúa y no más antiguo que `Plazos.HISTORIAL_PUNTUACION` (30 días).
- **400 previo:** perdido, silenciado o rechazado, de hasta `VENTANA_CORRELACION` de antigüedad, ese instante incluido. No sirve el de un número que el usuario dijo que no era publicidad. Un 400 sin resultado conocido tampoco: pasa cuando suena y la app no puede seguir el estado del teléfono.
- **Franja (3):** la hora del día, en la zona horaria del móvil, difiere 45 minutos o menos, también a través de medianoche.
- **Horario de *call center* (4):** de lunes a viernes, de 9:00 a 14:00 y de 16:00 a 21:00, sin contar la hora de cierre. **De noche** es antes de las 9:00 o desde las 21:00. No se tienen en cuenta los festivos.
- **Timbre (5):** una llamada anterior del número y un 400 previo, las dos sin contestar, sonaron con 3 segundos o menos de diferencia.
- **Otros números (7 y 8):** son los móviles y los fijos desconocidos, los que se puntúan, que llaman después del primer 400 previo y son distintos del que llama. Los números que el usuario dijo que conoce no cuentan, ni los 800, los 900, los de tarifa especial, los extranjeros ni los ocultos.
- **El 400 para (7):** hubo al menos dos 400 previos, llamó después otro número de esos y desde entonces ningún 400. Que el mismo número que llama ahora insista no cuenta: puede ser un repartidor.
- **Varios números (8):** 7,5 puntos por cada uno de esos otros números, cada uno una vez, hasta 15 entre móviles y fijos.
- **Intervalos regulares (9):** con las dos llamadas anteriores del número y la actual, los dos intervalos difieren como mucho el 15 % del más largo (`PesosCorrelacion.TOLERANCIA_INTERVALOS`), y nunca más de 4 horas. La parte proporcional sirve igual para llamadas cada hora que cada día. Los dos intervalos son de 30 minutos o más (`INTERVALO_MINIMO`): quien insiste a los pocos minutos suele tener prisa, como un médico o un repartidor.
- **Devolución (10):** 10 puntos sin tono y 5 sin respuesta; cuenta una vez. Con una conversación real con el número, de una llamada recibida o devuelta, no se suma. La señal en contra por conversación también cuenta una sola vez.
- Las señales en contra no añaden motivos.

### Fijos españoles

`ReglaCorrelacion400` también puntúa los fijos desconocidos: números de tipo `GEOGRAFICO`. Los `GRATUITO` (800 y 900), los `TARIFA_ESPECIAL` y los internacionales no se puntúan.

- El aviso de un fijo es **amarillo como máximo**, aunque la suma pase de 60 o haya tres señales a favor. El límite se aplica al nivel, en `shared`, y no se levanta en fases posteriores sin una decisión del autor.
- Sin un 400 perdido, silenciado o rechazado en `VENTANA_CORRELACION`, un fijo no recibe aviso: `ReglaGeneral` por sí sola no lo provoca.
- La cercanía con el 400 (señal 2) y el horario de *call center* (señal 4) no bastan: hace falta además al menos una señal propia de ese número. Valen la misma franja horaria (3), el mismo tiempo de timbre (5), la repetición a intervalos regulares (9) o la devolución sin tono o sin respuesta (10). Sin ella no hay aviso, aunque la suma llegue a 30. Las señales 7 y 8 hablan del conjunto de llamadas y no son propias del número.
- El límite es para lo que deduce la app. Si el usuario marca un fijo como publicidad o estafa, vale lo mismo que para un móvil: se silencia por defecto y puede deshacerlo.
- Muchos fijos son de médicos, colegios o administraciones. El aviso cuenta lo que ha pasado ("Esta llamada llegó a una hora parecida a la de una llamada 400") y no dice que sea publicidad.
- **La app no dice que un fijo incumple la norma**, ni lo da a entender, hasta confirmarlo en la resolución publicada en el BOE y con el visto bueno del autor. Vale para avisos, detalle, confirmaciones y exportación.

### Respuesta del usuario

```kotlin
enum class Respuesta { PUBLICIDAD, ESTAFA, CONOCIDO, NO_LO_SE }

class ValidadorRespuesta(private val plazos: Plazos) {
    /** Opciones que la pantalla puede ofrecer para este evento en este momento. Vacía = caducada. */
    fun opcionesPermitidas(evento: EventoLlamada, ahora: Instant): Set<Respuesta>
}
```

Reglas de `opcionesPermitidas`:

| Situación | Opciones |
| --- | --- |
| Llamada 400 | Ninguna (va por "No era publicidad") |
| Han pasado más de `RESPUESTA` desde la llamada | Ninguna: caducada |
| Contestada (`duracion_ms` ≥ `CONTESTADA_MINIMO`) | Las cuatro |
| No contestada, o duración desconocida | Solo `CONOCIDO` |

- Cambiar la respuesta sigue las mismas reglas: dentro del plazo se sobrescribe la anterior de ese evento.
- `NO_LO_SE` no cuenta para el motor; si el número vuelve a llamar, se vuelve a preguntar.
- `CONOCIDO` sobre una llamada no contestada queda marcada como `solo_local` y nunca se enviará al servidor.
- "No era publicidad" en un 400 guarda `CONOCIDO` con `solo_local`, sin plazo, y deja de silenciar ese número. Es la única excepción a la regla del 400.
- Desde entonces, las llamadas de ese 400 suenan, no llevan aviso de publicidad y no cuentan en el resumen de la semana; las anteriores siguen contando. Con la agenda sin comprobar no se registran, porque pueden ser de un contacto.

### Silenciar un número

Dos caminos, los dos decididos por el usuario:

| Origen | Cuándo | Se comparte (fase 3) |
| --- | --- | --- |
| `MARCADO` | Al responder `PUBLICIDAD` o `ESTAFA`, por defecto | La respuesta sí, con sus reglas |
| `MANUAL` | Botón "Silenciar este número" en el detalle de cualquier desconocido, sin plazo y sin haber contestado | Nunca: no dice nada de quién llamaba |


- Responder `PUBLICIDAD` o `ESTAFA` silencia el número **por defecto**, también cuando la respuesta llega desde la notificación. La confirmación lo dice ("Ya no sonará cuando llame.") y, debajo, el detalle ofrece "Dejar de silenciar"; tras pulsarlo, ofrece "Silenciar este número".
- Solo se silencian números por esos dos caminos. Nunca por la puntuación que calcula la app. Lo que se podrá activar en la fase 3 está en `docs/01-diseno-general.md`, "Silencio automático por lo que marcan otros usuarios".
- Solo se silencian números con `numero_nacional` que no sean 400: los 400 siguen el modo elegido para ellos.
- Un número que el usuario dejó de silenciar solo se vuelve a silenciar si él lo pide. Si lo último que dijo de él, sin contar «No lo sé», es que era publicidad o estafa, conserva ese motivo.
- No se pueden silenciar los números ocultos (no hay número que guardar) ni los de la agenda. Un número silenciado que después está en la agenda suena y no se registra.
- Si la agenda no se puede comprobar (sin permiso, con error o sin tiempo), el número silenciado no suena, porque lo decidió el usuario, pero no se registra ni se avisa.
- En el detalle, sin silenciar: botón "Silenciar este número". Silenciado: fila "Silenciado" con el botón "Dejar de silenciar".
- Silenciar usa `setSilenceCall(true)`, nunca rechazar: la llamada se sigue registrando (con `modo_aplicado = SILENCIAR`, `resultado = SILENCIADA` y el motivo "Silenciaste este número", si lo silenció a mano, o "Lo marcaste como publicidad" o "Lo marcaste como posible estafa") y sigue sirviendo para la correlación. Silenciarlo no cambia su categoría: no cuenta como publicidad, tampoco en el resumen de la semana.
- No caduca. Se deshace con "Dejar de silenciar" en el detalle de la llamada o en Ajustes, en «Silenciados». Cambiar la respuesta a `CONOCIDO` también lo deshace; `NO_LO_SE` lo deja como estaba.
- La notificación de llamada silenciada de estos números dice "Llamada silenciada: lo marcaste como publicidad" (o "como posible estafa"), para que el usuario sepa por qué no sonó. La de un número silenciado a mano dice "Llamada silenciada: silenciaste este número".
- `MotorReglas` no decide el silencio: lo decide `CallScreeningService` consultando `numero_silenciado` antes de evaluar las reglas, para responder en menos de 1 s. Los números silenciados se tienen que conocer sin esperar a la base: en la fase 1, con el móvil ocupado, abrirla podía tardar más que el plazo de 500 ms y la llamada sonaba. Allí se resolvió con una copia en un fichero ("Base de datos" de `docs/02-fase1-especificacion.md`).
- Aquí la copia es `filesDir/numeros_silenciados`: un objeto JSON con lo que el filtro tiene que saber de cada número, por ejemplo `{"marcas":{"612345678":"PUBLICIDAD"}}`. La marca es `SILENCIADO_A_MANO` (también el marcado cuya respuesta cambió a `NO_LO_SE`), `PUBLICIDAD`, `ESTAFA` o `NO_ES_PUBLICIDAD` (un 400 señalado como que no era publicidad, que suena). Una copia con el formato anterior vale como no tenerla. Manda la base. Se borra antes de cambiar la lista y se escribe después, para que un corte a mitad no la deje distinta; al abrir la app se iguala con la base. Sin copia legible se lee la base dentro del plazo de las consultas, y si no llega, la llamada suena. Como el resto de `filesDir`, queda fuera de las copias de seguridad.

### Base de datos

Migración `1.sqm` sobre el esquema de la fase 1.

Cambios en `evento_llamada`:

| Columna | Tipo | Notas |
| --- | --- | --- |
| `duracion_ms` | INTEGER | tiempo conectado; nulo si no se pudo medir o no se contestó |
| `direccion` | TEXT | añade `SALIENTE`, que en esta fase no se usa: no se guarda ninguna llamada saliente |
| `resultado_saliente` | TEXT | qué dijo el usuario que pasó al devolver la llamada de esta fila, que es entrante: `CONVERSACION` (hablaron más de un minuto), `DESCONOCIDO` (hablaron poco), `SIN_RESPUESTA` o `SIN_TONO`; nulo si no lo ha dicho |
| `notificacion_pregunta` | INTEGER | 1 si se mostró "¿Quién te ha llamado?", para no repetirla |
| `nivel_aviso` | TEXT | `NINGUNO`, `AMARILLO` o `ROJO`. La añade `2.sqm`; las llamadas anteriores quedan con `NINGUNO` |

Tabla nueva `etiqueta_usuario`:

| Columna | Tipo | Notas |
| --- | --- | --- |
| `id` | INTEGER PK | autoincremental |
| `evento_id` | INTEGER | referencia a `evento_llamada`; único (una respuesta por llamada) |
| `numero_nacional` | TEXT | para consultar por número; nulo si la llamada no lo tiene |
| `respuesta` | TEXT | valor de `Respuesta` |
| `instante_llamada_ms` | INTEGER | copia de la hora de la llamada |
| `instante_respuesta_ms` | INTEGER | cuándo respondió (o cambió la respuesta) |
| `solo_local` | INTEGER | 1 = nunca se envía |
| `enviada` | INTEGER | 0 en esta fase; la usará la fase 3 |

Tabla nueva `numero_silenciado`:

| Columna | Tipo | Notas |
| --- | --- | --- |
| `numero_nacional` | TEXT PK | |
| `origen` | TEXT | `MARCADO` o `MANUAL` |
| `etiqueta_id` | INTEGER | la respuesta `PUBLICIDAD` o `ESTAFA` que lo justifica; nulo si es `MANUAL` |
| `desde_ms` | INTEGER | cuándo se silenció |
| `activo` | INTEGER | 0 si el usuario pulsó "Dejar de silenciar"; no se vuelve a silenciar solo |

Ajustes nuevos: `colaborar` (falso; sin interruptor visible hasta la fase 3).

## App Android

### Duración de la llamada entrante

- Con el seguimiento de estados de la fase 1: `duracion_ms` = tiempo entre `OFFHOOK` e `IDLE` tras un `RINGING`. En cualquier otro caso queda nulo: sin `READ_PHONE_STATE`, en una llamada sin contestar, sin `RINGING` o si pasan más de 12 horas.
- El resultado y el timbre se guardan al contestar; la duración, al terminar, aunque el proceso haya muerto entre medias.
- Si durante la conversación llega otra llamada a la app, o los estados dan otro `RINGING` u `OFFHOOK`, la duración queda nula: ante la duda, no se anota.
- Es aproximada. En los emuladores, frente al tiempo entre las órdenes de contestar y colgar, la diferencia fue de −0,02 a 0,12 s en Android 10 y de hasta 1,5 s de más en Android 17. Con el umbral `CONTESTADA_MINIMO` de 5 s, en Android 17 una conversación de unos 3,5 s puede contar como contestada. El umbral no cambia ("Duración de la conversación" de `docs/notas-estados-llamada.md`).
- Si la prueba técnica de la fase 1 concluyó que no es fiable, se ofrece `READ_CALL_LOG` como permiso **opcional**, pedido solo al activar la pregunta y explicando para qué. La política de Google Play limita este permiso; la detección de spam figura entre sus excepciones admitidas, pero hay que comprobar la política vigente antes de usarlo y declararlo en la ficha. Sin el permiso ni estados fiables, `duracion_ms` queda nulo y solo se ofrece `CONOCIDO`.

### Avisos de números sospechosos

- En `CallScreeningService` se evalúa el motor completo. Con aviso amarillo o rojo, la llamada **se permite** y se muestra una notificación con el nivel y el primer motivo. Sigue valiendo el límite de 1 s para `respondToCall`: si el cálculo no está a tiempo, se permite la llamada y el aviso sale después.
- Canal "Avisos de llamadas" (importancia alta, sin sonido ni vibración, como el de las llamadas comerciales).
- El título dice el nivel, "Sospechosa" (amarillo) o "Muy sospechosa" (rojo), cortos para que quepan a 360 dp, y cada uno tiene su icono. El texto es "612 345 678 · " y el primer motivo. Al tocarlo se abre el detalle. Caduca con `NOTIFICACION_SILENCIADA` y se agrupa con los demás avisos. Se retira si el usuario responde que conoce el número.
- El cálculo va después de responder. Sustituye al aviso de número desconocido y no depende de su ajuste. Una llamada silenciada solo lleva el aviso de silenciada.
- Se puntúan las llamadas que se registran y no son 400; las de la agenda, y las que no se han podido comprobar, ni se puntúan ni se avisan. La llamada se guarda sin nivel nada más responder y el resultado del cálculo se añade después: si falla o el proceso muere, la llamada queda sin nivel.
- La puntuación, el nivel y los motivos se guardan en el evento. El historial y el detalle enseñan lo guardado, sin recalcularlo.

### Notificación "¿Quién te ha llamado?"

- Se muestra al terminar una llamada entrante de un número desconocido (ni agenda, ni 400, ni oculto) con `duracion_ms` ≥ `CONTESTADA_MINIMO`, una sola vez por llamada.
- Canal "Preguntas sobre llamadas" (importancia por defecto, sin sonido).
- Título "¿Quién te ha llamado?"; texto "612 345 678 · hablaste 1 min", o "hablaste 40 segundos" si fue menos de un minuto.
- No se pregunta por un número que ya tiene una respuesta que cuenta; con «No lo sé», sí. La pregunta queda anotada antes de mostrarse: si la app muere entre medias, no se repite.
- Al preguntar se retira el aviso de esa misma llamada y la pregunta anterior sobre ese número, que se puede seguir respondiendo en la app. Las preguntas sobre números distintos se quedan; Android 17 las junta y hay que desplegarlas para ver sus botones. Al responder en el detalle, se retira la pregunta sobre ese número.
- Si no se pudo guardar la respuesta o se acabó el plazo, la notificación lo dice y no da las gracias. Un toque repetido no cambia lo guardado.
- Acciones: "Publicidad", "Conocido", "Otro". Son cortas porque Android las pone en una fila y corta las que no caben: "Alguien conocido" y "Otra respuesta" se cortaban en un móvil de 411 dp con la letra normal. Las dos primeras guardan la respuesta con un `BroadcastReceiver` sin abrir la app, sustituyen la notificación por "Gracias" (con "Publicidad": "Gracias. Lo hemos silenciado.") y la quitan a los 4 s. "Otro" abre el detalle de la llamada (ahí están Estafa y No lo sé, que necesitan explicación).
- Con la letra más grande caben menos. En una pantalla de 360 dp, los tres salen con la letra normal; hasta 1,5 veces, solo "Publicidad" y "Conocido"; con más, solo "Responder", que abre el detalle. En una pantalla más ancha caben con letra algo mayor, y en una más estrecha, al revés. Tocar la notificación siempre abre el detalle.
- `setTimeoutAfter(NOTIFICACION_PREGUNTA)`. Al caducar, la pregunta sigue disponible en el detalle hasta que venza `RESPUESTA`.

### Notificación "Llamada de publicidad silenciada"

- La de la fase 1 pasa a tener `setTimeoutAfter(NOTIFICACION_SILENCIADA)`.
- Varias se agrupan con `setGroup` y una notificación resumen ("3 llamadas de publicidad silenciadas").
- Los demás avisos de llamadas (otras silenciadas, colgadas, publicidad que suena y número desconocido) caducan y se agrupan igual. El resumen solo cuenta las de publicidad silenciadas; si no hay ninguna, dice "Llamadas silenciadas" o, si alguna sonó o se colgó, "Avisos de llamadas". Van en un grupo porque Android 17 junta los avisos sueltos y esconde los botones de la pregunta.

### Pantallas

| Pantalla | Cambio |
| --- | --- |
| Historial | Tarjeta con el estado de la protección y los 400 frenados esta semana, y acceso a "¿Quién era?" para la llamada contestada más reciente sin responder y en plazo, salvo que el número ya tenga una respuesta que cuenta; con «No lo sé», solo por una llamada posterior. Cada fila: el número y, debajo, la hora y el nivel, "Publicidad · No sonó" o el resultado ("Contestaste"). El nivel se distingue con icono y texto, nunca solo color |
| Detalle de desconocido | Nueva. Número, cuándo y cuánto se habló; pregunta "¿Quién era?" con las opciones de `opcionesPermitidas`, línea "Puedes responder hasta …", confirmación por respuesta en el sitio de los botones, "Cambiar respuesta" y estado "Ya no se puede responder". Plegados, "Por qué es sospechosa" y "Más opciones" ("Silenciar este número", "Le devolví la llamada", cuánto sonó y las otras llamadas). Un número silenciado enseña "Silenciado · Dejar de silenciar" sin abrir nada |
| Detalle de 400 | Número, cuándo, si sonó, "Por qué es publicidad" plegado, el botón "No era publicidad" con su confirmación y "Más opciones" plegado |
| Detalle de número con aviso | Lista de motivos del motor, en frases completas. Si la llamada sonó, "Le devolví la llamada" (ver "Llamadas salientes") |
| Ajustes | Lista de apartados, cada uno con su pantalla y lo que hay elegido debajo: Publicidad, Desconocidos, Silenciados (con "Dejar de silenciar" en cada número), ¿No te avisa? y Más (ver `docs/03-pantallas-fase1.md`). El interruptor de colaborar llega en la fase 3 |
| Exportar | Nueva, desde Ajustes: periodo y formato, y botón "Compartir" |
| Bienvenida y Ajustes | Explicación de los bloqueos ajenos a la app (ver "Si otro bloquea la publicidad") |
| Ayuda según la marca | Nueva, opcional: al terminar la bienvenida y desde Ajustes (ver "Ayuda según la marca del móvil") |

Textos de confirmación:

| Respuesta | Mensaje |
| --- | --- |
| Publicidad | "Gracias" y, si quedó silenciado, "Ya no sonará cuando llame." (ver "Silenciar un número"). **Solo si llamó un móvil**: "Las empresas no pueden llamar con publicidad desde un móvil; la app guarda la fecha y la hora por si quieres denunciarlo." |
| Estafa | "Gracias" y, si quedó silenciado, "Ya no sonará cuando llame.". "No des ninguna información y cuelga; si dudas, llama gratis al 017." |
| Conocido | "No te avisaremos de este número. Puedes guardarlo en tus contactos." |
| No lo sé | "Si vuelve a llamar, te lo volveremos a preguntar." |

### Llamadas salientes

La app no detecta las llamadas salientes: **pregunta**. Decisión del autor del 26/12/2026, «de momento», tras las mediciones de `docs/notas-salientes.md`. No hay permisos ni roles nuevos (ni `READ_CALL_LOG` ni `CallRedirectionService`), la app no llama ni pregunta en una notificación y no guarda ninguna llamada saliente.

- **Dónde:** en el detalle de una llamada de un móvil o un fijo que sonó y lleva nivel de aviso, mientras la última respuesta sobre el número que diga algo no sea publicidad, estafa o conocido. Dentro de «Más opciones».
- **Cómo:** el botón «Le devolví la llamada» abre «¿Qué pasó?» con cuatro respuestas: «Hablamos más de un minuto», «Hablamos poco», «Nadie contestó» y «No dio tono o se cortó». Se puede cerrar sin responder. Después se ve lo respondido, se puede cambiar o quitar y no hay plazo.
- **Qué se guarda:** en `resultado_saliente` de la llamada entrante sobre la que se pregunta: `CONVERSACION`, `DESCONOCIDO`, `SIN_RESPUESTA` y `SIN_TONO`, en ese orden. No hace falta migración.
- **Qué cuenta:** vale para las siguientes llamadas del número; el nivel de la que se está viendo no cambia. «Nadie contestó» y «No dio tono o se cortó» activan la señal 10; «Hablamos más de un minuto», la señal en contra de la conversación; «Hablamos poco», nada.
- Como el motor solo mira `HISTORIAL_PUNTUACION`, lo dicho de una llamada deja de contar 30 días después de ella.
- **Qué promete la confirmación:** «Lo tendremos en cuenta si vuelve a llamar.» solo si cambiaría el aviso de una llamada que llegara ahora. Si no (hablaron poco, la llamada es de hace más de 30 días o no hubo respuesta pero ya se habló con el número más de un minuto), «Esto no cambia los avisos de este número.».
- La app no recomienda devolver la llamada.

### Exportación para denunciar

Se entra desde Ajustes, con «Guardar o compartir mis llamadas». La app no sube ni envía nada.

- **Qué se elige:** el periodo (últimos 7 días, últimos 30, que viene marcado, o todas; los días son de calendario e incluyen hoy) y el formato, explicado por su uso: «Para leer o imprimir (PDF)» o «Para una hoja de cálculo (CSV)». Antes del botón «Compartir» se dice qué lleva el fichero y que, al elegir una app, puede salir del móvil. Sin llamadas en el periodo no se crea ningún fichero y se dice.
- **Contenido:** fecha, hora (la del móvil), número, tipo, qué pasó, qué hizo la app y la respuesta del usuario, de la llamada más reciente a la más antigua. No lleva puntuaciones ni motivos. Sale solo lo guardado, que no incluye contactos salvo la excepción de los 400. En un 400, «Alguien que conozco» se escribe «Dijiste que no era publicidad». «Qué hizo la app» dice «La silenció», «La colgó», «Solo avisó» o «La dejó sonar»; esta última no dice si hubo aviso.
- **Qué se decide en `shared`:** filas, orden, palabras de cada columna (con los textos de la app) y el CSV entero.
- **CSV:** UTF-8 con BOM, separador `;`, saltos `\r\n` y todas las celdas entre comillas, con las comillas dobladas. Una celda que empiece por `=`, `+`, `-`, `@`, tabulador o retorno lleva un apóstrofo delante, igual que un número sin grupos que perdería ceros o cifras. La hoja de cálculo enseña ese apóstrofo.
- **PDF:** con `android.graphics.pdf.PdfDocument`, A4 apaisado, letra de 11 puntos, título, periodo, fecha de creación, cabecera de la tabla repetida, número de página y ninguna fila cortada entre páginas. Antes de la tabla, «Dónde reclamar»: si crees que una llamada de publicidad debía usar un número 400, la Oficina de Atención al Usuario de Telecomunicaciones o la CNMC; si usaron tus datos sin permiso o te llamaron con publicidad sin tu consentimiento, la AEPD, en su sede electrónica. Encima dice que la lista puede tener llamadas que no son publicidad y que estar en ella no significa incumplir la norma.
- **Ficheros:** en `cacheDir/exportaciones`, con la fecha y la hora en el nombre. Se comparten con `ACTION_SEND` y un `FileProvider` no exportado que solo sirve esa carpeta, con permiso de solo lectura. Al crear otro y al abrir la app se borran los anteriores, salvo el último si tiene menos de una hora (`Plazos.CONSERVAR_EXPORTACION`), que otra app puede estar leyendo.

### Ayuda según la marca del móvil

Algunas marcas paran las apps para ahorrar batería. Esta ayuda explica cómo permitir el inicio automático y el consumo en segundo plano. Es opcional: la app no exige ningún paso ni quita funciones a quien no la sigue.

- **Dónde:** al terminar la bienvenida, tras «Empezar», una sola vez y con una salida clara para dejarlo para otro momento. Siempre accesible desde un botón de Ajustes. Quien actualiza desde la fase 1 la encuentra en Ajustes. Si la bienvenida vuelve a salir porque falta el rol, la ayuda no se repite.
- **Qué muestra:** los pasos de la marca del móvil (`Build.BRAND` y, si no se reconoce, `Build.MANUFACTURER`), numerados y con los nombres que salen en ese móvil. Si la marca no se reconoce o no tiene pasos comprobados, unos pasos generales.
- **Marcas:** tienen pasos propios Samsung, Xiaomi (con Redmi y POCO), OPPO (con realme y OnePlus), Motorola, Honor y vivo (con iQOO). Cada marca lleva la fuente de sus pasos y la versión a la que se refiere, en `docs/notas-marcas.md`; lo que no se ha probado en un móvil real se anota así.
- **Si la app muere** antes de que se cierre la ayuda de la bienvenida, vuelve a salir al abrirla. Si la app se abre desde un aviso, sale en otra ocasión.
- **Orden:** para qué sirve, los pasos, cómo ha quedado el ajuste, el botón y la salida: «Ahora no» tras la bienvenida, que pasa a ser «Continuar» al volver de los ajustes o si la app ya está sin límite, y «Volver» desde Ajustes. Si el sistema no puede abrir los ajustes de la app, se dice.
- **Al volver de los ajustes**, en todas las marcas, la pantalla dice cómo ha quedado. Si Android confirma que la app está en «Sin restricciones» (`PowerManager.isIgnoringBatteryOptimizations`, que no necesita permiso), «Listo: la batería ya no limita esta app», también si ya lo estaba al entrar. En las marcas cuyos pasos nombran «Inicio automático» (Xiaomi, OPPO y vivo), que hace falta además y no se puede leer, no dice «Listo», sino «La batería ya no limita esta app» y «Comprueba también «Inicio automático».». Si no lo confirma, «No podemos comprobarlo en todos los móviles. Si ya has seguido los pasos, no tienes que hacer nada más.»: los ajustes propios de cada fabricante no se pueden leer.
- **Botón:** abre los ajustes de la app en el sistema (`ACTION_APPLICATION_DETAILS_SETTINGS`), el mismo destino en todas las marcas. No se abren pantallas internas de cada fabricante, que cambian entre versiones.
- **Lo que no hace:** no pide permisos nuevos (tampoco `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`), no cambia nada por su cuenta y solo dice «Listo» de lo que Android confirma, el límite de batería: no permite saber si el inicio automático está activado. No asusta: no dice que la app vaya a fallar sin estos pasos.
- Los textos se escriben con los principios de `docs/03-pantallas-fase1.md`.

### Si otro bloquea la publicidad

La app solo ve las llamadas que le llegan. Si el móvil, la operadora u otra app bloquean antes la publicidad o el spam, la app no puede contarlas ni usarlas. Hay que decirlo claramente, sin asustar.

- **Dónde:** en la propia bienvenida y en Ajustes («¿No te avisa?»), no solo en la ayuda según la marca. En la bienvenida sustituye al aviso «No bloquees los números 400 en tu móvil ni con tu operadora: la app no podría verlos.». Quien actualiza desde la fase 1 lo encuentra en Ajustes.
- **Qué explica:**
    1. Quién puede estar bloqueando: el móvil, la operadora u otra app.
    2. Qué pasa entonces con las llamadas 400: pueden no llegar a la app, no aparecer en «Mis llamadas» y no servir para avisar de las llamadas que vengan después.
    3. Dónde revisarlo: los ajustes de la app de teléfono (números bloqueados y filtro de spam), la app o el servicio de atención al cliente de la operadora, y otras apps que bloqueen llamadas.
    4. Qué pasa al desactivarlo: pueden volver a sonar otras llamadas que ese bloqueo frenaba y que esta app no frena.
- **Lo que no hace:** no dice que haya un bloqueo activo, porque la app no puede saberlo; no obliga a desactivar nada ni lo cambia por su cuenta; no pide permisos.
- Los puntos 2 y 4 se leen siempre juntos: nadie debe desactivar un bloqueo sin saber que otras llamadas pueden volver a sonar.
- Los cuatro puntos van a la vista, sin desplegar nada, con el mismo texto en los dos sitios. En la bienvenida son el último paso, «Revisa otros bloqueos», antes de «Empezar»; en Ajustes, en el apartado «¿No te avisa?».
- Los textos se escriben con los principios de `docs/03-pantallas-fase1.md`.

### Tema claro y oscuro

- `MaterialTheme` con dos esquemas fijos (claro y oscuro) que siguen `isSystemInDarkTheme()`. Sin color dinámico (Material You), para garantizar el contraste.
- Los colores vienen de los tokens de `docs/03-pantallas-fase1.md` ("Paleta"); ningún componente usa un color literal.

## Pruebas

- `commonTest`:
    - `ReglaCorrelacion400`: cada señal por separado, la suma limitada a 100, el decaimiento temporal y el caso sin 400 previo.
    - Fijos: con un 400 previo dan aviso; con la suma máxima no pasan de amarillo; sin 400 previo no hay aviso; con solo cercanía y horario tampoco, y con cada señal propia añadida, sí, si la suma llega a 30; los 800, 900 y de tarifa especial no puntúan.
    - Elección de los pasos por marca: cada marca de la lista, con mayúsculas y minúsculas, y una desconocida.
    - `ValidadorRespuesta`: contestada / no contestada / duración nula / justo antes y justo después de 24 h / llamada 400.
    - `ReglaRespuestaUsuario`: publicidad, estafa, conocido y no lo sé.
    - Usar un reloj falso (`Clock` inyectado) en todas las pruebas con plazos.
- Prueba manual en el emulador: `adb emu gsm call 400123456`, colgar, y a los pocos minutos `adb emu gsm call 612345678`; contestar más de 5 s (`adb emu gsm accept 612345678`) y comprobar la notificación y el aviso. Pasos en `docs/pruebas-manuales.md`.
- Comprobar las pantallas con TalkBack, letra al 200 % y tema oscuro (azul marino, ver la paleta de `docs/03-pantallas-fase1.md`).

## Criterios de aceptación

- [x] Un móvil que llama tras un 400 perdido en la misma franja horaria recibe aviso con motivos, y **suena**.
- [x] Un fijo español que llama tras un 400 perdido en la misma franja horaria recibe un aviso amarillo con motivos, nunca rojo, y **suena**.
- [x] Un fijo español que llama en horario laboral poco después de un 400, sin ninguna otra señal, suena sin aviso.
- [x] Ningún texto de la app dice ni da a entender que un fijo incumple la norma, salvo que se haya confirmado antes.
- [x] Tras una llamada contestada de 5 s o más aparece "¿Quién te ha llamado?" y desaparece sola a los 30 minutos.
- [x] Desde la notificación, "Publicidad" guarda la respuesta sin abrir la app.
- [x] En una llamada no contestada, el detalle solo ofrece "La conozco".
- [x] Pasadas 24 h, el detalle muestra "Ya no se puede responder" (probado con reloj falso).
- [x] Un número marcado como "Alguien que conozco" no vuelve a generar avisos.
- [x] Un móvil marcado como publicidad o estafa no suena en su siguiente llamada, que aparece en el historial como silenciada; tras "Dejar de silenciar", vuelve a sonar y no se vuelve a silenciar solo.
- [x] Un móvil con aviso rojo que el usuario no ha marcado **suena**.
- [x] Un desconocido no contestado se puede silenciar desde su detalle, y su siguiente llamada no suena.
- [x] "No era publicidad" en un 400 hace que la siguiente llamada de ese número suene.
- [x] El CSV exportado se abre bien en una hoja de cálculo en español.
- [x] La ayuda según la marca sale una vez al terminar la bienvenida, se puede saltar, se abre desde Ajustes y su botón abre los ajustes de la app.
- [x] La bienvenida y Ajustes explican qué pasa si el móvil, la operadora u otra app bloquean la publicidad, dónde revisarlo y que, al desactivarlo, pueden volver a sonar otras llamadas.
- [ ] Todas las pantallas se leen bien en tema oscuro y con TalkBack.
- [x] El manifiesto sigue sin el permiso `INTERNET`.
