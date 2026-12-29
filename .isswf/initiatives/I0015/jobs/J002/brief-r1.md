# Job brief

## Identity and authorization

- Job ID and brief revision: I0015 / J002, r1.
- Source issue or request: hito 4 de `docs/05-fase3-especificacion.md`, la parte de `shared`.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0015, `## Decisions`, 2026-12-29 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si. Abre iniciativa y atacala" (2026-12-29).
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: `shared` guarda lo que necesita la conexión y sabe enviar, corregir, borrar, renovar y bajar la lista, comprobado con una conexión simulada y una base de verdad.
- Why this work is needed: J003 solo tiene que poner la conexión de Android encima, y el iPhone usará lo mismo.
- Operator sees or pays: no: no cambia ninguna pantalla ni se conecta nada todavía; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: migración, envío y lista en `shared`; se comprueba con pruebas, sin emulador.
- Job kind: ordinary
- Indicative time: unknown: no hay trabajos parecidos medidos en este proyecto. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `DatosEvento` en `shared/.../datos/EventoLlamada.kt:51`, que construyen `DecisionFiltrado.kt:98`, `FilaEvento.kt:29` y `FiltroLlamadas.kt:93`; columnas de `evento_llamada` enumeradas en `RepositorioLlamadas.kt:27,51,120` y `CrearBaseDatos.kt:15`; exportación, que no debe cambiar, en `androidApp/.../exportacion/Exportador.kt:67`; `RepositorioAjustes.kt:56` (`leerColaborar`, sin más uso que su prueba); selección de llamadas en `envio/SelectorEnvio.kt:74` y contrato en `envio/LlamadaCompartida.kt:40,63`. Creación de la base en la app: `androidApp/.../Dependencias.kt:43`. Pruebas: `EsquemaTest`, `MigracionTest`, `RepositorioAjustesTest`, `RepositorioLlamadasTest`, `ExportacionTest`, `FiltroLlamadasTest`, `SelectorEnvioTest` y `CasosContratoTest`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`, que también valida las migraciones; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/`, y `docs/05-fase3-especificacion.md`, `contrato/README.md` y `docs/threat-model.md` solo donde este trabajo los cambie.
- Explicit exclusions: `androidApp/` (salvo que deje de compilar), `backend/`, `INTERNET`, WorkManager, el efecto de la lista en los avisos y el silencio automático (hitos 5 y 6), textos y pantallas. Sin dependencias nuevas.
- Design:
  - **Punto de partida:** el borrador `6f78ab64c4396c5d581ccaa4cab0cf527c1ef0a8`, sin probar ni revisar. Tráelo con `git cherry-pick -n 6f78ab64c4396c5d581ccaa4cab0cf527c1ef0a8` y trátalo como código ajeno: léelo entero, corrige lo que esté mal y quita lo que sobre.
  - `3.sqm` y `esquemas/4.db` (tarea `:shared:generateCommonMainBaseDatosSchema`): columna `evento_llamada.senales` y tablas `identificador`, `envio` y `numero_remoto`. Los números marcados y los envíos no salen en la exportación.
  - `ClienteServidor` traduce las cinco peticiones y los códigos del contrato sobre una `Conexion` que solo sabe mandar una petición. `shared` no aplica el plugin de serialización: `JsonObject`, no `@Serializable`.
  - `Sincronizador` hace una pasada: borrar lo pedido, renovar, enviar y bajar la lista. Una sola a la vez. Dice si conviene repetirla pronto.
  - Lo que se va a mandar se anota **antes** de mandarlo, con su `id`: si se pierde la respuesta, se repite lo mismo y una baja posterior sabe que quizá está en el servidor.
  - Lo que manda el servidor no es de fiar: respuestas, `Retry-After` y lista. Una lista con algo inesperado se descarta entera.
- Acceptance criteria:
  1. Las bases de las versiones 1, 2 y 3, con datos, se actualizan sin perder historial, respuestas, silenciados ni ajustes, y quedan con el mismo esquema que una nueva. Las señales de cada llamada nueva se guardan.
  2. Sin permiso no se envía ninguna llamada, aunque se retire entre dos lotes. Al darlo, solo cuentan las posteriores. Las bajas salen también sin permiso y sin poder mirar la agenda.
  3. Si no se puede comprobar la agenda, no sale ninguna llamada, tampoco los 400. La agenda se mira de nuevo en cada pasada.
  4. Si se pierde la respuesta a un alta, una renovación, un envío o un borrado, la pasada siguiente repite lo mismo: mismos `id`, mismo secreto, sin duplicar.
  5. Cada código del contrato hace lo que dice su tabla: `400` descarta, `401` deja de enviar y queda guardado para poder decirlo, `429` y `503` esperan lo que pide `Retry-After`, también en la pasada siguiente. Las rechazadas no se repiten.
  6. Los lotes cumplen los límites: 100 elementos y 20 respuestas, sumando bajas. Cada llamada se corrige y se borra con el secreto con el que se envió.
  7. La renovación toca a los 90 días. Después, la respuesta sobre un número marcado con el secreto anterior no se vuelve a mandar.
  8. Borrar lo compartido sin conexión queda pendiente y se completa después, con todos los secretos conservados.
  9. La lista: completa sustituye, cambios se suman, la completa atrasada pide después sus cambios, y con un dato no válido (tipo, formato, repetidos, un fijo para silenciar, un 400) se conserva la anterior. Apagada, se vacía y no se pide.
  10. Retirar la marca de una llamada ya enviada, sin permiso o sin poder mirar la agenda, pide borrarla: la marca no puede quedarse en el servidor porque ya no se pueda enviar la corrección (I0015/J001/V001, F9). Con permiso y agenda, se corrige como siempre. La especificación lo dice en una frase.
  11. Los ejemplos marcados de `SelectorEnvioTest` llevan una duración que el servidor admitiría (I0015/J001/V001, F8).
  12. El secreto no aparece en `toString()`, excepciones ni registros, tampoco dentro de los tipos que lo llevan.
- Checks and expected evidence:
  - `./gradlew :shared:allTests --console=plain`
  - `./gradlew :shared:verifySqlDelightMigration --console=plain`
  - `./gradlew ktlintCheck detekt --console=plain`
  - Además, `./gradlew build` una vez sobre el candidato final, que lanza el coordinador con `isswf-verify --tier job`.
  - Las pruebas nuevas cubren los riesgos de los criterios 1 a 12. La del `Sincronizador` usa un servidor simulado que guarda lo recibido y puede perder la respuesta **después** de guardar, no solo antes.
- Selected methods and required evidence: design principles: ningún tipo nuevo sin un uso real en este trabajo o en J003. execution principles: una prueba por cada punto donde se puede cortar una pasada. verification principles: las pruebas de los criterios 2, 3, 4 y 12, vistas fallar al quitar la línea que protegen.
- Methodology considered:
  - isswf-writing: not selected: los documentos solo cambian si el código se aparta de ellos
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: los hechos técnicos se comprueban en el código y en las pruebas
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: selected: añade tablas y una interfaz que implementará cada plataforma
  - execution principles: selected: reintentos, migración y operaciones que se cortan a medias
  - verification principles: selected: parte de un borrador sin pruebas propias
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: el recorrido con servidor y emulador es de J003
  - isswf-security: selected: decide qué datos personales salen del móvil y trata datos de un servidor que puede mentir
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/threat-model.md`, S1.
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, y de `.agents/roles/references/design-principles.md`, `.agents/roles/references/execution-principles.md`, `.agents/roles/references/verification-principles.md` y `.agents/skills/isswf-security/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Las pruebas previstas cubren los criterios, pero las escribe quien escribe el código y aquí se decide qué datos salen del móvil. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los doce criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): la punta de `initiative/I0015` que nombra el encargo del despacho.
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0015/plan.md`.
- Grounding or prior evidence: el borrador compila con las pruebas adaptadas (`:shared:compileAndroidHostTest`, 2026-12-29). No se ha ejecutado ninguna prueba sobre él.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle a la vez y sin emulador. Daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: None. J001 corrige a la vez `backend/` y documentos. Su único cambio del contrato: quitar una respuesta ya enviada no gasta el límite de 20 al día.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0015`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
