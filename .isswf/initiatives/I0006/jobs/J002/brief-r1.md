# Job brief

## Identity and authorization

- Job ID and brief revision: I0006 / J002, r1.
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

- Observable outcome: El usuario silencia un número desconocido desde su detalle, lo haya contestado o no.
- Why this work is needed: es el camino manual para que un número deje de sonar sin decir quién era.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: una pantalla de detalle con una sola acción nueva.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp/.../ui/llamadas/` (`PantallaDetalle.kt`, `Modelos.kt`, `Rutas.kt`), `strings.xml`, un icono y las pruebas de pantalla del detalle.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: El detalle de un desconocido y su modelo, los textos, el icono, las pruebas de pantalla, `docs/03-pantallas-fase1.md` si describe el detalle, y `docs/pruebas-manuales.md`. También las dos sugerencias de I0006/J001/V001: en «Base que falla» de esa guía, exceptuar los números silenciados con copia legible y explicar cómo borrar `files/numeros_silenciados` (F1), y llamar `valor` al parámetro de `SinCopia.guardar` en `RepositorioAjustesTest.kt` (F2).
- Explicit exclusions: La pregunta «¿Quién era?» y sus confirmaciones (I0007); la lista de Ajustes (J003); el detalle de los 400.
- Design:
  - Sin silenciar: botón de contorno «Silenciar este número», con icono. Silenciado: tarjeta con «Silenciado» y el botón «Dejar de silenciar», como en `docs/lienzo/DetalleDesconocido.dc.html`.
  - Sale para cualquier llamada con `numero_nacional` que no sea 400, sin plazo. No sale para ocultos, internacionales ni números sin identificar.
  - El estado viene de la base, así que cambia también en otras llamadas del mismo número. Si no se puede guardar, la pantalla lo dice, como en Ajustes.
  - TalkBack anuncia el cambio. Zonas táctiles de 56 dp y texto legible al 200 %.
- Acceptance criteria:
  1. El detalle de un desconocido muestra "Silenciar este número" o "Silenciado" con "Dejar de silenciar", como en el lienzo.
  2. No se ofrece para números sin identificar ni para los 400.
  3. Tras silenciar un desconocido no contestado desde su detalle, su siguiente llamada no suena; tras dejar de silenciarlo, suena.
  4. El estado sigue igual al girar el móvil y al volver a abrir la app.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Todas las pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, sin Gradle y emulador a la vez
  - Emulador: recorrido completo con `612345678` sin contestar: silenciar, llamar, dejar de silenciar y llamar
  - Capturas de 360 px de los dos estados, antes y después, y con la letra al 200 %
- Selected methods and required evidence: Capturas y pruebas de pantalla de los dos estados y de los casos en que el botón no sale.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: usa el repositorio que deja J001, sin contratos nuevos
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
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/DetalleDesconocido.dc.html`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: ofrecer el botón donde no se puede cumplir, y un estado en pantalla distinto del guardado.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): c11a2bcefeaf815c0d265aa38d23b725ce88bdc7
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/DetalleDesconocido.dc.html`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0006/plan.md`.
- Grounding or prior evidence:
  - «Números silenciados» de `docs/pruebas-manuales.md` silencia desde la base porque aún no hay botón: con este trabajo, pasa a hacerse desde el detalle.
  - `PantallaDetalle` no tiene hoy ninguna acción aparte de «Volver».
  - `ModeloAjustes` ya guarda en orden y avisa de los fallos: sirve de ejemplo.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0006`.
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
