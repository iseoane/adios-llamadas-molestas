# Job brief

## Identity and authorization

- Job ID and brief revision: I0003 / J001, r1.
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

- Observable outcome: Saber, con mediciones en el emulador, qué puede observar la app de cada llamada y con qué permisos.
- Why this work is needed: decide permisos, datos y textos del filtrado (J002) y de las pantallas (I0004); si se supone mal, la app promete algo que Android no hace.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: el resultado es incierto y exige medir en dos versiones de Android.
- Indicative time: unos 45 minutos, estimado a partir de I0001/J001 (talla M, 28 minutos) más dos emuladores. Es una guía, no un límite.

## Scope and acceptance

- Impact map: solo documentación: `docs/notas-estados-llamada.md` nuevo y, si una medición contradice la especificación, la frase afectada de `docs/02-fase1-especificacion.md`. El código de la prueba vive en una carpeta temporal fuera del repositorio.
- Quality inventory: documento sin código; `./gradlew build` confirma que la app no cambia.
- Included paths or behavior: `docs/notas-estados-llamada.md`; frases de `docs/02-fase1-especificacion.md` que las mediciones desmientan (y nada más de ese fichero).
- Explicit exclusions: cualquier cambio en `shared/`, `androidApp/` o las dependencias; el código de la prueba no se guarda en el repositorio; nada de `READ_CALL_LOG`.
- Design:
  - App de prueba mínima y desechable, con otro `applicationId`, fuera del repositorio: un `CallScreeningService` que escribe en logcat cada dato con marca de tiempo. Sus fragmentos imprescindibles se copian en las notas para poder repetir la medición.
  - Emuladores: `alm_api29` (Android 10) y `alm_api37` (Android 17), sin ventana, uno detrás de otro. Rol con `adb shell cmd role add-role-holder android.app.role.CALL_SCREENING <paquete>`; llamadas con `adb emu gsm call|accept|cancel <número>`.
  - Preguntas, en las dos versiones: (1) ¿recibe la app la llamada de un número de la agenda sin `READ_CONTACTS`?, ¿y con el permiso?; (2) ¿recibe la de un número oculto?; (3) ¿`setSilenceCall(true)` deja la llamada sin sonar?; (4) ¿vive el proceso hasta el final de la llamada si se registra el callback desde el servicio?; (5) ¿permiten los estados distinguir contestada de perdida y medir `timbre_ms`?, ¿qué pasa sin `READ_PHONE_STATE`?; (6) al silenciar y al colgar, ¿qué estados llegan?; (7) ¿aparece la llamada colgada en el registro y en las notificaciones del sistema con `setSkipCallLog(false)` y `setSkipNotification(false)`?
  - Para (4) y (5): al menos 5 llamadas por caso, una de ellas de 60 segundos o más, con la app sin abrir y en segundo plano. Comparar `timbre_ms` con el tiempo real entre las órdenes de `adb`.
  - "Sin sonar" se demuestra con el estado del sistema (`dumpsys audio`, `dumpsys telecom` u otro), comparado con una llamada de control que sí suena. Que la pantalla no muestre nada no lo demuestra.
  - Cada afirmación dice qué se midió, en qué versión y cuántas veces; lo que el emulador no demuestra (ahorro de energía de fabricantes, operadora) va en un apartado propio.
  - Las notas terminan con recomendaciones para: `setSilenceCall` en Android 10, permiso `READ_PHONE_STATE` en la bienvenida, `READ_CONTACTS` y valores de `timbre_ms` y `resultado`.
- Acceptance criteria:
  1. `docs/notas-estados-llamada.md` dice si el proceso vive hasta el final de la llamada y si `timbre_ms` y `resultado` son fiables, en Android 10 y en la última versión.
  2. Las notas confirman o desmienten que, sin `READ_CONTACTS`, una llamada de un contacto suena y no llega a la app, en las dos versiones.
  3. Las notas dicen si `setSilenceCall` silencia en Android 10 y confirman qué ocurre con un número oculto.
  4. Cada conclusión lleva los pasos para repetirla y lo que el emulador no permite demostrar.
  5. El código de prueba no queda en la app; el autor recibe las decisiones abiertas con una recomendación.
- Checks and expected evidence:
  - Salida de logcat y de `dumpsys` que apoya cada conclusión, resumida en las notas y en el registro.
  - `./gradlew build`
  - `git diff --stat` contra la base: solo documentos y el registro.
- Selected methods and required evidence: isswf-writing: documento en castellano llano, con la conclusión primero. verification principles: cada conclusión con su control y su límite.
- Methodology considered:
  - isswf-writing: selected: el resultado es un documento técnico que leerán personas y agentes
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: el resultado es evidencia medida, no código con pruebas
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: trigger does not apply
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("App Android") y el plan de I0003.

## Independent review

- Required: yes
- Mode: combinada. El revisor no repite las mediciones: comprueba que la evidencia sostiene cada conclusión, que hay control y que los límites están dichos. Riesgo principal: concluir de más a partir del emulador.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 03735ba6aa602f4904d3ea9023dd9a8da1a0711f
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("App Android") y el plan de I0003.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0003/plan.md`.
- Grounding or prior evidence:
  - Documentación de Android: `CallScreeningService.onScreenCall` y `CallResponse.Builder.setSilenceCall` (API 29).
  - Los dos emuladores arrancan sin ventana y aceptan `adb` (I0001/J001).
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: I0002 cerrada.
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
