# Job brief

## Identity and authorization

- Job ID and brief revision: I0008 / J002, r1.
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

- Observable outcome: El usuario recibe avisos de los números sospechosos y ninguna notificación queda para siempre.
- Why this work is needed: es lo que la fase 2 añade para quien recibe la llamada: saber, mientras suena, que puede ser la misma campaña.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: dos tipos de aviso con caducidad y agrupación, visibles también en el historial.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `FiltroLlamadas.kt`, `Aviso.kt`, `datos/RepositorioLlamadas.kt`, `EventoLlamada.sq`, `historial/`. `androidApp`: `Dependencias.kt`, `notificaciones/Notificaciones.kt`, `ui/llamadas/`, `strings.xml`, iconos y sus pruebas.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Calcular el nivel en cada llamada desconocida, avisar, guardar puntuación, nivel y motivos en su evento, y enseñarlos en el historial y en el detalle. Comprobar que la caducidad y la agrupación de I0007/J003 siguen valiendo. De la revisión de I0007/J003: reponer en `NotificacionPreguntaTest` la prueba de «Gracias. Lo hemos silenciado.», quitar de `NotificacionPregunta.kt` el parámetro `salvo` y las líneas de `respondida` que buscan otras preguntas del número, y ajustar la frase de la especificación que lo describe. Añadir `NOTIFICACION_GRACIAS` al bloque `Plazos` de la especificación. `docs/04-fase2-especificacion.md`, `docs/03-pantallas-fase1.md` si describe esas pantallas y `docs/pruebas-manuales.md`.
- Explicit exclusions: Cambiar los pesos o las señales (J001); llamadas salientes (J004); silenciar o colgar por puntuación; exportar.
- Design:
  - Como el nivel nunca cambia la respuesta al sistema, la llamada se permite primero y el cálculo va después. La respuesta no espera a la base.
  - El aviso sale en cuanto se calcula, también si llega tarde. Si la llamada ya terminó, sigue teniendo sentido: no dice que esté sonando.
  - Una sola notificación por llamada: el aviso de sospechoso sustituye al aviso opcional de desconocidos. No depende de ese ajuste.
  - Solo se avisa de números que se sabe que no están en la agenda. Sin poder comprobarla no hay evento ni aviso, como hasta ahora.
  - La llamada que se está evaluando no cuenta como su propio historial, se guarde antes o después de calcular.
  - Canal "Avisos de llamadas", importancia alta. Título con el nivel en palabras y texto con el número y el primer motivo. El rojo se distingue del amarillo por el texto y el icono, no solo por el color. Al tocarlo se abre el detalle de esa llamada.
  - El aviso caduca con `NOTIFICACION_SILENCIADA`, para que ninguna notificación quede para siempre.
  - El historial muestra el nivel guardado, no lo recalcula. Las llamadas anteriores a la actualización no llevan nivel. Si hace falta una columna, la migración conserva los datos y tiene su prueba.
  - El detalle lista los motivos en frases completas. En un fijo, nada dice ni da a entender que sea publicidad ni que incumpla la norma.
  - Los textos nuevos no están en el lienzo: se escriben con los principios de `docs/03-pantallas-fase1.md`.
- Acceptance criteria:
  1. Un móvil que llama tras un 400 perdido en la misma franja suena y muestra nivel y motivo.
  2. Un fijo en el mismo caso suena y muestra un aviso amarillo con su motivo, nunca rojo. Ni el aviso ni el detalle dicen que incumpla la norma.
  3. Un fijo que llama en horario laboral poco después de un 400, sin otra señal, suena sin aviso.
  4. Si el cálculo no llega a tiempo, la llamada suena y el aviso sale después.
  5. Los avisos de llamadas silenciadas caducan a las 2 horas y se agrupan.
  6. El historial muestra el nivel con icono y texto, y el detalle explica los motivos en frases completas.
  7. Un móvil con nivel rojo que el usuario no ha marcado suena.
  8. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, sin Gradle y emulador a la vez
  - Emulador `alm_api37` y `alm_api29`: un 400 perdido y después un móvil y un fijo de ejemplo; el caso rojo con el historial preparado a mano; con la app muerta antes de la llamada
  - Tiempo de respuesta al sistema de un desconocido con miles de llamadas en el historial, por debajo de 1 segundo
  - Capturas de 360 px de cada aviso, el historial y el detalle, y del detalle con la letra al 200 %
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: design principles: dónde se calcula, se guarda y se muestra el nivel. execution principles: muerte del proceso entre responder, avisar y guardar. verification principles: cada caso sin aviso es un control negativo.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: el nivel pasa por el filtro, la base, los avisos y las pantallas
  - execution principles: selected: responder, avisar y guardar se pueden cortar por separado
  - verification principles: selected: hacen falta llamadas reales en el emulador
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Avisos de números sospechosos", "Fijos españoles" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/Main.dc.html`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: retrasar la respuesta al sistema, avisar de un contacto, dos notificaciones por llamada, un aviso rojo o acusador en un fijo, y motivos que dejan de ser ciertos con los días.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 9281fd97bb6e1dee956765f93639da1673768bb4
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Avisos de números sospechosos", "Fijos españoles" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/Main.dc.html`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0008/plan.md`.
- Grounding or prior evidence:
  - `FiltroLlamadas` responde, y después avisa y guarda sin que una cosa espere a la otra.
  - La caducidad y la agrupación de los avisos silenciados llegan con I0007/J003.
  - I0004/J002: con el móvil ocupado, abrir la base podía tardar más que el plazo.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0008`.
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
