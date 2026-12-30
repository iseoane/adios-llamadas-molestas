# Adiós Llamadas Molestas — Documento de diseño

23 de diciembre de 2026

## Resumen y objetivos

La app avisa en el momento de que una llamada entrante es comercial y relaciona los móviles (6xx/7xx) y los fijos que llegan después de un 400 sin contestar. Así detecta campañas que se saltan la obligación de usar el prefijo 400. Funciona en el móvil desde el primer día y mejora con un backend colaborativo. Es gratuita, de código abierto (GPLv3) y está pensada solo para el mercado español. Es para cualquier persona, y sobre todo para personas mayores: letra grande, contraste alto, botones con texto y lenguaje llano.

Objetivos:

- Identificar al instante las llamadas 400 y permitir silenciarlas o rechazarlas sin perder el registro.
- Puntuar los móviles y fijos desconocidos según su comportamiento y avisar con nivel de confianza, explicando siempre el motivo.
- Vincular números entre usuarios para descubrir campañas (400 + móviles).
- Ayudar a denunciar: exportar fechas, horas y números para la AEPD y la operadora.
- No subir nunca la agenda del usuario y guardar el mínimo de datos.

Fuera de alcance en la primera versión: bloquear automáticamente móviles, grabar llamadas e identificar por nombre al llamante.

## Contexto normativo

Desde el 17 de octubre de 2026, las llamadas comerciales en España deben hacerse desde números de 9 dígitos que empiezan por 400, y queda prohibido usar numeración móvil para ellas ([La Moncloa](https://www.lamoncloa.gob.es/serviciosdeprensa/notasprensa/transformacion-digital-y-funcion-publica/Paginas/2026/160426-prefijo-400-llamadas-comerciales.aspx)). Un móvil que llama para vender incumple la norma.

| Aspecto | Situación | Efecto en el diseño |
| --- | --- | --- |
| Consentimiento previo (Ley 11/2022, art. 66) | En vigor desde junio de 2023 | Un 400 sin consentimiento sigue siendo denunciable |
| Prefijo 400 obligatorio | Resolución de abril de 2026, efectiva el 17/10/2026 | Regla fija sin datos externos |
| Prohibición de móviles para llamadas comerciales | Incluida en la misma resolución | La secuencia 400 → 6xx sirve como prueba |
| Bloqueo por operadoras de llamadas comerciales fuera del 400 | Las fuentes no coinciden en si es obligatorio ([Selectra](https://selectra.es/internet-telefono/noticias/prefijo-400-2026-llamadas-comerciales-movil), [Mobile World Live](https://www.mobileworldlive.com/spanish/las-llamadas-comerciales-en-espana-ya-deben-cursarse-con-el-prefijo-400/)) | Pendiente de revisar el BOE |
| Desactivar el rango 400 en la línea | Las operadoras pueden ofrecerlo | Si el usuario lo activa, la app deja de ver los 400 |
| Devolver la llamada a un 400 | No admite llamadas entrantes | La llamada de vuelta sin respuesta no indica que sea legítimo |

Canales de denuncia: la AEPD (sede.aepd.gob.es) y los derechos de acceso (art. 15 RGPD) y oposición (art. 21 RGPD) ante la empresa que llama.

## Competencia y propuesta diferencial

Detectar el 400 ya no diferencia: las operadoras pueden bloquearlo, Digi lo etiqueta en pantalla y hay apps sencillas que lo bloquean por prefijo. El hueco está en relacionar el 400 con los móviles posteriores, explicar el aviso y ayudar a denunciar.

| App | Plataformas | Modelo de datos | Precio premium (aprox.) |
| --- | --- | --- | --- |
| [Truecaller](https://apps.apple.com/us/app/-/id448142450) | Android, iOS | Colaborativo, usa la agenda de los usuarios | 9,99 USD/mes o 74,99 USD/año (App Store EE. UU.) |
| Hiya | Android, iOS; motor de Samsung Smart Call | Reputación de números | unos 2,99 USD/mes o 14,99 USD/año, sin confirmar |
| [Should I Answer?](https://apps.apple.com/us/app/should-i-answer/id1199812713?amp=) | Android; en iOS consta como retirada en abril de 2026 ([AppBrain](https://www.appbrain.com/appstore/should-i-answer/ios-1199812713)) | Base de datos en el móvil, no sube la agenda | unos 1,99 USD/mes |
| [ListaSpam — Call Blocker](https://apps.apple.com/es/app/call-blocker/id1180310843) | Android, iOS | Reportes por número | 4,99 €/mes o 9,99 €/3 meses (ficha antigua) |
| Tellows | Android, iOS, web | Reportes y puntuación de 1 a 9 | no encontrado |
| Teléfono de Google, Samsung Smart Call | Integradas | Datos propios no accesibles a terceros | Gratis |

Propuesta diferencial:

- Centrada en España: regla del 400 y aviso de que un móvil comercial incumple la norma.
- Puntuación por comportamiento, con correlación 400 → móvil y aviso explicado.
- Grafo de campañas en el backend.
- Privacidad: sin subir la agenda, con decisión tomada en el móvil.
- Exportación para denunciar ante la AEPD.

Los precios proceden de fichas de tienda y webs de terceros, y pueden variar por país.

## Arquitectura general

El móvil decide en el momento con sus propios datos; el backend agrega los eventos de muchos usuarios y le devuelve listas actualizadas.

```
 Móvil (Android)                              Backend
┌────────────────────────────────┐          ┌────────────────────────────────────┐
│ Filtrado de llamadas           │          │ API de eventos                     │
│  registra cada llamada, decide │   ┌─────▶│  lotes con consentimiento          │
│            │                   │   │      │            │                       │
│            ▼                   │   │      │            ▼                       │
│ Historial local (SQLDelight)   │───┘      │ Cloudflare Workers y D1            │
│  eventos, etiquetas, lista     │ eventos  │  eventos 90 días, reputación       │
│            │                   │ (opt-in) │            │                       │
│            ▼                   │          │            ▼                       │
│ Motor de puntuación            │◀──┐      │ Agregación periódica               │
│  reglas 400 → móvil, motivos   │   │      │  reglas de asociación, campañas    │
│            │                   │   │      │            │                       │
│            ▼                   │   │      │            ▼                       │
│ Aviso al usuario               │   └──────│ Listas publicadas                  │
│  silenciar, rechazar o avisar  │ listas en│  deltas                            │
└────────────────────────────────┘  deltas  └────────────────────────────────────┘
```

El móvil envía eventos solo si el usuario lo activa, y recibe las listas en deltas. Durante una llamada no se pregunta nada al backend: le diría quién llama a cada persona.

## Stack y estructura de módulos

La lógica se escribe una vez en Kotlin Multiplatform (KMP) y la usan Android e iOS; el backend está en TypeScript y pasa los mismos casos de prueba (ver «Alojamiento elegido»). Solo son nativas las piezas que cada sistema obliga: el filtrado de llamadas en Android y la extensión de identificación en iOS.

```
shared/        Kotlin Multiplatform
               normalización, regla del 400, motor de puntuación, modelos,
               SQLDelight, cliente de la API, sincronización de listas
androidApp/    Kotlin: CallScreeningService, receptor PHONE_STATE, notificaciones, UI
iosApp/        Swift: app + Call Directory Extension (lee la lista de un App Group)
backend/       Cloudflare Workers (TypeScript): API, agregación; no usa shared/: pasa los mismos casos de prueba
```

| Pieza | Android | iOS | Backend |
| --- | --- | --- | --- |
| Normalización, regla del 400, motor de puntuación | shared | shared | TypeScript propio: valida con los mismos casos de prueba |
| Modelos y serialización (kotlinx.serialization) | shared | shared | TypeScript propio, según `contrato/` |
| Base de datos local (SQLDelight) | shared | shared | — |
| Sincronización | shared | shared | — |
| Conexión, tras una interfaz de `shared` | `HttpURLConnection` | La de iOS | — |
| Interceptar la llamada | `CallScreeningService` | Call Directory Extension en Swift puro | — |
| Pantallas | Compose | SwiftUI, o Compose Multiplatform | — |

Motivos para elegir KMP frente a Flutter o React Native:

- El filtrado de Android se ejecuta en segundo plano con pocos segundos de margen. Con KMP llama a la lógica compartida sin puentes; Flutter o React Native tendrían que arrancar su motor dentro del servicio.
- Las extensiones de iOS tienen límites de memoria estrictos. La extensión en Swift puro solo lee la lista que la app principal deja en el App Group.
- El backend no reutiliza el módulo compartido: necesita muy poco, y los casos de `contrato/` evitan que las dos versiones se separen.

Idioma: todo en castellano, porque la app es solo para el mercado español. Clases, funciones, tablas, columnas, comentarios, mensajes de commit, documentación y textos de interfaz van en castellano, sin tildes ni eñes en los identificadores (`numeroNacional`, `TipoNumero.MOVIL`). Solo quedan en inglés las palabras de Kotlin y las APIs de Android y de las librerías.

## App Android: filtrado, modos y registro

La app usa `CallScreeningService` (Android 10+, rol `ROLE_CALL_SCREENING`): recibe cada llamada entrante antes de que suene, decide si avisar, silenciar o rechazar y la registra. La app bloquea sin dejar de observar.

### Flujo de una llamada entrante

1. Normalizar el número: quitar +34 / 0034, espacios y guiones. Si es nulo u oculto, dejarla pasar sin registrar.
2. Si está en la agenda (`READ_CONTACTS`), dejarla pasar sin registrar. Si no se puede comprobar, tratar y registrar solo los 400.
3. Calcular la puntuación local y, desde la fase 3, consultar la lista sincronizada del backend.
4. Desde la fase 3, si la persona lo activó, silenciar los móviles de la lista que marcó mucha gente.
5. Responder al sistema en menos de 1 segundo.
6. Guardar el evento en la base local (SQLDelight), sin retrasar la respuesta, y mostrar la notificación con los motivos.
7. Con un receptor `PHONE_STATE` del manifiesto (`READ_PHONE_STATE`, opcional), completar el tiempo de timbre y el resultado: contestada, perdida, silenciada o rechazada.

El sistema concede pocos segundos para responder: la decisión se basa en datos locales y el backend es solo un apoyo.

### Modos para llamadas 400

| Modo | Qué hace | Qué datos se conservan |
| --- | --- | --- |
| Silenciar y registrar (por defecto) | `setSilenceCall`: suena sin sonido y queda como perdida | Todo, incluido el tiempo de timbre |
| Rechazar y registrar | `setRejectCall`: corta al instante | Todo salvo el tiempo de timbre |
| Avisar | Suena y muestra la notificación “Llamada de publicidad” | Todo |

Los móviles y fijos desconocidos solo se avisan: la app nunca los bloquea por la puntuación que calcula. Desde la fase 3, la persona podrá activar que se silencien solos los móviles que muchos otros usuarios marcaron (ver [Silencio automático](#silencio-automático-por-lo-que-marcan-otros-usuarios-fase-3)).

### Dónde bloquear

| Bloqueo en | ¿La app ve la llamada? | Correlación local |
| --- | --- | --- |
| Operadora (desactivar el rango 400) | No | Se pierde |
| Lista de bloqueados del sistema | No | Se pierde |
| La app, rechazando | Sí | Se conserva sin el tiempo de timbre |
| La app, silenciando | Sí | Se conserva completa |

Recomendación al usuario: no bloquear el 400 en la operadora ni en el teléfono, sino dejar que lo haga la app.

### Permisos

| Permiso | Uso | Obligatorio |
| --- | --- | --- |
| Rol de filtrado de llamadas | Recibir las llamadas entrantes | Sí |
| `READ_CONTACTS` | Comprobar si el número está en la agenda | No: sin él solo se tratan y registran los 400 |
| `READ_PHONE_STATE` | Estados de la llamada: timbre y resultado | No |
| `POST_NOTIFICATIONS` | Avisos | No: sin él filtra y registra igual |
| `READ_CALL_LOG` | Duración real de las llamadas salientes | Opcional; Google Play pide justificarlo |

### Avisos

Notificación emergente con nivel y motivos, por ejemplo: “Muy probable que sea la misma campaña que el 400 del lunes: misma franja, tercer número distinto esta semana”. Tras una llamada contestada de un número desconocido, la app pregunta “¿Quién te ha llamado?” (ver Respuesta del usuario). No se pinta encima de la pantalla de llamada, porque `SYSTEM_ALERT_WINDOW` está restringido.

### Respuesta del usuario: ¿quién era?

El usuario dice quién le llamó solo si contestó la llamada, porque sin hablar no puede saberlo. Una llamada cuenta como contestada si estuvo conectada 5 segundos o más.

| Respuesta | Cuándo se ofrece | Efecto en el móvil | Se comparte si colabora |
| --- | --- | --- | --- |
| Publicidad | Llamada contestada | Lo silencia (el usuario puede dejarlo sonar) y guarda fecha y hora para denunciar | Sí |
| Intento de estafa | Llamada contestada | Lo silencia (el usuario puede dejarlo sonar) y muestra consejos y el 017 (INCIBE) | Sí |
| Alguien que conozco | Siempre | No vuelve a avisar de ese número | No, nunca |
| No lo sé | Llamada contestada | Vuelve a preguntar si llama otra vez | No |

- Se pregunta en dos sitios: una notificación justo después de colgar y el detalle de la llamada en el historial.
- Las llamadas 400 no se preguntan: ya son publicidad por ley. Su detalle tiene el botón “No era publicidad”, que deja de silenciar ese número.
- La respuesta se puede cambiar dentro del mismo plazo de 24 horas.
- Los desconocidos suenan por defecto. Un móvil solo se silencia si el propio usuario lo marcó como publicidad o estafa (queda silenciado por defecto) o pulsó "Silenciar este número" en su detalle, lo contestara o no. Se deshace con "Dejar de silenciar" en el detalle o en Ajustes. Hasta la fase 2 incluida, es la única excepción a no silenciar números que no sean 400, y la llamada se sigue registrando. Nunca se silencia por la puntuación que calcula la app. En la fase 3 se añadirá otra excepción, que la persona tiene que activar: el [silencio automático](#silencio-automático-por-lo-que-marcan-otros-usuarios-fase-3) por lo que marcan otros usuarios.

### Plazos y caducidad

Nada queda pendiente para siempre: las notificaciones desaparecen solas y la pregunta caduca.

| Elemento | Plazo | Al vencer |
| --- | --- | --- |
| Notificación “¿Quién te ha llamado?” | 30 minutos | Desaparece; la pregunta sigue en el detalle |
| Notificación “Llamada de publicidad silenciada” | 2 horas, agrupadas | Desaparece; la llamada sigue en el historial |
| Responder o cambiar la respuesta | 24 horas desde la llamada | El detalle muestra “Ya no se puede responder” |
| Envío de respuestas pendientes (fase 3) | 7 días de reintentos | Se descartan |

Las notificaciones caducan con `setTimeoutAfter()`. Los plazos son constantes con nombre en el módulo compartido. El de 24 horas lo comprueba solo el móvil: el servidor no podría probarlo.

### Interfaz: accesibilidad y modo oscuro

La interfaz sigue el tema claro u oscuro del sistema. Los dos temas usan la misma paleta de nombres y todos los textos superan un contraste de 6,9:1. Los bordes de los botones con contorno superan 3:1 en ambos temas.

## iOS: limitaciones

iOS no deja ejecutar código cuando entra una llamada, así que la correlación local 400 → móvil no es posible en iPhone. La versión de iOS se limita a etiquetar números que el backend ya conoce.

| Mecanismo | Qué permite | Límite |
| --- | --- | --- |
| Call Directory Extension | Cargar una lista de números para etiquetar o bloquear, incluido el rango 400 | Lista estática; sin consulta en tiempo real ni historial |
| Live Caller ID Lookup (iOS 18+) | Consultar al backend en tiempo real | El servidor debe usar cifrado homomórfico (PIR); montaje complejo |
| Ajustes del sistema | Silenciar o filtrar desconocidos | No distingue los comerciales |

Decisión: iOS queda para una fase posterior. La app principal usa el módulo KMP para sincronizar las campañas del backend y deja la lista en un App Group; la Call Directory Extension, en Swift puro, la carga. Las pantallas reutilizan la lógica compartida, así que iOS se añade sin rehacer la app.

## Motor de puntuación local: correlación 400 → 6xx/7xx

Cuando entra un móvil desconocido, la app busca llamadas 400 recientes en su propio historial y suma indicios hasta un máximo de 100. Sin un 400 previo no hay correlación: el móvil se puntúa solo con las señales generales.

### Señales a favor

| # | Señal | Peso inicial |
| --- | --- | --- |
| 1 | Llamada 400 perdida, silenciada o rechazada en las últimas 72 h | Requisito |
| 2 | Cercanía en el tiempo: peso que decae con unas 24 h de vida media | 0–30 |
| 3 | Misma franja horaria que algún 400 (±45 min, el mismo día o en días distintos) | 15 |
| 4 | Horario de *call center*: laborables, de 9 a 14 y de 16 a 21 | 10 |
| 5 | Mismo tiempo de timbre que los 400 (±3 s) | 15 |
| 6 | No deja mensaje en el buzón. Fuera de la fase 2: Android no da ese dato | 5 |
| 7 | El 400 deja de llamar cuando empiezan a llamar otros números, móviles o fijos desconocidos | 10 |
| 8 | Varios números desconocidos distintos, móviles o fijos, desde el 400 | 7,5 por número, hasta 15 |
| 9 | El mismo móvil repite en intervalos regulares | 10 |
| 10 | Devolviste la llamada y no hubo tono o nadie contestó | 5–10 |

### Señales en contra

| Señal | Efecto |
| --- | --- |
| Número en la agenda | Se descarta |
| Conversación real con el número: llamada contestada o devuelta de más de 60 s | −40, y aviso amarillo como máximo |
| El usuario lo marcó como “no era spam” | Se descarta durante 90 días |
| Llamada de noche o en fin de semana | −10 |
| Deja mensaje en el buzón. Fuera de la fase 2, por lo mismo | −10 |

Que el usuario haya devuelto la llamada no resta por sí solo: solo resta si hubo conversación.

### Umbrales

| Puntuación | Aviso |
| --- | --- |
| Menos de 30 | Ninguno |
| 30–60 | Amarillo: “Desconocido. Recibiste llamadas 400 ayer a una hora parecida” |
| Más de 60 | Rojo: “Muy probable que sea la misma campaña”, con los motivos |

El aviso rojo exige al menos tres señales a favor o la confirmación del backend. Un número con el que ya hubo una conversación real no pasa de amarillo, salvo que el usuario lo haya marcado como publicidad o estafa.

### Pseudocódigo

```kotlin
fun scoreMobileAfter400(incoming: String, now: Instant, history: List<CallEvent>): Score {
    val recent400 = history.filter {
        it.number.startsWith("400") &&
        it.outcome in setOf(MISSED, SILENCED, REJECTED) &&
        Duration.between(it.ts, now) < Duration.ofHours(72)
    }
    if (recent400.isEmpty()) return generalScore(incoming, now, history)

    val reasons = mutableListOf<String>()
    var score = 0.0
    val hours = Duration.between(recent400.maxOf { it.ts }, now).toHours()
    score += 30 * exp(-hours / 24.0); reasons += "Llamada 400 sin contestar hace $hours h"
    if (recent400.any { minutesOfDayDiff(it.ts, now) <= 45 }) { score += 15; reasons += "Misma franja horaria" }
    if (isCallCenterHours(now)) score += 10
    val others = history.filter { (isMobile(it.number) || isLandline(it.number)) && it.number != incoming &&
                                  it.ts > recent400.minOf { r -> r.ts } }.map { it.number }.distinct()
    if (others.isNotEmpty()) { score += min(15.0, 7.5 * others.size); reasons += "${others.size + 1}.º número distinto" }
    // señales 5–7, 9, 10 y las que restan
    return Score(score.coerceIn(0.0, 100.0), reasons)
}
```

Los pesos son iniciales y se recalibran con las respuestas de los usuarios (ver Backend).

### Fijos españoles

Un fijo desconocido que llega después de un 400 se puntúa con las mismas señales, pero su aviso es amarillo como máximo y sin un 400 previo no hay aviso. La cercanía y el horario laboral no bastan: hace falta otra señal propia de ese número (la 3, la 5, la 9 o la 10), para no avisar de un médico o un colegio. La app no dice que un fijo incumple la norma mientras no se confirme en el BOE. El detalle está en `docs/04-fase2-especificacion.md`.

## Llamadas salientes del usuario

Devolver la llamada solo indica que el número es legítimo si hubo conversación. Una llamada de vuelta sin tono o sin respuesta apunta a spam: las líneas de granjas de SIM y los números 400 no aceptan llamadas entrantes.

| Resultado de la llamada de vuelta | Interpretación |
| --- | --- |
| Conversación de más de 60 s | Resta 40 puntos |
| Contestaron y colgaron enseguida, o salió un contestador genérico | Neutro |
| Sonó y nadie contestó | Suma 5 |
| Sin tono, “no disponible” o cortada al momento | Suma 10 |

Android no avisa a las apps de terceros de cuándo contesta el otro lado: el estado pasa a “descolgado” en cuanto se marca. Por eso se usan tres fuentes:

1. Tiempo entre marcar y colgar, medido por la app: menos de 5 s significa que no hubo conversación. No necesita permisos especiales.
2. Pregunta al colgar, solo para números sospechosos: “¿Te contestaron? Sí / No / No había tono”. La respuesta queda como dato confirmado para el backend.
3. Duración en el registro de llamadas (`READ_CALL_LOG`, opcional): 0 s significa que no contestaron. Es la fuente más precisa.

La app solo registra las llamadas salientes a números que ya están en su historial de sospechosos, nunca todas.

**En la fase 2 no se usa ninguna de las tres fuentes**: la app no detecta las llamadas salientes ni pide permisos para ello (decisión del autor del 26/12/2026, «de momento»; ver `docs/notas-salientes.md`). La persona lo dice, si quiere, en el detalle de la llamada con aviso: «Le devolví la llamada» y qué pasó.

## Backend: eventos, reglas de asociación, grafo de campañas

El backend cruza los eventos de muchos usuarios para vincular números que actúan juntos. La técnica es la de reglas de asociación (análisis de cesta de la compra): “quien recibió el 400 X recibió después el móvil Y”.

### Métricas por par (400 X → móvil Y, ventana de 72 h)

| Métrica | Definición | Umbral inicial |
| --- | --- | --- |
| Soporte | Usuarios distintos que recibieron X y después Y | 5 o más |
| Confianza | De los usuarios que recibieron Y, porcentaje que había recibido antes X | 50 % o más |
| Lift | Confianza dividida entre la probabilidad general de recibir X | Más de 10 |

### Otras señales que solo ve el backend

- Muchos destinatarios: usuarios distintos a los que llama un número cada día.
- Coincidencia de listas: similitud de Jaccard entre los usuarios a los que llaman X e Y. Una similitud alta indica que trabajan la misma base de datos de clientes.
- Mismo orden y ritmo: Y recorre a los usuarios en el mismo orden que X, desfasado unas horas.
- Números nuevos con mucha actividad y rangos casi consecutivos. El registro de la CNMC da el operador original del rango, no el actual (por la portabilidad): es un indicio débil.
- Efecto del modo: comparar cuántos móviles reciben los usuarios que rechazan el 400 frente a los que lo silencian.

### Consulta de pares

Está escrita para PostgreSQL y describe el cálculo completo. En D1 (SQLite) se adapta la sintaxis y no se recalcula todo cada vez: solo los pares de los números con eventos nuevos.

```sql
WITH pares AS (
  SELECT a.caller AS num_400, b.caller AS num_movil, a.device
  FROM eventos a
  JOIN eventos b
    ON b.device = a.device
   AND b.ts BETWEEN a.ts AND a.ts + INTERVAL '72 hours'
  WHERE a.caller LIKE '+34400%'
    AND b.caller ~ '^\+34[67]'
    AND a.outcome IN ('missed','silenced','rejected')
  GROUP BY 1, 2, 3
),
stats AS (
  SELECT num_400, num_movil, COUNT(DISTINCT device) AS soporte
  FROM pares GROUP BY 1, 2
)
SELECT s.*,
       s.soporte::float / m.usuarios_movil                 AS confianza,
       (s.soporte::float / m.usuarios_movil)
         / (c.usuarios_400::float / t.total)               AS lift
FROM stats s
JOIN (SELECT caller, COUNT(DISTINCT device) usuarios_movil FROM eventos GROUP BY 1) m ON m.caller = s.num_movil
JOIN (SELECT caller, COUNT(DISTINCT device) usuarios_400   FROM eventos GROUP BY 1) c ON c.caller = s.num_400
CROSS JOIN (SELECT COUNT(DISTINCT device) total FROM eventos) t
WHERE s.soporte >= 5
ORDER BY lift DESC;
```

### Grafo de campañas

Los números son nodos y los pares que superan los umbrales son aristas, con su lift y su soporte. Cada componente conexa es una campaña, por ejemplo “2 números 400 y 14 móviles, activa desde el día 3”. Un móvil nuevo que empieza a llamar a usuarios de una campaña se vincula a ella desde sus primeras llamadas.

### Distribución al móvil

- Lista de números marcados con nivel y campaña, enviada en deltas comprimidos.
- Sin consulta puntual durante la llamada (decisión de la fase 3, por privacidad).
- Puntuación final en el móvil: el máximo entre la puntuación local y la del backend, con un extra si ambas coinciden.

### Silencio automático por lo que marcan otros usuarios (fase 3)

Es solo diseño: **en la fase 2 no existe**, porque la app no recibe datos de nadie.

Un móvil que muchos usuarios distintos marcaron como publicidad o estafa, sumadas las dos respuestas, se podrá silenciar solo.

- **Se activa a propósito.** Es un interruptor apagado al principio, que la app ofrece explicándolo.
- **Avisa de lo que se arriesga.** Antes de activarlo, y junto al interruptor, dice claramente que **se pueden perder llamadas válidas**, porque se basa en lo que dicen otros usuarios, que pueden equivocarse. Dice también dónde ver las llamadas silenciadas y cómo deshacerlo.
- **Por defecto.** Se activará por defecto solo cuando se vea que casi no se equivoca, y ese día el aviso se enseña igual.
- **Muchos usuarios.** El mínimo es mayor que los 5 usuarios distintos que ya hacen falta para marcar un número, y se ajusta con datos.
- **Caduca** si dejan de marcarlo.
- **Nunca** contactos ni números que la persona marcó como conocidos. Los fijos quedan fuera al empezar.
- **A la vista y reversible.** La llamada sale en «Mis llamadas» con el motivo y se puede deshacer.

Lo que decide el silencio es lo que marcaron otras personas, nunca la puntuación que calcula la app.

### Calibración

Con las respuestas “era spam” / “no era spam” se mide la precisión de cada señal y se ajustan los pesos con una regresión logística. Cada peso sigue siendo explicable.

## Modelo de datos

El móvil guarda el historial completo de llamadas sospechosas; el backend recibe eventos con la hora redondeada y sin datos de la agenda.

### Móvil (SQLDelight, módulo compartido)

| Tabla | Campos principales |
| --- | --- |
| `evento_llamada` | id, numero\_original, numero\_nacional, tipo\_numero, direccion (entrante/saliente), instante\_ms, timbre\_ms, resultado (contestada, perdida, silenciada, rechazada), duracion\_s, buzon, modo\_aplicado, puntuacion, categoria, motivos |
| `etiqueta_usuario` | numero, evento\_id, respuesta (publicidad, estafa, conocido, no\_lo\_se), instante\_llamada\_ms, instante\_respuesta\_ms, enviada |
| `numero_remoto` | numero, nivel, campana\_id, version\_lista |
| `ajustes` | modo\_400, avisar\_desconocidos, colaborar (falso por defecto) |

La especificación de la fase 1 detalla las columnas de `evento_llamada` y `ajustes`.

### Evento enviado al backend

Los campos definitivos están en «Qué datos lleva cada llamada» de `docs/05-fase3-especificacion.md`, que quita varios de este ejemplo inicial: buzón, duración exacta, tiempo de respuesta, devolución y la respuesta «conocido».

```json
{
  "numero": "+34612345678",
  "franja_hora": "2026-12-20T10:00",
  "timbre_s": 12,
  "resultado": "perdida|contestada|silenciada|rechazada",
  "duracion_s": 64,
  "buzon": false,
  "resultado_devolucion": "ninguna|hablo|sin_respuesta|sin_tono",
  "respuesta_usuario": "publicidad|estafa|conocido|null",
  "respuesta_tras_s": 340,
  "puntuacion_local": 72,
  "dispositivo": "id-seudonimo-rotatorio"
}
```

No se envían nunca: la agenda, números que estén en ella, el número propio del usuario ni llamadas salientes a números que no sean sospechosos.

### Backend (Cloudflare D1, SQLite)

| Tabla | Contenido | Conservación |
| --- | --- | --- |
| `eventos` | Eventos en bruto; un proceso diario borra los caducados por tandas | 90 días |
| `reputacion_numero` | Número, destinatarios por día, % no contestadas, etiquetas, nivel | Mientras queden llamadas suyas: como mucho, 90 días desde la última |
| `par_numeros` | 400, móvil, soporte, confianza, lift, última vez visto | 12 meses |
| `campana` | id, números, primera y última actividad | 12 meses |
| `dispositivo` | id seudónimo, reputación como informante, límites | Rotación periódica del id |
| `reclamacion` | Número reclamado, motivo, estado | 24 meses |

## Privacidad y RGPD

El número del llamante es un dato personal, aunque sea de una empresa, porque detrás puede haber una persona física. Calcular un hash del número no lo anonimiza: el espacio de números españoles es pequeño y se revierte por fuerza bruta en minutos.

- Base legal: interés legítimo en proteger frente a llamadas no deseadas, documentado.
- Envío de datos al backend solo con consentimiento expreso: el interruptor “Ayudar a otras personas” de Ajustes, apagado por defecto y reversible en cualquier momento. Apagado, no sale nada del móvil y las respuestas solo mejoran los avisos propios. En el primer arranque, el último paso de la bienvenida lo explica en lenguaje llano (qué se comparte y qué no se comparte nunca) con dos botones del mismo tamaño, “Sí, quiero ayudar” y “Ahora no”. No se usa una casilla premarcada: no sería un consentimiento válido (sentencia Planet49 del TJUE).
- Al pedir colaboración (fase 3) se iban a explicar tres cosas, por decisión del autor del 25/12/2026. El 30/12/2026 aprobó unas pantallas más cortas, que dicen la segunda y la tercera (`docs/03-pantallas-fase1.md`, «Avisar a otros usuarios»):
    - Dejar que los 400 lleguen a la app, en lugar de bloquearlos en el móvil, en la operadora o con otra app, ayuda a proteger a otros usuarios.
    - Solo se comparte con el permiso de la persona.
    - Qué datos se envían. La lista de la pantalla tiene que coincidir con lo que se envíe de verdad: el evento de «Modelo de datos» lleva hoy más datos que los tres que dibuja el lienzo («Bienvenida: ayudar»), y habrá que igualarlos.
- Solo se envían las llamadas posteriores al consentimiento, nunca las que ya estaban en el historial (decisión del autor del 29/12/2026).
- La decisión se toma en el móvil; la app funciona sin enviar nada.
- Minimización: hora redondeada, sin agenda, sin número propio, identificador de dispositivo seudónimo y rotatorio.
- Conservación: eventos en bruto 90 días; la reputación de un número se borra al quedarse sin ellos; pares y campañas (fase 4), 12 meses.
- Umbral mínimo: un número no se marca hasta que lo reportan al menos 5 usuarios distintos.
- Procedimiento de reclamación para quien considere que su número está mal marcado (derechos de rectificación y oposición).
- Evaluación de impacto (EIPD) antes de abrir el backend, porque se tratan datos de terceros a escala.
- No se publican los números en una web pública. ListaSpam ganó un juicio por publicar reportes ([ADSLZone](https://www.adslzone.net/noticias/internet/listaspam-absuelta-demanda-bennu/)), pero esta app no lo necesita.
- No se extraen datos de webs de terceros: sus condiciones lo prohíben y las bases de datos tienen protección propia (Directiva 96/9/CE). La vía legítima es un acuerdo, por ejemplo con la API de Tellows.

## Antiabuso

Si la app decide qué es spam, alguien intentará marcar a un competidor o limpiar su propio número. Las defensas actúan sobre quién informa y sobre la forma de los reportes.

| Riesgo | Defensa |
| --- | --- |
| Eventos falsos desde emuladores o scripts | Códigos de invitación en la prueba cerrada; Play Integrity API antes de abrir a cualquiera |
| Un dispositivo que envía muchos reportes | Límite de eventos y respuestas por dispositivo y día |
| Marcar un número sin haber hablado con él | Publicidad y estafa solo tras una llamada contestada de 5 s o más; el servidor descarta respuestas sin un evento de llamada contestada del mismo dispositivo |
| Marcar números antiguos en masa | Plazo de 24 h entre la llamada y la respuesta, comprobado en el móvil |
| App modificada que se salta las comprobaciones | Play Integrity y consenso: un número solo se marca cuando lo marcan al menos 5 usuarios distintos |
| Campaña coordinada contra un número | Detección de picos de reportes sobre un número; revisión antes de marcarlo |
| Informantes poco fiables | Reputación del dispositivo: pesa más quien coincide habitualmente con el consenso |
| Número legítimo mal marcado | Reclamación con revisión y retirada de la marca |

## Infraestructura, dominio y web

Las fases 1 y 2 no necesitan nada: la app se instala en el propio móvil por ADB. Desde la fase 3 hacen falta una cuenta gratuita de Cloudflare y una web sencilla; antes de abrir la fase 3 al público, un dominio; para publicar, las cuentas de desarrollador.

El grupo cerrado de prueba funciona sin dominio (decisión del autor del 29/12/2026): el backend en una dirección `workers.dev`, la web en `iseoane.github.io` y un correo solo para la app. El dominio se compra antes de abrirla a más gente, porque la dirección del backend va dentro de la app: con dominio propio se puede cambiar de proveedor sin dejar atrás a quien no actualice.

### Qué hace falta y cuándo

| Elemento | Para qué | Desde | Coste aproximado |
| --- | --- | --- | --- |
| Cloudflare Workers y D1 | Backend y base de datos, guardada en la UE | Fase 3 | Gratis; 5 USD/mes si se supera el plan gratuito |
| Copias de seguridad | D1 permite volver a cualquier minuto de los últimos 7 días; además, una exportación periódica cifrada fuera de Cloudflare | Fase 3 | Gratis |
| Dominio (.es o .app) | `api.` para el backend, `www.` para la web, correo de contacto | Fase 3, antes de abrirla al público | 10–15 €/año |
| Web estática | Requisitos de las tiendas y del RGPD (abajo) | Fase 3 | Gratis (GitHub Pages o Cloudflare Pages) |
| Cuenta de Google Play | Publicar en Android | Fase 5, o antes para pruebas cerradas | 25 USD, pago único |
| Cuenta de Apple Developer | Publicar en iOS | Fase 5 | 99 USD/año |

Coste de arranque: 0 € para el grupo cerrado de prueba; el dominio, antes de abrirla al público. Los precios son aproximados y conviene comprobarlos con cada proveedor.

### Camino de coste mínimo

Como la app es gratuita, lo único inevitable es la cuota de las tiendas. El backend puede costar 0 €.

| Escenario | Coste |
| --- | --- |
| Fases 1 y 2: uso personal en Android | 0 € |
| Android en Google Play + backend gratuito | 25 USD, pago único |
| Android + iOS en las tiendas | 25 USD una vez + 99 USD/año |
| Todo, con el plan de pago de Cloudflare y dominio propio | Lo anterior + 60 USD/año y el dominio |

- Backend gratuito: Cloudflare Workers y D1 (ver «Alojamiento elegido»). Descartados: Oracle Cloud Always Free, porque pide tarjeta, y un servidor en casa, que hay que mantener.
- AWS: Lambda y DynamoDB son gratuitos de forma permanente dentro de sus límites, pero obligan a cambiar PostgreSQL por DynamoDB y a hacer la agregación en código. AWS Amplify queda descartado: solo aportaría el alojamiento de la web, y su backend usa TypeScript y GraphQL.
- La web puede estar en `iseoane.github.io` sin dominio propio al principio.
- Google Play exige a las cuentas personales nuevas una prueba cerrada con 12 personas durante 14 días antes de publicar.
- Google anunció que los móviles Android certificados solo instalarán apps de desarrolladores verificados, también fuera de Play, con una modalidad gratuita para aficionados. En España se esperaba para 2027; hay que comprobarlo antes de publicar.

### Alojamiento elegido: Cloudflare Workers y D1

Comprobado el 26/12/2026 en la documentación oficial. Los límites se revisan otra vez al empezar la fase 3.

| Qué | Plan gratuito | Qué supone aquí |
| --- | --- | --- |
| [Peticiones](https://developers.cloudflare.com/workers/platform/limits/) | 100.000 al día | Sobra: un envío al día por persona y alguna consulta |
| [Procesador](https://developers.cloudflare.com/workers/platform/limits/) | 10 ms por petición, también en las tareas programadas | Obliga a repartir el cálculo en pasos pequeños |
| [Filas escritas en D1](https://developers.cloudflare.com/d1/platform/pricing/) | 100.000 al día; cada índice cuenta como otra fila | **Es el límite que manda**: unas 8 filas por evento, contando su borrado, dan unos 12.000 eventos al día |
| [Filas leídas en D1](https://developers.cloudflare.com/d1/platform/pricing/) | 5 millones al día | Basta si la lista se prepara una vez y se sirve ya hecha |
| [Tamaño](https://developers.cloudflare.com/d1/platform/limits/) | 500 MB por base | Sobra: 900.000 eventos con dos índices ocuparon 62 MB en una prueba local con SQLite |
| [Vuelta atrás](https://developers.cloudflare.com/d1/reference/time-travel/) | 7 días | Se completa con una exportación cifrada |

Con una llamada al día por persona, el plan gratuito llega a unas 10.000 personas que colaboren. Al pasarse, D1 devuelve errores hasta la medianoche UTC y no cobra. La app tiene que guardar los eventos y reintentarlo, y sigue decidiendo sola.

Reglas para construirlo:

- **Datos en la UE.** La base se crea con la [jurisdicción `eu`](https://developers.cloudflare.com/d1/configuration/data-location/), que solo se puede elegir al crearla.
- **Límite de esa garantía.** Cubre dónde se guarda y funciona la base, no dónde se atiende cada petición: el programa se ejecuta en el centro de datos más cercano a la persona. La EIPD y la política de privacidad tienen que decirlo y nombrar a Cloudflare como encargado del tratamiento.
- **Sin rastro de más.** Se apagan los [registros automáticos de peticiones](https://developers.cloudflare.com/workers/observability/logs/workers-logs/) y la dirección IP no se guarda.
- **Cálculo por partes.** Cada envío marca los números que cambian; una tarea programada recalcula unos pocos cada vez. Nunca se cruzan todos los eventos de golpe.
- **Lenguaje.** TypeScript para la API, porque Cloudflare lo admite de forma directa y no ejecuta Ktor. No se compila `shared` a JavaScript, porque no compensa (`docs/notas-servidor.md`): lo poco que hace falta está en TypeScript y las dos versiones pasan los mismos casos de prueba.
- **Play Integrity.** Una comprobación por envío, no por evento: Google permite [10.000 al día](https://developer.android.com/google/play/integrity/setup) de partida.
- **Salida.** El esquema usa SQL corriente y la API no depende de Cloudflare en su contrato, para poder pasar a otro servidor.

Alternativa si D1 se queda corto: la base en Neon (PostgreSQL, con región en Fráncfort) y el mismo programa en Workers.

### Contenido de la web

| Página | Motivo |
| --- | --- |
| Política de privacidad | Obligatoria en Google Play y en la App Store; base legal, datos, conservación |
| Soporte y contacto | La App Store exige una URL de soporte |
| Reclamación de un número mal marcado | Derechos de rectificación y oposición del RGPD |
| Aviso legal | Ley 34/2002 (LSSI) si hay actividad económica |
| Cómo funciona | Qué se envía y qué no, el prefijo 400 y por qué no conviene bloquearlo en la operadora |
| Denunciar | Guía para usar la exportación de la app ante la AEPD |

## Código abierto y licencia

El proyecto se publica en GitHub con licencia GPLv3 o posterior, a nombre de [Iseoane](https://github.com/Iseoane). La GPLv3 obliga a quien distribuya una copia modificada a publicar también su código, así que nadie puede cerrar la app y venderla.

| Elemento del repositorio | Contenido |
| --- | --- |
| `LICENSE` | Texto oficial de la GPLv3, en inglés porque es la única versión con validez legal |
| `README.md` | Presentación en castellano: qué hace, privacidad, cómo compilar, hoja de ruta, aviso legal |
| `CLAUDE.md` | Reglas para el agente de desarrollo: fase actual, idioma, privacidad, licencia |
| `docs/` | Este diseño, la especificación de la fase 1 y las pantallas |

Reglas:

- Cada fichero de código empieza con `// SPDX-License-Identifier: GPL-3.0-or-later`.
- Solo dependencias con licencia compatible: Apache 2.0, MIT, BSD, LGPL o GPL.
- Nada de secretos ni datos reales de llamadas en el repositorio.
- Copyright: `Copyright (C) 2026 Iseoane`; si se aceptan contribuciones, `Iseoane y colaboradores`.

Publicación y código abierto:

- F-Droid acepta la app si no lleva librerías propietarias. Play Integrity (cuando se abra a cualquiera) lo es: habrá que publicar en F-Droid una variante sin ella, con otra defensa antiabuso.
- El código del backend es público, pero los datos no: ni la lista de números ni los eventos.
- Las reglas públicas se pueden estudiar para esquivarlas. Los umbrales de partida están en el repositorio; el servidor los guarda en su base, donde se pueden cambiar.

## Riesgos y preguntas abiertas

El mayor riesgo es el arranque: con pocos usuarios el backend no ve patrones, así que las capas locales tienen que ser útiles por sí solas.

| Riesgo | Mitigación |
| --- | --- |
| Arranque sin datos | Regla del 400 y correlación local desde el primer día |
| Falsos positivos: repartidor, técnico, médico | La puntuación solo avisa, nunca silencia; aviso rojo con varias señales; etiqueta “no era spam”. El silencio automático de la fase 3 se activa a propósito, avisa de que se pueden perder llamadas válidas y se deshace |
| La propia compañía del usuario llama por un 400 y por otro número para una incidencia real | Las etiquetas del usuario deciden; la puntuación nunca bloquea el móvil |
| El móvil, la operadora u otra app bloquean los 400 antes que la app | Desde la fase 2, la bienvenida y Ajustes explican qué se pierde, dónde revisarlo y que, al desactivarlo, pueden volver a sonar otras llamadas; el backend sigue aportando la correlación colectiva |
| Google Play rechaza `READ_CALL_LOG` | El permiso es opcional; hay fuentes alternativas para las llamadas salientes |
| Poco historial en instalaciones nuevas | Puntuación prudente hasta tener 7 días de historial |

Preguntas abiertas:

- [ ] ¿Obliga la resolución de abril de 2026 a las operadoras a bloquear las llamadas comerciales fuera del 400? Revisar el texto en el BOE.
- [ ] ¿Prohíbe la resolución de abril de 2026 llamar con publicidad desde un fijo? Revisar el texto en el BOE antes de decirlo en la app.
- [ ] ¿Reacciona el marcador de forma distinta si la llamada se rechaza o se deja sonar? Medirlo en el backend.
- [ ] ¿Compensa un acuerdo con Tellows para tener cobertura inicial?
- [ ] ¿Sigue disponible Should I Answer? en la App Store de España?
- [x] ¿Se usa `shared` compilado a JavaScript en Cloudflare Workers? No: no compensa (29/12/2026).
- [ ] ¿Cuánto procesador gastan de verdad las peticiones y las consultas en una cuenta gratuita de Cloudflare?

## Plan por fases

Cada fase es útil por sí sola y solo se pasa a la siguiente cuando se cumple su criterio de salida. Excepción del autor del 25/12/2026: la fase 2 se construye ya en la rama `fase-2`, y el criterio de salida de la fase 1 era condición para pasarla a `main`. El 29/12/2026 el autor autorizó el paso sin completar las dos semanas. La fase 1 tiene en el repositorio su especificación detallada (`docs/02-fase1-especificacion.md`), sus pantallas (`docs/03-pantallas-fase1.md`) y las reglas para el agente de desarrollo (`CLAUDE.md`). La fase 2 tiene su especificación en `docs/04-fase2-especificacion.md`.

1. **Fase 1 — Prototipo local (Android).** Proyecto KMP con el módulo compartido (normalización, regla del 400, base local con SQLDelight) y la app Android: filtrado de llamadas con los tres modos, estados de llamada y notificación con motivos.
   - Criterio de salida: dos semanas de uso propio sin fallos, con todos los 400 registrados.
2. **Fase 2 — Correlación local.** Motor de puntuación 400 → móvil o fijo, ayuda según la marca del móvil, explicación de los bloqueos ajenos a la app, llamadas salientes, respuesta del usuario (“¿Quién era?”) con sus plazos, modo oscuro y exportación para denunciar (CSV o PDF con fechas, horas y números).
   - Criterio de salida: los avisos sobre las propias llamadas del usuario se revisan a mano y la mayoría acierta.
3. **Fase 3 — Backend mínimo.** Cloudflare Workers y D1 con los datos en la UE, web con la política de privacidad y, antes de abrirla al público, dominio. API de eventos, sin consulta durante la llamada, reputación por número, lista por cambios, consentimiento, códigos de invitación en vez de Play Integrity y EIPD. El backend guarda desde el primer día los datos que necesita la fase 4 (decisión del autor del 29/12/2026).
   - Criterio de salida: un grupo cerrado de usuarios de prueba enviando eventos.
4. **Fase 4 — Campañas y calibración.** Reglas de asociación, grafo de campañas, reputación de informantes y recalibración de pesos.
   - Criterio de salida: campañas detectadas con soporte de 5 usuarios o más.
5. **Fase 5 — iOS y publicación.** App iOS sobre el módulo compartido, Call Directory Extension en Swift con la lista del App Group, cuentas de desarrollador, fichas en las tiendas y publicación en F-Droid.

Stack: Kotlin Multiplatform para la lógica compartida, Kotlin en Android, Swift en la extensión de iOS y Cloudflare Workers con D1 en el backend (ver Stack y estructura de módulos).

## Fuentes

- [La Moncloa: prefijo 400 desde octubre](https://www.lamoncloa.gob.es/serviciosdeprensa/notasprensa/transformacion-digital-y-funcion-publica/Paginas/2026/160426-prefijo-400-llamadas-comerciales.aspx)
- [Mobile World Live: llamadas comerciales con el 400](https://www.mobileworldlive.com/spanish/las-llamadas-comerciales-en-espana-ya-deben-cursarse-con-el-prefijo-400/)
- [Selectra: prefijo 400 y móviles](https://selectra.es/internet-telefono/noticias/prefijo-400-2026-llamadas-comerciales-movil)
- [Xataka Móvil: Movistar y Digi y el 400](https://www.xatakamovil.com/movistar/sabras-que-somos-nosotros-movistar-aclara-que-numero-utilizara-para-llamadas-comerciales-llegada-prefijo-400/amp)
- [Should I Answer? en la App Store](https://apps.apple.com/us/app/should-i-answer/id1199812713?amp=) y [AppBrain](https://www.appbrain.com/appstore/should-i-answer/ios-1199812713)
- [Call Blocker (ListaSpam) en la App Store](https://apps.apple.com/es/app/call-blocker/id1180310843)
- [Truecaller en la App Store](https://apps.apple.com/us/app/-/id448142450)
- [ADSLZone: ListaSpam absuelta](https://www.adslzone.net/noticias/internet/listaspam-absuelta-demanda-bennu/)

Los precios y la disponibilidad de las apps proceden de fichas de tienda y webs de terceros, consultadas en diciembre de 2026.
