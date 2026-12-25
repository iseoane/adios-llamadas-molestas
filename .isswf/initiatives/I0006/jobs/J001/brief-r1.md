# Job brief

## Identity and authorization

- Job ID and brief revision: I0006 / J001, r1.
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

- Observable outcome: Los números que el usuario decide silenciar dejan de sonar, y solo esos.
- Why this work is needed: el botón del detalle, la lista de Ajustes y las respuestas «Publicidad» y «Estafa» se apoyan en esta decisión.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: cambia la decisión en directo sobre si suena una llamada.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `FiltroLlamadas.kt` (`decidir` lee hoy la agenda y la copia del modo), `DecisionFiltrado.kt`, `Aviso.kt` (`tipoDeAviso`), `Motivos.kt`, `historial/` (`actuacion`, `desenlace`), `datos/ModoConCopia.kt` y `CopiaModo400EnFichero.kt` como ejemplo de copia, `datos/NumeroSilenciado.sq`, `androidApp/.../Dependencias.kt`, `AplicacionAdiosLlamadas.kt`, `notificaciones/Notificaciones.kt` y los textos del detalle; pruebas `FiltroLlamadasTest`, `DecisionFiltradoTest`, `CopiaModo400Test`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (repositorio de números silenciados, su copia en fichero, decisión y aviso) y sus pruebas; en `androidApp/`, el enlace de dependencias, la notificación y los textos que hacen falta para que una llamada así se vea bien; el comentario de `READ_PHONE_STATE` en `AndroidManifest.xml`, que ya no es «solo» para el timbre y si se contestó, sino también para la duración (F1 de I0005/J003/V001); `docs/04-fase2-especificacion.md` ("Silenciar un número"), `docs/pruebas-manuales.md`.
- Explicit exclusions: El botón del detalle (J002) y la lista de Ajustes (J003); las respuestas del usuario y el origen `MARCADO` más allá de guardarlo y leerlo (I0007); la lista de números 400 que no son publicidad (I0007).
- Design:
  - La base manda y un fichero de `filesDir` guarda una copia de los números activos con su origen, que se lee sin esperar a la base, como `modo_400`. Un corte a mitad de un cambio no deja una copia que contradiga a la base; al arrancar se igualan. Sin copia legible, se lee de la base dentro del plazo de las consultas; si no llega, la llamada suena.
  - La copia debe quedar fuera de las copias de seguridad, como el resto de `filesDir`: se comprueba en `reglas_*.xml`.
  - El repositorio ofrece silenciar (con origen), dejar de silenciar (`activo` = 0) y observar los activos. Un número que el usuario dejó de silenciar solo se vuelve a silenciar si él lo pide.
  - Solo se silencian números con `numero_nacional` y que no sean 400: los 400 siguen su propio modo. El motor de reglas no interviene, y ninguna puntuación silencia.
  - Un contacto conocido suena y no se registra, aunque esté silenciado. Si la agenda no se puede comprobar, el número silenciado no suena, porque lo decidió el usuario, pero no se registra ni se avisa: `CLAUDE.md` solo admite esa excepción para los 400.
  - Se silencia con `setSilenceCall(true)`, nunca colgando. El evento lleva `SILENCIAR`, `SILENCIADA` y el motivo «Silenciaste este número» si es `MANUAL`; su categoría no pasa a publicidad ni entra en el resumen semanal de publicidad.
  - La notificación de estas llamadas dice «Llamada silenciada: silenciaste este número», sin la palabra publicidad. El detalle y el historial tampoco la llaman publicidad.
- Acceptance criteria:
  1. Un número silenciado no suena en su siguiente llamada y queda registrado con su motivo.
  2. Al dejar de silenciarlo vuelve a sonar y no se silencia solo otra vez.
  3. Ninguna puntuación silencia un número.
  4. La respuesta al sistema sigue por debajo de 1 segundo, también en la primera llamada tras matar la app.
  5. Un contacto de la agenda que estuviera silenciado suena y no se registra.
  6. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Emulador `alm_api37` y `alm_api29`: con `612345678` silenciado en la base de una compilación de prueba, al menos 5 llamadas por versión, una de ellas con la app recién muerta, sin que suene ninguna; tras dejar de silenciarlo, suena. Anotar los milisegundos de respuesta
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: execution principles: cortes a mitad de un cambio de la lista, probados en `shared`. verification principles: un control negativo por cada caso que debe sonar (número no silenciado, contacto, copia ilegible).
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: contrato nuevo entre repositorio, copia y decisión
  - execution principles: selected: base y copia se escriben por separado y el proceso puede morir entre medias
  - verification principles: selected: la decisión en directo necesita medidas en el emulador
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número"), `docs/02-fase1-especificacion.md` ("Base de datos" y "Notificaciones"), `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: silenciar un número que el usuario no eligió, una copia que contradice a la base, retrasar la respuesta y dejar rastro de un contacto.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): b6faa0d124b307286e89934d8f239b298153023d
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Silenciar un número"), `docs/02-fase1-especificacion.md` ("Base de datos" y "Notificaciones"), `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0006/plan.md`.
- Grounding or prior evidence:
  - `ModoConCopia` borra la copia antes de guardar en la base y la rehace después: así un corte no deja un modo falso.
  - En la fase 1, abrir la base con el móvil ocupado podía tardar más de los 500 ms del plazo y la llamada sonaba.
  - `NormalizadorTelefono` deja `nacional` nulo en ocultos, internacionales y números no reconocidos.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: I0005, cerrada e integrada en `fase-2`.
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
