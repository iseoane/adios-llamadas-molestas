# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J005, r1.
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

- Observable outcome: El usuario sabe qué se pierde si otro bloquea la publicidad antes que la app, y dónde revisarlo.
- Why this work is needed: lo pidió el autor: la app solo ve las llamadas que le llegan, y hoy la bienvenida lo cuenta a medias.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: textos nuevos en dos pantallas existentes, sin lógica nueva.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/bienvenida/PantallaBienvenida.kt`, `ui/ajustes/PantallaAjustes.kt`, `strings.xml` y sus pruebas.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Sustituir `bienvenida_aviso_bloqueo` por la explicación, y ponerla también en Ajustes. `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: Detectar bloqueos ajenos; abrir pantallas de otras apps; permisos; mezclarlo con la ayuda según la marca (J004).
- Design:
  - Los cuatro puntos de la especificación, en este orden: quién puede bloquear, qué pasa con los 400, dónde revisarlo y qué pasa al desactivarlo. Los puntos 2 y 4 están a la vista a la vez, sin tener que desplegar nada.
  - El mismo texto en las dos pantallas, desde los mismos recursos y con el mismo componente. En la bienvenida no empuja el botón de continuar fuera del recorrido normal.
  - Condicional: «si tu móvil, tu operadora u otra app bloquean…». No dice que haya un bloqueo activo ni pide desactivarlo: explica lo que pasa en cada caso.
  - Frases cortas, sin «spam» a secas: se explica como «llamadas no deseadas».
  - En Ajustes ya hay dos botones seguidos bajo la protección («Evitar que el móvil pare la app» y «Guardar o compartir mis llamadas»): la explicación va donde no los separe ni se confunda con ellos, y su título no se parece al de la ayuda según la marca.
  - `docs/pruebas-manuales.md` también dice «No bloquees los números 400» en la guía de instalación: se actualiza sin dar a entender que la fase 1 ya lo explica en la app.
  - De paso, `ayuda_marca_sin_ajustes` empieza por «No se han podido abrir los ajustes desde aquí» (I0009/J004/V002, I03), con la prueba que busca ese texto.
- Acceptance criteria:
  1. La bienvenida y Ajustes explican que, si el móvil, la operadora u otra app bloquean publicidad o spam, los 400 pueden no llegar a la app, no aparecer en «Mis llamadas» y no servir para avisar de las llamadas que vengan después.
  2. Dicen dónde revisarlo y, junto a ello, que al desactivar ese bloqueo pueden volver a sonar otras llamadas.
  3. Sustituye al aviso actual de la bienvenida, sin repetirlo, y no afirma que haya un bloqueo activo.
  4. Se lee bien con letra al 200 % y en los dos temas.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`
  - Árbol de accesibilidad con `uiautomator dump`: orden de lectura en las dos pantallas
  - Capturas de 360 px de las dos pantallas, con letra normal, al 200 % y en oscuro
- Selected methods and required evidence: isswf-writing: texto para personas mayores, comprobado contra los cuatro puntos y lo que no debe decir.
- Methodology considered:
  - isswf-writing: selected: el trabajo es una explicación para el usuario
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: textos en pantallas existentes
  - execution principles: not selected: sin operaciones
  - verification principles: not selected: bastan las pruebas de pantalla y las capturas
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Si otro bloquea la publicidad"), `docs/03-pantallas-fase1.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: dar a entender que hay un bloqueo activo, animar a desactivar sin avisar de que sonarán otras llamadas, y un texto demasiado largo para la bienvenida.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): ea23620750915ef903bee4fd3dde95f6c9677300
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Si otro bloquea la publicidad"), `docs/03-pantallas-fase1.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - El texto que se sustituye es `bienvenida_aviso_bloqueo`.
  - Desde el 17/10/2026 los operadores pueden bloquear llamadas comerciales hechas desde números distintos del 400 ([Ministerio](https://digital.gob.es/comunicacion/notas-prensa/secretaria-estado-telecomunicaciones-e-infraestructuras-digitales/2026/10/a-partir-de-manana-las-llamadas-comerciales-solo-podran-realizar)).
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002 y J004, integrados en `initiative/I0009`.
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
