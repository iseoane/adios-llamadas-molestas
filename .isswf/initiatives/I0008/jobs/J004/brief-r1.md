# Job brief

## Identity and authorization

- Job ID and brief revision: I0008 / J004, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0008, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La devolución de llamadas a números sospechosos cuenta en la puntuación.
- Why this work is needed: si el usuario devolvió la llamada, lo que pasó dice mucho: una conversación larga apunta a un número legítimo, y que no haya tono, a una campaña.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una pregunta nueva en el detalle, su guardado y su efecto en la puntuación.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `ReglaGeneral.kt`, `datos/EventoLlamada.kt`, `EventoLlamada.sq`, `datos/RepositorioLlamadas.kt`, `historial/` y sus pruebas. `androidApp`: `ui/llamadas/` (`PantallaDetalle.kt`, `Modelos.kt`, `Rutas.kt` y un fichero nuevo si hace falta), `strings.xml` y sus pruebas. `docs/01-diseno-general.md`, `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md`, `docs/notas-salientes.md` y `docs/pruebas-manuales.md`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: El botón «Le devolví la llamada» en el detalle, sus respuestas, guardarlas y usarlas en la puntuación. De la revisión V002 de J003, en `docs/notas-salientes.md`: `copias.sh` fija y devuelve el modo (F10), se cita en «Cómo repetirlo», se explican las dos filas del 112 sin avisos (F11) y se añaden los permisos de ejecución (F12). Apuntar en ese documento que el autor eligió preguntar, «de momento». De la revisión V001 de J005 (F1), en `docs/01-diseno-general.md`: decir que la otra señal que necesita un fijo es propia del número (3, 5, 9 o 10). Apuntar en `docs/01-diseno-general.md`, solo como diseño de la fase 3, el silencio automático por lo que marcan otros usuarios (Decisions 2026-12-26).
- Explicit exclusions: `READ_CALL_LOG`, `CallRedirectionService` o cualquier permiso o rol nuevo; detectar llamadas salientes; preguntar en una notificación; llamar desde la app; recalcular niveles ya guardados; cambiar pesos; programar nada de la fase 3 ni cambiar lo que `CLAUDE.md` y la especificación dicen de la fase 2.
- Design:
  - Solo sale en el detalle de una llamada que sonó y lleva nivel de aviso, y mientras el número no esté marcado como publicidad, estafa o conocido: en esos casos la respuesta ya decide. Va debajo de «¿Quién era?», para no competir con ella.
  - Un botón, «Le devolví la llamada». Al pulsarlo salen «¿Qué pasó?» y cuatro respuestas de un toque: «Hablamos más de un minuto», «Hablamos poco», «Nadie contestó» y «No dio tono o se cortó». También se puede cerrar sin responder. Los textos se pueden ajustar con los principios de `docs/03-pantallas-fase1.md`, sin cambiar lo que significan.
  - Después se ve lo que respondió y se puede cambiar o quitar, por si se pulsó sin querer. No hay plazo: la respuesta solo se usa en este móvil y se puede devolver la llamada días después.
  - Se guarda en `resultado_saliente` de la llamada entrante sobre la que se pregunta: `CONVERSACION`, `DESCONOCIDO`, `SIN_RESPUESTA` y `SIN_TONO`, en ese orden. No se crean filas `SALIENTE`: la app no sabe cuándo se llamó y no debe inventarlo. La especificación y los comentarios de esa columna se ajustan. Si no hace falta migración, no se añade.
  - Puntuación: `CONVERSACION` activa la señal en contra `CONVERSACION_REAL`, una sola vez aunque haya también una entrante larga. `SIN_TONO` y `SIN_RESPUESTA` activan la señal 10, como ya hace `ReglaGeneral`. `DESCONOCIDO` no suma ni resta. Si hay una conversación real con el número, de cualquier clase, la señal 10 no se suma.
  - Cuenta para las llamadas siguientes de ese número. El nivel de la que se está viendo no cambia, y la confirmación lo dice en lenguaje llano: que se tendrá en cuenta si vuelve a llamar.
  - Guardar sigue el patrón de `ModeloDetalle.guardar`: de uno en uno, fuera del hilo principal, y si falla se dice.
  - Diseño de la fase 3, solo texto: un móvil que muchos usuarios distintos marcaron como publicidad o estafa, sumadas las dos, se podrá silenciar solo. Interruptor apagado al principio, que la app ofrece explicándolo; antes de activarlo, y junto al interruptor, avisa claramente de que se pueden perder llamadas válidas, porque se basa en lo que dicen otros usuarios, que pueden equivocarse, y dice dónde ver las llamadas silenciadas y cómo deshacerlo. Si algún día viene activado por defecto, ese aviso se enseña igual; se activará por defecto cuando se vea que casi no se equivoca. Mínimo de usuarios mayor que los 5 que ya pide marcar un número, por ajustar con datos. Caduca si dejan de marcarlo. Nunca contactos ni números marcados como conocidos. La llamada sale en «Mis llamadas» con el motivo y se puede deshacer. Los fijos quedan fuera al empezar. Se corrigen las frases que hoy lo descartan («Nunca se silencia por puntuación ni por listas del servidor», «solo se avisan, nunca se bloquean automáticamente» y la fila de falsos positivos), y se mantiene que nunca se silencia por la puntuación que calcula la app.
  - En un fijo, nada dice ni da a entender que sea publicidad ni que incumpla la norma. La app no recomienda devolver la llamada.
- Acceptance criteria:
  1. El detalle de un número con aviso permite decir que se devolvió la llamada y qué pasó, y cambiarlo o quitarlo.
  2. No sale en llamadas sin aviso, silenciadas o colgadas, 400, ni en números marcados como publicidad, estafa o conocidos.
  3. «Nadie contestó» y «No dio tono o se cortó» activan la señal 10 con su peso en la siguiente llamada del número; «Hablamos más de un minuto», la señal en contra, y su nivel es amarillo como máximo; «Hablamos poco» no cambia nada.
  4. La respuesta sigue guardada al cerrar la app y al girar el móvil, y no altera el historial ni la cuenta de veces que ha llamado el número.
  5. La app no pide ni declara permisos nuevos y no guarda ninguna llamada saliente.
  6. Se lee y se maneja con la letra al 200 %, con zonas táctiles de 56 dp o más, y TalkBack recibe el cambio por la región en vivo, como en «¿Quién era?».
  7. `docs/notas-salientes.md` recoge F10 a F12 y la decisión del autor.
  8. `docs/01-diseno-general.md` describe el silencio automático de la fase 3 con sus límites y el aviso de que se pueden perder llamadas válidas, sin contradecirse, y deja claro que en la fase 2 no existe.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew comprobarPermisos`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`
  - En `alm_api37`: responder en el detalle, cerrar la app, repetir la llamada y ver el motivo nuevo; con una conversación, ver que baja el nivel
  - Capturas de 360 px del detalle en `alm_api37`: antes (base), con el botón, con las respuestas y con la confirmación, y de las respuestas con la letra al 200 %
  - `herramientas/probar-llamadas-400.sh --sin-instalar` en `alm_api37`
- Selected methods and required evidence: design principles: qué significa la columna reutilizada. execution principles: respuestas repetidas y cambiadas. verification principles: cada caso en que no sale es un control negativo.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: cambia el significado de una columna guardada
  - execution principles: selected: responder, cambiar y quitar se pueden repetir o cortar
  - verification principles: selected: hacen falta llamadas repetidas en el emulador
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/01-diseno-general.md` ("Llamadas salientes del usuario"), `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` ("Llamadas salientes"), `docs/notas-salientes.md`, `.isswf/initiatives/I0008/jobs/J003/V002.md` (F10 a F12), `.isswf/initiatives/I0008/plan.md` ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: preguntar donde no toca, contar dos veces la conversación, contar la respuesta en la llamada equivocada, sobrecargar el detalle a una persona mayor y textos que inviten a devolver llamadas.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): c9dfca3b08f7dc42e13e96b4af0ddee1b62e70cf
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/01-diseno-general.md` ("Llamadas salientes del usuario"), `docs/03-pantallas-fase1.md`, `docs/04-fase2-especificacion.md` ("Llamadas salientes"), `docs/notas-salientes.md`, `.isswf/initiatives/I0008/jobs/J003/V002.md` (F10 a F12), `.isswf/initiatives/I0008/plan.md` ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0008/plan.md`.
- Grounding or prior evidence:
  - Decisions 2026-12-26: el autor eligió preguntar en el detalle, «A de momento...».
  - `ReglaGeneral.devolucion` ya lee `resultadoSaliente` de cualquier evento del número.
  - `resultado_saliente` existe desde la migración 1 y ninguna pantalla la escribe todavía.
  - `docs/notas-salientes.md` recomienda preguntar también si se habló más de un minuto.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002, J003 y J005, integrados en `initiative/I0008`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0008`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
