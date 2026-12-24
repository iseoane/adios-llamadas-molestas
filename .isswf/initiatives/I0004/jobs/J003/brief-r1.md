# Job brief

## Identity and authorization

- Job ID and brief revision: I0004 / J003, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0004, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario cambia el modo, revisa sus permisos y consulta la licencia de la app.
- Why this work is needed: permite cambiar lo que hace la app y enterarse de si ha dejado de proteger.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una pantalla de opciones sobre repositorios ya existentes y otra de texto fijo.
- Indicative time: unos 35 minutos, estimado a partir de I0003/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: usa `RepositorioAjustes`, los componentes y la lectura de permisos de J001, y el botón "Ajustes" del historial de J002. El modo guardado lo lee el filtrado de I0003.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `androidApp/` (ajustes, acerca de, textos y recurso con el aviso de Fluent Emoji), `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: "Ayudar a otras personas" (fase 3), tema oscuro y cualquier ajuste nuevo.
- Design:
  - Medidas y textos de `docs/lienzo/Ajustes.dc.html` y de Decisions del plan de I0004.
  - El modo se elige entre tres opciones que se comportan como un grupo de selección única; el interruptor ocupa toda la fila. Los cambios se guardan al momento y la pantalla muestra lo guardado.
  - "Protección activada" solo aparece con el rol y los permisos concedidos. Se vuelve a leer al volver a la app.
  - Cada permiso que falta se explica con palabras y tiene un botón que lleva a concederlo, con la misma lógica que la bienvenida, sin duplicarla.
  - "Avisarme también de ellos" necesita avisos y contactos: si faltan, se dice.
  - "Acerca de la app": nombre, versión tomada de la compilación, GPLv3 con enlace al repositorio y texto completo del aviso de Fluent Emoji (`recursos/icono/fuente/LICENSE-fluent-emoji.txt`). El enlace lo abre el navegador; la app sigue sin permiso `INTERNET`. Sin navegador, no falla.
  - Si los ajustes no se pueden leer o guardar, la pantalla lo dice y no enseña un modo que no consta; reutilizar `Lectura` de J002.
  - Las licencias de las bibliotecas incluidas que obliguen a citarlas se mencionan aquí; indicar en el registro cuáles se han revisado.
- Acceptance criteria:
  1. El modo elegido se guarda y se aplica a la siguiente llamada.
  2. Un permiso denegado se indica con palabras y lleva a donde se puede conceder.
  3. "Acerca de la app" muestra la versión, la GPLv3 con enlace al repositorio y el aviso de Fluent Emoji, sin conexión.
  4. No aparece "Ayudar a otras personas", que es de la fase 3.
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, `alm_api29` y `alm_api37`: cambiar de modo y comprobar la siguiente llamada; quitar cada permiso y el rol desde el sistema y volver; abrir un aviso con la app cerrada, en ajustes y en otro detalle (los límites de V001 de J002 piden repetirlo al cambiar la navegación).
  - Capturas antes y después: ajustes con todo concedido, con permisos que faltan y sin el rol; acerca de; con letra normal y al 200 %.
- Selected methods and required evidence: isswf-writing: aplicación anotada en el registro.
- Methodology considered:
  - isswf-writing: selected: actualiza el documento de pantallas y el del lienzo
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: pantallas fijadas por el lienzo; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Ajustes.dc.html`, `docs/02-fase1-especificacion.md` ("Identidad de la app") y el plan de I0004 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. El revisor mira las capturas además del código. Riesgos: decir que protege cuando no lo hace, un ajuste que no se aplica y texto cortado.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 134dc2a08d9ab17b9b73d8be5656ad6b61533b88
- Referenced input paths: `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Ajustes.dc.html`, `docs/02-fase1-especificacion.md` ("Identidad de la app") y el plan de I0004 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0004/plan.md`.
- Grounding or prior evidence:
  - `docs/lienzo/README.md`, "Textos de la fase 1".
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0004` (los dos cambian la navegación y los textos).
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0004`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
