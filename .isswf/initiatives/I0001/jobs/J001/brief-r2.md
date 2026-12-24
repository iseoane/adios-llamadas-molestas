# Job brief

## Identity and authorization

- Job ID and brief revision: I0001 / J001, r2. Cambia respecto a r1: fija la base, corrige la selección de revisión y admite `.gitattributes`. No cambia el objetivo ni los criterios.
- Source issue or request: el autor pidió el 2026-12-24 "¿preparas el proyecto y sus iniciativas?"; hito 1 de `PROMPT-INICIAL.md`.
- Trusted authorization reference: plan de I0001, `## Decisions`, 2026-12-24 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; el push, el PR y la integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" (Decisions 2026-12-24, "Confirmación").
- Network: autorizada solo para leer documentación oficial y descargar lo que pide la compilación: distribución de Gradle (services.gradle.org), Google Maven, Maven Central y el portal de plugins de Gradle. No se instala nada más en el equipo ni se cambia la configuración global.
- Gradle wrapper: Gradle no está instalado. Se autoriza descargar la distribución oficial a un directorio temporal nuevo, fuera del repositorio, comprobar su SHA-256 publicado, generar el wrapper con ella y fijar `distributionSha256Sum`.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, con índice vacío porque aún no hay código.

## Objective

- Observable outcome: el proyecto Kotlin Multiplatform compila desde un clon limpio y la app se abre en el emulador con su nombre y su icono.
- Why this work is needed: todos los demás trabajos parten de esta estructura.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: crea la estructura de compilación de la que depende todo lo demás y elige versiones compatibles entre sí.
- Indicative time: unknown; el proyecto no tiene trabajos terminados.

## Scope and acceptance

- Impact map: no hay código ni consumidores en la base. Condicionan el trabajo `docs/02-fase1-especificacion.md` ("Identidad de la app" y "Requisitos técnicos"), `CLAUDE.md` ("Estructura", "Código abierto" y "Comandos"), `README.md` ("Compilar") y `recursos/icono/README.md` ("Cómo se usa en la app"). Todos los trabajos posteriores consumen los módulos, el catálogo de versiones y el tema de compilación que se creen aquí.
- Quality inventory: lint, ninguno (ktlint aprobado, se configura en J002); pruebas, ninguna (este trabajo añade la primera de `shared`); compilación, ninguna (este trabajo la crea); código muerto y lógica duplicada, sin herramienta (detekt aprobado, se configura en J002).
- Included paths or behavior: `.gitattributes` (finales de línea de `gradlew.bat`), `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/`, `gradlew`, `gradlew.bat`, `.gitignore`, `shared/`, `androidApp/`, y las secciones de comandos de `CLAUDE.md` y `README.md`.
- Explicit exclusions: normalización, reglas, base de datos, filtrado de llamadas, permisos, pantallas definitivas, CI, ktlint, detekt, iOS y backend.
- Acceptance criteria:
  1. `./gradlew build` termina sin errores desde un clon limpio y ejecuta al menos una prueba de `shared`.
  2. La app se instala en el emulador, se abre y muestra su nombre y su icono; el lanzador la llama "Adiós Llamadas".
  3. Identidad, SDK y herramientas cumplen las tablas de la especificación de la fase 1, con las versiones en `libs.versions.toml`.
  4. El manifiesto combinado no declara `INTERNET`, y la copia de seguridad y la transferencia entre dispositivos excluyen los datos de la app, en Android 10 y 11 y desde Android 12.
  5. `.gitignore` excluye secretos, `local.properties`, almacenes de claves y resultados de compilación, sin dejar fuera el wrapper de Gradle.
  6. `CLAUDE.md` y `README.md` citan los comandos reales, incluido el de las pruebas de `shared`.
- Checks and expected evidence:
  - `./gradlew build`
  - `./gradlew :androidApp:installDebug` (con el emulador en marcha; adjuntar una captura de la app y otra del lanzador)
  - Lectura del manifiesto combinado de `androidApp`, con su ruta y los permisos encontrados.
  - Compatibilidad de versiones: antes de fijar el catálogo, una prueba desechable y sin commit demuestra que la versión estable de SQLDelight genera código en `shared` con `com.android.kotlin.multiplatform.library`, y que hay versiones estables de ktlint y detekt para el Kotlin elegido. Si algo no encaja, se devuelve la evidencia al coordinador. SQLDelight, ktlint y detekt no se añaden en este trabajo.
- Selected methods and required evidence: ningún método seleccionado.
- Methodology considered:
  - isswf-writing: not selected: solo se corrigen comandos en documentos existentes
  - isswf-interview: not selected: la especificación fija identidad, versiones y estructura, y las dudas se resolvieron en Decisions 2026-12-24
  - researcher: not selected: las versiones vigentes se consultan en la documentación oficial durante el propio trabajo
  - planner: not selected: las iniciativas I0001 a I0004 ya dividen la fase
  - design principles: not selected: la estructura de módulos viene dada por la especificación
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: es configuración de compilación, sin comportamiento que dirigir con pruebas
  - isswf-e2e: not selected: todavía no hay ningún recorrido de usuario
  - isswf-security: not selected: la app no recibe datos ni permisos en este trabajo; J002 comprueba el manifiesto
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: se decide al preparar la revisión, según el tamaño del diff
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md` y `recursos/icono/README.md`.

## Independent review

- Required: yes
- Criteria: Standards (`CLAUDE.md`: castellano, SPDX, licencias, sin dependencias propietarias de Google) y Spec (los seis criterios).
- Mode: combinada. Las pruebas no cubren los criterios porque es configuración de compilación; riesgos concretos: que los datos salgan por copia o transferencia, permisos añadidos por dependencias, secretos sin excluir, licencias y versiones incompatibles. Se detiene con los seis criterios evaluados.
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 9aade06e892c3193d1307274fb875d6142ec24ee
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `recursos/icono/README.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0001/plan.md`.
- Grounding or prior evidence:
  - El plugin oficial para el módulo compartido es `com.android.kotlin.multiplatform.library`; `com.android.library` con KMP está obsoleto (https://developer.android.com/kotlin/multiplatform/plugin, leído el 2026-12-24). Por eso el comando `:shared:testDebugUnitTest` de `CLAUDE.md` puede no existir.
  - La copia automática está activa por defecto, y desde Android 12 `allowBackup="false"` no evita por sí solo la transferencia entre dispositivos en algunos fabricantes (https://developer.android.com/guide/topics/data/autobackup, leído el 2026-12-24).
- Pending decisions: None.
- Context gaps, when relevant: ninguna. Entorno comprobado el 2026-12-24: Java 21 (Temurin, con `mise`), `ANDROID_HOME` definido en la configuración global de `mise`, plataforma `android-37.2`, build-tools 37.0.0, y los emuladores `alm_api29` y `alm_api37`. Si la shell no carga `mise`, usar `mise exec -- ./gradlew …`. `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`.
- Machine limits: el equipo tiene unos 5 GB de memoria libres. Un solo emulador a la vez, sin ventana (`-no-window -no-audio -no-boot-anim`), heap de Gradle acotado, y emulador y daemons propios parados antes de devolver el trabajo.

## Dependencies and ownership

- Dependencies: None; el entorno de Android ya está instalado.
- Unblock condition for each dependency: `java -version` da 17 o posterior, y `adb`, el SDK y una imagen de emulador responden.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Effective model and effort, when known: se anota al despachar.
- Checkpoint cadence or stopping point: un commit al compilar y otro al abrirse la app en el emulador.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0001`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 ciclos de corrección como máximo; un worker y un reviewer por ronda; sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: el inicio de I0001 cubre integrar en `main` con CI en verde; el de J001 por sí solo, no.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
