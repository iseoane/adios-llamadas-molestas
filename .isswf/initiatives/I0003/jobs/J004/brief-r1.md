# Job brief

## Identity and authorization

- Job ID and brief revision: I0003 / J004, r1.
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

- Observable outcome: El historial sabe si cada llamada se contestó y cuánto sonó, sin asignar nunca el dato de otra llamada.
- Why this work is needed: el historial dirá "Contestaste" o "No sonó" y cuánto sonó; un dato mal asignado sería peor que ninguno.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una máquina de estados pequeña sobre un receptor ya medido.
- Indicative time: unos 35 minutos, estimado a partir de I0003/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: completa los eventos que guarda J002 con `RepositorioLlamadas.actualizarEstado`. Añade un receptor y `READ_PHONE_STATE` al manifiesto. No cambia la respuesta a la llamada ni las notificaciones de J003.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (cálculo del resultado y del tiempo), `androidApp/` (receptor y manifiesto), `docs/pruebas-manuales.md`, `docs/notas-estados-llamada.md` (F9 de V002 de J001: medir en la misma llamada `RINGING` frente a `START_RINGER` y ajustar las frases que presentan el exceso como un máximo).
- Explicit exclusions: pedir el permiso en pantalla (I0004), `READ_CALL_LOG`, llamadas salientes y cambios en el esquema de la base.
- Design:
  - Receptor de `android.intent.action.PHONE_STATE` declarado en el manifiesto, según `docs/notas-estados-llamada.md`; los valores siguen su tabla "Valores recomendados".
  - La transición (evento pendiente, estado recibido, hora) → (resultado, tiempo, sigue pendiente o no) es lógica pura en `shared`, con pruebas.
  - El timbre empieza al llegar `RINGING`, no en la creación de la llamada. Sin `RINGING`, `timbre_ms` es nulo.
  - El proceso puede morir entre dos estados: lo pendiente y la hora de `RINGING` se guardan en el móvil. Como máximo hay un evento pendiente.
  - Los estados son del teléfono, no de una llamada: un estado solo se asigna si encaja con el evento pendiente. Los avisos de J003 siguen saliendo igual. Una llamada nueva, también la de un contacto o la de un número sin registrar, descarta lo pendiente anterior. Ante la duda, `timbre_ms` nulo y el resultado que ya tenía.
  - Si `respondToCall` falla, la llamada suena: el evento se guarda como una que sonó (`DESCONOCIDO`, modo `NINGUNO`), igual que ya dice el aviso, y no como silenciada o colgada (F4 de V001 de J003).
  - Una llamada colgada por la app no queda pendiente. Una silenciada que se contesta es `CONTESTADA`.
  - `RINGING` llega entre 8 y 60 ms después de responder en Android 10: puede llegar antes de que el evento esté guardado. Si llega `OFFHOOK` sin `RINGING`, el resultado es `CONTESTADA` y `timbre_ms` nulo (F10 de V002 de J001).
  - El aviso y el guardado de J002 pueden cruzarse: el resultado no puede depender de cuál termine antes. El trabajo del receptor termina con `goAsync` dentro de su plazo.
  - El receptor es exportado: debe ignorar avisos que no vengan del sistema si Android lo permite distinguir, y nunca fallar con datos raros.
  - Sin `READ_PHONE_STATE`, todo sigue funcionando como en J002.
- Acceptance criteria:
  1. `timbre_ms` y `resultado` se completan con el receptor `PHONE_STATE`, en Android 10 y 17, también si el proceso muere mientras suena.
  2. Un estado de otra llamada, incluida la de un contacto, nunca cambia un evento guardado.
  3. Sin `READ_PHONE_STATE`, la app filtra, registra y avisa igual, con `timbre_ms` nulo.
  4. Si la respuesta al sistema falla, la llamada se guarda como una que sonó, igual que dice el aviso (F4 de la revisión V001 de J003).
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, `alm_api29` y `alm_api37`, proceso muerto entre estados: perdida, contestada, silenciada perdida, silenciada contestada, colgada, contacto justo después de una desconocida, y sin permiso; una de más de 60 segundos. Para cada caso, la fila guardada frente al tiempo real. Deja medio minuto entre llamadas cuando midas tiempos: el emulador va lento mientras pinta el aviso anterior (A001 de J003).
- Selected methods and required evidence: execution principles: demostrar el cruce entre el guardado y el primer estado, y la muerte del proceso. isswf-security: acotado al receptor exportado. design principles: aplicación anotada en el registro.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: máquina de estados pura separada del receptor
  - execution principles: selected: estado que sobrevive al proceso y avisos que se cruzan
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: la tabla de transiciones está cerrada; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: receptor exportado y datos de llamadas
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/notas-estados-llamada.md`, `docs/02-fase1-especificacion.md` ("Estados de la llamada") y el plan de I0003 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: asignar a una llamada el estado de otra, perder la actualización por un cruce y mantener vivo el proceso sin motivo.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): a8fb196c8f7fe8d24ea8a4c5796691fbe9cba6c6
- Referenced input paths: `CLAUDE.md`, `docs/notas-estados-llamada.md`, `docs/02-fase1-especificacion.md` ("Estados de la llamada") y el plan de I0003 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0003/plan.md`.
- Grounding or prior evidence:
  - `docs/notas-estados-llamada.md`, "Estados de la llamada con un receptor del manifiesto".
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J003, integrado en `initiative/I0003` (los dos tocan el mismo flujo).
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
