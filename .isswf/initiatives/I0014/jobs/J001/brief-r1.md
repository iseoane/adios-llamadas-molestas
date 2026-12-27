# Job brief

## Identity and authorization

- Job ID and brief revision: I0014 / J001, r1.
- Source issue or request: propuestas de `.isswf/retrospectives/fase-2.md`.
- Trusted authorization reference: plan de I0014, `## Decisions`, 2026-12-27 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "Apruebo las mejoras" (2026-12-27).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: lo que manda en los textos se dice una vez, una orden encuentra en los documentos los textos retirados de la app y los guiones llevan la cabecera de licencia comprobada.
- Why this work is needed: en la fase 2, seis hallazgos y uno de los dos fallos que pasaron la revisión fueron documentos con textos antiguos, y dos trabajos entregaron guiones sin cabecera (hallazgos 2 y 12 de la retrospectiva).
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una tarea de Gradle, un guion pequeño y las frases de los documentos que dicen qué manda.
- Indicative time: unknown: no hay trabajos parecidos medidos en este proyecto. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `build.gradle.kts:40-97` (`ComprobarCabeceras` y la lista de `git ls-files`); `docs/03-pantallas-fase1.md:17`, `docs/04-fase2-especificacion.md:7` y `docs/lienzo/README.md:3,5,7`, que repiten qué manda; otras menciones del lienzo en `docs/01-diseno-general.md:440`, `docs/03-pantallas-fase1.md:62,113,195,206,249` y `docs/04-fase2-especificacion.md:29,291,306`; `CLAUDE.md:65` (descripción de la orden) y su apartado «Documentación»; `AGENTS.md`, tabla «Comprobaciones». Hay más de 50 `.sh` y `.py` con seguimiento, casi todos en `.isswf/`, y todos tienen hoy la cabecera.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `build.gradle.kts`, un guion nuevo en `herramientas/`, `CLAUDE.md`, `AGENTS.md`, `docs/01` a `docs/04` y `docs/lienzo/README.md`.
- Explicit exclusions: el código y los textos de la app, los ficheros `.dc.html` del lienzo, `.github/workflows/`, `README.md`, dependencias nuevas y el guion de pruebas de pantalla (J002).
- Design:
  - Qué manda: `androidApp/src/main/res/values/strings.xml` tiene el texto exacto; `docs/03-pantallas-fase1.md` dice qué lleva cada pantalla, en qué orden y en qué caso sale cada texto. Si se contradicen, es un fallo que se corrige. Se dice en `docs/03` y los demás documentos lo enlazan en una frase, sin copiar excepciones.
  - El lienzo es histórico: `docs/lienzo/README.md` lo dice al principio. Lo que siga vigente y solo esté allí pasa a `docs/03` o a la especificación, sin duplicar lo que ya está. El diseño de `BienvenidaColaborar.dc.html` sigue siendo el punto de partida de la fase 3, no una norma.
  - Guion `herramientas/buscar-textos-retirados.sh <versión>`: compara `strings.xml` de esa versión de Git con el del directorio de trabajo, toma los textos que ya no existen con ese valor en ninguna cadena (también en `plurals` y `string-array`) y los busca en `docs/` y `README.md`, menos `docs/lienzo/`. Escribe `fichero:línea: texto`. Sale con 0 si no hay ninguno, 1 si los hay y 2 si no ha podido comprobar. Puede apoyarse en `python3`, sin nada que instalar.
  - Los textos con `%1$s` se buscan con cualquier valor en ese hueco. Un texto de una o dos palabras corrientes solo cuenta si va entre comillas, para no llenar la salida de falsas alarmas. Los documentos pueden nombrar a propósito un texto antiguo: la salida es una lista que se revisa, y `AGENTS.md` lo dice.
  - El guion se lanza a mano cuando cambia `strings.xml`: no entra en `./gradlew build`, porque necesita saber con qué versión comparar.
  - `comprobarCabeceras` incluye `*.sh` y `*.py`, con `# SPDX-License-Identifier: GPL-3.0-or-later` en la primera línea, o en la segunda si la primera es la del intérprete (`#!`). Para el resto de ficheros no cambia nada.
- Acceptance criteria:
  1. Solo `docs/03-pantallas-fase1.md` explica qué manda en los textos; `docs/04`, el lienzo y `CLAUDE.md` lo enlazan o lo nombran sin repetir excepciones.
  2. Nada que solo estuviera en el lienzo y siga vigente en la app se pierde. El intento anota qué se ha movido y adónde, o por qué no hacía falta.
  3. Con la versión anterior al rediseño del detalle (la que precede a `13176c4`) y los documentos tal como quedaron en ese cambio, el guion encuentra en `docs/01-diseno-general.md` el botón «¿No era publicidad? Avísanos». Con la versión actual contra sí misma no encuentra nada y sale con 0.
  4. Una versión que no existe, o sin `strings.xml`, sale con 2 y lo explica.
  5. `comprobarCabeceras` falla, nombrando el fichero, con un `.sh` y con un `.py` sin cabecera, y pasa con y sin línea de intérprete. Sigue fallando con un `.kt` sin cabecera.
  6. `CLAUDE.md` («Comandos») y `AGENTS.md` («Comprobaciones») recogen las órdenes y cuándo usarlas.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `./gradlew comprobarCabeceras`, con un fichero sin cabecera de cada clase, añadido y retirado después
  - El guion sobre el caso histórico, sobre la versión actual y con una versión que no existe; salida y código de salida en el intento
  - `bash -n` del guion y, si está instalado, `shellcheck`
- Selected methods and required evidence: verification principles: cada comprobación, vista fallar por la causa que busca. design principles: una sola fuente, con enlaces. isswf-writing: documentos para personas en lenguaje llano; `AGENTS.md` y `CLAUDE.md`, instrucciones breves sin repetir.
- Methodology considered:
  - isswf-writing: selected: cambia documentos del proyecto y las instrucciones de CLAUDE.md y AGENTS.md
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-27
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: selected: cambia qué documento es la fuente de los textos
  - execution principles: not selected: sin operaciones que se repitan ni datos que migrar
  - verification principles: selected: dos comprobaciones nuevas que tienen que fallar cuando deben
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `build.gradle.kts`, `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` (cabecera y «Alcance»), `docs/lienzo/README.md`, `herramientas/probar-llamadas-400.sh` (estilo de los guiones), `.agents/skills/isswf-writing/SKILL.md`, `.agents/roles/references/design-principles.md` y `.agents/roles/references/verification-principles.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: perder una regla vigente que solo estaba en el lienzo, un guion que no encuentra lo que debe o que da demasiadas falsas alarmas, y una comprobación de cabeceras que deja pasar ficheros.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 0d023fb9f5505de2025ccd912bd88ae475561c69
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `build.gradle.kts`, `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` (cabecera y «Alcance»), `docs/lienzo/README.md`, `herramientas/probar-llamadas-400.sh` (estilo de los guiones), `.agents/skills/isswf-writing/SKILL.md`, `.agents/roles/references/design-principles.md` y `.agents/roles/references/verification-principles.md` de isSWF.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0014/plan.md`.
- Grounding or prior evidence:
  - `docs/03`, `docs/04` y el lienzo dicen hoy, cada uno con su lista de excepciones, qué texto prevalece.
  - La retrospectiva avisa de que comparar todo lo entrecomillado daría muchas falsas alarmas: por eso se parte solo de los textos retirados.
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
- Delivery destination: rama del trabajo hacia `initiative/I0014`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
