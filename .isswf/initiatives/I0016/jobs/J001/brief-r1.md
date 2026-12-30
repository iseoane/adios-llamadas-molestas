# Job brief

## Identity and authorization

- Job ID and brief revision: I0016 / J001, r1.
- Source issue or request: hito 5 de `docs/05-fase3-especificacion.md`, «Efecto de la lista en el aviso».
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0016, `## Decisions`, 2026-12-30 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si a todo!" (2026-12-30).
- Operation ownership: el coordinador se encarga de push, PR, CI, capturas y medida de llamadas; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: un número que marcaron varias personas suena y recibe su aviso, con ese motivo el primero, también en el detalle de la llamada.
- Why this work is needed: la app ya baja la lista, pero nada la usa.
- Operator sees or pays: yes: ve el motivo nuevo en el aviso y en el detalle; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una regla nueva en `shared` y su motivo en el aviso y el detalle; cuidado con no retrasar la respuesta a la llamada.
- Job kind: ordinary
- Indicative time: entre 6 y 16 minutos, lo que tardaron los intentos de I0015/J001 y J002, parecidos por hacerse en `shared` y sin emulador (registro de la retrospectiva de I0015). Es una guía, no un límite.

## Scope and acceptance

- Impact map: `MotorReglas.evaluar` en `shared/.../MotorReglas.kt:31`, con `nivelDeAviso` en `NivelAviso.kt:31`; `ContextoRegla` en `ContextoRegla.kt:10`, que implementan `ContextoSinHistorial` (`:21`, el del filtro antes de responder), `ContextoHistorial` (`datos/ContextoHistorial.kt:10`) y las pruebas; se puntúa **después** de responder, en `FiltroLlamadas.kt:80,93`, desde `androidApp/.../Dependencias.kt:114`; el aviso toma el primer motivo en `FiltroLlamadas.kt:128` y lo escribe `notificaciones/Notificaciones.kt:76`; el detalle usa `motivosDelAviso` (`historial/LoOcurrido.kt:78`) en `ui/llamadas/PantallaDetalle.kt:176`; lista guardada en `datos/RepositorioLista.kt:21`, desde `envio/Sincronizador.kt:296`; ajuste `recibir_lista` en `datos/AjustesCompartir.kt:43`; lo que se envía, en `envio/SelectorEnvio.kt:137,159,172,203`; lectura del JSON, en `envio/ListaRemota.kt:37` y `envio/ClienteServidor.kt:98,125`, y quién recoge los errores, en `androidApp/.../envio/ConexionHttp.kt:69` y `TareasEnvio.kt:133`. Pruebas: `MotorReglasTest`, `NivelAvisoTest`, `AvisoDeSospechaTest`, `FiltroLlamadasTest`, `ReglaRespuestaUsuarioTest`, `SelectorEnvioTest`, `SincronizadorTest`, `TipoAvisoTest` y las de `ListaRemota`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión. `isswf-verify --stale`: al día.
- Included paths or behavior: `shared/`, `androidApp/.../Dependencias.kt` si hace falta, y `docs/05-fase3-especificacion.md` y `docs/threat-model.md` donde este trabajo los cambie.
- Explicit exclusions: silenciar por la lista (hito 6); pantallas y ajustes nuevos (J002 a J004); `backend/` y `contrato/`; la fecha de última conexión que enseñará Ajustes (J003). Sin dependencias nuevas ni migración: la fecha de la lista cabe en `ajustes`.
- Design, decidido por el coordinador:
  - La lista no es una regla más. `MotorReglas` la aplica después de sumar, porque solo ahí se sabe si una regla descarta el número o si manda lo que dijo la persona. El dato llega por `ContextoRegla`, que solo se consulta después de responder; `ContextoSinHistorial` dice que no.
  - La puntuación es la mayor entre la del móvil y 80; si la del móvil ya daba aviso por sí sola, suma 10, hasta 100. El nivel sale de la tabla de la especificación, no de `nivelDeAviso`.
  - Motivo nuevo en `Motivos`, el primero de la lista: «Varias personas marcaron este número como publicidad o estafa». Reconocer después que contó la lista se hace por ese motivo, como ya se hace con los de la marca. Ninguna `Senal` nueva: el contrato las enumera.
  - Al servidor no vuelve lo que vino de él: con ese motivo, la llamada va sin puntuación, y un fijo sin marcar no se comparte por ese aviso.
- Acceptance criteria:
  1. Móvil en la lista: rojo, 80 como poco. Móvil con conversación de más de un minuto, y fijo con o sin 400 anterior: amarillo. Número que la persona dijo que conoce: sin aviso. Número que marcó: igual que sin lista. Un 400 no se ve afectado. Una prueba por fila, con el filtro y la base de verdad donde ya se hace así.
  2. Ningún número de la lista deja de sonar por estar en ella, tampoco los marcados para silenciar.
  3. La lista cuenta hasta 14 días después de la última vez que se bajó bien, aunque llegara sin cambios; con más, no. Se prueba justo antes y justo después, con reloj falso. Una lista guardada por la versión anterior, sin fecha, no cuenta hasta que se baje otra vez.
  4. Con «recibir avisos» apagado no se avisa por la lista, desde el momento en que se apaga: con una bajada en marcha, con una esperando y sin ninguna.
  5. La lista se consulta después de responder a la llamada. Si la consulta falla, la llamada se avisa y se guarda como sin lista.
  6. Lo que se envía cumple el diseño: sin puntuación si contó la lista, y el fijo sin marcar con ese aviso no se comparte. La especificación lo dice en una frase.
  7. Una respuesta del servidor con miles de listas u objetos anidados, en la lista y en la respuesta a un envío, cuenta como no válida: ni `StackOverflowError` ni nada que tumbe el proceso que filtra las llamadas. Primero se comprueba qué pasa hoy y se dice; si ya aguanta, basta la prueba.
- Checks and expected evidence:
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:allTests --console=plain`
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :androidApp:testDebugUnitTest ktlintCheck detekt --console=plain`
  - Las lanza el coordinador sobre el candidato: `isswf-verify --tier job`, las llamadas 400 comparadas con la base en el mismo emulador, y las capturas del aviso y del detalle, antes y después, con un número de la lista bajada del servidor local.
- Selected methods and required evidence: verification principles: las pruebas de los criterios 1 (conocido y marcado), 3, 4 y 6, vistas fallar al quitar la línea que protegen. isswf-security: `docs/threat-model.md`, S1 y S3, al día con lo que cambie, W5 incluido.
- Methodology considered:
  - isswf-writing: not selected: los documentos solo recogen lo que cambia el código
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: los hechos técnicos se comprueban en el código y en las pruebas
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: la forma ya está decidida en este encargo
  - execution principles: not selected: no añade reintentos ni operaciones que se repitan
  - verification principles: selected: hay plazos, cruces con la bajada y un fallo posible sin comprobar
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - property tests: not selected: son pocas filas y cada una tiene su prueba
  - isswf-e2e: not selected: el recorrido entero desde las pantallas es de J004
  - isswf-security: selected: usa datos de un servidor que puede mentir y cambia qué se envía
  - isswf-performance: not selected: el límite de 500 ms ya tiene su herramienta, probar-llamadas-400.sh
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/threat-model.md`, S1 y S3.
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, y de `.agents/roles/references/verification-principles.md` y `.agents/skills/isswf-security/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los siete criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 140922b5f2d79e28f4a53a98148d9ba9ed0a5a00
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0016/plan.md`.
- Grounding or prior evidence: código leído por el coordinador en la base; no se ha probado qué hace hoy un JSON muy anidado.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otras sesiones. Una sola orden de Gradle a la vez, en primer plano, y sin emulador.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: el primer commit en cuanto compile, y uno por criterio o grupo de criterios.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0016`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda; 22 ejecuciones en toda la iniciativa. Ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
