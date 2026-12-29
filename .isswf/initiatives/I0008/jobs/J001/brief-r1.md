# Job brief

## Identity and authorization

- Job ID and brief revision: I0008 / J001, r1.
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

- Observable outcome: La app puntúa los móviles y fijos desconocidos según su relación con los 400 recientes y explica por qué.
- Why this work is needed: es el cálculo que J002 enseña en los avisos y en el historial.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: muchas señales con pesos, pero en funciones puras.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `Regla.kt`, `MotorReglas.kt`, `ContextoRegla.kt`, `Motivos.kt`, `Plazos.kt`, `ReglaRespuestaUsuario.kt` y reglas nuevas. Quien crea `ResultadoRegla` o recorre `Categoria`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `ReglaCorrelacion400`, `ReglaGeneral`, `PesosCorrelacion`, el nivel de aviso (ninguno, amarillo, rojo) y sus motivos, con sus pruebas en `shared/`. `docs/04-fase2-especificacion.md` ("Reglas nuevas" y "Fijos españoles"), con lo que aquí se concreta.
- Explicit exclusions: Mostrar avisos, guardar el resultado de una llamada y cambiar pantallas (J002); registrar llamadas salientes (J004): la señal 10 se calcula si el historial ya las trae, y hoy no las trae; la señal 6 y la del buzón; silenciar o colgar por puntuación.
- Design:
  - Cada señal cuenta una vez en el total. `ReglaCorrelacion400` lleva las señales 2, 3, 5, 7 y 8 y exige un 400 perdido, silenciado o rechazado en `VENTANA_CORRELACION`. `ReglaGeneral` lleva las 4, 9 y 10 y las señales en contra. La señal 1 es el requisito y no cuenta como señal a favor.
  - Un 400 que el usuario señaló como que no era publicidad no sirve de 400 previo.
  - El nivel se decide en `shared`, después de sumar: menos de 30, ninguno; de 30 a 60, amarillo; más de 60 y al menos tres señales a favor con puntos, rojo; más de 60 con menos señales, amarillo. Un fijo no pasa de amarillo, y sin 400 previo o sin una de las señales 3, 5, 9 o 10 no recibe aviso. El nivel de una respuesta del usuario no lleva ese límite.
  - El resultado dice qué señales han contado, para no deducirlo de los textos.
  - Señal 2: 30 puntos que se reducen a la mitad cada 24 horas desde el 400 más reciente. La tabla del diseño general habla de vida media, y su pseudocódigo no la cumple: manda la tabla.
  - Señal 5: al llegar la llamada no se sabe cuánto va a sonar. Se compara el timbre de llamadas anteriores de ese número con el de los 400. Sin una anterior medida, no puntúa. Solo valen timbres de llamadas que sonaron y nadie contestó.
  - Señal 7: hubo al menos dos 400 en la ventana y ninguno desde el primer móvil desconocido posterior. Señal 8: cuenta móviles distintos desde el 400, sin el que llama. En las dos, los fijos no cuentan, para que un fijo no suba el nivel de un móvil.
  - Señal 9: al menos dos llamadas anteriores del mismo número, con intervalos parecidos. La tolerancia es una constante con nombre y se explica en la especificación.
  - Horario laboral, franja y fin de semana se calculan en la zona horaria del móvil, que se inyecta, también en los cambios de hora y alrededor de medianoche. Los festivos no se tienen en cuenta.
  - Conversación de más de `CONVERSACION_REAL` con ese número: −40. De noche o en fin de semana: −10. El total nunca baja de 0.
  - `eventosDesde` se consulta lo menos posible y con límite de tiempo: la señal 9 y la conversación real miran como mucho 30 días.
  - Los motivos se guardan y se leen días después: el texto no puede decir "ayer" ni "hoy" respecto a cuándo se lee. Se escriben respecto a la llamada ("el día antes de esta llamada, a una hora parecida") y son frases completas. Los de un fijo cuentan solo lo que ha pasado.
- Acceptance criteria:
  1. Cada señal incluida tiene su prueba, además de la suma limitada a 100, el decaimiento y el caso sin 400 previo.
  2. El nivel rojo exige más de 60 puntos y al menos tres señales a favor.
  3. Un fijo no recibe aviso si solo suma la cercanía y el horario laboral: necesita además la señal 3, 5, 9 o 10.
  4. Un fijo español con un 400 anterior recibe como máximo el nivel amarillo, probado con la suma máxima. Sin un 400 anterior, ninguno. Los 800, 900 y de tarifa especial no se puntúan.
  5. Los motivos se leen en lenguaje llano y los pesos son constantes con nombre. Los de un fijo no dicen que sea publicidad ni que incumpla la norma.
  6. Un número respondido como conocido no recibe nivel, sumen lo que sumen las demás señales.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
- Selected methods and required evidence: design principles: por qué cada señal está en una regla y no en dos. verification principles: cada señal con su control negativo y los límites justos (30, 60, 45 minutos, 3 segundos, 72 horas).
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: contratos nuevos entre reglas, nivel y motivos
  - execution principles: not selected: funciones puras, sin operaciones que se repitan o se corten
  - verification principles: selected: límites y combinaciones que ninguna prueba actual cubre
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Reglas nuevas", "Fijos españoles" y "Pruebas"), `docs/01-diseno-general.md` ("Motor de puntuación local").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: contar dos veces una señal, dar rojo a un fijo o avisar de un médico o un colegio, motivos falsos al leerlos otro día y errores de zona horaria.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 3c7a5bc551ecf0c1eb22fb006ddd6452d6eab3cc
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Reglas nuevas", "Fijos españoles" y "Pruebas"), `docs/01-diseno-general.md` ("Motor de puntuación local").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0008/plan.md`.
- Grounding or prior evidence:
  - `MotorReglas` suma los puntos de las reglas, une los motivos y descarta el número si el usuario dijo que lo conoce (I0007/J001).
  - Las llamadas de contactos no se registran, así que el historial solo trae desconocidos y 400.
  - La norma y los fijos: Decisions del plan, 2026-12-25.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: I0007, cerrada e integrada en `fase-2`. No depende de J003.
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
