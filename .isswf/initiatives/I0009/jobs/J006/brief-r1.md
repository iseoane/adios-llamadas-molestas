# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J006, r1.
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

- Observable outcome: En el tema oscuro, los botones rellenos se distinguen claramente del fondo.
- Why this work is needed: lo pidió el autor: el azul #0B4F96 de los botones solo contrasta 2,26:1 con el fondo oscuro.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: cambia dos colores del tema oscuro y separa el del resumen semanal.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp`: `ui/tema/Tema.kt`, `values-night/colores.xml`, `ui/llamadas/PantallaHistorial.kt` y sus pruebas. Usan `acento` también `ui/componentes/Botones.kt`, `ui/ajustes/Desconocidos.kt` (interruptor encendido) y `notificaciones/Comunes.kt` (color del aviso).
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: En oscuro, `acento` pasa a `#9CC3F5` y `sobreAcento` a `#111418`. La tarjeta del resumen semanal conserva `#0B4F96` con texto blanco en los dos temas, con tokens propios. `docs/03-pantallas-fase1.md` (paleta y contraste medido) y `docs/pruebas-manuales.md` si cita esos colores.
- Explicit exclusions: El tema claro, que no cambia; contornos nuevos; otros colores de la paleta; el PDF.
- Design:
  - Dos tokens nuevos para la tarjeta del resumen, por ejemplo `resumenFondo` y `resumenTinta`, iguales en los dos temas. Ningún componente usa un color literal.
  - El interruptor encendido sigue `acento` y `sobreAcento`: debe distinguirse del apagado también por la posición, como ahora.
  - El recurso `acento` de `values-night` sigue siendo igual que el token: comprobar cómo queda el icono de los avisos en oscuro.
  - Mirar los botones desactivados y pulsados en oscuro: siguen leyéndose y distinguiéndose del normal.
- Acceptance criteria:
  1. En oscuro, cada botón relleno contrasta al menos 3:1 con el fondo en el que está, y su texto al menos 6,3:1 con el botón.
  2. La tarjeta del resumen semanal se ve igual que antes en los dos temas.
  3. El tema claro no cambia.
  4. Una prueba falla si esos contrastes bajan de lo indicado, y la paleta de `docs/03-pantallas-fase1.md` coincide con el código.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en oscuro en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px, antes y después, en oscuro: bienvenida, ayuda según la marca, historial con resumen, detalle, Ajustes con el interruptor encendido y exportar; una del historial en claro
  - Un aviso en oscuro en `alm_api29` y en `alm_api37`
- Selected methods and required evidence: verification principles: contraste calculado para cada fondo y capturas de antes y después.
- Methodology considered:
  - isswf-writing: not selected: solo se actualiza una tabla
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: el color ya está decidido
  - execution principles: not selected: sin operaciones
  - verification principles: selected: la aceptación pide contraste medido y capturas
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` ("Paleta de colores").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: un uso de `acento` que quede con poco contraste, cambiar la tarjeta sin querer o tocar el tema claro.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): ea2e6f6c816f2b6496e7db261061d70377855f98
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/03-pantallas-fase1.md` ("Paleta de colores").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - Contrastes calculados: `#9CC3F5` con `#111418`, 10,15:1; sobre `superficie`, 8,98:1; sobre `neutro`, 7,30:1; sobre `acentoSuave`, 7,11:1.
  - La comprobación final (J003) se hizo con el color anterior: este trabajo repite las pruebas de pantalla y las capturas en oscuro.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002 y J003, integrados en `initiative/I0009`.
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
