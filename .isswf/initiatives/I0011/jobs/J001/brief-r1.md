# Job brief

## Identity and authorization

- Job ID and brief revision: I0011 / J001, r1.
- Source issue or request: propuestas 1 y 2 de `.isswf/retrospectives/fase-1.md`.
- Trusted authorization reference: plan de I0011, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Ok" (2026-12-25), a la propuesta que copia el plan en "Inicio".
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: coordinator inline: el coordinador escribe el guion porque ya midió con esta técnica en I0010; también se encarga de push, PR y CI.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: Una orden instala la versión de uso diario en el emulador, hace 30 llamadas 400 con la app parada y falla si alguna suena o tarda 500 ms o más.
- Why this work is needed: en I0003 ya sonaban 5 de 24 llamadas y nadie lo trató como fallo, porque no había un límite que lo dijera. Además, la guía prepara los casos de llamada del emulador con la versión lenta.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: un guion y los documentos que lo citan; una sola revisión.
- Indicative time: unknown: no hay trabajos S comparables hechos por el coordinador. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `filtrado/ServicioFiltrado.kt:28` escribe «Respuesta … en N ms», que es lo que lee el guion; `docs/pruebas-manuales.md`, «Preparación de las llamadas» (línea 51) y «Tiempo de respuesta»; `AGENTS.md`, «Comprobaciones»; `CLAUDE.md`, «Estructura» y «Comandos»; `README.md`, «Estructura». Ningún cambio en el código de la app.
- Quality inventory: lint, ninguna herramienta para guiones de shell (`shellcheck` no está instalado): `bash -n` y la revisión; pruebas, ejecutar el guion con un caso que pasa y otro que falla; compilación, `./gradlew build`; código muerto y lógica duplicada, la revisión.
- Included paths or behavior: `herramientas/probar-llamadas-400.sh`, `docs/pruebas-manuales.md`, `AGENTS.md`, `CLAUDE.md` y `README.md`.
- Explicit exclusions: cambios en la app, en Gradle o en la CI; dependencias; ejecutar el guion en un móvil; arrancar el emulador desde el guion.
- Design:
  - Guion de `bash` con cabecera SPDX. Usa `adb` de `ANDROID_HOME`. Exige un solo dispositivo y que sea un emulador, y lo comprueba antes de instalar.
  - Instala `release`, concede el rol y los permisos, y repite: `am kill`, llamada, 2 s, cancelar. Unas 30 llamadas, una cada 4 s aproximadamente.
  - Cuenta las respuestas en el registro de la app y mira en Telecom si alguna sonó de verdad. Falla también si faltan respuestas: una llamada que no llega a la app suena.
  - Límite: 500 ms, decidido por el autor; es el plazo de `FiltroLlamadas.PLAZO_LECTURAS`.
  - Opción `--sin-instalar` para medir lo que ya está instalado: hace falta para el control con la versión de depuración.
- Acceptance criteria:
  1. El guion hace por defecto 30 llamadas desde `400123456`, con el proceso parado antes de cada una y los avisos activos, sobre la variante `release` recién instalada.
  2. Termina con error si alguna llamada suena, si alguna respuesta tarda 500 ms o más o si falta la respuesta de alguna llamada, y dice cuál de las tres cosas ha pasado.
  3. Solo funciona con un emulador: con un móvil conectado se niega antes de instalar o cambiar nada.
  4. Se demuestra que pasa con la versión `release` en Android 17 y en Android 10, y que falla cuando una llamada suena.
  5. En la guía, los casos de llamada del emulador se preparan con `installRelease`, y se ha comprobado que las órdenes con `adb root` y `sqlite3` siguen valiendo con esa versión.
  6. `AGENTS.md` pide ejecutar el guion cuando cambian el filtrado, los avisos o el arranque de la app, y `CLAUDE.md` recoge la orden.
- Checks and expected evidence:
  - `bash -n herramientas/probar-llamadas-400.sh`.
  - El guion en `alm_api37` y en `alm_api29` con `release`: 30 llamadas, sale con 0.
  - Control: con el modo «Solo avisar», que deja sonar los 400, sale con error.
  - Control: con la versión de depuración, anotar el resultado (el fallo es intermitente).
  - Control: con un dispositivo que no es un emulador, se niega sin instalar (con un `adb` simulado).
  - En `release`: `adb root` y las órdenes `sqlite3` de la guía.
  - `./gradlew build`, una vez, sobre el candidato final.
- Selected methods and required evidence: verification principles: controles que hacen fallar el guion. isswf-writing: órdenes ejecutables y sin afirmar más de lo medido.
- Methodology considered:
  - isswf-writing: selected: cambia la guía, `AGENTS.md` y `CLAUDE.md`
  - isswf-interview: not selected: el autor lo decidió en Decisions 2026-12-25
  - researcher: not selected: la causa y la forma de medir vienen de I0010
  - planner: not selected: un solo trabajo pequeño
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: es una comprobación nueva: hace falta ver que falla cuando debe
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: trigger does not apply
  - isswf-e2e: not selected: el guion usa la interfaz de llamadas del emulador, sin herramienta de pruebas nueva
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: no se optimiza nada: el límite y la medida ya están decididos
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/pruebas-manuales.md` y `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/filtrado/ServicioFiltrado.kt`.

## Independent review

- Required: yes
- Mode: combinada. El revisor mira si el guion puede dar por buena una tanda en la que algo sonó, si puede tocar un móvil real y si los documentos se pueden seguir. Los tiempos dependen de la carga del equipo.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 932943b31f6b92b7d0b4582fb6876c4847371454
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/pruebas-manuales.md` y `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/filtrado/ServicioFiltrado.kt`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0011/plan.md`.
- Grounding or prior evidence:
  - Plan de I0010: causa y medidas del 24/12/2026.
  - `.isswf/retrospectives/fase-1.md`, propuestas 1 y 2.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `opus` / `low` (coordinator inline).
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0011`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
