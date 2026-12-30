# Job brief

## Identity and authorization

- Job ID and brief revision: I0016 / J004, r1.
- Source issue or request: hito 5 de `docs/05-fase3-especificacion.md`, «Dejar de compartir», con el boceto que aprobó el autor.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0016, `## Decisions`, 2026-12-30 ("Inicio", "Boceto de las pantallas" y "Respuesta a las capturas de J003").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si a todo!" (2026-12-30); capturas de J003 y empezar con otra sesión en el equipo, "Avisar a otros usuarios?? Es compartir con ellos no?? Por lo demás ok" (2026-12-30).
- Operation ownership: el coordinador se encarga de push, PR, CI, emulador y capturas; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: en Ajustes, quien compartió puede borrarlo y ve si está pendiente o ya está borrado. Las pantallas dicen «compartir», no «avisar a otros».
- Why this work is needed: hoy no hay forma de borrar desde la app, y el autor no reconoce «Avisar a otros usuarios» como compartir.
- Operator sees or pays: yes: ve todas las pantallas; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: un solo recorrido, borrar lo compartido, con su aviso previo y su estado pendiente.
- Job kind: ordinary
- Indicative time: unos 30 minutos, lo que tardaron J002 y J003. Es una guía, no un límite.

## Scope and acceptance

- Impact map: leído en la base; `…` es `io/github/iseoane/adiosllamadas`:
  - `shared/src/commonMain/kotlin/…/envio/Compartir.kt`: `EstadoCompartir`, `Peticion`, `estado` y `borrarLoCompartido`, que hoy no apunta el fallo al guardar, como sí hace `desactivar`.
  - `…/envio/Sincronizador.kt`: `borrarLoCompartido`, `borrarLoPedido`, `hayAlgoCompartido` (incluye lo ya pedido) y `cambiosAlCompartir`. `…/datos/AjustesCompartir.kt`, `retirarPermisoYPedirBorrado`; `…/datos/EstadoIdentificador.kt`.
  - `androidApp/src/main/kotlin/…/Dependencias.kt`: `cambiarCompartir`, `ambitoDePantallas`. `…/ui/ajustes/AvisarAOtros.kt`, `RutaAjustes.kt` (`RutaAvisarAOtros`, `AlSalir`, `yaAbierta`), `ApartadoDeAjuste.kt`, `Apartado.kt`; `…/ui/NavegacionAjustes.kt` (`abiertaDesde`); `…/ui/avisar/PantallaAvisar.kt` (`EnlaceQueSeComparte`); `…/ui/componentes/` (`PantallaConVolver`, `Pagina`, `Botones`, `ALaVista`).
  - Textos: `androidApp/src/main/res/values/strings.xml`, `avisar_*` y `apartado_avisar_a_otros`.
  - Pruebas: `SincronizadorTest`, `ModeloAvisarTest`, `PantallaAjustesTest`, `NavegacionAjustesTest`, `PantallaAvisarTest`, `PantallaHistorialTest`, `RecorridoCompartirTest`, `TareasEnvioTest`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests :androidApp:testDebugUnitTest`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión. `isswf-verify --stale`: al día.
- Included paths or behavior: `androidApp/`; `shared/`, para enseñar qué queda y qué está pendiente; `docs/`.
- Explicit exclusions: cambiar cómo se borra en el servidor o en `Sincronizador.sincronizar`; `backend/` y `contrato/`; silenciar por la lista (hito 6); la política de privacidad (hito 7). Sin dependencias ni permisos nuevos. Los identificadores del código (`AvisarAOtros`, `avisar_*`, `ui/avisar/`) no se renombran: solo lo que se lee.
- Design, decidido por el coordinador sobre el boceto, `.isswf/initiatives/I0016/diseno/boceto.png` (es una imagen: ábrela; última pantalla de la segunda fila y primera de la tercera). Donde el boceto dice «avisar», vale esta tabla:

  | Hoy | Pasa a |
  | --- | --- |
  | Fila de Ajustes «Avisar a otros usuarios» | «Compartir con otros», para que quepa en una línea |
  | Título de su pantalla «Avisar a otros usuarios» | «Compartir con otros usuarios» |
  | Interruptor «Avisar a otros» | «Compartir» |
  | «¿Avisamos a otros usuarios?» | «¿Compartes con otros usuarios?» |
  | «Compartiremos los números desconocidos que te llamen. Nunca tu nombre ni tus contactos.» | «Compartiremos los números desconocidos que te llamen, para avisarles. Nunca tu nombre ni tus contactos.» |
  | «Sí, avisar» | «Sí, compartir» |
  | «Gracias por avisar» | «Gracias por compartir» |

  - «Borrar lo que compartí» es un enlace subrayado, en `secundario`, de 56 dp, abajo del todo en la pantalla del apartado; con la letra grande, al final de lo que se desplaza. Sale si queda algo que borrar y no se ha pedido ya, se comparta o no.
  - Abre una pantalla: «Volver», «¿Borrar lo que compartiste?», «Ya no servirá para avisar a otros. Si vuelves, te pediremos otro código.», y abajo «No borrar» (relleno) y «Sí, borrar» (contorno). «No borrar», «Volver» y «Atrás» vuelven sin hacer nada.
  - «Sí, borrar» vuelve al apartado al momento, apagado, sin esperar a la red. El borrado sigue aunque se cierre la pantalla.
  - Mientras quede algo por borrar, una tarjeta neutra dice «Has pedido borrar lo que compartiste. Se borrará cuando tengas internet.». Sale también al abrir la app otro día.
  - Si termina con el apartado a la vista, la tarjeta pasa a decir «Borrado.», hasta que se sale. Si no, solo desaparece.
  - Si no se puede guardar la petición, «No se ha podido guardar el cambio.», como los demás apartados, y la línea sigue.
  - La línea ocupa el mismo sitio que «Sí, borrar»: la segunda de dos pulsaciones seguidas no puede borrar.
  - Lo que se enseña sale de `Compartir` y de la base, no de la pantalla.
  - Texto mínimo: ninguno que no esté aquí. Así lo pidió el autor.
- Acceptance criteria:
  1. La línea, su pantalla, la tarjeta y «Borrado.» son los de este encargo. Sin nada compartido, la línea no sale.
  2. Pedir el borrado apaga compartir y lo deja pendiente en la base antes de contestar. Se prueba con el `Sincronizador` de verdad: con una pasada en marcha, con una esperando un reintento y sin ninguna. En los tres casos se ve pendiente y, al completarse, deja de salir.
  3. Sin conexión sigue pendiente y se dice, también al volver a crear `Compartir` con la misma base. Al volver la red se completa.
  4. Encender mientras hay un borrado pendiente pide otro código; con el código nuevo se comparte, la petición de borrado no se pierde y la línea vuelve a salir por lo nuevo.
  5. Apagar nunca borra ni pide borrar. Dos pulsaciones seguidas sobre la línea no borran, ni dos sobre «Sí, borrar» hacen nada más.
  6. Girar el móvil en la pantalla de confirmar no la cierra ni borra.
  7. Todas las pantallas llevan los textos de la tabla, y las seis filas siguen cabiendo en 360 × 640 dp.
  8. Los documentos dicen lo mismo que la app:
     - `docs/03-pantallas-fase1.md`: los nombres, la pantalla de borrar y la tarjeta. Los nombres, también donde salgan en `docs/01`, `docs/04` y `docs/05`.
     - `docs/threat-model.md`: I37 con los nombres nuevos y una invariante para el borrado pedido desde la pantalla.
     - `docs/notas-tiendas.md`: la revisión del hito 5, con lo que el encargo del despacho trae del guard.
     - `herramientas/buscar-textos-retirados.sh` no encuentra restos.
  9. Accesibilidad de `docs/03-pantallas-fase1.md`: 56 dp, `sp`, tokens de color. TalkBack lee la línea como botón, empieza por el título en la pantalla de borrar y anuncia la tarjeta, «Borrado.» y el fallo sin volver a pulsar. Al 200 % no se parte ninguna palabra y se llega a todo.
- Checks and expected evidence:
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :shared:allTests :androidApp:testDebugUnitTest ktlintCheck detekt --console=plain`
  - `mise exec -- ./gradlew --no-daemon --max-workers=2 -Pkotlin.compiler.execution.strategy=in-process :androidApp:compileDebugAndroidTestKotlin --console=plain`
  - Las lanza el coordinador sobre el candidato: `isswf-verify --tier job`; las pruebas de pantalla y `herramientas/probar-compartir.sh` en `alm_api29`; y en `alm_api37`, contra el servidor local y desde las pantallas, compartir, recibir un aviso, tocarlo mientras la app espera respuesta, quedarse sin conexión y borrar, con las capturas en claro, en oscuro y con la letra al 200 %.
- Selected methods and required evidence: verification principles: las pruebas de los criterios 2, 3, 4 y 5, vistas fallar al quitar la línea que protegen; las que necesitan emulador, las ve fallar el coordinador: dile en A001 qué línea quitar. isswf-security: `docs/threat-model.md`, S1, al día. isswf-writing: los textos de `docs/`, cortos y sin repetir la especificación.
- Methodology considered:
  - isswf-writing: selected: corrige varios documentos
  - isswf-interview: not selected: el autor ya aprobó el boceto y las capturas de J003
  - researcher: not selected: los hechos técnicos se comprueban en el código
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: la forma ya está decidida en este encargo
  - execution principles: selected: pedir el borrado se cruza con la pasada en marcha y con su reintento
  - verification principles: selected: hay peticiones que se cruzan con una tarea en marcha
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - property tests: not selected: trigger does not apply
  - isswf-e2e: not selected: el recorrido desde las pantallas lo hace el coordinador en el emulador, con sus capturas
  - isswf-security: selected: es el borrado de datos personales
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
- Target codebase base (full Git SHA): e56140cabaf4ce2873ffcd489b7a0c5b07768de9
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `docs/notas-tiendas.md`, `.isswf/initiatives/I0016/diseno/boceto.png`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0016/plan.md`.
- Grounding or prior evidence: código leído por el coordinador en la base.
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otras sesiones. Una sola orden de Gradle a la vez, en primer plano, y sin emulador.

## Dependencies and ownership

- Dependencies: J003, integrado en `initiative/I0016`.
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
