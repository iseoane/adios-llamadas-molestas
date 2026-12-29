# Job brief

## Identity and authorization

- Job ID and brief revision: I0005 / J002, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0005, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La base de datos admite respuestas, números silenciados y duración sin perder el historial de la fase 1.
- Why this work is needed: todos los trabajos de la fase 2 guardan o leen estos datos, y quien actualiza no puede perder su historial.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: primera migración de datos reales del usuario.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared/src/commonMain/sqldelight/io/github/iseoane/adiosllamadas/datos/EventoLlamada.sq:12` (tabla) y sus consultas `SELECT *`, que entran por posición en `RepositorioLlamadas.kt:80` (`aEvento`); `CrearBaseDatos.kt:15` (adaptadores); `EventoLlamada.kt:7` (`Direccion`) y `EventoLlamada.kt:32` (`DatosEvento`), que construyen `DecisionFiltrado.kt`, `DatosDePrueba.kt`, `DatosDePantalla.kt` y las pruebas de `shared`; `ContextoRegla.kt:5`, con su implementación vacía en `DecisionFiltrado.kt:36` y en `MotorReglasTest`; `RepositorioAjustes.kt` (ajuste nuevo); `EsquemaTest.kt`; `shared/build.gradle.kts:55` (`verifyMigrations` y el esquema `1.db`).
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (migración `1.sqm`, tablas, esquema `2.db`, `Plazos`, `ContextoRegla` y su implementación, tipos y repositorios que hagan falta) y sus pruebas; `docs/04-fase2-especificacion.md` si algo se precisa; `docs/pruebas-manuales.md` (cómo comprobar la actualización).
- Explicit exclusions: medir la duración (J003), silenciar números (I0006), validar respuestas y pantallas (I0007), reglas nuevas y su uso en el filtrado (I0008). El filtro de llamadas no pasa a leer el historial en este trabajo.
- Design:
  - Tablas, columnas, tipos y valores: los de «Base de datos» de la especificación, incluidos `SALIENTE` y `resultado_saliente`, que no dependen de cómo se detecten las llamadas devueltas.
  - La base nueva creada desde cero y la migrada desde la versión 1 acaban con el mismo esquema; lo comprueba `verifyMigrations` y una prueba.
  - `evento_id` es único en `etiqueta_usuario`. Índice por `numero_nacional` donde se consulte por número.
  - `colaborar` no se guarda: sin valor vale falso, como los demás ajustes. Solo se lee; nada lo activa en esta fase.
  - `Plazos` es un único objeto con los valores de la especificación; ninguna otra constante los repite.
  - `ContextoRegla` tiene la forma de la especificación. Su implementación lee SQLDelight y recibe el reloj (`Clock`) por el constructor. `respuestaPara` devuelve la más reciente del número.
  - No se añaden operaciones ni columnas al modelo que nadie vaya a usar en la fase 2.
- Acceptance criteria:
  1. La migración `1.sqm` conserva todos los eventos y ajustes de una base de la fase 1, comprobado con una prueba que parte del esquema 1 con datos.
  2. Las tablas y columnas coinciden con la especificación de la fase 2; `colaborar` queda en falso.
  3. `Plazos` reúne todos los plazos y `ContextoRegla` lee el historial con un reloj inyectado, sin ver llamadas anteriores al límite pedido y con la respuesta más reciente de cada número.
  4. Al actualizar en el emulador desde el APK de `main` con llamadas y ajustes guardados, el historial y los ajustes siguen ahí, y la primera llamada 400 tras actualizar no suena.
  5. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Emulador `alm_api37`, y `alm_api29` para la actualización: instalar el APK `release` de la fase 1 (compilado en la carpeta de `main`, `~/Work/adios-llamadas-molestas-fase-1/androidApp/build/outputs/apk/release/androidApp-release.apk`; solo se lee, no se cambia nada en esa carpeta), generar llamadas y cambiar un ajuste, actualizar con `adb install -r` y comparar las filas antes y después
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: execution principles: qué pasa si la migración se corta a mitad (la transacción de SQLite) y si la app se abre dos veces. verification principles: la prueba de la migración falla si se quita una columna o se pierde una fila (control negativo anotado). isswf-security no seleccionada.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: cambia el modelo de datos y el contrato de las reglas
  - execution principles: selected: es una migración de datos reales
  - verification principles: selected: la prueba tiene que detectar una pérdida de datos
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Plazos", "Contexto de las reglas" y "Base de datos"), `docs/02-fase1-especificacion.md` ("Base de datos"), `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: perder o alterar datos al migrar, columnas leídas en otro orden, un esquema nuevo distinto del migrado y tipos que la especificación no pide.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): da4d5e9b5fecba88e0df09e6e082a0e800565399
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Plazos", "Contexto de las reglas" y "Base de datos"), `docs/02-fase1-especificacion.md` ("Base de datos"), `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0005/plan.md`.
- Grounding or prior evidence:
  - El fichero `.sq` ya avisa de que los enumerados no llevan `CHECK` porque la fase 2 añade valores (`EventoLlamada.sq:8`).
  - `crearDriver` crea el driver con el esquema de la app: comprobar que aplica la migración al abrir (`shared/src/androidMain/kotlin/io/github/iseoane/adiosllamadas/datos/CrearDriver.kt`).
  - El modo de los 400 se lee de un fichero, sin esperar a la base (I0012): la migración no debe retrasar la primera respuesta.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0005`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
