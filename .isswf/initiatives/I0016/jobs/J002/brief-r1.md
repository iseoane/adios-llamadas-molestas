# Job brief

## Identity and authorization

- Job ID and brief revision: I0016 / J002, r1.
- Source issue or request: hito 5 de `docs/05-fase3-especificacion.md`, «Pantallas», corregido por el boceto que aprobó el autor.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0016, `## Decisions`, 2026-12-30 ("Inicio" y "Boceto de las pantallas").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si a todo!" (2026-12-30); boceto, "Ok" (2026-12-30).
- Operation ownership: el coordinador se encarga de push, PR, CI, emulador y capturas; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: la persona ve la pregunta «¿Avisamos a otros usuarios?» al final de la bienvenida, o una vez en «Mis llamadas» si ya usaba la app, y decide.
- Why this work is needed: compartir ya funciona por dentro, pero ninguna pantalla lo pide.
- Operator sees or pays: yes: ve todas las pantallas; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una pantalla con dos entradas, bienvenida y «Mis llamadas», y el código de invitación; los textos los juzga el autor.
- Job kind: ordinary
- Indicative time: unos 30 minutos. Es una guía, no un límite.

## Scope and acceptance

- Impact map: bienvenida en `ui/bienvenida/` (`PantallaBienvenida.kt`, `EstadoBienvenida.kt` con `PASO_FINAL`, `RutaBienvenida.kt`, `PreferenciasBienvenida.kt`); portada en `ui/llamadas/PantallaHistorial.kt`, `TarjetasHistorial.kt` y `Rutas.kt`; `ui/Navegacion.kt`; `envio/Compartir.kt`, que es nulo sin dirección (`Dependencias.kt`, `compartir`); `Sincronizador.activar`, `haceFaltaCodigo` y `ResultadoActivar`; campos que salen, en `LlamadaCompartida.aJson`; textos en `strings.xml`, con «no envía nada por su cuenta» en `bienvenida_filtrar_frase`, `no_envia_nada` y `exportar_aviso`. Pruebas: `PantallaBienvenidaTest`, `PantallaHistorialTest`, `PreferenciasBienvenidaTest`, `NavegacionAjustesTest` y las de `EstadoBienvenida`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests :androidApp:testDebugUnitTest`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión. `isswf-verify --stale`: al día.
- Included paths or behavior: `androidApp/`; `shared/` solo si hace falta para la prueba de los campos; `docs/05-fase3-especificacion.md` («Pantallas»), `docs/03-pantallas-fase1.md` y `docs/threat-model.md` donde este trabajo los cambie.
- Explicit exclusions: el apartado de Ajustes, retirar `recibir_lista` y la hora de la última conexión (J003); borrar lo compartido (J004); silenciar por la lista; la política de privacidad; `backend/` y `contrato/`. Sin dependencias ni permisos nuevos.
- Design, decidido por el coordinador sobre el boceto, `.isswf/initiatives/I0016/diseno/boceto.png` (es una imagen: ábrela y míralo; primera fila y la tarjeta de la segunda):
  - Una sola ruta para decidir, con cuatro pantallas, que usan la bienvenida, la tarjeta y, en J003, Ajustes. Paquete propio, `ui/avisar/`.
  - Pregunta: dibujo, «¿Avisamos a otros usuarios?», «Compartiremos los números desconocidos que te llamen. Nunca tu nombre ni tus contactos.», enlace «Qué se comparte» y dos botones iguales con contorno, «Sí, avisar» y «Ahora no».
  - «Qué se comparte»: tarjeta «Se comparte» con «El número, el día y la hora», «Cuánto sonó y si hablaste poco o mucho» y «Si parecía publicidad o estafa»; tarjeta «Nunca» con «Tu nombre ni tu número» y «Tus contactos». Cada línea, con su icono. La segunda línea cambia la del boceto, «Cuánto sonó y si contestaste», porque también se envía si la conversación fue corta o larga (`conversacion`).
  - Código, solo si hace falta: «Escribe tu código de invitación», el campo, «Seguir» y «Ahora no». Admite minúsculas y espacios. Con menos de 8 letras o cifras dice que no vale sin preguntar al servidor.
  - Final: «Gracias por avisar», «Puedes dejarlo en Ajustes.» y «Empezar» desde la bienvenida; desde la tarjeta, «Volver».
  - Mensajes: código que no vale, «No vale. Revísalo.»; sin conexión o servidor ocupado, «Ahora no se puede. Inténtalo más tarde.». Mientras espera, el botón pulsado dice «Un momento…» y no admite otra pulsación.
  - En la bienvenida es el paso 6 de 6, detrás de «Revisa otros bloqueos», cuyo botón pasa a «Seguir». Sin dirección del servidor, todo queda como hoy: cinco pasos, «Empezar» y ninguna tarjeta.
  - La tarjeta sale en «Mis llamadas» a quien terminó la bienvenida sin que se le preguntara: «¿Avisamos a otros usuarios?», «Ver» y «Ahora no». Desaparece para siempre al decidir, sí o no, en cualquiera de las dos entradas. Volver atrás desde la pregunta no es decidir. La decisión se recuerda; perder el rol y repetir la bienvenida no vuelve a preguntar.
  - Donde este encargo y el boceto digan algo distinto, manda este encargo.
  - Texto mínimo: ninguno que no esté aquí o en el boceto, y nada del funcionamiento interno. Así lo pidió el autor.
- Acceptance criteria:
  1. Las dos entradas llevan a la misma decisión, con los textos de este encargo y en su orden. La tarjeta sale una sola vez.
  2. Sin pulsar «Sí, avisar» no se comparte nada ni se contacta con el servidor para darse de alta. Ninguna opción viene elegida ni destacada.
  3. Una prueba falla si `LlamadaCompartida.aJson` lleva un campo que «Qué se comparte» no cuenta: cada línea declara los campos que explica y la prueba compara los dos conjuntos. El `id`, que es al azar, se exceptúa por su nombre y con su motivo.
  4. Los cuatro resultados de `activar` tienen su salida: activado, pide código, no vale, más tarde. Con un código que ya no hace falta, no se pide.
  5. Dejarlo mientras `activar` espera, con «Ahora no» o con «Atrás», deja compartir apagado aunque el servidor conteste después que sí. Se prueba con una pasada en marcha, con una esperando un reintento y sin ninguna. Girar el móvil mientras espera no pierde ni repite la petición, ni borra lo escrito.
  6. Si se pide borrar mientras `activar` espera, no se pide otro código ni se dan las gracias.
  7. Ningún texto sigue diciendo que la app no envía nada: `bienvenida_filtrar_frase` queda en «La app las silencia por ti.»; `no_envia_nada`, en «La app solo comparte llamadas si tú quieres.»; `exportar_aviso` pierde su primera frase. `herramientas/buscar-textos-retirados.sh` no encuentra restos en los documentos vigentes.
  8. Accesibilidad de `docs/03-pantallas-fase1.md`: 56 dp, letra en `sp`, tokens de color, el foco al título al cambiar de pantalla, y los errores y «Un momento…» se anuncian a TalkBack. A 360 × 640 dp con letra normal, la pregunta cabe entera; al 200 % se desplaza y no parte palabras.
  9. El código no sale en ningún registro.
- Checks and expected evidence:
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:allTests :androidApp:testDebugUnitTest ktlintCheck detekt --console=plain`
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :androidApp:assembleDebugAndroidTest --console=plain`
  - Las lanza el coordinador sobre el candidato: `isswf-verify --tier job`; las pruebas de pantalla en `alm_api29`; y las capturas de antes y después en `alm_api37`, en claro, en oscuro y con la letra al 200 %.
- Selected methods and required evidence: verification principles: las pruebas de los criterios 2, 3 y 5, vistas fallar al quitar la línea que protegen. isswf-security: `docs/threat-model.md`, S1, al día. isswf-writing: los textos de `docs/`, cortos y sin repetir la especificación.
- Methodology considered:
  - isswf-writing: selected: corrige tres documentos
  - isswf-interview: not selected: el autor ya aprobó el boceto
  - researcher: not selected: los hechos técnicos se comprueban en el código
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: la forma ya está decidida en este encargo
  - execution principles: not selected: no añade reintentos; los que hay son de I0015
  - verification principles: selected: hay peticiones que se cruzan con una tarea en marcha
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - property tests: not selected: el código de invitación tiene una forma simple, de 8 letras o cifras
  - isswf-e2e: not selected: el recorrido entero desde las pantallas es de J004
  - isswf-security: selected: es el permiso para compartir datos
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/03-pantallas-fase1.md`, "Principios" y "Paleta"; `docs/threat-model.md`, S1.
- Required-resource consumption evidence: registrar la lectura de esos tres, de `docs/05-fase3-especificacion.md`, del boceto, y de `.agents/roles/references/verification-principles.md`, `.agents/skills/isswf-security/SKILL.md` y `.agents/skills/isswf-writing/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`, `docs/03-pantallas-fase1.md`) y Spec (los nueve criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): c8f50aed4caa348cff71ed5013b095961c2579a4
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `.isswf/initiatives/I0016/diseno/boceto.png`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0016/plan.md`.
- Grounding or prior evidence: código leído por el coordinador en la base.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otras sesiones. Una sola orden de Gradle a la vez, en primer plano, y sin emulador.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0016`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: el primer commit en cuanto compile, y uno por criterio o grupo de criterios. El registro del intento se rellena según avanza.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0016`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda; 22 ejecuciones en toda la iniciativa. Ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
