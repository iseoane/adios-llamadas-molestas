# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J002, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0009, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La app sigue el tema claro u oscuro del sistema.
- Why this work is needed: quien usa el móvil en oscuro recibe hoy una app blanca, y a muchas personas mayores les deslumbra.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: añade una columna de colores a los tokens existentes.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/tema/Tema.kt`, `ActividadPrincipal.kt` (barras del sistema), `res/values/themes.xml` y `res/values-night/`, avisos si usan color, y las pruebas de pantalla.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: El esquema oscuro con la columna de la paleta, las barras del sistema y la pantalla de arranque, y una prueba que calcula el contraste. `docs/03-pantallas-fase1.md` si cambia algún color.
- Explicit exclusions: Un ajuste para elegir tema dentro de la app; color dinámico; cambiar los colores del tema claro; rediseñar pantallas.
- Design:
  - `TemaAdiosLlamadas` elige el esquema con `isSystemInDarkTheme()`. Los componentes no preguntan en qué tema están.
  - Cada color de Material que un componente use sin recibirlo (superficies de diálogos, listas e interruptores incluidas) sale de un token en los dos temas.
  - Ningún color literal fuera de `Tema.kt` y de los recursos de arranque. Los iconos y dibujos se ven en los dos temas.
  - Una prueba calcula el contraste de cada pareja de texto y fondo que usa la app, en los dos temas: 6,3:1 o más en los textos y 3:1 en los bordes de botones. Si una pareja no llega, se dice y se propone el color: no se cambia la paleta sin decirlo.
  - Al cambiar de tema con la app abierta se conserva la pantalla y lo que se estaba haciendo.
  - El PDF de llamadas (`exportacion/Pdf.kt`) sale siempre con los colores claros, también con el móvil en oscuro: es para leer e imprimir.
- Acceptance criteria:
  1. Las pantallas usan la paleta oscura sin colores literales ni color dinámico.
  2. Los textos y los bordes cumplen el contraste indicado en la paleta.
  3. Al abrir la app en oscuro no hay un destello blanco, y la hora y los iconos de la barra de estado se leen en los dos temas.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, en oscuro
  - Búsqueda de colores literales fuera de `Tema.kt`
  - Capturas de 360 px de todas las pantallas en oscuro, y de las que tienen avisos o diálogos en los dos temas
  - Arranque en oscuro en `alm_api29` y `alm_api37`: capturas seguidas del primer segundo
- Selected methods and required evidence: verification principles: el contraste se calcula, no se estima; se recorren todas las pantallas, también las confirmaciones, los fallos y las listas vacías.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: los tokens ya existen y no cambia ningún contrato
  - execution principles: not selected: no hay operaciones que se repitan
  - verification principles: selected: hay que recorrer todas las pantallas y medir el contraste
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Tema claro y oscuro"), `docs/03-pantallas-fase1.md` ("Paleta").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: un color de Material sin token, un icono que desaparece en oscuro, contraste insuficiente en avisos y estados poco vistos.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): cc38cbf238288625dcebf3799a6c62622e3e85f0
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Tema claro y oscuro"), `docs/03-pantallas-fase1.md` ("Paleta").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - Los tokens están en `Tema.kt` con los nombres de la paleta; falta la columna oscura.
  - La paleta declara 6,3:1 en textos y 3:1 en bordes.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0009`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0009`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
