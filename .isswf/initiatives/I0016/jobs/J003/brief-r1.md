# Job brief

## Identity and authorization

- Job ID and brief revision: I0016 / J003, r1.
- Source issue or request: hito 5 de `docs/05-fase3-especificacion.md`, «Pantallas», corregido por el boceto que aprobó el autor.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0016, `## Decisions`, 2026-12-30 ("Inicio", "Boceto de las pantallas" y "Capturas de J002").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si a todo!" (2026-12-30); boceto, "Ok"; capturas de J002 y empezar con otra sesión en el equipo, "Ok y ok" (2026-12-30).
- Operation ownership: el coordinador se encarga de push, PR, CI, emulador y capturas; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: en Ajustes, «Avisar a otros usuarios» enseña si se comparte y deja encenderlo y apagarlo. Todo el mundo recibe los avisos de otros usuarios.
- Why this work is needed: hoy, quien dijo «Ahora no» no puede cambiar de idea, y quien dijo que sí no puede dejarlo.
- Operator sees or pays: yes: ve todas las pantallas; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: un apartado de Ajustes con su interruptor, y retirar el ajuste de recibir la lista; se cruza con el envío en segundo plano.
- Job kind: ordinary
- Indicative time: unos 30 minutos. Es una guía, no un límite.

## Scope and acceptance

- Impact map: Ajustes en `ui/ajustes/` (`Apartado.kt`, `ApartadoDeAjuste.kt`, `PantallaAjustes.kt`, `ModeloAjustes.kt`, `RutaAjustes.kt`; el interruptor está en `Desconocidos.kt`) y `ui/NavegacionAjustes.kt`; la decisión, en `ui/avisar/` (`ModeloAvisar`, `PantallaAvisar`, `RutaAvisar`), que hoy empieza siempre en la pregunta; la tarjeta, en `ui/llamadas/Rutas.kt`, con `PreferenciasBienvenida.decidirAvisar`; `envio/Compartir.kt` y `Dependencias.kt` (`compartir`, nulo sin dirección; `ambitoDePantallas`; `dejarDeCompartir`); en `shared`, `Sincronizador` (`activar`, `desactivar`, `haceFaltaCodigo`, `haDejadoDeValer`, `recibirLista`, `vaciarListaApagada`), `AjustesCompartir` y `RepositorioLista` (`vaciar`, `estaEnLista`). Pruebas: `PantallaAjustesTest`, `ModeloAjustesTest`, `NavegacionAjustesTest`, `SincronizadorTest`, `AvisarSincronizadorTest`, `ModeloAvisarTest`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests :androidApp:testDebugUnitTest`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión. `isswf-verify --stale`: al día.
- Included paths or behavior: `androidApp/`; `shared/`, para retirar `recibir_lista` y para que se pueda observar si se comparte; `docs/05-fase3-especificacion.md`, `docs/03-pantallas-fase1.md` y `docs/threat-model.md`.
- Explicit exclusions: borrar lo compartido, también su línea en la pantalla (J004); silenciar por la lista (hito 6); el enlace a la política de privacidad (hito 7); construir el guion de códigos (hito 8), que aquí solo se escribe en la especificación; `backend/` y `contrato/`. Sin dependencias ni permisos nuevos.
- Design, decidido por el coordinador sobre el boceto, `.isswf/initiatives/I0016/diseno/boceto.png` (es una imagen: ábrela y míralo; segunda fila):
  - Fila «Avisar a otros usuarios», la tercera, detrás de «Desconocidos», con `ic_personas`. Debajo, «Sí» o «No», según si ahora se comparte. Sin dirección del servidor, la fila no sale.
  - Su pantalla: «Volver», el título «Avisar a otros usuarios», una tarjeta que es toda ella el interruptor «Avisar a otros», y el enlace «Qué se comparte», que abre la pantalla que ya existe y vuelve aquí. Nada más.
  - Apagar vale al momento y no pregunta nada.
  - Encender sin que haga falta código: se enciende. Mientras espera, el interruptor sale encendido con «Un momento…» debajo del nombre, y otra pulsación lo apaga. Si no se puede, vuelve a apagado y dice «Ahora no se puede. Inténtalo más tarde.».
  - Encender cuando hace falta código: se abre la pantalla del código que ya existe. Con el sí conseguido vuelve al apartado, ya encendido, sin la pantalla de gracias. «Ahora no» y «Atrás» vuelven con él apagado.
  - Si el servidor ha dejado de admitir el código, sale apagado, con «Tu código ya no vale. Enciende para poner otro.» en la tarjeta, y la fila dice «No».
  - Si un cambio no se puede guardar, el texto que ya usan los demás apartados.
  - Encender o apagar aquí cuenta como decidir: la tarjeta de «Mis llamadas» no vuelve a salir.
  - Lo que se enseña sale de un solo sitio, que vive lo que el proceso (`Compartir`), y no de la pantalla: si se comparte, si se está pidiendo y si el código ya no vale. En J002 el estado vivía en la pantalla y «Ahora no» podía dejar compartir encendido. Salir del apartado mientras espera no cancela lo pedido; la pantalla del código mantiene la regla de J002.
  - `recibir_lista` desaparece del código: ni se lee ni se guarda. Lo que alguien tuviera guardado deja de contar, sin migración. Se van también `recibirLista` y lo que solo servía para vaciar la lista apagada, con sus pruebas.
  - Texto mínimo: ninguno que no esté aquí o en el boceto, y nada del funcionamiento interno. Así lo pidió el autor.
- Acceptance criteria:
  1. La fila y su pantalla son las de este encargo, y con las seis filas la lista cabe en 360 × 640 dp con la letra normal, como pide `docs/03-pantallas-fase1.md`. Sin dirección del servidor, Ajustes queda como hoy.
  2. Vale siempre lo último que pidió la persona, y la pantalla lo enseña. Se prueba encender, apagar y encender y apagar seguidos, con el `Sincronizador` de verdad: con una pasada en marcha, con una esperando un reintento y sin ninguna.
  3. Salir del apartado o girar el móvil mientras espera no pierde ni repite la petición; al volver se ve cómo ha quedado o que sigue esperando. Apagar en «Mis llamadas» («Ahora no» de la tarjeta) o en la pantalla del código también gana a un encendido pedido en Ajustes.
  4. Apagar no borra nada ni lo ofrece: lo ya compartido sigue hasta caducar a los 90 días.
  5. Si el servidor deja de admitir el código, la pantalla lo dice y encender lleva a poner otro. Con otro válido se vuelve a compartir.
  6. Los avisos de otros usuarios llegan comparta o no. Una base con `recibir_lista` en `false` vuelve a bajar la lista y a avisar por ella; se prueba.
  7. Los documentos dicen lo mismo que la app:
     - `docs/05-fase3-especificacion.md`: la decisión 2 y el alcance, sin «puede apagarlo» y con el nombre nuevo; «Dejar de compartir», sin preguntar por el borrado; los ajustes nuevos, sin `recibir_lista`; la fila de Ajustes de «Pantallas», sin recibir avisos ni la última conexión; y, en el hito 8, `herramientas/crear-codigos.sh <cuántos>`: se ejecuta en el ordenador del autor con su sesión de Cloudflare, enseña los códigos una sola vez y guarda en el servidor solo su resumen.
     - `docs/03-pantallas-fase1.md`: el apartado nuevo en el dibujo, la lista y la tabla de «Ajustes».
     - `docs/threat-model.md`: I36, sin «recibir avisos», e I37 con la entrada nueva.
     - `herramientas/buscar-textos-retirados.sh` no encuentra restos.
  8. Accesibilidad de `docs/03-pantallas-fase1.md`: 56 dp, `sp`, tokens de color. TalkBack lee la tarjeta de una vez, con su nombre, su estado y lo que diga debajo, y anuncia «Un momento…», los fallos y el resultado. Al 200 % no se parte ninguna palabra: el interruptor pasa debajo, como en «Desconocidos».
  9. El código y los números no salen en ningún registro.
- Checks and expected evidence:
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:allTests :androidApp:testDebugUnitTest ktlintCheck detekt --console=plain`
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :androidApp:assembleDebugAndroidTest --console=plain`
  - Las lanza el coordinador sobre el candidato: `isswf-verify --tier job`; las pruebas de pantalla en `alm_api29`; y las capturas de antes y después en `alm_api37`, en claro, en oscuro y con la letra al 200 %.
- Selected methods and required evidence: verification principles: las pruebas de los criterios 2, 3 y 6, vistas fallar al quitar la línea que protegen; las que necesitan emulador, las ve fallar el coordinador: dile en A001 qué línea quitar. isswf-security: `docs/threat-model.md`, S1, al día. isswf-writing: los textos de `docs/`, cortos y sin repetir la especificación.
- Methodology considered:
  - isswf-writing: selected: corrige tres documentos
  - isswf-interview: not selected: el autor ya aprobó el boceto y las capturas de J002
  - researcher: not selected: los hechos técnicos se comprueban en el código
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: la forma ya está decidida en este encargo
  - execution principles: selected: encender y apagar se cruzan con la pasada en marcha y con su reintento
  - verification principles: selected: hay peticiones que se cruzan con una tarea en marcha
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - property tests: not selected: trigger does not apply
  - isswf-e2e: not selected: el recorrido entero desde las pantallas es de J004
  - isswf-security: selected: es el permiso para compartir datos
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/03-pantallas-fase1.md`, "Principios" y "Paleta"; `docs/threat-model.md`, S1.
- Required-resource consumption evidence: registrar la lectura de esos tres, de `docs/05-fase3-especificacion.md`, del boceto, y de `.agents/roles/references/verification-principles.md`, `.agents/roles/references/execution-principles.md`, `.agents/skills/isswf-security/SKILL.md` y `.agents/skills/isswf-writing/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`, `docs/03-pantallas-fase1.md`) y Spec (los nueve criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): c5eeb966b68bfe40f6df96cae935ff2d98a6b0cd
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `.isswf/initiatives/I0016/diseno/boceto.png`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0016/plan.md`.
- Grounding or prior evidence: código leído por el coordinador en la base.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otras sesiones. Una sola orden de Gradle a la vez, en primer plano, y sin emulador.

## Dependencies and ownership

- Dependencies: J002, integrado en `initiative/I0016`.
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
