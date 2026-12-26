# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J004, r1.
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

- Observable outcome: El usuario sabe cómo evitar que su móvil pare la app, con los pasos de su marca.
- Why this work is needed: algunas marcas paran las apps para ahorrar batería y la app dejaría de ver llamadas sin que nadie lo note.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una pantalla nueva en dos recorridos, con pasos distintos por marca que hay que documentar.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: la elección de los pasos según la marca. `androidApp`: `ui/bienvenida/`, `ui/ajustes/`, `ui/Navegacion.kt`, una pantalla nueva, `PreferenciasBienvenida.kt`, `strings.xml` y sus pruebas. `docs/notas-marcas.md`, nuevo.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: La pantalla de ayuda, su paso al terminar la bienvenida, su botón en Ajustes y la nota con las fuentes. `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` (la lista de marcas) y `docs/pruebas-manuales.md`.
- Explicit exclusions: Permisos nuevos, también `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`; abrir pantallas internas de cada fabricante; comprobar o decir que está «Hecho»; probar en un móvil real.
- Design:
  - Marcas con pasos propios: Samsung, Xiaomi (con Redmi y POCO), OPPO (con realme y OnePlus, si comparten pasos) y Motorola. Honor, solo si su ayuda oficial da los pasos. El resto, pasos generales.
  - La fuente de cada paso es la ayuda oficial del fabricante, mejor la de España. Si no la hay en español, se usa otra página oficial y se anota. Un medio especializado solo sirve para contrastar. Si no hay fuente oficial de una marca, esa marca lleva los pasos generales.
  - `docs/notas-marcas.md`: por marca, enlace, fecha de consulta, versión del sistema a la que se refiere, nombres de los menús y «No probado en un móvil real».
  - Los nombres de los menús cambian con la versión: los pasos dicen qué buscar («Batería», «Inicio automático») y admiten que en algún móvil se llame de otra forma.
  - La elección de la marca es una función pura en `shared` sobre `Build.MANUFACTURER` y `Build.BRAND`, sin distinguir mayúsculas.
  - Orden de la pantalla: para qué sirve en una frase, los pasos numerados, el botón que abre los ajustes de la app (`ACTION_APPLICATION_DETAILS_SETTINGS`) y una salida clara («Ahora no» en la bienvenida, volver en Ajustes). Al volver de los ajustes, la ayuda sigue ahí.
  - Sale una sola vez al terminar la bienvenida, aunque se mate la app en medio o vuelva a salir la bienvenida por falta de rol. Quien actualiza no la ve sola: la tiene en Ajustes.
  - Si el sistema no puede abrir los ajustes de la app, se dice y no falla.
- Acceptance criteria:
  1. La ayuda sale una sola vez al terminar la bienvenida, se puede saltar y se abre siempre desde Ajustes.
  2. Explica el inicio automático y el consumo en segundo plano con los pasos de la marca del móvil; si no se reconoce, con pasos generales.
  3. Su botón abre los ajustes de la app en el sistema.
  4. `docs/notas-marcas.md` recoge la fuente de los pasos de cada marca y dice cuáles se han probado en un móvil real.
  5. No pide permisos nuevos ni dice «Hecho» de algo que Android no permite comprobar.
  6. Se lee bien con TalkBack, letra al 200 % y tema oscuro.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`; las de cada marca, con la marca inyectada
  - En `alm_api29` y `alm_api37`: terminar la bienvenida, saltar la ayuda, matar la app y volver a abrirla, y abrirla desde Ajustes
  - Árbol de accesibilidad de la pantalla con `uiautomator dump`: orden de lectura, títulos y botones
  - Capturas de 360 px por marca, con letra normal, al 200 % y en oscuro
- Selected methods and required evidence: design principles: dónde se elige la marca y cómo se añade otra. execution principles: la ayuda no se repite ni se pierde si la app muere. verification principles: cada paso con su fuente oficial. isswf-writing: instrucciones para personas mayores.
- Methodology considered:
  - isswf-writing: selected: instrucciones paso a paso y nota de fuentes
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: pasos por marca que se ampliarán
  - execution principles: selected: lo que sale una sola vez y puede cortarse
  - verification principles: selected: los pasos no se pueden probar en el emulador
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Ayuda según la marca del móvil"), `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: pasos inventados o de otra versión, repetir la ayuda, asustar, y decir que algo está hecho sin saberlo.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 07a42b48543c2925f65a071d60f61078100929c5
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Ayuda según la marca del móvil"), `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - Android más usado en España, de más a menos: Samsung, Xiaomi, OPPO y Motorola ([Statcounter, agosto de 2026](https://gs.statcounter.com/vendor-market-share/mobile/spain)); mide navegación web, no ventas.
  - El emulador se identifica como Google: los pasos de cada marca no se pueden comprobar en él.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0009`.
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
