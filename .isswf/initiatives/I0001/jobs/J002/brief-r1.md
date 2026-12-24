# Job brief

## Identity and authorization

- Job ID and brief revision: I0001 / J002, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0001, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: Cada pull request pasa en GitHub Actions por compilación, pruebas, ktlint, detekt y la comprobación de permisos.
- Why this work is needed: sin CI no se puede integrar ninguna iniciativa en `main`, y las reglas de `CLAUDE.md` (SPDX, permisos) dependen hoy de la memoria de quien revisa.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: configuración sin lógica de la app, comprobable con una ejecución de CI.
- Indicative time: unos 30 minutos: es lo que tardó I0001/J001 (talla M) según su despacho 22baf1f6. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `build.gradle.kts`, `androidApp/build.gradle.kts` y `shared/build.gradle.kts` reciben las comprobaciones; `gradle/libs.versions.toml` sus versiones; `gradle.properties` el paralelismo. Las consumen `./gradlew build` (única comprobación de `.isswf/verification.json`) y el workflow nuevo. Todo el código futuro pasa por aquí. La única prueba existente es `EntornoDePruebasTest`.
- Quality inventory: lint, Android Lint en `build` (0 errores, 3 avisos), falta ktlint; pruebas, `:shared:allTests`; compilación, `./gradlew build` (unos 30 s con caché); código muerto, falta detekt; lógica duplicada, detekt no la cubre bien y no se añade otra herramienta, queda para la revisión.
- Included paths or behavior: ficheros de Gradle de la raíz y de los módulos, `buildSrc/` o `build-logic/` si hace falta, `gradle/libs.versions.toml`, `gradle.properties`, `.editorconfig`, `config/detekt/`, `.github/workflows/ci.yml`, `.isswf/verification.json` (solo `derivedFrom`), `.isswf/project-setup.md` (huella y pendientes), la sección de comandos de `CLAUDE.md`, y los cambios de formato que pidan los linters.
- Explicit exclusions: lógica de la app, publicación, firma, F-Droid, Dependabot y cualquier workflow que no sea el de comprobación.
- Design:
  - Una sola puerta: las cuatro comprobaciones nuevas cuelgan de `check`, y así `./gradlew build` en local y la CI comprueban lo mismo.
  - ktlint: el plugin `org.jlleitschuh.gradle.ktlint` si funciona con Gradle 9.8.1, AGP 9.4.1 y los conjuntos de fuentes multiplataforma; si no, la CLI de ktlint con una tarea `JavaExec`. Los nombres en mayúscula de las funciones `@Composable` se permiten en `.editorconfig`.
  - detekt 1.23.8, la última estable, sin resolución de tipos; analiza `shared` y `androidApp`, también las pruebas. Se parte de la configuración por defecto y cada excepción lleva su motivo. No se usan versiones alfa ni ficheros `baseline`.
  - `comprobarPermisos`: lee como entrada el manifiesto combinado de cada variante (API de variantes de AGP, artefacto `MERGED_MANIFEST`), no una ruta fija, y falla con `INTERNET`, `READ_CALL_LOG` o `SYSTEM_ALERT_WINDOW`, también si están en `uses-permission-sdk-23`.
  - `comprobarCabeceras`: cada `.kt` y `.kts` del repositorio con seguimiento, incluidos los de la raíz, empieza por la línea SPDX de `CLAUDE.md`.
  - Las tareas propias declaran entradas y salidas, respetan la caché de configuración y dan un mensaje en castellano con el fichero y el motivo.
  - `org.gradle.parallel=true` para acortar la compilación, si no da problemas de memoria.
  - Workflow: `pull_request` hacia `main` y `push` a `main` con `paths-ignore: .isswf/initiatives/**`; `permissions: contents: read`; sin secretos; `concurrency` con `cancel-in-progress`; `timeout-minutes: 30`; `persist-credentials: false`; acciones fijadas por SHA con la versión en un comentario; instala con `sdkmanager` la plataforma y las build-tools del catálogo si faltan; al fallar, sube los informes.
  - `.isswf/verification.json`: `derivedFrom` recoge `.github/workflows/ci.yml` con su SHA-256, y `.isswf/project-setup.md` la nueva huella del fichero; el autor lo aprobó de antemano.
- Acceptance criteria:
  1. El workflow se ejecuta en los pull requests a `main` y falla si falla la compilación, una prueba, ktlint o detekt.
  2. Falla también si el manifiesto combinado declara `INTERNET`, `READ_CALL_LOG` o `SYSTEM_ALERT_WINDOW`.
  3. Un fichero Kotlin sin la cabecera SPDX hace fallar la comprobación.
  4. El workflow usa permisos de solo lectura y no necesita secretos.
  5. El autor recibe para aprobar la propuesta de `.isswf/verification.json`, `.isswf/project-guards.json` y `.isswf/visual-surfaces.json`.
- Checks and expected evidence:
  - `./gradlew build`
  - `./gradlew check`
  - Controles negativos, cada uno sobre el cambio desechable y sin commit, con la tarea concreta y su mensaje de error: prueba rota, falta de estilo, función privada sin usar, cabecera ausente en un `.kt` y en un `.kts`, y cada uno de los tres permisos. Después, árbol limpio.
  - Tiempo de `build` antes y después, con y sin caché.
  - La ejecución real en GitHub la comprueba el coordinador en el pull request de la iniciativa.
- Selected methods and required evidence: `isswf-security`, limitado al workflow: indicar para cada riesgo (token, secretos, acciones de terceros, inyección en `run`, `pull_request_target`) la línea que lo resuelve.
- Methodology considered:
  - isswf-writing: not selected: solo cambian comandos de una sección existente
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: son reglas de compilación; se demuestran con controles negativos
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: la CI ejecuta código de pull requests de terceros en un repositorio público: revisar permisos del token, secretos, acciones fijadas y expresiones no confiables en `run`
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `.isswf/verification.json` y `.isswf/initiatives/I0001/jobs/J001/A001.md`.

## Independent review

- Required: yes
- Mode: combinada. Las pruebas no cubren los criterios; los cubren los controles negativos. Riesgos: una comprobación que pasa sin mirar nada, exclusiones demasiado amplias, permisos del token y acciones sin fijar. El revisor nombra las marcas `gate-tamper:workflow` y `gate-tamper:quality`, porque el trabajo toca esas rutas a propósito.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): ff250224ef2e5ac113f469b742ee8ff89b337e0c
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `.isswf/verification.json` y `.isswf/initiatives/I0001/jobs/J001/A001.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0001/plan.md`.
- Grounding or prior evidence:
  - `build.gradle.kts`, `androidApp/build.gradle.kts` y `shared/build.gradle.kts`: hoy solo aplican los plugins de Kotlin y Android.
  - A001 de J001 comprobó en una prueba desechable que detekt 1.23.8 y ktlint 1.8.0 analizan código de Kotlin 2.5.0.
  - Versiones leídas el 2026-12-24 en GitHub: actions/checkout v7.0.1 `3d3c42e5aac5ba805825da76410c181273ba90b1`; actions/setup-java v6.3.0 `d1374f8ac74474200d16ef8ecee22c7ae7a51880`; actions/upload-artifact v7.0.2 `cf430e030ddbb5b0abf93d22962f4752f3646cd9`. `gradle/actions` no se usa: su licencia no es estándar, y `setup-java` ya ofrece caché de Gradle.
  - Última versión del plugin de ktlint en el portal de Gradle el 2026-12-24: 15.0.1.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0001` (38738f4).
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0001`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
