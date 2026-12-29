# Job brief

## Identity and authorization

- Job ID and brief revision: I0007 / J003, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0007, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario responde "¿Quién te ha llamado?" desde la notificación, sin abrir la app.
- Why this work is needed: justo después de colgar es cuando se recuerda quién era; pocas personas abrirán la app para decirlo.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: acciones en segundo plano con efectos sobre los datos.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `RepositorioRespuestas`, `SeguimientoLlamadas.kt` y el guardado del estado (ahí se conoce la duración), `EventoLlamada.sq` (`notificacion_pregunta`), `Aviso.kt`. `androidApp`: `ReceptorEstadoLlamada.kt`, `Notificaciones.kt`, `Dependencias.kt`, `AndroidManifest.xml` (receptor no exportado) y `strings.xml`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Los tres remates de J002 que cita el fundamento. Decidir en `shared` cuándo se pregunta; la notificación, sus acciones y su caducidad; la caducidad y la agrupación de los avisos de llamadas silenciadas; pruebas; `docs/02-fase1-especificacion.md` no se toca, `docs/04-fase2-especificacion.md` y `docs/pruebas-manuales.md` sí, si algo cambia.
- Explicit exclusions: Permisos nuevos; avisos de números sospechosos (I0008); preguntar por llamadas anteriores a la actualización.
- Design:
  - Se pregunta al terminar una llamada entrante registrada, que no sea 400 ni oculta, con `duracion_ms` de al menos `CONTESTADA_MINIMO`, una sola vez. No se pregunta por un número que ya tiene una respuesta que cuenta; con `NO_LO_SE`, sí.
  - `notificacion_pregunta` se marca en la base antes de mostrar: si el proceso muere entre medias, es mejor no preguntar que preguntar dos veces.
  - Canal "Preguntas sobre llamadas", importancia por defecto y sin sonido. Texto como "612 345 678 · hablaste 1 min", con segundos si fue menos de un minuto.
  - "Publicidad" y "Alguien conocido" guardan con un `BroadcastReceiver` no exportado, con `PendingIntent` inmutable y sin abrir la app. El trabajo no se corta al volver `onReceive`. Un toque repetido no guarda dos veces ni falla.
  - Tras guardar: "Gracias. Lo hemos silenciado." solo si quedó silenciado; si no, "Gracias". Se quita a los 4 s. Si no se pudo guardar o el plazo venció, se dice y no se da las gracias.
  - "Otra respuesta" y tocar la notificación abren el detalle de esa llamada.
  - La pregunta caduca con `NOTIFICACION_PREGUNTA`. Los avisos de llamadas silenciadas caducan con `NOTIFICACION_SILENCIADA`, y varios se agrupan con un resumen que cuenta solo los de publicidad.
- Acceptance criteria:
  1. Aparece una sola vez tras una llamada de 5 segundos o más de un desconocido y desaparece a los 30 minutos.
  2. "Publicidad" y "Alguien conocido" guardan la respuesta sin abrir la app; "Otra respuesta" abre el detalle.
  3. No aparece tras una llamada de menos de 5 s, perdida, de un contacto, de un 400 o de un número ya respondido.
  4. Funciona con el proceso muerto antes de colgar y antes de tocar una acción.
  5. El motivo de cada aviso de llamada silenciada se puede leer entero.
  6. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, sin Gradle y emulador a la vez
  - Emulador `alm_api37` y `alm_api29`: cada criterio, con las acciones pulsadas en la sombra de notificaciones y con el proceso muerto. La caducidad se comprueba en `dumpsys notification`, sin esperar 30 minutos
  - Capturas de 360 px de la pregunta, el agradecimiento y el resumen agrupado
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: execution principles: muerte del proceso en cada paso y toques repetidos. verification principles: cada caso en que no se pregunta es un control negativo.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: decidir cuándo preguntar es lógica de `shared`, y mostrarlo, de `androidApp`
  - execution principles: selected: acciones en segundo plano que se pueden cortar o repetir
  - verification principles: selected: hacen falta pruebas con el sistema real
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Notificación «¿Quién te ha llamado?»", "Notificación «Llamada de publicidad silenciada»" y "Plazos"), `docs/lienzo/NotificacionPregunta.dc.html`, `docs/notas-estados-llamada.md`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: preguntar dos veces o por un contacto, perder la respuesta al morir el proceso, dar las gracias sin haber guardado y que otra app dispare las acciones.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 1edef47588f2a98f4ca7632262c68ec8ca0d139d
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Notificación «¿Quién te ha llamado?»", "Notificación «Llamada de publicidad silenciada»" y "Plazos"), `docs/lienzo/NotificacionPregunta.dc.html`, `docs/notas-estados-llamada.md`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0007/plan.md`.
- Grounding or prior evidence:
  - Tres remates de I0007/J002/V002 que se hacen aquí. F1: `quien_era_sin_saber` pasa a «La app no ha podido medir si hablaste ni cuánto tiempo. Por eso solo puedes decir si era alguien que conoces.». F2: `sigue_silenciado` y `caducada_texto_silenciado` dicen «Está silenciado…» y «El número está silenciado…», porque también salen al silenciarlo en ese momento. F3: se borran las importaciones `getValue` y `setValue` sin uso de `DatosLlamada.kt`. Con sus pruebas y `docs/`.
  - `RepositorioRespuestas.responder` ya valida plazo y opciones, y devuelve `Guardada(silenciado)` o `NoPermitida`; `respuestaDe` y `esConocido` dicen si ya se respondió. Se reutilizan: no hay otra validación en el receptor.
  - El detalle (J002) ya dice qué pasa si el plazo venció o no se pudo guardar; la notificación usa las mismas palabras si caben.
  - Hallazgo F7 de I0007/J001/V001, que se resuelve aquí: en el aviso agrupado, «Llamada silenciada: lo marcaste como posible estafa» se corta. Cada aviso debe poder leerse entero, plegado o al desplegarlo, también con la letra grande.
  - La duración llega con el estado de reposo, en el receptor `PHONE_STATE`, quizá en un proceso recién creado (I0005/J003).
  - En Android 17 la duración puede guardarse hasta 1,5 s de más: una llamada de 3,5 s puede dar pie a la pregunta. El umbral no se cambia.
  - Las llamadas de contactos y las que no se pudo comprobar en la agenda no se registran, así que no dan pie a preguntar.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0007`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0007`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
