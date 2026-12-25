# Job brief

## Identity and authorization

- Job ID and brief revision: I0012 / J001, r2. Cambia el filtro: lee la copia en el hilo que decide y sin plazo, por la primera medida (Decisions 2026-12-25). Los criterios no cambian.
- Source issue or request: hallazgo de I0011, `docs/pruebas-manuales.md`, «Tiempo de respuesta».
- Trusted authorization reference: plan de I0012, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Ok" (2026-12-25), a la propuesta que copia el plan en "Inicio".
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: coordinator inline: el coordinador escribe el cambio porque ya midió la causa y el arreglo en I0010 e I0011; también se encarga de push, PR y CI.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El modo elegido para los 400 se conoce a tiempo aunque la base tarde o falle.
- Why this work is needed: con el equipo cargado, abrir la base tarda más que el plazo de 500 ms y el 400 suena: 4 de 60 en Android 17 y 1 de 30 en Android 10 (I0011).
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: un riesgo acotado, el de los tiempos y el dato en dos sitios, con cambios en `shared`, `androidApp` y la especificación.
- Indicative time: unknown: no hay trabajos M comparables hechos por el coordinador. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared/…/datos/RepositorioAjustes.kt` (`leerModo400`, `guardarModo400`) y su constructor, que usan `Dependencias.kt`, `RepositorioAjustesTest` y `ModeloAjustesTest`; `FiltroLlamadas` recibe además `leerCopiaModo`, y con ella sus pruebas; `ModeloAjustes` guarda con `guardarModo400`; `ActividadPrincipal.onCreate`; `docs/02-fase1-especificacion.md` (tabla `ajustes`, pasos 3 y 5 del filtrado); `docs/pruebas-manuales.md` («Elegir el modo», «Avisos», «Tiempo de respuesta», «Ajustes», «Base que falla»); `README.md`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y `connectedDebugAndroidTest`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, la revisión.
- Included paths or behavior: los ficheros de la línea anterior, la copia nueva en `shared` y sus pruebas.
- Explicit exclusions: cambiar la duración del plazo, el motor de reglas o la lectura de la agenda; `avisar_desconocidos`; la fase 2; dependencias nuevas; permisos.
- Design:
  - `CopiaModo400` en `shared`: leer, guardar y borrar. En Android, un fichero de texto de la app con el nombre del modo, escrito aparte y renombrado. Lo que no se entiende es «no se sabe».
  - `RepositorioAjustes` lleva la copia dentro, para que nadie guarde el modo sin pasar por ella, y no abre la base hasta que la necesita.
  - El filtro lee la copia en el hilo que decide, que no es el principal, y sin plazo: es un fichero diminuto y otro hilo puede tardar cientos de milisegundos en arrancar. Si no hay copia, base con el plazo de siempre, y rellenar. Guardar: borrar la copia, guardar en la base, escribir la copia. Si falla la base, se repone la copia anterior. Guardar y rellenar comparten turno.
  - Al abrir la app se iguala la copia con la base, en segundo plano.
  - Un fallo al escribir la copia no impide guardar: queda sin copia y se lee la base, como hasta ahora.
- Acceptance criteria:
  1. Con la copia guardada, el filtro decide con el modo elegido sin abrir ni esperar a la base, también si la base falla o no responde.
  2. Si la copia falta o no se entiende, el modo sale de la base, no de un valor supuesto, y la copia se rellena. Quien actualiza con «Colgarlas» o «Solo avisarme» conserva su modo desde la primera llamada.
  3. Un cambio de modo vale desde la llamada siguiente. Ningún fallo al guardar, ni un corte a mitad, deja en la copia un modo distinto del de la base.
  4. Sin carga añadida, `herramientas/probar-llamadas-400.sh` pasa en Android 17 y en Android 10.
  5. Con el equipo muy cargado, en Android 17 y en Android 10, no suena ninguna de al menos 60 llamadas y todas se responden en menos de 1000 ms, medido en tandas alternas con la versión actual de `main`.
  6. La especificación, la guía de pruebas y el `README.md` dicen lo que hace la app ahora, también con la base estropeada, y la guía explica cómo cambiar el modo en las pruebas con `sqlite3`.
- Checks and expected evidence:
  - Pruebas de `shared`: copia presente con la base rota; copia ausente e ilegible; base rota sin copia; fallo en cada paso del guardado; relleno a la vez que un cambio; copia distinta de la base al abrir.
  - `./gradlew build`, una vez, sobre el candidato final.
  - `ModeloAjustesTest` en un emulador.
  - Emulador: actualizar desde el APK de `main` con `RECHAZAR` y con `AVISAR` guardados; primera llamada tras una instalación limpia; base rota con copia.
  - El guion en `alm_api37` y `alm_api29` sin carga añadida.
  - Con carga: tandas alternas del APK de `main` y del candidato, 60 llamadas de cada uno por emulador, anotando versión, carga, sonadas y tiempos.
- Selected methods and required evidence: verification principles: tandas alternas con la versión de `main` como control. isswf-writing: la guía dice solo lo medido.
- Methodology considered:
  - isswf-writing: selected: cambian la especificación, la guía y el `README.md`
  - isswf-interview: not selected: el autor lo decidió en Decisions 2026-12-25
  - researcher: not selected: la causa ya está medida
  - planner: not selected: un solo trabajo
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: un fallo intermitente: hace falta un control con la versión que falla
  - isswf-debug: not selected: la causa se midió en I0010 e I0011
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: la copia vive en la carpeta privada de la app, como la base, y ya está excluida de las copias de seguridad
  - isswf-performance: not selected: el límite y la medida están decididos; el control lo cubre verification principles
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/02-fase1-especificacion.md`, `docs/pruebas-manuales.md`, `RepositorioAjustes.kt`, `FiltroLlamadas.kt` y `Dependencias.kt`.

## Independent review

- Required: yes
- Mode: combinada. El revisor mira si alguna secuencia deja la copia distinta de la base, si la lectura de la copia puede acabar abriendo la base, si se silencia a quien eligió otra cosa y si las medidas permiten decir que está arreglado.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): cd99daa6b73ecc8b1582a401c030e90ac58d6543
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/02-fase1-especificacion.md`, `docs/pruebas-manuales.md`, `RepositorioAjustes.kt`, `FiltroLlamadas.kt` y `Dependencias.kt`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0012/plan.md`.
- Grounding or prior evidence:
  - Plan de I0010: con el modo en un fichero pequeño, 0 de 24 sonaron con una copia experimental.
  - Plan de I0011 y guía, «Tiempo de respuesta»: medidas de `release` con y sin carga.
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
- Delivery destination: rama del trabajo hacia `initiative/I0012`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
