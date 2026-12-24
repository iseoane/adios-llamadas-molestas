# Job brief

## Identity and authorization

- Job ID and brief revision: I0003 / J003, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0003, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario recibe un aviso claro de lo que hizo la app con cada llamada de publicidad.
- Why this work is needed: sin aviso, la persona no sabría que la app frenó una llamada.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una notificación sobre un flujo ya resuelto.
- Indicative time: unos 35 minutos, estimado a partir de I0003/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: usa la decisión y el evento de J002. Añade el permiso `POST_NOTIFICATIONS` al manifiesto. I0004 usará el identificador de la llamada para abrir el detalle. `.isswf/visual-surfaces.json` cubre los ficheros de notificaciones: hacen falta capturas.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (formato del número y qué aviso toca), `androidApp/` (canal, notificación, textos en `strings.xml`, tokens de color si se usan), `docs/02-fase1-especificacion.md` ("Notificaciones") y `docs/03-pantallas-fase1.md` ("Notificación"), `docs/lienzo/README.md` (huecos resueltos), `docs/pruebas-manuales.md`.
- Explicit exclusions: pantalla de detalle, petición del permiso en pantalla (I0004) y pregunta "¿Quién era?" (fase 2).
- Design:
  - Textos aprobados por el autor. Silenciar: "Llamada de publicidad silenciada" y "400 123 456 · Tu móvil no sonó". Colgar: "Llamada de publicidad colgada" y "400 123 456 · La app colgó por ti". Avisar: "Llamada de publicidad" y "400 123 456 · Puedes no cogerla". Desconocido: "Número desconocido" y "612 345 678 · No está en tus contactos".
  - Todas llevan la acción "Ver llamada", con el icono del lienzo cuando el sistema lo muestre. Tocar el aviso o la acción abre la app con el identificador de la llamada, que I0004 usará.
  - El aviso dice lo que de verdad hizo la app: si la respuesta fue dejar sonar por un fallo, usa el texto de avisar, nunca el de silenciar.
  - "Avisar" y "Desconocido" salen mientras suena, sin retrasar la respuesta ni depender de que la base responda. "Desconocido" solo si el ajuste está activo y la agenda se ha comprobado; un número oculto no avisa.
  - Canal "Llamadas comerciales", de importancia alta. El aviso del canal no suena ni vibra cuando la llamada se silencia o se cuelga: silenciar significa que el móvil no molesta. Si hace falta otro canal para "Avisar" y "Desconocido", se justifica en el registro.
  - Cada llamada tiene su aviso; dos llamadas seguidas no se pisan. En la pantalla de bloqueo se respeta la preferencia de la persona.
  - Número con formato "400 123 456"; uno internacional o corto se muestra legible y completo. La función de formato vive en `shared` y la reutilizará I0004.
  - Sin permiso de notificaciones no se intenta avisar y todo lo demás sigue igual.
- Acceptance criteria:
  1. Cada modo muestra su notificación, con el número formateado y los textos aprobados, en el canal "Llamadas comerciales".
  2. Sin permiso de notificaciones, la app sigue filtrando y registrando.
  3. "Avisarme también de ellos" cambia los avisos de desconocidos según la decisión del autor.
  4. Al tocarla se abre la app; el detalle de la llamada llega en I0004.
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, `alm_api29` y `alm_api37`: cada aviso, su acción, dos llamadas seguidas, sin permiso y ajuste de desconocidos apagado y encendido.
  - Capturas de cada aviso en las dos versiones y una con la letra del sistema al máximo; no hay capturas de antes porque la app no avisaba.
  - Comprobar en `dumpsys notification` o en el audio que el aviso de una llamada silenciada no suena.
- Selected methods and required evidence: isswf-writing: los documentos quedan con los textos aprobados y sin las versiones antiguas.
- Methodology considered:
  - isswf-writing: selected: actualiza la especificación y las pantallas con los textos aprobados
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: los textos y los casos están cerrados; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Notificaciones"), `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Notificacion.dc.html` y el plan de I0003 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: un aviso que afirma algo que no pasó, sonar al silenciar, retrasar la respuesta y textos distintos de los aprobados.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): aa45364934f11b842c5759d4a3db9233f3ba9111
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Notificaciones"), `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Notificacion.dc.html` y el plan de I0003 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0003/plan.md`.
- Grounding or prior evidence:
  - Textos: Decisions del plan de I0003, 2026-12-24, y `docs/lienzo/README.md`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0003`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0003`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
