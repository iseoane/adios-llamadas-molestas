# Job brief

## Identity and authorization

- Job ID and brief revision: I0006 / J003, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0006, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario revisa y deshace en Ajustes los números que silencia.
- Why this work is needed: sin esta lista, deshacer un silencio obliga a encontrar una llamada de ese número en el historial.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una lista en una pantalla existente.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp/.../ui/ajustes/` (`ModeloAjustes.kt`, `PantallaAjustes.kt`, `RutaAjustes.kt`), `strings.xml` y las pruebas de pantalla de Ajustes.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: La lista en Ajustes y su modelo, los textos, las pruebas de pantalla, `docs/03-pantallas-fase1.md` si describe Ajustes, y `docs/pruebas-manuales.md`.
- Explicit exclusions: Añadir números a mano desde Ajustes; los 400; cualquier cambio en la decisión de J001.
- Design:
  - Apartado «Números que silencias» con los activos: número con el formato de la app, por qué está silenciado en palabras llanas y el botón «Dejar de silenciar» en cada uno.
  - Sin números, una frase corta dice que no hay ninguno y dónde se silencian. Una lista larga no rompe la pantalla ni esconde los demás ajustes.
  - Cada botón se distingue con TalkBack por su número. Zonas táctiles de 56 dp y texto legible al 200 %. Si no se puede guardar, se dice.
  - `BotonContorno` no deja margen arriba y abajo cuando el texto ocupa dos líneas: al 200 %, «Silenciar este número» toca el borde (captura `despues-sin-silenciar-200.png` de J002). Se corrige en el componente, sin cambiar los botones de una línea.
  - No está en el lienzo: se siguen `docs/03-pantallas-fase1.md` y el estilo de las tarjetas de Ajustes.
- Acceptance criteria:
  1. "Números que silencias" lista los activos y permite dejar de silenciar cada uno.
  2. Al dejar de silenciar uno, sale de la lista, su detalle lo muestra sin silenciar y su siguiente llamada suena.
  3. Con la lista vacía, con varios números y con la letra al 200 %, la pantalla se lee entera.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Todas las pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, sin Gradle y emulador a la vez
  - Emulador: silenciar dos números desde su detalle, dejar de silenciar uno en Ajustes y llamar con los dos
  - Capturas de 360 px de Ajustes antes y después: vacía, con números y con la letra al 200 %; y del botón del detalle al 200 %
- Selected methods and required evidence: Capturas y pruebas de pantalla de la lista vacía, con números y con un fallo al guardar.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: usa el repositorio que deja J001, y el modelo de J002, sin contratos nuevos
  - execution principles: not selected: no hay migraciones ni propiedad en paralelo
  - verification principles: not selected: bastan las pruebas de pantalla y el recorrido en el emulador
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número" y "Pantallas"), `docs/03-pantallas-fase1.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: botones que no se distinguen entre sí y deshacer el silencio de otro número.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 64138aef55fd0a4f14a1a99d5de475487e568d6f
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número" y "Pantallas"), `docs/03-pantallas-fase1.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0006/plan.md`.
- Grounding or prior evidence:
  - `PantallaAjustes` usa `PantallaConVolver` y muestra los fallos al guardar bajo cada ajuste.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001 y J002, integrados en `initiative/I0006`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0006`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
