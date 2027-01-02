# Job brief

## Identity and authorization

- Job ID and brief revision: I0017 / J001, r1.
- Source issue or request: hito 6 de `docs/05-fase3-especificacion.md`, «Silencio automático», sin sus pantallas.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0017, `## Decisions`, 2027-01-02 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "sigue y si puedes paralelizar ya sabes.." (2027-01-02).
- Operation ownership: el coordinador se encarga de push, PR, CI y medidas en el emulador; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: con el ajuste encendido, un móvil que marcaron muchas personas no suena; ante cualquier duda, suena.
- Why this work is needed: la lista ya dice qué números son para silenciar, pero nada lo usa.
- Operator sees or pays: yes: paga las ejecuciones aceptadas en `## Decisions`. No ve nada nuevo hasta J002, porque nadie puede encender el ajuste.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una copia rápida de los números y una condición más en el filtro de llamadas; lo delicado es no retrasar la respuesta ni silenciar a quien no toca.
- Job kind: ordinary
- Indicative time: entre 15 y 30 minutos, lo que tardaron los intentos de I0016 (su retrospectiva). Es una guía, no un límite.

## Scope and acceptance

- Impact map (rutas bajo `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/` salvo que se diga): `FiltroLlamadas.kt` `decidir` y `leer`; `DecisionFiltrado.kt:45-86`; `Aviso.kt` `tipoDeAviso`; `Motivos.kt`; `historial/LoOcurrido.kt` `actuacion` y `motivosDelAviso`; `datos/MarcaNumero.kt`; `datos/RepositorioSilenciados.kt:69,91`; `datos/RepositorioLista.kt:27,51`; `datos/ValorConCopia.kt`; `datos/RepositorioRespuestas.kt` `silenciarSegun` (`loDeshizo` mira `estaActivo`) y `respuestaMasReciente`; `datos/RepositorioEnvios.kt:87` (solo cuenta los activos: una fila inactiva no excluye del envío); `envio/SelectorEnvio.kt` `contoLaLista`; `envio/Sincronizador.kt` `bajarLista`; consultas en `shared/src/commonMain/sqldelight/.../NumeroSilenciado.sq`, `EtiquetaUsuario.sq` y `NumeroRemoto.sq`; copias en fichero en `shared/src/androidMain/.../datos/CopiaEnFichero.kt`; montaje en `androidApp/.../Dependencias.kt` (`filtroLlamadas`, `compartir`, `prepararCopias`, que solo se llama al abrir la pantalla, `ActividadPrincipal.kt:42`); `when` exhaustivos en `androidApp/.../notificaciones/Notificaciones.kt:149`, `ResumenAvisos.kt:15`, `ui/llamadas/PantallaDetalle.kt` y `ui/ajustes/Silenciados.kt:120`. Pruebas: `FiltroLlamadasTest`, `DecisionFiltradoTest`, `AvisoPorListaTest`, `TipoAvisoTest`, `LoOcurridoTest`, `RepositorioSilenciadosTest`, `RepositorioRespuestasTest`, `SincronizadorTest`, `SelectorEnvioTest`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión. `isswf-verify --stale`: al día.
- Included paths or behavior: `shared/`; en `androidApp/`, `Dependencias.kt` y lo que obliguen los `when` exhaustivos; `docs/05-fase3-especificacion.md` y `docs/threat-model.md` donde este trabajo los cambie.
- Explicit exclusions: el interruptor, su advertencia y cualquier otra pantalla (J002); `backend/` y `contrato/`; una migración; dependencias nuevas.
- Design, decidido por el coordinador:
  - **Dos copias.** Lo que la persona dijo de un número va en la copia de marcas que ya existe, con un `MarcaNumero` nuevo que significa «suena»: los móviles cuya última respuesta es «Alguien que conozco» (la última, como `respuestaMasReciente`; `numerosRespondidos` no lo mira) y los que tienen `activo` a 0. No aparece en «Silenciados». Un número silenciado o marcado conserva su marca de hoy.
  - **La copia nueva** está en `filesDir`, solo existe con el ajuste `silencio_colectivo` encendido y lleva los números de `numero_remoto` con `silenciar`, más `lista_bajada_ms` y `version_lista`. Es binaria, con los números ordenados, y se consulta por búsqueda binaria sin cargarla entera. Se sustituye de una vez, con un fichero nuevo y `renameTo`. Un fichero cortado o que no se entiende vale como que no hay copia.
  - **Sin copia, suena.** No se mira la base, así que no sirve `ValorConCopia.leer`.
  - **Un solo cerrojo** para encender, apagar, rehacer tras una bajada e igualar. El ajuste se lee de la base dentro del cerrojo: una bajada en marcha no puede recrear la copia después de apagar. Encender y apagar borran la copia antes de tocar la base; una bajada la sustituye después de guardarse. Cada bajada buena renueva la fecha, aunque llegue sin cambios.
  - **Igualar al abrir la app** compara la cabecera con los ajustes y solo rehace la copia si no coinciden.
  - **Filtro.** La copia nueva se mira solo en un móvil, con `leer { }` y dentro del plazo que ya hay. Se silencia por la lista solo con la agenda en `FUERA`, las marcas leídas y el número sin marca. Un 400 no la mira.
  - **Motivo propio**, con su `TipoAviso` y su `Actuacion`, para no decir «Silenciaste este número». Textos provisionales, que cerrará J002: «Lo marcaron otros usuarios» y, en el aviso, «Llamada silenciada: la marcaron otros usuarios». En el detalle no se repite junto a `Motivos.OTROS_USUARIOS`.
  - **«Dejar de silenciar»** añade la fila con `activo` a 0 si no la hay. Solo el botón: responder «Alguien que conozco» ya queda en la respuesta.
  - **Envío.** La llamada se comparte como `SILENCIADA`, sin `puntuacion`, también si puntuarla falló y solo lleva el motivo nuevo.
- Acceptance criteria:
  1. Con el ajuste apagado, ningún número de la lista se silencia y la copia no existe.
  2. Encendido, suena siempre un número si está en la agenda, si no se pudo comprobar la agenda, si la persona dijo que lo conoce, si pulsó «Dejar de silenciar» (también uno silenciado solo por la lista), si no es un móvil, si solo es para avisar, si no se pudieron leer las marcas o si la copia falta, está rota o no se lee a tiempo. Cada caso tiene su prueba.
  3. Una lista bajada hace 14 días justos silencia; con un milisegundo más, no.
  4. La copia cambia al encender, al apagar y al bajar una lista; lo que la persona dice de un número cambia la de marcas. Encender y apagar se prueban con una bajada en marcha, con una esperando un reintento, sin ninguna y tras recrear los repositorios, como cuando Android cierra la app: vale siempre lo último que pidió la persona.
  5. Lo que la persona silenció o marcó sigue mandando, con su propio motivo, también con la agenda sin comprobar.
  6. La llamada se guarda como silenciada, con el motivo de la lista, y se envía como dice el diseño.
  7. Una prueba con 50.000 números comprueba que la copia se escribe, se lee y encuentra el primero, el último y uno ausente.
  8. `docs/threat-model.md` deja de decir en I36 que la lista no silencia, y dice qué lo limita y dónde se cumple. La especificación nombra las dos copias en una frase.
- Checks and expected evidence:
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:allTests --console=plain`
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :androidApp:testDebugUnitTest :androidApp:compileDebugAndroidTestKotlin ktlintCheck detekt --console=plain`
  - Las lanza el coordinador sobre el candidato: `isswf-verify --tier job`; en `alm_api29`, con la versión publicable y 50.000 números puestos en la base con `adb root`, las llamadas 400 alternadas con las de la base y 30 llamadas de un móvil para silenciar, con la app parada.
- Selected methods and required evidence: verification principles: las pruebas de los criterios 2, 3 y 4, vistas fallar al quitar la línea que protegen. execution principles: cómo se ordenan la base y la copia, y qué queda si el proceso muere entre una y otra. isswf-security: `docs/threat-model.md`, S1 y S3, al día.
- Methodology considered:
  - isswf-writing: not selected: los documentos solo recogen lo que cambia el código
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: los hechos técnicos ya se han leído en el código
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: la forma ya está decidida en este encargo
  - execution principles: selected: la bajada, la persona y el cierre de la app se cruzan sobre la misma copia
  - verification principles: selected: hay plazos y cruces, y un fallo deja a alguien sin oír una llamada
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - property tests: not selected: son pocos casos y cada uno tiene su prueba
  - isswf-e2e: not selected: el recorrido entero desde las pantallas es de J002
  - isswf-security: selected: datos de un servidor que puede mentir pasan a silenciar llamadas
  - isswf-performance: not selected: el límite de 500 ms lo mide el coordinador en el emulador
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/threat-model.md`, S1 y S3.
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md` («Silencio automático»), `docs/threat-model.md`, y de `.agents/roles/references/verification-principles.md`, `.agents/roles/references/execution-principles.md` y `.agents/skills/isswf-security/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los ocho criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 53865dd8e11e644b29727edc16e6e99f3c3d7c08
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0017/plan.md`.
- Grounding or prior evidence: código leído por el coordinador en la base.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria. Una sola orden de Gradle a la vez, en primer plano, y sin emulador.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: el primer commit en cuanto compile, y uno por criterio o grupo de criterios.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0017`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda; 12 ejecuciones en toda la iniciativa. Ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
