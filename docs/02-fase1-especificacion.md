# Fase 1 — Especificación: prototipo local (Android)

Objetivo: una app Android que detecte las llamadas del prefijo 400, las silencie, rechace o avise según el modo elegido, y registre en una base local las llamadas de números desconocidos. Sin servidor, sin red y sin cuentas de pago.

Contexto completo: `docs/01-diseno-general.md`. Pantallas: `docs/03-pantallas-fase1.md`.

## Alcance

Incluido:

- Proyecto Kotlin Multiplatform con módulo `shared` y app `androidApp`.
- Normalización y clasificación de números españoles (en `shared`).
- Regla del prefijo 400 sobre un motor de reglas extensible (en `shared`).
- Base de datos local con SQLDelight (en `shared`).
- `CallScreeningService` con tres modos para los 400: silenciar, rechazar, avisar.
- Registro de los estados de la llamada (tiempo de timbre y resultado) cuando sea posible.
- Notificación de lo que la app hizo con la llamada.
- Pantallas: bienvenida y permisos, historial, detalle de llamada, ajustes.

Excluido (fases siguientes):

- Motor de correlación 400 → móvil y puntuación de móviles (fase 2).
- Pregunta "¿Quién era?", modo oscuro y exportación para denunciar (fase 2, ver `docs/04-fase2-especificacion.md`).
- Seguimiento de llamadas salientes (fase 2).
- Cualquier comunicación con un servidor (fase 3). **La app no declara el permiso `INTERNET` en esta fase.**
- iOS (fase 5). Los targets de iOS pueden declararse en `shared`, pero no hace falta compilarlos.

## Identidad de la app

| Aspecto | Valor |
| --- | --- |
| Nombre (`app_name`, ficha de la tienda) | Adiós Llamadas Molestas |
| Nombre corto (etiqueta del icono en el lanzador) | Adiós Llamadas |
| `applicationId` y paquete raíz | `io.github.iseoane.adiosllamadas` |
| Proyecto Gradle (`rootProject.name`) y repositorio | `adios-llamadas-molestas` |
| Icono del lanzador y de las notificaciones | Ya generados en `recursos/icono/`: copia `recursos/icono/android/res/` en `androidApp/src/main/res/` y sigue su README |

El nombre se escribe siempre con tildes y con mayúscula en cada palabra: "Adiós Llamadas Molestas". En los textos de interfaz se usa "la app" cuando no hace falta el nombre.

El icono se basa en los emojis Fluent Emoji de Microsoft (licencia MIT), que obliga a incluir su aviso de copyright con la app. Por eso Ajustes termina con una entrada «Acerca de la app» que muestra la versión, la licencia GPLv3 con enlace al repositorio y el aviso de Fluent Emoji (`recursos/icono/fuente/LICENSE-fluent-emoji.txt`). Es texto fijo, sin conexión a internet.

## Requisitos técnicos

| Aspecto | Valor |
| --- | --- |
| Lenguaje | Kotlin (versión estable más reciente) |
| Build | Gradle con Kotlin DSL y catálogo de versiones (`libs.versions.toml`) |
| `minSdk` | 29 (Android 10: rol de filtrado de llamadas) |
| `targetSdk` / `compileSdk` | La última versión estable |
| UI | Jetpack Compose con Material 3 |
| Base de datos | SQLDelight (driver Android en `androidMain`) |
| Fechas | kotlinx-datetime |
| Inyección de dependencias | Manual o Koin; sin Hilt (no es multiplataforma) |
| Pruebas | `commonTest` con kotlin.test |

Dependencias añadidas a la tabla, aprobadas por el autor el 24/12/2026:

- `kotlinx-coroutines` y `kotlinx-serialization-json`.
- AndroidX: `core-ktx`, `activity-compose`, `lifecycle` con `viewmodel-compose` y `navigation-compose`.
- Solo para pruebas: AndroidX Test y Compose UI Test.
- Solo para desarrollo: ktlint (estilo) y detekt (código muerto y duplicado).

Pedir confirmación antes de añadir cualquier otra dependencia.

## Módulo `shared`

### Normalización (`NormalizadorTelefono`)

Entrada: la cadena que da Android (`Call.Details.handle.schemeSpecificPart`), que puede ser nula o vacía si el número está oculto.

Salida: `NumeroNormalizado(nacional: String?, e164: String?, tipo: TipoNumero)`.

Reglas:

1. Quitar espacios, guiones, puntos y paréntesis.
2. Quitar el prefijo internacional español: `+34`, `0034`, o `34` cuando quedan 11 dígitos.
3. Si queda otro prefijo internacional (`+` o `00` distinto de 34), el tipo es `INTERNACIONAL` y se conserva el número completo.
4. Clasificar los números nacionales de 9 dígitos:

| Patrón nacional | Tipo |
| --- | --- |
| `400` + 6 dígitos | `COMERCIAL_400` |
| `6` + 8 dígitos | `MOVIL` |
| `71`–`74` + 7 dígitos | `MOVIL` |
| `800`, `900` + 6 dígitos | `GRATUITO` |
| `80x`, `90x` (resto) + 6 dígitos | `TARIFA_ESPECIAL` |
| `8` o `9` + 8 dígitos (resto) | `GEOGRAFICO` |
| Vacío o nulo | `OCULTO` |
| Cualquier otro | `DESCONOCIDO` |

Pruebas obligatorias: una tabla de casos que cubra cada fila, con y sin prefijo internacional, con separadores, y entradas nulas, vacías o con letras.

### Motor de reglas

```kotlin
interface Regla {
    val id: String
    fun evaluar(llamada: LlamadaEntrante, contexto: ContextoRegla): ResultadoRegla?
}

data class ResultadoRegla(val puntuacion: Int, val motivos: List<String>, val categoria: Categoria)

enum class Categoria { COMERCIAL, SOSPECHOSA, NINGUNA }
```

- `ContextoRegla` da acceso de solo lectura al historial; en fase 1 no se usa, pero existe para la fase 2.
- `MotorReglas` evalúa todas las reglas, suma las puntuaciones (máximo 100) y junta los motivos.
- Fase 1 implementa una sola regla, `ReglaPrefijoComercial`: si el tipo es `COMERCIAL_400`, la puntuación es 100, la categoría `COMERCIAL` y el motivo "Prefijo 400: llamada comercial".
- Los textos de los motivos se definen en `shared` y están en español.

### Base de datos (SQLDelight)

Tabla `evento_llamada`:

| Columna | Tipo | Notas |
| --- | --- | --- |
| `id` | INTEGER PK | autoincremental |
| `numero_original` | TEXT | tal como llega; nulo si está oculto |
| `numero_nacional` | TEXT | nulo si no aplica |
| `tipo_numero` | TEXT | valor de `TipoNumero` |
| `direccion` | TEXT | `ENTRANTE` (en fase 1, solo entrantes) |
| `instante_ms` | INTEGER | momento en que llega la llamada |
| `timbre_ms` | INTEGER | nulo si no se pudo medir |
| `resultado` | TEXT | `CONTESTADA`, `PERDIDA`, `SILENCIADA`, `RECHAZADA`, `DESCONOCIDO` |
| `modo_aplicado` | TEXT | `SILENCIAR`, `RECHAZAR`, `AVISAR`, `NINGUNO` |
| `puntuacion` | INTEGER | 0–100 |
| `categoria` | TEXT | valor de `Categoria` |
| `motivos` | TEXT | lista de motivos codificada en JSON |

Tabla `ajustes` (clave/valor): `modo_400` (por defecto `SILENCIAR`), `avisar_desconocidos` (por defecto falso).

De `modo_400` hay además una copia en un fichero de la app, `modo_400`, con el nombre del modo. Existe para saber el modo sin abrir la base, que con el móvil ocupado puede tardar más que el plazo del filtrado. Manda la base:

- Si la copia falta o no se entiende, se lee la base y se rellena la copia.
- Al cambiar de modo se borra la copia, se guarda en la base y se escribe la copia nueva, para que un corte a mitad no deje un modo antiguo.
- Al abrir la app, la copia se iguala con la base.

Índices: por `instante_ms` y por `numero_nacional`.

## App Android

### Filtrado de llamadas (`CallScreeningService`)

Flujo en `onScreenCall(details)`:

1. Ignorar las llamadas salientes (`details.callDirection`, API 29+) con una respuesta neutra.
2. Normalizar el número. Si es nulo u oculto, la llamada suena y no se registra ni se avisa.
3. Fuera del hilo principal, consultar la agenda y leer el modo de su copia (ver "Base de datos"). Si no hay copia, leerlo de la base, en paralelo con la agenda. La agenda y la base tienen un plazo común de 500 ms contado desde que llega la llamada; la copia no tiene plazo, porque se lee al momento. La llamada de un contacto se permite y no se registra (ver "Contactos").
4. Evaluar el motor de reglas.
5. Decidir la respuesta según la categoría y el modo:

| Categoría | Modo | Respuesta |
| --- | --- | --- |
| `COMERCIAL` | `SILENCIAR` | `setSilenceCall(true)` |
| `COMERCIAL` | `RECHAZAR` | `setDisallowCall(true)`, `setRejectCall(true)`, `setSkipCallLog(false)`, `setSkipNotification(false)` |
| `COMERCIAL` | `AVISAR` | permitir y notificar |
| `NINGUNA` | — | permitir |

`SILENCIAR` funciona igual en Android 10 que en las versiones posteriores. Con la base estropeada o lenta, un 400 se trata con el modo de la copia. Si no hay copia y la base falla o no llega a tiempo, la llamada suena; si después se puede guardar, queda con `modo_aplicado = NINGUNO`.

6. Llamar a `respondToCall` **una sola vez** y en menos de 1 segundo.
7. Guardar el evento en la base de datos en una corrutina, **sin retrasar la respuesta**. `instante_ms` es `Call.Details.creationTimeMillis`, `timbre_ms` queda nulo y `resultado` es `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO` (ver "Estados de la llamada").
8. Mostrar la notificación si corresponde, sin esperar al guardado (ver "Notificaciones").

La app nunca bloquea un número que no sea 400 en esta fase.

Las llamadas con número oculto quedan fuera del registro: suenan con normalidad y no aparecen en el historial. Android [documenta](https://developer.android.com/reference/android/telecom/CallScreeningService#onScreenCall(android.telecom.Call.Details)) que no las entrega a `CallScreeningService`, pero la app no lo da por hecho: un número nulo se trata como `OCULTO` (ver `docs/notas-estados-llamada.md`).

### Contactos

La app pide `READ_CONTACTS` en todas las versiones y comprueba con `ContactsContract.PhoneLookup`, antes de decidir, si el número está en la agenda. No lee ni guarda ningún otro dato de los contactos. Mira también la agenda del perfil de trabajo, si lo hay y su administrador lo permite.

Sin el permiso, o si la consulta falla o no llega a tiempo, la app no sabe si un número es de un contacto: trata, registra y avisa solo los 400, y el resto suena sin registro. Ajustes explica lo que pasa sin el permiso. Un 400 guardado en la agenda puede, por tanto, silenciarse o colgarse, y quedar en el historial, si la agenda no contesta a tiempo.

Android [documenta](https://developer.android.com/reference/android/telecom/CallScreeningService#onScreenCall(android.telecom.Call.Details)) que, sin ese permiso, las llamadas de los contactos no llegan a la app. No se cumple en el emulador de Android 10 (sí en el de Android 17), y Android 11 a 16 no se han medido. Las mediciones están en `docs/notas-estados-llamada.md`.

### Estados de la llamada

Objetivo: completar `timbre_ms` y `resultado`.

- Se miden con un `BroadcastReceiver` del manifiesto para `android.intent.action.PHONE_STATE`, no con una escucha registrada desde el servicio, que en Android 17 se congela. Las mediciones están en `docs/notas-estados-llamada.md`.
- `READ_PHONE_STATE` es opcional. Sin él, `timbre_ms` queda nulo y `resultado` es el que se guardó al responder: `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO`.
- El timbre empieza cuando llega `RINGING`. En Android 17 el valor es aproximado, a veces con más de 2 s de más, y no se presenta como exacto.
- Los estados son del teléfono, no de una llamada. Si no está claro que un estado sea de la llamada guardada (otra llamada empieza a sonar, o ya había una en curso), no se usa: `timbre_ms` queda nulo y `resultado`, como se guardó al responder.
- No usar `READ_CALL_LOG` en esta fase.

### Notificaciones

- Canal "Llamadas comerciales", de importancia alta y sin sonido ni vibración: una llamada silenciada o colgada no molesta con el aviso, y mientras suena ya se oye el timbre. Sirve para los cuatro avisos.
- Textos, con el botón "Ver llamada":

| Cuándo | Título | Texto |
| --- | --- | --- |
| 400 silenciada | Llamada de publicidad silenciada | 400 123 456 · Tu móvil no sonó |
| 400 colgada | Llamada de publicidad colgada | 400 123 456 · La app colgó por ti |
| 400 que suena: «Solo avisarme», o la app no pudo frenarla | Llamada de publicidad | 400 123 456 · Puedes no cogerla |
| Número que no está en la agenda, con «Avisarme si llaman» | Número desconocido | 612 345 678 · No está en tus contactos |

- El aviso dice lo que de verdad hizo la app: sale de la respuesta dada a Android, no del modo elegido.
- Sale justo después de responder, sin retrasar la respuesta ni esperar a que se guarde la llamada.
- El número español se muestra en grupos de tres; uno internacional, corto o no reconocido, completo.
- «Avisarme si llaman» (en la fase 1, «Avisarme también de ellos»; desde la fase 2, en «Ajustes», «Desconocidos»; `avisar_desconocidos`) está apagado por defecto. La llamada suena con normalidad. Sin `READ_CONTACTS`, o si el ajuste o la agenda no se pueden comprobar a tiempo, no hay aviso de desconocidos.
- Los contactos y los números ocultos no tienen aviso.
- Cada llamada tiene su aviso. En la pantalla de bloqueo se respeta la preferencia de la persona.
- Al tocar el aviso o el botón se abre la app con el identificador de la llamada, y el aviso se retira. Qué pantalla sale está en [Notificación](03-pantallas-fase1.md#notificación).
- Sin permiso de notificaciones, o con los avisos desactivados, la app no avisa y filtra y registra igual.
- Pedir `POST_NOTIFICATIONS` en Android 13+.

### Permisos y rol

| Permiso / rol | Cuándo se pide |
| --- | --- |
| `ROLE_CALL_SCREENING` (`RoleManager`) | En la bienvenida |
| `READ_PHONE_STATE` | En la bienvenida, opcional, para el tiempo de timbre y el resultado |
| `READ_CONTACTS` | En la bienvenida, para no filtrar ni registrar contactos |
| `POST_NOTIFICATIONS` | En la bienvenida (Android 13+) |

Si el usuario rechaza un permiso, la app sigue funcionando con lo que tenga y lo indica en Ajustes.

## Pruebas

- Pruebas unitarias en `commonTest` para la normalización y el motor de reglas. Deben pasar con `./gradlew :shared:allTests` (sin targets de iOS equivale a `:shared:testAndroidHostTest`).
- Prueba manual en el emulador: con la consola del emulador se simulan llamadas entrantes, por ejemplo `adb emu gsm call 400123456` y `adb emu gsm call 612345678`. Documentar los pasos en `docs/pruebas-manuales.md`.
- Prueba real en el móvil del autor durante dos semanas.

## Criterios de aceptación

- [x] `./gradlew build` termina sin errores y las pruebas de `shared` pasan.
- [x] Una llamada simulada desde un 400 se silencia, rechaza o avisa según el modo elegido en Ajustes.
- [x] Esa llamada aparece en el historial con hora, número, modo aplicado y motivo.
- [x] Con `READ_CONTACTS`, una llamada de un número de la agenda suena con normalidad y no se registra, salvo un 400 si la agenda falla o no contesta a tiempo (ver "Contactos"). Sin él, solo se tratan y registran los 400.
- [x] Una llamada de un móvil desconocido suena con normalidad y se registra con categoría `NINGUNA`.
- [x] El normalizador clasifica una entrada nula o vacía como `OCULTO` sin errores.
- [x] La app no declara el permiso `INTERNET`.
- [x] La prueba técnica de estados de llamada tiene sus conclusiones documentadas.
