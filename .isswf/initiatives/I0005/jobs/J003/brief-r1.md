# Job brief

## Identity and authorization

- Job ID and brief revision: I0005 / J003, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0005, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La app sabe si una llamada entrante se contestó y cuánto duró.
- Why this work is needed: la pregunta «¿Quién era?» solo se ofrece si se habló al menos 5 segundos, y una conversación larga cuenta en contra de la sospecha.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: depende del ciclo de vida del proceso y de la fiabilidad medida en la fase 1.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/Seguimiento.kt` (`EstadoFinal`, `LlamadaPendiente`, `alCambiar`, `resolver`: hoy la llamada deja de seguirse al contestar), `SeguimientoLlamadas.kt`, `datos/RepositorioSeguimiento.kt` (el seguimiento se guarda como 7 campos separados por «;»), `actualizarEstado` en `EventoLlamada.sq`, `androidApp/.../filtrado/ReceptorEstadoLlamada.kt`; pruebas `SeguimientoTest`, `SeguimientoLlamadasTest`, `RepositorioLlamadasTest` y `FiltroLlamadasTest`; documentos que describen el seguimiento.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (seguimiento y su guardado) y sus pruebas, el receptor de estados si hace falta, `docs/04-fase2-especificacion.md` ("Duración de la llamada entrante"), `docs/notas-estados-llamada.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: `READ_CALL_LOG` y cualquier permiso nuevo; la pregunta y sus pantallas (I0007); llamadas salientes (I0008); mostrar la duración en pantalla.
- Design:
  - `duracion_ms` es el tiempo entre `OFFHOOK` e `IDLE` de una llamada que antes dio `RINGING`. En cualquier otro caso queda nula.
  - El resultado y el timbre se guardan al contestar, como ahora; la duración, al terminar. Si el proceso muere durante la conversación, el fin se sigue pudiendo anotar, porque lo pendiente está guardado.
  - Una segunda llamada durante la conversación no puede dar a la primera una duración que no es suya: ante la duda, nula.
  - Un seguimiento guardado por la fase 1 (7 campos) que quede pendiente al actualizar no rompe nada: vale como no tener nada pendiente o se entiende bien.
  - La duración es aproximada (en Android 17 se midió un error de hasta 1,5 s): se anota qué efecto tiene en el umbral de 5 s, sin cambiar `Plazos`.
- Acceptance criteria:
  1. Una llamada contestada guarda su duración; una no contestada o no medible la deja nula.
  2. La app no pide `READ_CALL_LOG`: usa el receptor de estados de la fase 1 y funciona sin el permiso del teléfono.
  3. La duración se guarda también si el proceso muere mientras se habla.
  4. Otra llamada que entra durante la conversación no deja una duración falsa en ninguna de las dos.
  5. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Emulador `alm_api29` y `alm_api37`: por versión, al menos 5 contestadas con conversaciones de entre 3 y 20 s, con el proceso muerto mientras se habla en alguna, y 2 perdidas; comparar `duracion_ms` con el tiempo entre órdenes
  - Emulador: una contestada sin `READ_PHONE_STATE` deja la duración nula
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: execution principles: cada paso puede cortarse y repetirse sin dejar datos falsos. verification principles: las secuencias de estados se prueban en `shared`, con la de dos llamadas como control negativo.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: cambia el estado guardado entre procesos
  - execution principles: selected: el proceso puede morir entre dos estados
  - verification principles: selected: hacen falta secuencias y medidas además de las pruebas actuales
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Plazos" y "Duración de la llamada entrante"), `docs/notas-estados-llamada.md`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: una duración que es de otra llamada, perder el resultado o el timbre que ya se guardaban, y que un seguimiento antiguo falle al actualizar.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): cd2ef493ac32284fd69ee8d082ef2e913ac91a41
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Plazos" y "Duración de la llamada entrante"), `docs/notas-estados-llamada.md`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0005/plan.md`.
- Grounding or prior evidence:
  - `docs/notas-estados-llamada.md`, "Estados de la llamada con un receptor del manifiesto": la conversación, de `OFFHOOK` a `IDLE`, tuvo un error de menos de 0,1 s en Android 10 y de hasta 1,5 s en Android 17.
  - El mismo documento, "Medición con la app": una llamada que entra con el teléfono descolgado genera sus propios `RINGING` y `OFFHOOK`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0005`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0005`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
