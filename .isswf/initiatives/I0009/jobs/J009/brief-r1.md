# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J009, r1.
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

- Observable outcome: La bienvenida pide una sola cosa en cada pantalla.
- Why this work is needed: lo pidió el autor: ve demasiado texto y quiere una app sencilla de entender y usar. 
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: la bienvenida pasa de una pantalla a cinco pasos, con permisos y giros de pantalla.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/bienvenida/`, `ui/componentes/ExplicacionBloqueos.kt`, `Navegacion.kt` si hace falta, `strings.xml` y `PantallaBienvenidaTest`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Cuatro pasos de permisos, el paso final de los bloqueos ajenos y su texto, compartido con Ajustes. `docs/03`, `docs/04` y `docs/pruebas-manuales.md` al día. En `docs/03`, en el detalle, añadir a la lista de cuándo se mueve la pantalla el caso de «Silenciar este número» (I0009/J008/V002, F6).
- Explicit exclusions: Cómo se piden los permisos y cuándo se manda a los ajustes del móvil; la ayuda según la marca, que sigue saliendo después.
- Design:
  - Cada paso: progreso, dibujo, título, una frase, el botón del permiso y «Ahora no», salvo en el primero, que es obligatorio.
  - Al conceder un permiso se pasa solo al siguiente. Los ya concedidos se saltan, también al volver a la bienvenida por haber perdido el rol. Si se niega, la persona sigue en el paso y puede elegir «Ahora no».
  - Los estados de hoy se conservan: hay que ir a los ajustes del móvil, y el móvil no permite filtrar.
  - «Atrás» vuelve al paso anterior. Al girar o recrear la pantalla se sigue en el mismo paso.
  - El paso final explica los cuatro puntos de «Si otro bloquea la publicidad», sin afirmar que haya un bloqueo activo, y mantiene juntos qué se pierde y qué puede volver a sonar.
  - El progreso se dice también con palabras a TalkBack, y al cambiar de paso el foco va al título.
  - La propuesta fija la estructura, el orden y los textos. Las reglas de la especificación mandan sobre el prototipo cuando no coinciden, y se anota la diferencia.
  - Zonas táctiles de 56 dp, `sp`, nada que dependa solo del color y TalkBack como hasta ahora. Los textos que ya no se usan se borran de `strings.xml`.
- Acceptance criteria:
  1. Cada paso cabe en una pantalla a 360 × 640 dp con letra normal; al 200 % se puede desplazar y el botón se alcanza.
  2. Se puede terminar con solo el primer permiso, y no se puede sin él.
  3. Conceder, negar, negar dos veces, volver de los ajustes, girar y pulsar «Atrás» funcionan, en Android 10 y 17.
  4. El paso final cumple los cuatro puntos de la especificación y dice que la app no envía nada por su cuenta en algún paso.
  5. Quien ya terminó la bienvenida no la vuelve a ver al actualizar.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `PantallaBienvenidaTest` en `alm_api29` y la tanda completa en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px, antes y después: los cinco pasos, un permiso negado y el móvil sin filtrado; en claro y en oscuro, y con la letra al 200 %
- Selected methods and required evidence: verification principles: pruebas de cada transición y capturas.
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
- Mode: combinada. Riesgos: quedarse atrapado en un paso, saltarse el obligatorio, perder el paso al recrear y repetir la bienvenida al actualizar.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 3375699a157e85d43188dd3ba442a7c997b9b072
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` (principios de accesibilidad y paleta), `docs/04-fase2-especificacion.md` (pantallas), `.isswf/initiatives/I0009/diseno/propuesta.html`: la propuesta aprobada, versión «Propuesta».
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - `PantallaBienvenida.kt` pone hoy los cuatro permisos y la explicación de los bloqueos en una sola pantalla larga.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J008, integrado en `initiative/I0009`.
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
