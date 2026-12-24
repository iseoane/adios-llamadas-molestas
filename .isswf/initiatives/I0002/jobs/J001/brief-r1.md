# Job brief

## Identity and authorization

- Job ID and brief revision: I0002 / J001, r1.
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

- Observable outcome: `NormalizadorTelefono` en `shared` limpia y clasifica los números españoles según la especificación.
- Why this work is needed: la regla del 400, el historial y las pantallas dependen de clasificar bien cada número; un error aquí silencia a quien no debe.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: función pura con una tabla de casos cerrada.
- Indicative time: unos 15 minutos, estimado a partir de I0001/J001 (talla M, 28 minutos). Es una guía, no un límite.

## Scope and acceptance

- Impact map: código nuevo en `shared/src/commonMain`, que hoy no existe. Lo consumirán `MotorReglas` (J002), la tabla `evento_llamada` (J003) y el filtrado (I0003). La única prueba actual es el marcador `EntornoDePruebasTest`, que se borra al llegar pruebas reales.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `.isswf/project-setup.md` (la CI ya está observada en el PR #3, run 51576301378, y la vinculación del worktree en los despachos de I0001: quitar el pendiente, poner el estado al día y anotar el SHA-256 actual de `.isswf/verification.json`, cuyas huellas añadió I0001/J002 con la aprobación ya registrada; la línea de `.isswf/project-guards.json` añade "y en los `build.gradle.kts`"), `shared/src/commonMain` y `shared/src/commonTest`, paquete `io.github.iseoane.adiosllamadas`; borrar `EntornoDePruebasTest.kt`.
- Explicit exclusions: reglas, base de datos, formato para pantalla, Android y cualquier dependencia nueva.
- Design:
  - `NormalizadorTelefono.normalizar(entrada: String?): NumeroNormalizado`, sin estado; `NumeroNormalizado(nacional: String?, e164: String?, tipo: TipoNumero)`; `TipoNumero` con los valores de la tabla de la especificación.
  - Se quitan espacios (también los duros), guiones, puntos y paréntesis. Si no queda nada, `OCULTO`.
  - Número español de 9 dígitos reconocido: `nacional` son los 9 dígitos y `e164` es `+34` más esos dígitos.
  - `INTERNACIONAL`: `nacional` nulo y `e164` con `+` y el número completo, también si llegó con `00`.
  - `DESCONOCIDO` y `OCULTO`: `nacional` y `e164` nulos; el texto original lo conserva quien llama. Aquí entran los números cortos (`112`, `1004`), los de 9 dígitos fuera de la tabla (`5…`, `70…`), un `+34` con otra longitud, un `+` solo y todo lo que lleve letras.
  - Solo cuentan los dígitos ASCII. Un `34` sin `+` ni `00` solo se quita si hay 11 dígitos en total: `341234567` es un número de 9 dígitos y no pierde el 34.
  - Se comprueba primero lo específico (800, 900, 80x, 90x) y después el resto de 8 y 9.
- Acceptance criteria:
  1. Hay pruebas para cada fila de la tabla de tipos, con y sin prefijo internacional y con separadores.
  2. Las entradas nulas o vacías dan `OCULTO`; las que llevan letras dan `DESCONOCIDO`, sin excepciones.
  3. Los números de otros países dan `INTERNACIONAL` y conservan el número completo.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`
- Selected methods and required evidence: ningún método seleccionado.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: una tabla de casos cerrada fija el comportamiento; las pruebas se escriben a la vez que el código, como pide CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md` y `docs/02-fase1-especificacion.md` ("Normalización").

## Independent review

- Required: yes
- Mode: combinada. Las pruebas nuevas cubren los criterios con una tabla de casos; el revisor busca lo que la tabla no cubra. Riesgo principal: clasificar como 400 un número que no lo es, o al revés.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 07af8d2f6811ba8c0b19ddb7ca3e9f0389cfe1a6
- Referenced input paths: `CLAUDE.md` y `docs/02-fase1-especificacion.md` ("Normalización").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0002/plan.md`.
- Grounding or prior evidence:
  - Tabla y reglas: `docs/02-fase1-especificacion.md`, "Normalización (`NormalizadorTelefono`)".
  - `shared/build.gradle.kts`: objetivo Android con `withHostTest {}` y `kotlin-test` en `commonTest`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: None.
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
