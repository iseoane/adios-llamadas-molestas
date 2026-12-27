# Job brief

## Identity and authorization

- Job ID and brief revision: I0014 / J002, r1.
- Source issue or request: propuestas de `.isswf/retrospectives/fase-2.md`.
- Trusted authorization reference: plan de I0014, `## Decisions`, 2026-12-27 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "Apruebo las mejoras" (2026-12-27).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: una orden arranca el emulador, ejecuta las pruebas de pantalla y acaba siempre, con error si alguna falla o no se ha podido medir.
- Why this work is needed: en la fase 2 las tandas se repitieron por límites cortos, por datos que dejaban otras pruebas y por emuladores que se cerraban al arrancar, y una orden sin límite esperó casi ocho horas (hallazgos 6 y 7 de la retrospectiva).
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): S: un guion y los documentos que lo citan; se prueba en dos emuladores.
- Indicative time: unknown; solo las dos tandas completas son unos 25 minutos, según I0009/J011. Es una guía, no un límite.

## Scope and acceptance

- Impact map: un guion nuevo en `herramientas/`; `docs/pruebas-manuales.md:82-88` («Pruebas de pantalla»); `CLAUDE.md`, «Comandos» (`connectedDebugAndroidTest`); `AGENTS.md`, tabla «Comprobaciones». `androidApp/build.gradle.kts:26` fija el ejecutor `AndroidJUnitRunner`. `comprobarCabeceras` ya mira los `.sh` desde J001.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `herramientas/pruebas-de-pantalla.sh`, `docs/pruebas-manuales.md`, `CLAUDE.md` y `AGENTS.md`.
- Explicit exclusions: las pruebas y el código de la app, la CI, `probar-llamadas-400.sh`, dependencias nuevas y los guiones de evidencia de trabajos cerrados.
- Design:
  - Uso: `herramientas/pruebas-de-pantalla.sh <emulador> [clase]`. Con una clase ejecuta solo esa; sin ella, todas.
  - Orden: compila los dos APK de depuración sin dejar un proceso de Gradle vivo (`--no-daemon`), comprueba que hay memoria, arranca el emulador, instala, limpia la app, concede el rol y los permisos, ejecuta con `am instrument` y para el emulador. Nunca compila con el emulador en marcha.
  - Arranca con `-gpu swiftshader_indirect -no-window -no-audio -no-boot-anim -read-only -no-snapshot`, entrada cerrada, `ANDROID_TMP` en una carpeta propia del disco que borra al salir, y un puerto libre elegido por el guion. Todas las órdenes `adb` van a ese emulador por su número de serie.
  - Si el emulador se cierra o no arranca a tiempo, lo intenta hasta tres veces, comprobando que el proceso sigue vivo en vez de esperar todo el plazo.
  - Cada espera tiene límite, y la tanda uno holgado: hoy dura unos 11 minutos. Al agotarse, sale como «no se ha podido medir». El límite de la tanda se puede cambiar con una variable de entorno documentada en la cabecera.
  - Al salir por cualquier motivo (final, fallo, límite o Ctrl+C) para solo el emulador que arrancó él. No usa `./gradlew --stop` ni `adb kill-server`, porque pueden cortar otros trabajos del equipo.
  - Códigos de salida, como en `probar-llamadas-400.sh`: 0, pasan todas; 1, falla alguna, y dice cuáles; 2, no se ha podido medir: sin compilar, sin arrancar, límite agotado, proceso roto o cero pruebas. `am instrument` sale con 0 aunque fallen: se decide por su salida (`OK (N tests)`).
  - La salida completa de `am instrument` se guarda en un fichero dentro de `build/`, y el guion dice cuál.
- Acceptance criteria:
  1. La tanda completa pasa en `alm_api29` y en `alm_api37` con el guion, y el intento anota cuántas pruebas son y cuánto tarda.
  2. Una prueba que falla da salida 1 y su nombre. Se demuestra con una prueba rota a propósito, sin confirmarla en Git.
  3. Una clase que no existe, un emulador que no existe y un límite agotado dan salida 2 con su explicación.
  4. Si el emulador se cierra al arrancar, el guion lo repite. Se demuestra cerrando su proceso durante el primer arranque.
  5. Tras cada salida, también con Ctrl+C, no queda en marcha el emulador que arrancó, y no se ha tocado ningún otro dispositivo ni proceso de Gradle. Con otro dispositivo en la lista de `adb`, ninguna orden va a él; si no se puede tener otro a la vez por la memoria, se demuestra con un `adb` de mentira que anota lo que recibe.
  6. `docs/pruebas-manuales.md` sustituye la receta manual por el guion; `CLAUDE.md` y `AGENTS.md` lo recogen, y `AGENTS.md` lo pide cuando cambian las pantallas.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - `herramientas/pruebas-de-pantalla.sh alm_api29` y `herramientas/pruebas-de-pantalla.sh alm_api37`, completas, una vez cada una
  - Los casos de error, con una sola clase o sin llegar a las pruebas, para que duren poco
  - `bash -n` y, si está instalado, `shellcheck`
- Selected methods and required evidence: verification principles: cada código de salida, visto por su causa. execution principles: limpieza y reintentos demostrados. isswf-writing: guía en lenguaje llano, sin repetir la receta antigua.
- Methodology considered:
  - isswf-writing: selected: cambia la guía de pruebas y las instrucciones de CLAUDE.md y AGENTS.md
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-27
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: no cambia contratos ni límites entre módulos
  - execution principles: selected: arranca procesos, reintenta y tiene que parar lo que arrancó
  - verification principles: selected: el guion tiene que fallar cuando debe y no dar por bueno lo que no ha medido
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: no se añaden ni cambian recorridos; el guion ejecuta las pruebas que ya hay
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/pruebas-manuales.md` («En el emulador» y «Pruebas de pantalla»), `herramientas/probar-llamadas-400.sh` (estilo, códigos de salida y órdenes que comparte), `.isswf/initiatives/I0009/jobs/J011/evidencia/guiones/pruebas-pantalla.sh` y `arrancar.sh`: lo que se usó a mano, `.agents/skills/isswf-writing/SKILL.md`, `.agents/roles/references/execution-principles.md` y `.agents/roles/references/verification-principles.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: dar por buena una tanda que no se ha ejecutado, actuar sobre un móvil conectado, dejar procesos vivos y esperas sin límite.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): f9247b646c30edf7658fe3a6f207a61db4204885
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/pruebas-manuales.md` («En el emulador» y «Pruebas de pantalla»), `herramientas/probar-llamadas-400.sh` (estilo, códigos de salida y órdenes que comparte), `.isswf/initiatives/I0009/jobs/J011/evidencia/guiones/pruebas-pantalla.sh` y `arrancar.sh`: lo que se usó a mano, `.agents/skills/isswf-writing/SKILL.md`, `.agents/roles/references/execution-principles.md` y `.agents/roles/references/verification-principles.md` de isSWF.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0014/plan.md`.
- Grounding or prior evidence:
  - En I0009/J011 pasaron 180 de 180 pruebas en los dos emuladores.
  - Dos pruebas fallan si quedan números silenciados a mano: por eso se limpia la app antes de cada tanda.
  - `alm_api37` se ha cerrado solo al arrancar en varios trabajos.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0014`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0014`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
