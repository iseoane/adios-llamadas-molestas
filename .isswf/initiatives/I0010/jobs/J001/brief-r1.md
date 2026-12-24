# Job brief

## Identity and authorization

- Job ID and brief revision: I0010 / J001, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0010, `## Decisions`, 2026-12-24 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Si y una vez arreglado todo la retro" (2026-12-24), en respuesta a si se encargaba investigar el 400 que suena.
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: coordinator inline: el coordinador hace el cambio, porque ya midió la causa y el arreglo son pocas líneas; también push, PR y CI. La revisión es independiente.
- Profile path and applicable skills: `.agents/skills/isswf-coordinator/SKILL.md` de isSWF, con las reglas de `.agents/roles/worker.md`.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La versión que se instala en el móvil responde a los 400 antes de que venza el plazo.
- Why this work is needed: la guía pide instalar en el móvil la compilación de depuración, con la que un 400 puede sonar si la app no estaba en marcha.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: un ajuste de compilación y los documentos que dicen cómo instalar la app.
- Indicative time: unknown: no hay trabajos S comparables hechos por el coordinador. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp/build.gradle.kts:14` (bloque `android`, sin `buildTypes`): la variante `release` existe, pero sin firma, así que no hay tarea `installRelease`. `comprobarPermisos` (`androidApp/build.gradle.kts:117`) ya cubre todas las variantes. La CI ejecuta `./gradlew build`, que ya compila `release`. Consumidores de la orden de instalar: `README.md:74`, `CLAUDE.md:64`, `PROMPT-INICIAL.md:28` y `docs/pruebas-manuales.md:274`.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`, que ya compila y analiza la variante `release`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `androidApp/build.gradle.kts`, `README.md`, `CLAUDE.md`, `PROMPT-INICIAL.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: cambios en el filtrado, el plazo o la base; publicar versiones; claves propias de publicación; reducir u ofuscar el código; dependencias nuevas.
- Design:
  - `release` usa la configuración de firma `debug`, la que Android crea en cada equipo. Un comentario dice que no vale para publicar.
  - En el emulador se sigue usando `installDebug`; en un móvil, `installRelease`.
  - La guía explica en lenguaje llano por qué, y que se puede instalar encima de la otra sin perder el historial.
  - La nota sobre las llamadas seguidas deja de decir que la causa no está demostrada: cuenta lo medido, con qué versión y que falta un móvil real.
- Acceptance criteria:
  1. `./gradlew :androidApp:installRelease` instala una versión no depurable, sin claves en el repositorio, también encima de la de depuración y sin perder las llamadas guardadas.
  2. Con esa versión, el proceso en frío, los avisos activos y un 400 cada 4 segundos, ninguna de al menos 24 llamadas suena en el emulador de Android 17, y todas se responden en menos de 1 segundo.
  3. En Android 10 se comprueba lo mismo con al menos 10 llamadas.
  4. La guía de pruebas, el `README.md` y `CLAUDE.md` dicen qué versión instalar en cada caso y por qué, y la guía cuenta la causa medida y sus límites.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final.
  - `./gradlew :androidApp:installRelease` en `alm_api37`, encima de la de depuración y con llamadas guardadas; `dumpsys package` sin `DEBUGGABLE`.
  - `alm_api37`, `am kill` antes de cada llamada, avisos activos y un 400 cada 4 segundos: al menos 24 llamadas; contar `PERMITIR` y el máximo de «Respuesta … en N ms».
  - Control: la misma tanda con la compilación de depuración reproduce el fallo.
  - `alm_api29`: al menos 10 llamadas iguales con `release`.
- Selected methods and required evidence: isswf-debug: reproducción y comprobación que distingue la causa, en Decisions del plan. verification principles: tanda con y sin el arreglo. isswf-writing: pasos ejecutables para el autor.
- Methodology considered:
  - isswf-writing: selected: cambia la guía, el `README.md` y `CLAUDE.md`
  - isswf-interview: not selected: el autor pidió el arreglo en Decisions 2026-12-24
  - researcher: not selected: la causa ya está medida
  - planner: not selected: un solo trabajo pequeño
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: un fallo intermitente: hace falta reproducirlo y un control
  - isswf-debug: selected: la causa no estaba demostrada
  - isswf-tdd: not selected: el defecto está en la compilación y en el tiempo, y no hay una prueba barata que lo reproduzca
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: la medición comparada la cubren isswf-debug y verification principles
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `androidApp/build.gradle.kts`, `docs/pruebas-manuales.md` y `README.md`.

## Independent review

- Required: yes
- Mode: combinada. El revisor mira si el arreglo ataca la causa medida, si la firma expone algo y si los documentos se pueden seguir y no afirman de más. Las pruebas automáticas no cubren el tiempo de respuesta en frío: depende del equipo.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): b5d327685a18da7be82e2b6385ca622926d5d2d0
- Referenced input paths: `CLAUDE.md`, `androidApp/build.gradle.kts`, `docs/pruebas-manuales.md` y `README.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0010/plan.md`.
- Grounding or prior evidence:
  - `FiltroLlamadas.kt`: plazo de 500 ms para leer agenda y modo; sin modo, el 400 suena.
  - I0003/J003, V001 F1 y A002: 5 de 24 sonaron en frío, sin causa demostrada.
  - Decisions de este plan: mediciones del 24/12/2026.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. El coordinador también escribe el registro del intento.

## Execution and checkpoints

- Requested model and effort: el de la sesión del coordinador.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0010`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un reviewer por ronda y ningún worker. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
