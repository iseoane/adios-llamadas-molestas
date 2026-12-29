# Job brief

## Identity and authorization

- Job ID and brief revision: I0009 / J001, r1.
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

- Observable outcome: El usuario exporta sus llamadas para denunciarlas.
- Why this work is needed: para denunciar hacen falta fechas, horas y números, y hoy solo se pueden copiar a mano.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: dos formatos de fichero con datos personales que se comparten fuera de la app.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `shared`: `datos/RepositorioLlamadas.kt`, `EventoLlamada.sq`, `EtiquetaUsuario.sq` y un paquete `exportacion/` nuevo. `androidApp`: `AndroidManifest.xml` (`FileProvider`), `res/xml/`, `Dependencias.kt`, `ui/Navegacion.kt`, `ui/ajustes/`, una pantalla nueva, `strings.xml` y sus pruebas.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: Elegir periodo y formato, crear el CSV o el PDF y compartirlo con el selector del sistema. `docs/04-fase2-especificacion.md` ("Exportación para denunciar"), `docs/03-pantallas-fase1.md` si describe la pantalla desde la que se entra y `docs/pruebas-manuales.md`.
- Explicit exclusions: Subir o enviar nada desde la app; rellenar denuncias; permiso `INTERNET` o de almacenamiento; dependencias nuevas; exportar puntuaciones o motivos.
- Design:
  - Qué filas salen, en qué orden y con qué texto se decide en `shared`, con pruebas. El CSV se genera entero en `shared`; el PDF, en `androidApp` con `android.graphics.pdf.PdfDocument`, a partir de las mismas filas.
  - Contenido de las dos: fecha, hora, número, tipo, resultado, modo aplicado y respuesta del usuario, con las palabras que ya usa la app. Hora local del móvil, con el mismo formato que el historial.
  - CSV: UTF-8 con BOM, separador `;`, saltos `\r\n`, comillas dobladas. Una celda que empiece por `=`, `+`, `-`, `@`, tabulador o retorno lleva un apóstrofo delante, para que la hoja de cálculo no la tome por una fórmula. Un número que empieza por «+» también. Los números no pierden cifras ni ceros.
  - Periodos: últimos 7 días, últimos 30 días y todas. Viene marcado 30 días. Con cero llamadas no se crea fichero y se dice.
  - Se entra desde Ajustes con un botón «Guardar o compartir mis llamadas» o parecido, en lenguaje llano. El formato se explica por su uso, no por sus siglas: «Para leer o imprimir (PDF)» y «Para una hoja de cálculo (CSV)».
  - Antes de compartir se dice qué lleva el fichero y que, al elegir una app, el fichero sale del móvil por decisión del usuario.
  - El fichero va a una carpeta propia de `cacheDir`, con nombre sin datos personales, y se comparte con `FileProvider` no exportado, `ACTION_SEND` y `FLAG_GRANT_READ_URI_PERMISSION` solo de lectura. El proveedor solo sirve esa carpeta. Los ficheros anteriores se borran al crear otro y al abrir la app; no se borra el que se acaba de compartir, que otra app puede estar leyendo.
  - PDF: A4, título, periodo, fecha en que se creó, tabla con cabecera repetida y número de página. Letra de 11 puntos o más. Acaba o empieza con dónde reclamar, en dos líneas: por haber usado un número que no es 400, la Oficina de Atención al Usuario de Telecomunicaciones o la CNMC; por usar tus datos sin permiso o llamar sin consentimiento, la AEPD, en su sede electrónica. No dice que las llamadas de la lista sean ilegales.
  - La lista solo trae lo que ya está en la base, que no guarda contactos. Un 400 de la agenda sigue la excepción de `CLAUDE.md`.
  - Crear el fichero va fuera del hilo principal. Con miles de llamadas no se carga todo en memoria más de una vez y se ve que está trabajando. Si falla, se dice y se puede repetir.
- Acceptance criteria:
  1. El usuario elige periodo y formato, y comparte un CSV o un PDF con el selector del sistema.
  2. El CSV se abre bien en una hoja de cálculo en español y neutraliza el contenido que parezca una fórmula.
  3. El contenido coincide con la especificación y no incluye contactos.
  4. La app no deja copias accesibles a otras apps más allá del permiso concedido al compartir.
  5. El PDF se lee bien con una llamada, con ninguna fila cortada en el cambio de página y con cientos.
  6. La pantalla se lee y se maneja con la letra al 200 %.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`
  - En `alm_api29` y `alm_api37`: compartir los dos formatos hasta el selector del sistema, y abrir el fichero desde otra app con el permiso concedido; sin él, no se puede
  - CSV sacado del emulador y abierto con LibreOffice en español (`soffice --headless --convert-to`), si está instalado: columnas, tildes, ceros y números con «+»
  - PDF sacado del emulador, convertido a imagen con `pdftoppm` y mirado: una página, varias y ninguna llamada
  - Capturas de 360 px de la pantalla y del PDF, y de la pantalla con la letra al 200 %
- Selected methods and required evidence: design principles: qué va en `shared` y qué en `androidApp`. execution principles: repetir, cancelar o cortar la exportación. verification principles: controles negativos de fórmulas, contactos y acceso sin permiso. isswf-security: datos personales que salen de la app.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: contrato nuevo entre las filas y dos formatos
  - execution principles: selected: ficheros temporales que se crean, comparten y borran
  - verification principles: selected: hay que abrir los ficheros de verdad
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: datos personales compartidos con otras apps
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Exportación para denunciar"), `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: exponer ficheros a otras apps, fórmulas en el CSV, un fichero borrado mientras otra app lo lee, un PDF ilegible y textos que acusen a quien llamó.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 12607cf3a9840eaab2cc0e746b96abfacea906a7
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Exportación para denunciar"), `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0009/plan.md`.
- Grounding or prior evidence:
  - Dónde reclamar: [CNMC](https://www.cnmc.es/sectores-que-regulamos/telecomunicaciones/llamadas-comerciales) y [nota del Ministerio del 16/10/2026](https://digital.gob.es/comunicacion/notas-prensa/secretaria-estado-telecomunicaciones-e-infraestructuras-digitales/2026/10/a-partir-de-manana-las-llamadas-comerciales-solo-podran-realizar), consultadas el 26/12/2026: OAUT o CNMC por la numeración, AEPD por los datos personales.
  - Según la CNMC, no todas las empresas están obligadas a usar el 400: el fichero no puede dar por ilegal una llamada.
  - La base no guarda llamadas de contactos.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: I0008, cerrada e integrada en `fase-2`.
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
