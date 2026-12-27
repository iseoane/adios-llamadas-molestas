# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J008, r1.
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

- Observable outcome: En una llamada se ve primero el número y «¿Quién era?», se responde con un toque y la confirmación queda a la vista.
- Why this work is needed: lo pidió el autor: ve demasiado texto y quiere una app sencilla de entender y usar. También pidió arreglar que, con la letra al 200 %, el título «De acuerdo» quedara tapado.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: reordena una pantalla con muchos estados.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/llamadas/PantallaDetalle.kt`, `QuienEra.kt`, `Devolucion.kt`, `Confirmacion.kt`, `ui/componentes/ALaVista.kt`, `strings.xml` y `PantallaDetalleTest`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: El detalle de desconocidos y el de 400. `docs/03`, `docs/04` y `docs/pruebas-manuales.md` al día.
- Explicit exclusions: Las reglas de las respuestas, los plazos, el motor y las demás pantallas.
- Design:
  - Orden: número, cuándo y cuánto se habló, «¿Quién era?» con botones grandes con icono, «Por qué es sospechosa» plegado y «Más opciones» plegado, con silenciar, devolver la llamada, cuánto sonó y las otras llamadas del número.
  - Las opciones siguen siendo las de `opcionesPermitidas`. El caso difícil del prototipo enseña «No lo sé» en una llamada no contestada: manda la especificación, que solo ofrece «La conozco». Si faltan opciones, una frase corta dice por qué.
  - La confirmación ocupa el sitio de los botones, en una o dos frases. Se conservan el aviso del 017 en una estafa, que las empresas no pueden llamar con publicidad desde un móvil, solo para móviles, y «Cambiar respuesta».
  - El plazo para responder sigue a la vista, en una línea corta.
  - La pantalla se mueve solo si, tras una pulsación, el título de la confirmación no está a la vista; nunca al abrir una llamada ya respondida ni al recrearla. Se anuncia una sola vez.
  - En un 400: número, cuándo, si sonó, «Por qué es publicidad» plegado en una frase y «No era publicidad».
  - Si el número está silenciado, se ve sin abrir «Más opciones».
  - La propuesta fija la estructura, el orden y los textos. Las reglas de la especificación mandan sobre el prototipo cuando no coinciden, y se anota la diferencia.
  - Zonas táctiles de 56 dp, `sp`, nada que dependa solo del color y TalkBack como hasta ahora. Los textos que ya no se usan se borran de `strings.xml`.
- Acceptance criteria:
  1. A 360 × 640 dp con letra normal, una llamada contestada sin responder enseña el número y las cuatro opciones sin desplazar la pantalla.
  2. Con letra normal y al 200 %, tras cada respuesta, tras anotar la devolución y tras «No era publicidad», el título de la confirmación queda a la vista y se anuncia, en Android 10 y 17.
  3. Al abrir una llamada ya respondida la pantalla empieza arriba y no salta al recrearla.
  4. Todo lo que se podía hacer o leer en el detalle se sigue pudiendo, y lo plegado dice a TalkBack si está abierto o cerrado.
  5. Ningún texto dice ni da a entender que un fijo incumple la norma.
  6. La prueba del título tapado falla con el código anterior.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `PantallaDetalleTest` en `alm_api29` y la tanda completa en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px, antes y después: llamada sin responder, cada confirmación, no contestada, fuera de plazo, silenciada y 400; en claro y en oscuro, y con la letra al 200 %
- Selected methods and required evidence: verification principles: prueba que falla con el código anterior y capturas de antes y después.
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
- Mode: combinada. Riesgos: perder una función al plegar, ofrecer respuestas no permitidas, saltos de pantalla y anuncios repetidos.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 04294982fcaaf7a2c898a5121742a6fc9132d156
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` (principios de accesibilidad y paleta), `docs/04-fase2-especificacion.md` (pantallas), `.isswf/initiatives/I0009/diseno/propuesta.html`: la propuesta aprobada, versión «Propuesta».
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - `evidencia/confirmacion-detalle-api29.txt` de J003: con la letra al 200 %, «De acuerdo» no queda a la vista.
  - `Modifier.anunciado` mueve la pantalla también la primera vez que se compone: no vale tal cual al abrir una llamada ya respondida.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J007, integrado en `initiative/I0009`.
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
