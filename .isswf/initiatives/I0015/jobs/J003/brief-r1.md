# Job brief

## Identity and authorization

- Job ID and brief revision: I0015 / J003, r1.
- Source issue or request: hito 4 de `docs/05-fase3-especificacion.md`, la parte de Android.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0015, `## Decisions`, 2026-12-29 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si. Abre iniciativa y atacala" (2026-12-29).
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: la app habla de verdad con el servidor del ordenador desde el emulador, en segundo plano, y solo por HTTPS fuera de la versión de depuración.
- Why this work is needed: J002 deja la lógica probada con una conexión simulada; falta la conexión y quién la pone en marcha. Las pantallas llegan en la iniciativa siguiente.
- Operator sees or pays: no: ninguna pantalla cambia, y sin dirección del servidor la app no se conecta; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: conexión, tarea en segundo plano y permisos de Android; necesita emulador y servidor local.
- Job kind: ordinary
- Indicative time: unknown: no hay trabajos parecidos medidos en este proyecto. Es una guía, no un límite.

## Scope and acceptance

- Impact map: interfaz `Conexion` y `Sincronizador` en `shared/.../envio/`; repositorios `AjustesCompartir`, `RepositorioIdentificadores`, `RepositorioEnvios` y `RepositorioLista` en `shared/.../datos/`; `androidApp/.../Dependencias.kt` (objetos `lazy`, `alFallar`), `AplicacionAdiosLlamadas.kt`, `filtrado/Agenda.kt` (`estaEnAgenda`), `filtrado/ServicioFiltrado`, `ActividadPrincipal`; `androidApp/src/main/AndroidManifest.xml`; `androidApp/build.gradle.kts` (`ComprobarPermisos.PROHIBIDOS`, `buildFeatures`); `gradle/libs.versions.toml`; `herramientas/pruebas-de-pantalla.sh`, `herramientas/probar-llamadas-400.sh`; `backend/wrangler.jsonc` y tabla `invitacion` de `backend/migraciones/0002_recibir.sql`. Documentos: `README.md` línea 57 («no tiene permiso de internet»), `CLAUDE.md`, `docs/01-diseno-general.md` líneas 173, 564 y 597, `docs/notas-tiendas.md`, `docs/threat-model.md`.
- Quality inventory: lint, ktlint, detekt (líneas de 120) y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests :androidApp:testDebugUnitTest` y las del emulador; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `androidApp/`, `gradle/libs.versions.toml`, `herramientas/` y los documentos del mapa. `shared/` solo si falta algo pequeño para conectar, y dicho en el registro.
- Explicit exclusions: pantallas y textos (hito 5), efecto de la lista en los avisos y silencio automático (hitos 5 y 6), cambios en `backend/src` y en `.github/`, cuenta de Cloudflare, móviles reales, firma y R8. Dependencias nuevas: solo `androidx.work`, aprobada en la especificación, y su módulo de pruebas si hace falta.
- Design:
  - **Conexión:** `HttpURLConnection`, sin lanzar errores de conexión: nulo si no hay respuesta entera. `CancellationException` sí sale. Un código de error es una respuesta con su código, aunque venga sin cuerpo, sin `WWW-Authenticate` o con `Retry-After`. Sin seguir redirecciones, sin caché ni cookies, con tiempos máximos y con un tope de tamaño que se cuenta ya descomprimido. `User-Agent` fijo y neutro: el de Android lleva el modelo del móvil, que la especificación promete no enviar.
  - **Dirección:** se elige al compilar con una propiedad de Gradle, vacía por defecto. Vacía: ni tarea ni petición alguna. La variante publicable no compila con una dirección que no sea `https://`; la comprobación es de esa variante y no estorba a la de depuración. La de depuración admite además HTTP, solo hacia el ordenador, con la configuración de red de Android y no solo con código. La app apunta a Android 17, que limita el acceso a la red local: antes de elegir `10.0.2.2`, mira la documentación y prueba `adb reverse` con `127.0.0.1`, que no necesita permiso. No se añade ningún permiso de red local.
  - **Segundo plano:** WorkManager. Una tarea única cada 12 horas con red, y abrir la app no reinicia ese plazo. Otra inmediata para cuando la persona enciende, apaga o borra: si se pide durante una pasada, no la corta ni se pierde, sino que provoca otra después (mira `APPEND_OR_REPLACE`). Si `sincronizar()` devuelve falso, se reintenta con la espera de WorkManager. Nada de esto se prepara al arrancar el proceso por una llamada: WorkManager se inicia al usarlo, no con su inicializador automático, y no retrasa `respondToCall`.
  - **Una sola pieza:** un único `Sincronizador` en todo el proceso, en `Dependencias`. Sus cerrojos no protegen entre dos (I0015/J002/V002).
  - **Secreto:** 32 bytes de `SecureRandom` en hexadecimal; identificador de cada envío, aleatorio. Está en la base privada de la app, fuera de las copias de seguridad; se comprueba que las reglas de extracción lo cubren.
  - **Registros:** solo el tipo del error, como `alFallar`. Nunca la dirección pedida, el cuerpo, el secreto ni un número.
  - **Permisos:** `comprobarPermisos` deja de prohibir `INTERNET` y prohíbe todo lo que no esté en una lista escrita de permitidos, con los que añade WorkManager anotados uno a uno. Los que WorkManager trae y no se usan se quitan del manifiesto si se puede sin romperlo.
- Acceptance criteria:
  1. En el emulador, contra el servidor local y con números de ejemplo: alta con código, compartir una llamada, corregirla, retirarla, bajar la lista con un número marcado por suficientes dispositivos simulados, quedarse sin servidor y seguir después, y borrar. Se comprueba mirando lo que guarda el servidor, no solo lo que dice la app. La prueba usa las `dependencias` de `AplicacionAdiosLlamadas`, no otro `Sincronizador`. La llamada compartida lleva marca y conversación, para no esperar 24 horas: la app no gana ningún atajo de reloj. Quedarse sin servidor es pararlo.
  2. Una herramienta del repositorio repite el criterio 1 con una sola orden: prepara una base local nueva, crea el código de invitación, arranca servidor y emulador, y lo para todo al salir. La base va en una carpeta temporal (`--persist-to` en cada orden de wrangler) y no toca el `.wrangler` que haya. Reutiliza el arranque y la parada de `pruebas-de-pantalla.sh` sin copiarlos, y toda orden de `adb` lleva el número de serie del emulador, por si hay un móvil conectado. Sale con 0, 1 o 2 como `pruebas-de-pantalla.sh`. Sin ella, las pruebas que necesitan servidor se saltan y no fallan.
  3. Sin dirección al compilar, la app no hace ninguna petición ni deja tareas programadas, tampoco si se instala encima de una versión que ya tenía la suya.
  4. La versión publicable rechaza HTTP: no compila con una dirección HTTP, y su manifiesto no admite tráfico sin cifrar. La de depuración solo lo admite hacia el ordenador.
  5. Con un servidor de prueba en el propio proceso: redirección no seguida, respuesta desmesurada (también comprimida), respuesta cortada, tiempo agotado, `User-Agent` neutro, `401` sin `WWW-Authenticate`, `429` con `Retry-After`, error sin cuerpo y cancelación.
  6. Los registros del recorrido completo no contienen el secreto, el código, la dirección ni ningún número.
  7. Entra `INTERNET`. `comprobarPermisos` falla con `READ_CALL_LOG`, `SYSTEM_ALERT_WINDOW` o cualquier permiso que no esté en su lista, y se ha visto fallar.
  8. `herramientas/probar-llamadas-400.sh` da 30 de 30 por debajo de 500 ms, con la versión publicable compilada con una dirección `https://` reservada (`.invalid`), abierta una vez y con su tarea confirmada en `dumpsys jobscheduler` antes de las llamadas.
  9. Apagar compartir o pedir el borrado sin red queda hecho o pendiente sin bloquear, y se completa al volver la red sin abrir la app. Aquí se corta la red del emulador, no el servidor: con `adb reverse`, `127.0.0.1` puede seguir respondiendo. Además, una prueba pide el borrado con una pasada retenida y ve que sale otra pasada después.
  10. `docs/notas-tiendas.md` recoge la revisión de `app-store-compliance` del hito 4, con «Credenciales sin cifrar» vuelta a mirar. `docs/threat-model.md` está al día. `docs/01-diseno-general.md` deja de contradecir la especificación en las tres líneas (I0015/J001/V002, F10). `README.md` y `CLAUDE.md` dicen lo que hace ahora esta rama, con las órdenes nuevas.
- Checks and expected evidence:
  - `./gradlew :androidApp:testDebugUnitTest :shared:allTests --console=plain`
  - `./gradlew ktlintCheck detekt comprobarPermisos comprobarCabeceras --console=plain`
  - La herramienta del criterio 2 en `alm_api29` y en `alm_api37`.
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`.
  - `bash ~/.claude/plugins/cache/app-store-compliance-marketplace/app-store-compliance/2.6.2/agent-os/hooks/app-store-compliance-guard.sh "$PWD"`
  - Además, `./gradlew build` una vez sobre el candidato final, que lanza el coordinador con `isswf-verify --tier job`.
- Selected methods and required evidence: design principles: una sola clase conoce `HttpURLConnection` y una sola conoce WorkManager. execution principles: la tarea puede repetirse, coincidir con otra o cortarse a medias sin enviar dos veces. verification principles: los criterios 3, 4, 6 y 7, vistos fallar al quitar lo que los protege. isswf-e2e: el recorrido del criterio 1, repetible con una orden.
- Methodology considered:
  - isswf-writing: not selected: los documentos solo recogen lo que cambia el código
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: las dudas de WorkManager y de la configuración de red se miran en la documentación oficial durante el trabajo
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: selected: implementa la interfaz que usará cada plataforma
  - execution principles: selected: tareas en segundo plano que se repiten y se cortan
  - verification principles: selected: varios criterios prohíben algo, y una prueba que siempre pasa no los demuestra
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: selected: el recorrido completo contra el servidor local es el resultado del trabajo
  - isswf-security: selected: es la primera conexión de la app con el exterior y lleva un secreto
  - isswf-performance: not selected: el límite de 500 ms ya tiene su herramienta, `probar-llamadas-400.sh`
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/threat-model.md`, S1 y S3.
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, y de `.agents/roles/references/design-principles.md`, `.agents/roles/references/execution-principles.md`, `.agents/roles/references/verification-principles.md`, `.agents/skills/isswf-security/SKILL.md` y `.agents/skills/isswf-e2e/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. El recorrido en el emulador cubre los criterios 1 a 4 y 6 a 9, pero lo escribe quien escribe el código, y aquí la app gana acceso a internet. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los diez criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): e78ea863189e92fe45ad321123f3c40841551ee8
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, `docs/notas-tiendas.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0015/plan.md`.
- Grounding or prior evidence: registros de J001 y J002; `npm run local --prefix backend` sirve en el puerto 8787 y admite lanzar el recuento a mano (`--test-scheduled`).
- Pending decisions: None.
- Context gaps, when relevant: si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle a la vez, y ninguna mientras hay un emulador encendido. Un solo emulador. Daemons, emulador y servidor propios parados al terminar.

## Dependencies and ownership

- Dependencies: J002 integrado en `initiative/I0015`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando, en este orden: conexión con sus pruebas, WorkManager y permisos, recorrido en el emulador, documentos. Si no hay memoria para el emulador, parar y decirlo, sin bajar `MEMORIA_MB`.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0015`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
