# Job brief

## Identity and authorization

- Job ID and brief revision: I0008 / J005, r1.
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

- Observable outcome: La puntuación y el detalle de un 400 siguen lo que decidió el autor el 2026-12-26.
- Why this work is needed: el autor contestó a tres preguntas abiertas y el código sigue hecho con las recomendaciones anteriores.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: tres cambios acotados en reglas puras y un texto.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `ReglaCorrelacion400.kt`, `NivelAviso.kt`, `Motivos.kt`, `PesosCorrelacion.kt`, `Regla.kt` y sus pruebas. `androidApp`: `strings.xml` y las pruebas que citen los textos. `docs/01-diseno-general.md`, `docs/04-fase2-especificacion.md` y, si citan esos textos, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md` y `docs/pruebas-manuales.md`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Que los fijos cuenten en las señales 7 y 8, el máximo amarillo para un número con conversación real y el texto nuevo de `detalle_por_que_400`.
- Explicit exclusions: Cambiar pesos o umbrales; llamadas devueltas (J004); recalcular el nivel ya guardado; silenciar o colgar por puntuación; cambiar nada en `main`.
- Design:
  - Señales 7 y 8: «los otros números» pasan a ser los móviles y los fijos desconocidos (`sePuntua`) que llaman después del primer 400 sin contestar, distintos del que llama y sin los marcados como conocidos. El peso y el tope no cambian: 7,5 por número y 15 como máximo, sumando las dos clases.
  - Los nombres que dicen «móviles» y ahora cuentan también fijos se cambian (`Senal.VARIOS_MOVILES`, `POR_OTRO_MOVIL`, `MAXIMO_VARIOS_MOVILES`, `otrosMoviles`...), después de comprobar que ninguno se guarda en la base ni en un fichero.
  - Los motivos dejan de decir «móvil»: «otro número desconocido» u «otros N números desconocidos». Siguen contando hechos y no dicen que un fijo haga publicidad ni que incumpla la norma. Los motivos ya guardados no se tocan.
  - Las señales 7 y 8 no son propias del número: un fijo sigue necesitando la 3, la 5, la 9 o la 10 para dar aviso y no pasa de amarillo.
  - Conversación real: si está la señal en contra `CONVERSACION_REAL`, el nivel es amarillo como máximo, aunque la suma pase de 60. El límite se aplica en `nivelDeAviso`, junto al de los fijos. Lo que marcó el usuario como publicidad o estafa sigue mandando.
  - Texto: «Empieza por 400. Desde el 17 de octubre de 2026, las grandes empresas y las de servicios como luz, teléfono o bancos tienen que usar números 400 para llamar con publicidad.». La frase después de «Empieza por 400.» está aprobada por el autor y no se cambia. Si otro texto de la app repite la afirmación antigua, no se toca: se devuelve como pregunta.
- Acceptance criteria:
  1. Los fijos desconocidos cuentan en las señales 7 y 8 igual que los móviles; los conocidos, los 800, 900, de tarifa especial, extranjeros y ocultos, no.
  2. El mismo número no cuenta dos veces ni cuenta el que llama.
  3. Ningún motivo llama móvil a un fijo.
  4. Un fijo sigue en amarillo como máximo y no recibe aviso solo con las señales 2, 4, 7 y 8.
  5. Un número con el que ya se habló más de un minuto sale en amarillo como máximo, probado con todas las señales a favor; con 60 segundos justos o menos puede salir en rojo.
  6. El detalle de un 400 muestra el texto aprobado y se lee entero con la letra al 200 %.
  7. La especificación y el diseño general dicen lo mismo que el código.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`
  - Capturas de 360 px del detalle de un 400 en `alm_api37`, antes (base) y después, y después con la letra al 200 %
- Selected methods and required evidence: verification principles: cada límite tiene su caso a los dos lados.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: límites de nivel con casos a los dos lados
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/01-diseno-general.md` ("Motor de puntuación local"), `docs/04-fase2-especificacion.md` ("Reglas nuevas" y "Fijos españoles"), `.isswf/initiatives/I0008/plan.md` ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. Riesgos: que un fijo pase a dar aviso sin señal propia, contar dos veces un número, motivos que acusen a un fijo, y documentos que contradigan al código.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 96e05d321514abc456c5eb3ce85b29e74ee5b24b
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/01-diseno-general.md` ("Motor de puntuación local"), `docs/04-fase2-especificacion.md` ("Reglas nuevas" y "Fijos españoles"), `.isswf/initiatives/I0008/plan.md` ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0008/plan.md`.
- Grounding or prior evidence:
  - Decisions 2026-12-26: el autor aprobó el texto, que los fijos cuenten en las señales 7 y 8 y el máximo amarillo tras una conversación.
  - `ReglaCorrelacion400.otrosMoviles` filtra hoy por `TipoNumero.MOVIL`.
  - `nivelDeAviso` recibe ya las señales en contra, también `CONVERSACION_REAL`.
  - El 400 solo obliga a servicios básicos y grandes empresas (CNMC).
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001 y J002, integrados en `initiative/I0008`.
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
