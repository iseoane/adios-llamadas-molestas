# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J011, r1.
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

- Observable outcome: La fase 2 queda comprobada con las pantallas nuevas, y se sabe qué no se ha podido demostrar.
- Why this work is needed: el rediseño (J006 a J010) cambió todas las pantallas después de la comprobación de J003, y el autor decidirá con esto si la fase 2 pasa a `main`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: repite comprobaciones que ya existen.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `docs/pruebas-manuales.md` y las casillas de `docs/04-fase2-especificacion.md`. Código solo si un criterio falla y el arreglo es pequeño.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Recorrer de nuevo los criterios de aceptación de la fase 2 en `alm_api29` y `alm_api37` con la compilación `release`; actualizar desde el APK de la fase 1; revisar que la guía manual y las especificaciones nombran los botones y textos actuales.
- Explicit exclusions: Funciones nuevas; cambios de diseño; un móvil real; pasar nada a `main`; dar por probado con TalkBack lo que solo se ha mirado en el árbol de accesibilidad.
- Design:
  - La tabla de J003 es el punto de partida: una fila por criterio, con cómo se ha probado, versión de Android, resultado y evidencia de este trabajo. «No probado» es un resultado válido y dice por qué.
  - Se reutilizan los guiones y pruebas que ya hay, adaptados a los textos nuevos. No se escriben otros si los actuales valen.
  - Datos difíciles: historial largo, números internacionales y ocultos, varias llamadas del mismo número, muchos silenciados, permisos sin conceder y fallos al guardar.
  - Si un criterio falla: un arreglo pequeño y local se hace aquí, con su prueba; otro mayor se devuelve al coordinador con la evidencia, sin empezarlo.
  - Los tiempos de los 400 se miden con la compilación `release` y la carga del equipo por debajo de 7; se anota la carga.
- Acceptance criteria:
  1. Cada criterio de aceptación de la fase 2 tiene su resultado anotado en Android 10 y 17, con evidencia de este trabajo; TalkBack queda como pendiente del autor.
  2. El recorrido completo (bienvenida, portada, detalle, Ajustes y exportar) funciona con letra normal y al 200 %, en claro y en oscuro, también con los datos difíciles, sin textos cortados ni botones tapados.
  3. Actualizar desde el APK de la fase 1 conserva el historial y los ajustes, y la primera llamada 400 tras actualizar no suena.
  4. 30 llamadas 400 seguidas en cada versión de Android: ninguna suena y todas se responden en menos de 500 ms.
  5. Con «Publicidad», «Números desconocidos» y «Silenciados» abiertos, tocar un aviso de llamada abre su detalle y quitar el rol lleva a la bienvenida, sin que la app se cierre.
  6. El manifiesto combinado sigue sin `INTERNET`, `READ_CALL_LOG` ni `SYSTEM_ALERT_WINDOW`.
  7. `docs/pruebas-manuales.md` se puede seguir con las pantallas nuevas, incluida la parte del móvil del autor, y ningún documento nombra un botón que ya no existe.
  8. No quedan en `strings.xml` textos de la app sin usar.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Tanda completa de pruebas de pantalla con `am instrument` en `alm_api29` y `alm_api37`, con los APK ya compilados
  - `herramientas/probar-llamadas-400.sh --sin-instalar` en las dos versiones
  - `aapt2 dump permissions` del APK `release`
  - Actualización desde el APK de la fase 1 con `sqlite3` antes y después
  - Capturas de 360 px de cada pantalla en claro y en oscuro, con letra normal y al 200 %
- Selected methods and required evidence: verification principles: tabla de criterio, prueba y resultado, con casos negativos (lo que no debe avisar ni silenciar). isswf-writing: la guía se puede seguir sin leer el código. isswf-e2e: recorridos con llamadas simuladas de principio a fin.
- Methodology considered:
  - isswf-writing: selected: pone al día la guía de pruebas manuales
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
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`, `.isswf/initiatives/I0009/jobs/J003/A001.md` (la tabla anterior).

## Independent review

- Required: yes
- Mode: combinada. Riesgos: dar por demostrado lo que no se ha observado, evidencia de una versión anterior y una guía que nombre botones que ya no existen.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 15b6bda47f4957a4b61c5830f1c4bf80caaca4a0
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`, `.isswf/initiatives/I0009/jobs/J003/A001.md` (la tabla anterior).
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - El APK `release` de la fase 1 está en la carpeta `../adios-llamadas-molestas-fase-1`, que solo se lee.
  - La tanda completa y `alm_api29` no se repitieron tras la corrección de J007.
  - Salir de golpe de un apartado lo prueba `NavegacionAjustesTest` con un navegador de prueba; falta verlo con la app real (F4 de I0009/J010, V001).
  - Toda orden larga va con `timeout` y con la entrada en `/dev/null`: una se quedó parada horas esperando la entrada.
  - De noche y en fin de semana el motor resta puntos: para ver un aviso rojo hay que poner el emulador en un día de diario en horario de trabajo (`settings put global auto_time 0` y `date`, con `adb root`).
  - La primera llamada tras arrancar puede fallar: hacer antes una de calentamiento.
  - Android 17 junta avisos y esconde sus botones; Android descarta más de cinco actualizaciones de avisos por segundo.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J010, integrado en `initiative/I0009`.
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
