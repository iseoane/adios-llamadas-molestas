# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J010, r1.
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

- Observable outcome: Ajustes es una lista corta de apartados, y cada uno abre su pantalla.
- Why this work is needed: lo pidió el autor: ve demasiado texto y quiere una app sencilla de entender y usar.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una pantalla larga pasa a varias, con navegación nueva.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/ajustes/`, `ui/Navegacion.kt`, `strings.xml` y `PantallaAjustesTest`, `ModeloAjustesTest`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Apartados Publicidad, Desconocidos, Silenciados, «¿No te avisa?» y Más, con su valor actual debajo. `docs/03`, `docs/04` y `docs/pruebas-manuales.md` al día.
- Explicit exclusions: Lo que hace cada ajuste, la exportación, la ayuda según la marca y «Acerca de» por dentro.
- Design:
  - Si falta un permiso, se ve arriba en Ajustes con su botón, sin entrar en ningún apartado.
  - «¿No te avisa?» lleva la explicación de los bloqueos ajenos y la ayuda según la marca.
  - «Más» lleva guardar o compartir las llamadas, «Acerca de» y que la app no envía nada por su cuenta.
  - «Atrás» y «Volver» vuelven a Ajustes desde cada apartado; dos pulsaciones seguidas no se saltan pantallas.
  - Los fallos al leer o guardar se siguen diciendo en su apartado, y los anuncios de TalkBack al dejar de silenciar funcionan como hasta ahora.
  - La propuesta fija la estructura, el orden y los textos. Las reglas de la especificación mandan sobre el prototipo cuando no coinciden, y se anota la diferencia.
  - Zonas táctiles de 56 dp, `sp`, nada que dependa solo del color y TalkBack como hasta ahora. Los textos que ya no se usan se borran de `strings.xml`.
- Acceptance criteria:
  1. Ajustes cabe en una pantalla a 360 × 640 dp con letra normal si no falta ningún permiso.
  2. Todo lo que había en Ajustes se alcanza en dos toques como mucho.
  3. El valor de cada apartado se actualiza al volver.
  4. Dejar de silenciar se anuncia y conserva el sitio en la lista, como en J003.
  5. Las pantallas exportar, ayuda y «Acerca de» vuelven al sitio desde el que se abrieron.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `PantallaAjustesTest` en `alm_api29` y la tanda completa en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px, antes y después: la lista de apartados, cada apartado y un permiso sin conceder; en claro y en oscuro, y con la letra al 200 %
- Selected methods and required evidence: verification principles: pruebas de navegación y capturas.
- Methodology considered:
  - isswf-writing: not selected: los textos son de interfaz y los fija la propuesta
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: no cambia ningún contrato entre módulos
  - execution principles: not selected: sin operaciones
  - verification principles: selected: la aceptación pide capturas y pruebas de pantalla
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` (principios de accesibilidad y paleta), `docs/04-fase2-especificacion.md` (pantallas), `.isswf/initiatives/I0009/diseno/propuesta.html`: la propuesta aprobada, versión «Propuesta».

## Independent review

- Required: yes
- Mode: combinada. Riesgos: esconder que falta un permiso, romper la vuelta atrás y perder los anuncios de silenciados.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 3c6106d02b3cf952dcc6796f4fd27d048046654a
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` (principios de accesibilidad y paleta), `docs/04-fase2-especificacion.md` (pantallas), `.isswf/initiatives/I0009/diseno/propuesta.html`: la propuesta aprobada, versión «Propuesta».
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - `PantallaAjustes.kt` ocupa hoy seis pantallas de alto a 360 × 640 dp.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J009, integrado en `initiative/I0009`.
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
