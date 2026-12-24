# Job brief

## Identity and authorization

- Job ID and brief revision: I0002 / J003, r1.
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

- Observable outcome: El historial y los ajustes se guardan en el móvil con SQLDelight, detrás de repositorios de `shared`.
- Why this work is needed: es el esquema que se quedará en los móviles y que heredará la fase 2.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: define el esquema persistente que heredará la fase 2.
- Indicative time: unos 30 minutos: es lo que tardó I0001/J001 (talla M) según su despacho 22baf1f6. Es una guía, no un límite.

## Scope and acceptance

- Impact map: añade SQLDelight, corrutinas y serialización a `gradle/libs.versions.toml` y `shared/build.gradle.kts`. Usa `TipoNumero`, `Categoria` y `ResultadoRegla` de J001 y J002. Lo consumirán el filtrado (I0003) y las pantallas (I0004). La comprobación de permisos y la de cabeceras de I0001/J002 ya cubren las dependencias nuevas y los ficheros `.kt`.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `gradle/libs.versions.toml`, `shared/` (también `androidMain`, los `.sq` y el esquema de referencia para migraciones).
- Explicit exclusions: `androidApp`, pantallas, exportación, borrado del historial y tablas de la fase 2.
- Design:
  - Tablas `evento_llamada` y `ajustes` con las columnas, los tipos, los índices y los valores por defecto de la especificación.
  - Dependencias permitidas: SQLDelight (driver Android en `androidMain`; driver SQLite de JVM solo en pruebas), `kotlinx-coroutines`, `kotlinx-serialization-json` y `kotlinx-datetime` si hace falta. Nada más.
  - Enumerados `Direccion`, `ResultadoLlamada` y `ModoAplicado` con los valores de la especificación; `Modo400` para el ajuste.
  - `RepositorioLlamadas`: guardar un evento (devuelve su id), actualizar `timbre_ms` y `resultado` de un evento, historial reciente con límite, un evento por id, otras llamadas del mismo número y número de 400 desde un instante. Las lecturas para pantalla son `Flow`.
  - "Mismo número": por `numero_nacional` cuando existe y, si no, por `numero_original`; un número oculto nunca coincide con otro.
  - `RepositorioAjustes`: `modo_400` (por defecto `SILENCIAR`) y `avisar_desconocidos` (por defecto falso), como `Flow` y con lectura puntual. Un valor guardado desconocido equivale al valor por defecto.
  - El dispatcher de E/S se inyecta. Un motivo ilegible en la base no hace fallar la lectura del historial.
  - Fábrica del driver en `androidMain`; el nombre de la base es `adios-llamadas.db`. `verifyMigrations` activo y el esquema de la versión 1 guardado.
- Acceptance criteria:
  1. Las tablas, las columnas, los índices y los valores por defecto coinciden con la especificación.
  2. Los motivos se guardan y se leen como lista JSON sin pérdida, también con tildes y comillas.
  3. Las consultas dan el historial reciente, un evento, las llamadas del mismo número y los 400 de los últimos siete días.
  4. Las pruebas usan una base real en memoria y el esquema queda preparado para verificar migraciones.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`
  - La tarea de SQLDelight que verifica las migraciones pasa; indicar su nombre.
  - Prueba con el esquema real en memoria de cada consulta, índice y valor por defecto.
- Selected methods and required evidence: design principles: explicar en el registro qué estados inválidos impide el esquema y cómo podrá migrar la fase 2.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: define el esquema persistente y los contratos de los repositorios
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: el esquema lo fija la especificación; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Base de datos"), `docs/03-pantallas-fase1.md` y `docs/04-fase2-especificacion.md` (solo para no cerrarle puertas).

## Independent review

- Required: yes
- Mode: combinada. Las pruebas con base en memoria cubren los criterios. Riesgos: pérdida de datos al cambiar el esquema, límites de los siete días, mezcla de llamadas de números distintos y dependencias con permisos o licencias no compatibles.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): fbbec2c51b83f99cfcc8808b6b1fc7b46dd58e54
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md` ("Base de datos"), `docs/03-pantallas-fase1.md` y `docs/04-fase2-especificacion.md` (solo para no cerrarle puertas).
- Current plan path and revision, if applicable: `.isswf/initiatives/I0002/plan.md`.
- Grounding or prior evidence:
  - A001 de I0001/J001 comprobó que SQLDelight 2.4.1 genera código con `com.android.kotlin.multiplatform.library`.
  - Dependencias aprobadas: `docs/02-fase1-especificacion.md`, "Requisitos técnicos".
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0002`.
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
