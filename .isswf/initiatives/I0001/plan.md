# I0001: Fase 1: prototipo local para Android

Type: enhancement

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md), [pantallas](../../../docs/03-pantallas-fase1.md) y [lienzo](../../../docs/lienzo/README.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

El criterio de salida de la fase, dos semanas de uso propio, se comprueba después de cerrar esta iniciativa, en el J001 de [I0002](../I0002/plan.md).

## Decisions

- 2026-12-24: Origen. El autor aportó la definición y pidió: "¿preparas el proyecto y sus iniciativas?". Autoriza la preparación, no el inicio de ningún trabajo.
- 2026-12-24: Número oculto. El coordinador explicó que Android no entrega esas llamadas a `CallScreeningService` y preguntó qué hacer con el criterio. El autor eligió "Quitarlo de la fase 1".
- 2026-12-24: Lienzo. El autor eligió incorporar al repositorio público "Textos y pantallas". Sus textos prevalecen sobre los bocetos de `docs/03-pantallas-fase1.md`.
- 2026-12-24: Dependencias. El autor aprobó los cuatro grupos propuestos: corrutinas y serialización, AndroidX básicas, pruebas de Android y calidad de código (ktlint y detekt). Están en la especificación de la fase 1.
- 2026-12-24: Orden (coordinador). La prueba técnica de estados pasa del último hito a J006, antes del filtrado y de las pantallas, porque decide permisos, datos y textos de los dos.
- 2026-12-24: Copias de seguridad (coordinador). La app desactiva la copia automática de Android: por defecto está activa y subiría el historial a la nube, en contra de "Nada sale de tu móvil".
- 2026-12-24: Contactos. Según la documentación de Android, sin `READ_CONTACTS` el sistema no entrega a la app las llamadas de los contactos. El coordinador recomendó no pedir el permiso. El autor preguntó cómo se sabría entonces si la llamada es de un contacto y, tras la explicación, respondió: "si lo hace ya android lo de los contactos de la agenda entonces me parece bien tu propuesta!". J006 lo comprueba en el emulador; si no se cumple, se vuelve a pedir el permiso, como en la especificación original.

Decisiones que se presentarán al autor con una propuesta antes del trabajo que las necesita:

- J007: en Android 10 la especificación da por no disponible silenciar, pero la documentación de Android ofrece `setSilenceCall` desde esa versión (API 29). Recomendación: silenciar también en Android 10 si J006 lo confirma.
- J008: textos de la notificación al colgar y al avisar, y qué muestra "Avisarme también de ellos". El lienzo solo define la notificación de silenciar.
- J009: la especificación añade a la bienvenida el permiso de estado del teléfono, que no está en el lienzo. Recomendación: pedirlo solo si J006 demuestra que la medición es fiable.

## J001

- Status: awaiting-human
- Size: M: crea la estructura de compilación de la que depende todo lo demás y elige versiones compatibles entre sí.
- Objective: Proyecto Kotlin Multiplatform con `shared` y `androidApp` que compila, se instala en el emulador y abre una pantalla mínima con el nombre y el icono de la app.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: Dos decisiones del autor: iniciar I0001 y autorizar la instalación de JDK 17 o posterior, Android SDK, emulador y `adb`, que faltan en este equipo.
- Next step: Con las dos respuestas, instalar el entorno, fijar la base del brief y despachar.

### Acceptance

- `./gradlew build` termina sin errores desde un clon limpio y ejecuta al menos una prueba de `shared`.
- La app se instala en el emulador, se abre y muestra su nombre y su icono; el lanzador la llama "Adiós Llamadas".
- Identidad, SDK y herramientas cumplen las tablas de la especificación de la fase 1, con las versiones en `libs.versions.toml`.
- El manifiesto combinado no declara `INTERNET` y la copia de seguridad y la transferencia entre dispositivos excluyen los datos de la app.
- `.gitignore` excluye secretos, `local.properties`, almacenes de claves y resultados de compilación.
- `CLAUDE.md` y `README.md` citan los comandos reales, incluido el de las pruebas de `shared`.

### Evidence

- None.

## J002

- Status: pending
- Size: S: configuración sin lógica de la app, comprobable con una ejecución de CI.
- Objective: Cada pull request pasa en GitHub Actions por compilación, pruebas, ktlint, detekt y la comprobación de permisos.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El workflow se ejecuta en los pull requests a `main` y falla si falla la compilación, una prueba, ktlint o detekt.
- Falla también si el manifiesto combinado declara `INTERNET`, `READ_CALL_LOG` o `SYSTEM_ALERT_WINDOW`.
- Un fichero Kotlin sin la cabecera SPDX hace fallar la comprobación.
- El workflow usa permisos de solo lectura y no necesita secretos.
- El autor recibe para aprobar la propuesta de `.isswf/verification.json`, `.isswf/project-guards.json` y `.isswf/visual-surfaces.json`.

### Evidence

- None.

## J003

- Status: pending
- Size: S: función pura con una tabla de casos cerrada.
- Objective: `NormalizadorTelefono` en `shared` limpia y clasifica los números españoles según la especificación.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Hay pruebas para cada fila de la tabla de tipos, con y sin prefijo internacional y con separadores.
- Las entradas nulas o vacías dan `OCULTO`; las que llevan letras dan `DESCONOCIDO`, sin excepciones.
- Los números de otros países dan `INTERNACIONAL` y conservan el número completo.

### Evidence

- None.

## J004

- Status: pending
- Size: S: contratos pequeños y una sola regla, sin entrada ni salida.
- Objective: `MotorReglas` evalúa reglas extensibles y `ReglaPrefijoComercial` reconoce los 400.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Un 400 da puntuación 100, categoría `COMERCIAL` y el motivo de la especificación.
- Cualquier otro tipo de número da puntuación 0 y categoría `NINGUNA`.
- La suma de varias reglas se limita a 100 y junta los motivos, probado con reglas de prueba.
- `ContextoRegla` existe como interfaz de solo lectura para la fase 2.

### Evidence

- None.

## J005

- Status: pending
- Size: M: define el esquema persistente que heredará la fase 2.
- Objective: El historial y los ajustes se guardan en el móvil con SQLDelight, detrás de repositorios de `shared`.
- Depends on: J004
- Brief: [brief-r1.md](jobs/J005/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Las tablas, las columnas, los índices y los valores por defecto coinciden con la especificación.
- Los motivos se guardan y se leen como lista JSON sin pérdida, también con tildes y comillas.
- Las consultas dan el historial reciente, un evento, las llamadas del mismo número y los 400 de los últimos siete días.
- Las pruebas usan una base real en memoria y el esquema queda preparado para verificar migraciones.

### Evidence

- None.

## J006

- Status: pending
- Size: M: el resultado es incierto y exige medir en dos versiones de Android.
- Objective: Saber, con mediciones en el emulador, qué puede observar la app de cada llamada y con qué permisos.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J006/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- `docs/notas-estados-llamada.md` dice si el proceso vive hasta el final de la llamada y si `timbre_ms` y `resultado` son fiables, en Android 10 y en la última versión.
- Las notas confirman o desmienten que, sin `READ_CONTACTS`, una llamada de un contacto suena y no llega a la app, en las dos versiones.
- Las notas dicen si `setSilenceCall` silencia en Android 10 y confirman qué ocurre con un número oculto.
- Cada conclusión lleva los pasos para repetirla y lo que el emulador no permite demostrar.
- El código de prueba no queda en la app; el autor recibe las decisiones abiertas con una recomendación.

### Evidence

- None.

## J007

- Status: pending
- Size: M: une reglas, base de datos y sistema con un límite de tiempo estricto.
- Objective: La app aplica a cada llamada 400 el modo elegido y registra las llamadas de desconocidos.
- Depends on: J005, J006
- Brief: [brief-r1.md](jobs/J007/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Una llamada simulada desde un 400 se silencia, se rechaza o suena según el modo, con la respuesta de la especificación.
- Un móvil desconocido suena con normalidad y se registra con categoría `NINGUNA`.
- Una llamada de un contacto suena con normalidad y no se registra, sin que la app declare `READ_CONTACTS` (salvo que J006 lo desmienta).
- `respondToCall` se llama una sola vez y en menos de 1 segundo, también si falla la base de datos; ante un fallo, la llamada suena.
- El evento se guarda después de responder y sin bloquear la respuesta.
- `timbre_ms` y `resultado` siguen las conclusiones de J006.

### Evidence

- None.

## J008

- Status: pending
- Size: S: una notificación sobre un flujo ya resuelto.
- Objective: El usuario recibe un aviso claro de lo que hizo la app con cada llamada de publicidad.
- Depends on: J007, J009
- Brief: [brief-r1.md](jobs/J008/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Cada modo muestra su notificación, con el número formateado y los textos aprobados, en el canal "Llamadas comerciales".
- Al tocarla se abre el detalle de esa llamada.
- Sin permiso de notificaciones, la app sigue filtrando y registrando.
- "Avisarme también de ellos" cambia los avisos de desconocidos según la decisión del autor.

### Evidence

- None.

## J009

- Status: pending
- Size: M: fija el tema, los componentes y la navegación que usan todas las pantallas.
- Objective: El usuario entiende qué hace la app y activa el filtrado desde la bienvenida.
- Depends on: J002, J006
- Brief: [brief-r1.md](jobs/J009/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- La bienvenida sigue el lienzo, sin el paso de contactos, y cada paso muestra su estado real, también al volver de los ajustes del sistema.
- "Continuar" solo exige el rol de filtrado; la bienvenida reaparece si se pierde el rol.
- Se muestra el aviso de no bloquear los 400 en la operadora ni en el teléfono.
- Los colores salen de los tokens de la paleta y los textos de `strings.xml`.
- Las zonas táctiles miden al menos 56 dp y la pantalla se puede usar con la letra al 200 %.

### Evidence

- None.

## J010

- Status: pending
- Size: M: dos pantallas con agrupación, resumen y estados vacíos.
- Objective: El usuario ve qué números le han llamado, qué hizo la app y por qué.
- Depends on: J005, J009
- Brief: [brief-r1.md](jobs/J010/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El historial agrupa por día, con la llamada más reciente arriba, y resume los 400 de los últimos siete días.
- Cada fila distingue la categoría con icono y palabra, no solo con color.
- El detalle muestra número, momento, qué hizo la app, por qué y otras llamadas del mismo número; un tiempo de timbre nulo dice "No disponible".
- Sin llamadas se muestra el texto de historial vacío.
- No aparecen los elementos del lienzo que son de las fases 2 y 3.

### Evidence

- None.

## J011

- Status: pending
- Size: S: una pantalla de opciones sobre repositorios ya existentes y otra de texto fijo.
- Objective: El usuario cambia el modo, revisa sus permisos y consulta la licencia de la app.
- Depends on: J005, J009
- Brief: [brief-r1.md](jobs/J011/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El modo elegido se guarda y se aplica a la siguiente llamada.
- Un permiso denegado se indica con palabras y lleva a donde se puede conceder.
- "Acerca de la app" muestra la versión, la GPLv3 con enlace al repositorio y el aviso de Fluent Emoji, sin conexión.
- No aparece "Ayudar a otras personas", que es de la fase 3.

### Evidence

- None.

## J012

- Status: pending
- Size: M: recorre todos los criterios de la fase en dos versiones de Android.
- Objective: Demostrar que la fase 1 cumple su especificación y dejarla lista para el móvil del autor.
- Depends on: J008, J010, J011
- Brief: [brief-r1.md](jobs/J012/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Todos los criterios de aceptación de la fase 1 se comprueban en el emulador, en Android 10 y en la última versión, con su resultado anotado.
- `docs/pruebas-manuales.md` permite repetir las pruebas y explica cómo instalar la app en un móvil real y hacer las dos semanas de uso.
- Las pantallas se recorren con TalkBack y con la letra al máximo, sin textos cortados ni acciones inaccesibles.
- El `README.md` describe lo que la app hace realmente.

### Evidence

- None.
