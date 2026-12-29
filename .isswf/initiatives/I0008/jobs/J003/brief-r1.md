# Job brief

## Identity and authorization

- Job ID and brief revision: I0008 / J003, r1.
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

- Observable outcome: Saber si la app puede reconocer que el usuario devolvió una llamada sospechosa y qué pasó.
- Why this work is needed: las dos opciones piden algo al usuario, un rol o un permiso, y el autor quiere elegir con mediciones.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: el resultado es incierto y compara dos mecanismos de Android.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `docs/notas-salientes.md`, nuevo. Se lee, sin tocarlo, `SeguimientoLlamadas.kt`, `ReceptorEstadoLlamada.kt` y el manifiesto de `androidApp/`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `docs/notas-salientes.md` con las mediciones, las órdenes para repetirlas, los límites y una recomendación. El código de la app de prueba que haga falta va en la nota, como en `docs/notas-estados-llamada.md`.
- Explicit exclusions: Cambiar la app, su manifiesto o sus permisos; elegir una opción (la elige el autor); implementar la señal 10 (J004); el buzón; llamar o probar en un móvil real.
- Design:
  - Se prueba con una app mínima aparte, fuera del repositorio, para no añadir a la app ni el rol ni el permiso. No se piden dependencias nuevas.
  - Tres variantes: A, `CallRedirectionService` con `ROLE_CALL_REDIRECTION`, que deja la llamada sin modificar, más el tiempo medido con `PHONE_STATE`; B, `READ_CALL_LOG`, con el número que llega en `PHONE_STATE` y la duración del registro de llamadas; C, no detectar nada solo y preguntar al usuario, como referencia de lo que se pierde. C no necesita medición.
  - Para A y B, en Android 10 y 17: conversación de más de 60 s, conversación corta, nadie contesta, ocupado o rechazada y colgar antes de 5 s. El otro extremo se simula con la consola del emulador (`gsm accept`, `gsm busy`, `gsm cancel`). Lo que el emulador no sepa simular se anota como no comprobado.
  - En cada caso se anota qué número llega, cuándo, con qué retraso, qué duración da y qué `resultado_saliente` saldría. También con la app de prueba muerta antes de marcar.
  - A: si añade retraso o pantallas al marcar, qué pasa si la app no responde a tiempo, si otra app tiene el rol, y si las llamadas de emergencia pasan por ella. B: si con el permiso cada estado llega dos veces, qué texto enseña Android al pedirlo y qué más podría leer la app con él.
  - Efecto en la duración de las entrantes (I0005/J003): una saliente hecha durante una entrante y los estados duplicados. Se mide con las dos opciones o se dice por qué no se ha podido.
  - Se distingue siempre lo medido de lo que dice la documentación oficial, con su enlace. La política de Google Play sobre `READ_CALL_LOG` y el efecto en F-Droid se citan de su fuente.
  - La nota acaba con una tabla que compara permisos, qué ve el usuario, qué resultados distingue, fallos y coste de mantenerlo, y con una recomendación en lenguaje llano para el autor.
- Acceptance criteria:
  1. `docs/notas-salientes.md` compara `CallRedirectionService` y `READ_CALL_LOG` con mediciones repetibles.
  2. El autor recibe una recomendación con los permisos que exige cada opción y decide.
  3. Cada `resultado_saliente` de la especificación dice con qué opción se puede saber y con cuál no.
  4. La nota dice qué opción estropea la duración de las llamadas entrantes y cómo evitarlo.
  5. El código de la app y su manifiesto no cambian.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Cada caso medido al menos 3 veces en `alm_api29` y en `alm_api37`, con la hora de cada orden y de cada aviso
  - `git diff --stat` contra la base: solo `docs/notas-salientes.md` y los registros
- Selected methods and required evidence: verification principles: cada afirmación de la nota lleva su medición o su enlace; se repiten los casos que contradigan la documentación.
- Methodology considered:
  - isswf-writing: selected: el resultado es un documento que se usa para decidir
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: no cambia código ni contratos
  - execution principles: not selected: es una prueba técnica sin operaciones que repetir en la app
  - verification principles: selected: la decisión del autor depende de mediciones nuevas
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Llamadas salientes (prueba técnica)"), `docs/01-diseno-general.md` ("Llamadas salientes del usuario"), `docs/notas-estados-llamada.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: presentar como medido lo que solo dice la documentación, generalizar del emulador a móviles reales y recomendar sin contar lo que ve el usuario.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 3c7a5bc551ecf0c1eb22fb006ddd6452d6eab3cc
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Llamadas salientes (prueba técnica)"), `docs/01-diseno-general.md` ("Llamadas salientes del usuario"), `docs/notas-estados-llamada.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0008/plan.md`.
- Grounding or prior evidence:
  - `CallScreeningService` no ve las llamadas salientes.
  - Según la documentación, con `READ_CALL_LOG` cada estado del teléfono llega dos veces; hoy eso dejaría nulas las duraciones (Decisions 2026-12-25).
  - Una saliente durante una entrante alarga la duración guardada de la entrante (I0005/J003).
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: I0007, cerrada e integrada en `fase-2`.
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
