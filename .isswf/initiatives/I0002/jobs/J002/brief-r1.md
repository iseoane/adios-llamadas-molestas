# Job brief

## Identity and authorization

- Job ID and brief revision: I0002 / J002, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0002, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: `MotorReglas` evalúa reglas extensibles y `ReglaPrefijoComercial` reconoce los 400.
- Why this work is needed: decide si una llamada es publicidad; la fase 2 añadirá reglas sin tocar el motor.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: contratos pequeños y una sola regla, sin entrada ni salida.
- Indicative time: unos 15 minutos, estimado a partir de I0002/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: código nuevo en `shared/src/commonMain`; usa `NumeroNormalizado` y `TipoNumero` de J001. Lo consumirán el repositorio de llamadas (J003, guarda puntuación, categoría y motivos) y el filtrado (I0003). Las pruebas de J001 no cambian.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/src/commonMain` y `shared/src/commonTest`.
- Explicit exclusions: correlación con móviles, reglas de la fase 2, base de datos y Android.
- Design:
  - Pruebas de J001: añadir a los números desconocidos de `NormalizadorTelefonoTest` los vecinos del 400 (`401234567`, `410123456`, `499123456`), pendiente de F1 de V001.
  - `Regla`, `ResultadoRegla` y `Categoria` exactamente como en la especificación.
  - `LlamadaEntrante(numeroOriginal: String?, numero: NumeroNormalizado, instanteMs: Long)`.
  - `ContextoRegla`: interfaz vacía. `docs/04-fase2-especificacion.md`, "Contexto de las reglas", dice que se crea vacía en la fase 1 y fija lo que tendrá después; no se adelanta.
  - `MotorReglas(reglas)` devuelve un `ResultadoRegla`: suma limitada a 100, motivos en el orden de las reglas y sin repetir, y la categoría más grave (`COMERCIAL`, `SOSPECHOSA`, `NINGUNA`). Sin resultados: 0, sin motivos, `NINGUNA`.
  - `ReglaPrefijoComercial`: 100, `COMERCIAL` y "Prefijo 400: llamada comercial".
  - Los textos de los motivos viven en `shared`, en un solo sitio.
- Acceptance criteria:
  1. Un 400 da puntuación 100, categoría `COMERCIAL` y el motivo de la especificación.
  2. Cualquier otro tipo de número da puntuación 0 y categoría `NINGUNA`.
  3. La suma de varias reglas se limita a 100 y junta los motivos, probado con reglas de prueba.
  4. `ContextoRegla` existe como interfaz de solo lectura para la fase 2.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`
- Selected methods and required evidence: design principles: justificar en el registro que el motor admite las reglas de la fase 2 sin cambiar su contrato.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: los contratos de `Regla`, `MotorReglas` y `ContextoRegla` los hereda la fase 2
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: contratos pequeños fijados por la especificación; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Motor de reglas") y `docs/04-fase2-especificacion.md` (solo para no cerrarle puertas).

## Independent review

- Required: yes
- Mode: combinada. Las pruebas cubren los criterios, también con reglas de prueba. Riesgos: adelantar la fase 2, una categoría mal combinada y una puntuación fuera de 0 a 100.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 5117069f972e6ba2f8c371f6ce9b9e82fa905299
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Motor de reglas") y `docs/04-fase2-especificacion.md` (solo para no cerrarle puertas).
- Current plan path and revision, if applicable: `.isswf/initiatives/I0002/plan.md`.
- Grounding or prior evidence:
  - Contratos: `docs/02-fase1-especificacion.md`, "Motor de reglas".
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0002`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0002`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
