# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J007, r1.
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

- Observable outcome: El modo oscuro es azul marino y «Mis llamadas» dice de un vistazo si la app protege, qué llamada queda por responder y qué números llamaron.
- Why this work is needed: lo pidió el autor: ve demasiado texto y quiere una app sencilla de entender y usar. También pidió un azul marino en lugar del fondo casi negro.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: paleta oscura completa, una consulta nueva en `shared` y la pantalla principal.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: consulta de la llamada pendiente de respuesta y sus pruebas. `androidApp`: `ui/tema/Tema.kt`, `values-night/colores.xml`, `ui/llamadas/PantallaHistorial.kt`, `Modelos.kt`, `Rutas.kt`, `strings.xml` y pruebas.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Paleta oscura: fondo `#0E1B33`, superficie `#182844`, tinta `#EEF2F8`, sobreTinta `#0E1B33`, texto `#D6DEEA`, secundario `#B7C3D6`, borde `#7F90AD`, separador `#2A3C5C`, neutro `#263858`, publicidad `#43301F` / `#FFC48A`, bien `#8FD9B6`, bienFondo `#143A38`, bienTinta `#9FE2C2`, acento `#9CC3F5`, sobreAcento `#0E1B33`. Tarjeta de estado, acceso a «¿Quién era?» y filas nuevas. `docs/03`, `docs/04` y `docs/pruebas-manuales.md` al día. En la tabla de la paleta, la fila de `acento` dice que también da color a los avisos.
- Explicit exclusions: El tema claro, el detalle, la bienvenida y Ajustes, salvo su color en oscuro; las reglas del motor y de las respuestas.
- Design:
  - Arriba, una tarjeta con el estado de la protección y las llamadas de publicidad frenadas esta semana. Si alguna sonó, lo dice. Si falta un permiso, lo dice y lleva a Ajustes. Sustituye a la tarjeta azul del resumen, y sus tokens se retiran si nada más los usa.
  - Debajo, «¿Quién era?» con el número, solo para la llamada contestada más reciente que admite todas las respuestas, no tiene ninguna y sigue en plazo. Desaparece al responder o al vencer el plazo. La regla va en `shared`.
  - Cada fila: el número en grande y, debajo, la hora y una sola palabra o dos: el nivel si lo hay, «Publicidad · No sonó» en los 400 o el resultado en el resto. Sin etiqueta de fondo. El nivel rojo se distingue también por el icono. TalkBack sigue leyendo todo, también si se contestó.
  - `control`, `acentoSuave` y `acentoTexto` en oscuro no están en la propuesta: elegirlos con el mismo tono y el contraste medido.
  - El pie actual se quita de la lista; lo que dice de los contactos se conserva en un sitio donde se pueda leer, por ejemplo la lista vacía o Ajustes.
  - La propuesta fija la estructura, el orden y los textos. Las reglas de la especificación mandan sobre el prototipo cuando no coinciden, y se anota la diferencia.
  - Zonas táctiles de 56 dp, `sp`, nada que dependa solo del color y TalkBack como hasta ahora. Los textos que ya no se usan se borran de `strings.xml`.
- Acceptance criteria:
  1. En oscuro ningún fondo es negro ni casi negro: usa la paleta indicada, y los textos contrastan al menos 6,3:1 y los bordes y botones 3:1, con una prueba que lo comprueba.
  2. La tarjeta de estado nunca dice que la protección está activada si falta el rol, y si falta un permiso lo dice.
  3. «¿Quién era?» sale y desaparece según la regla, con pruebas en `shared` de plazo, respuesta, llamada corta y no contestada.
  4. A 360 × 640 dp con letra normal se ven al menos tres llamadas sin desplazar la pantalla, y con la letra al 200 % ningún número de nueve cifras se parte.
  5. El tema claro conserva sus colores.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `PantallaHistorialTest` en `alm_api29` y la tanda completa en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px, antes y después: «Mis llamadas» con datos, vacía, con un permiso sin conceder y con un número extranjero y otro oculto; en claro y en oscuro, y con la letra al 200 %
  - `herramientas/probar-llamadas-400.sh` no hace falta: el filtrado no cambia
  - Pruebas de `shared`
- Selected methods and required evidence: verification principles: contraste calculado, pruebas de la regla y capturas de antes y después.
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
- Mode: combinada. Riesgos: decir que protege cuando no lo hace, enseñar «¿Quién era?» fuera de plazo, perder información para TalkBack o dejar un color antiguo.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): cc140b85847711c6181d9ca917db4a9a428724c3
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` (principios de accesibilidad y paleta), `docs/04-fase2-especificacion.md` (pantallas), `.isswf/initiatives/I0009/diseno/propuesta.html`: la propuesta aprobada, versión «Propuesta».
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - Contrastes calculados de la propuesta: el texto más justo, `secundario` sobre `neutro`, 6,59:1; `borde` sobre `superficie`, 4,56:1; `acento` sobre `fondo`, 9,43:1.
  - Sin el rol, `Navegacion.kt` lleva siempre a la bienvenida: en esta pantalla solo pueden faltar los otros permisos.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J006, integrado en `initiative/I0009`.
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
