# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J003, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0009, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: Demostrar, con resultados observados, que la fase 2 cumple su especificación, y decir qué no se ha podido demostrar.
- Why this work is needed: el autor decidirá con esto si la fase 2 pasa a `main`; cada trabajo se probó por separado y falta recorrerlo todo junto.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: recorre todos los criterios de la fase.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `docs/pruebas-manuales.md` y la casilla de cada criterio en `docs/04-fase2-especificacion.md`. Código solo si un criterio falla y el arreglo es pequeño.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Recorrer los criterios de aceptación de la fase 2 en `alm_api29` y `alm_api37` con la compilación `release`, sobre la app completa; actualizar desde el APK de la fase 1; guía de pruebas manuales de la fase 2, incluida la parte «En tu móvil».
- Explicit exclusions: Funciones nuevas; un móvil real; pasar nada a `main`; dar por probado con TalkBack lo que solo se ha mirado en el árbol de accesibilidad.
- Design:
  - Una tabla con una fila por criterio: cómo se ha probado, versión de Android, resultado y evidencia. «No probado» es un resultado válido y dice por qué.
  - Solo se marca la casilla de un criterio en la especificación si está demostrado entero. El de TalkBack se deja sin marcar si no se ha podido usar.
  - Si un criterio falla: un arreglo pequeño y local se hace aquí, con su prueba; otro mayor se devuelve al coordinador con la evidencia, sin empezarlo.
  - La guía dice qué debe comprobar el autor en su móvil: llamadas que devuelven el timbre real, avisos con la pantalla bloqueada, TalkBack, la ayuda de su marca y los bloqueos de su operadora.
  - Cada prueba manual se puede repetir con lo que está escrito, con la app limpia al empezar.
  - El CSV se abre con LibreOffice en español. Excel se deja como no probado.
  - Los tiempos de los 400 se miden con la compilación `release` y la carga del equipo por debajo de 7; se anota la carga.
- Acceptance criteria:
  1. Cada criterio de aceptación de la fase 2 tiene su resultado anotado, con evidencia de este trabajo y no de uno anterior.
  2. `docs/pruebas-manuales.md` incluye las pruebas de la fase 2 y su parte para el móvil del autor.
  3. Las pantallas se comprueban con letra al 200 %, tema claro y oscuro, y el árbol de accesibilidad en las dos versiones de Android; TalkBack se prueba o se anota como pendiente del autor.
  4. Se comprueba en ese árbol que «El … volverá a sonar cuando llame.» y el texto de fallo al guardar se anuncian. Si no, el contenedor anunciado queda siempre en pantalla y cambia solo su texto.
  5. Actualizar desde el APK de la fase 1 conserva el historial y los ajustes, y la primera llamada 400 tras actualizar no suena.
  6. El manifiesto combinado sigue sin `INTERNET`, `READ_CALL_LOG` ni `SYSTEM_ALERT_WINDOW`.
  7. 30 llamadas 400 seguidas en cada versión de Android: ninguna suena y todas se responden en menos de 500 ms.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla con `am instrument` en `alm_api29` y `alm_api37`, con los APK ya compilados
  - `herramientas/probar-llamadas-400.sh --sin-instalar` en las dos versiones
  - `aapt2 dump permissions` del APK `release`
  - Actualización desde el APK de la fase 1 con `sqlite3` antes y después
  - Capturas de 360 px de cada pantalla de la fase 2 en claro, oscuro y al 200 %
- Selected methods and required evidence: verification principles: tabla de criterio, prueba y resultado, con al menos un caso negativo por aviso (lo que no debe avisar ni silenciar). isswf-writing: la guía se puede seguir sin leer el código. isswf-e2e: recorridos con llamadas simuladas de principio a fin.
- Methodology considered:
  - isswf-writing: selected: actualiza la guía de pruebas manuales
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: sin diseño nuevo
  - execution principles: not selected: sin operaciones nuevas
  - verification principles: selected: la aceptación pide evidencia más allá de las pruebas existentes
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: selected: recorridos completos con llamadas simuladas en el emulador
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: dar por demostrado lo que no se ha observado, evidencia de otra versión y una guía que no se puede repetir.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 14ddea9dea1599c39a1bbf7b98e9d76ec01fc618
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - El APK `release` de la fase 1 está en la carpeta `../adios-llamadas-molestas-fase-1`, que solo se lee.
  - De noche y en fin de semana el motor resta puntos: para ver un aviso rojo hay que poner el emulador en un día de diario en horario de trabajo (`settings put global auto_time 0` y `date`, con `adb root`).
  - `gsm accept` en la primera llamada tras arrancar puede adelantarse a Telecom: hacer antes una llamada de calentamiento.
  - Tras «Continuar» sale una vez la ayuda según la marca: «Ahora no» lleva a «Mis llamadas».
  - En `alm_api37` la ventana de la app salió alguna vez en negro puro tras instalar encima o cambiar la hora, también con el APK anterior a I0009/J002, y no se sabe la causa: si aparece, anotar cuándo y si se quita al reabrir.
  - Android 17 junta avisos y esconde sus botones; Android descarta más de cinco actualizaciones de avisos por segundo.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J002, J004 y J005, integrados en `initiative/I0009`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0009`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
