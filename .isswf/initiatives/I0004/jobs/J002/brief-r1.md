# Job brief

## Identity and authorization

- Job ID and brief revision: I0004 / J002, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0004, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario ve qué números le han llamado, qué hizo la app y por qué.
- Why this work is needed: es la pantalla que se abre cada día y la que explica qué hizo la app.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: dos pantallas con agrupación, resumen y estados vacíos.
- Indicative time: unos 45 minutos, estimado a partir de I0003/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: sustituye el destino provisional de J001. Lee `RepositorioLlamadas` y usa el formato de número de I0003/J003. La notificación de I0003 ya envía el identificador de la llamada.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (agrupación por día, resumen semanal y qué se dice de cada llamada), `androidApp/` (historial, detalle, navegación desde la notificación, textos), `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: ajustes (J003), "¿Quién era?", "¿No era publicidad? Avísanos", "Número oculto", borrar o exportar el historial y tema oscuro.
- Design:
  - El identificador que llega con el aviso no es de fiar: puede faltar (si se toca antes de guardar), valer 0, no existir en la base o venir mal formado de otra app. En esos casos se abre el historial, sin cerrarse (F2 de V001 de I0003/J003).
  - Medidas, iconos y textos de `docs/lienzo/Main.dc.html` y `docs/lienzo/Detalle.dc.html`, y de Decisions del plan de I0004.
  - La lógica va en `shared` y con pruebas: agrupar por día en la zona horaria del móvil, "Hoy", "Ayer" y la fecha con palabras para el resto, y el resumen de los últimos siete días. "Frenadas" cuenta solo las silenciadas y colgadas.
  - Lo que se dice sale de lo que pasó (`modo_aplicado` y `resultado`), nunca del ajuste actual. Una llamada silenciada que se contestó dice "Contestaste".
  - La lista se actualiza sola al llegar una llamada, no carga todo el historial de golpe y conserva la posición al volver del detalle. "Hoy" cambia al pasar la medianoche.
  - Detalle: número, cuándo, cuánto sonó, por qué es publicidad (solo en los 400) y las otras llamadas del número. Si la llamada ya no existe, vuelve al historial.
  - Abrir desde una notificación muestra esa llamada, con la app cerrada, abierta o en otra pantalla, y "Volver" lleva al historial. Si falta el rol, manda la bienvenida.
  - Un número internacional o largo se lee completo. Fechas y horas en castellano, con independencia del idioma del móvil.
  - Accesibilidad: cada fila se lee como una sola frase, con categoría, número, resultado y hora.
- Acceptance criteria:
  1. El historial agrupa por día, con la llamada más reciente arriba, y resume los 400 de los últimos siete días.
  2. Cada fila distingue la categoría con icono y palabra, no solo con color.
  3. El detalle muestra número, momento, qué hizo la app, por qué y otras llamadas del mismo número; si sonó y no se pudo medir cuánto, dice "No disponible".
  4. Sin llamadas se muestra el texto de historial vacío.
  5. No aparecen los elementos del lienzo que son de las fases 2 y 3.
  6. Al tocar una notificación se abre el detalle de esa llamada.
  7. Si el aviso no trae identificador, o esa llamada no existe en la base, la app se abre en el historial y no falla (F2 de la revisión V001 de I0003/J003).
  8. Al abrir la app en Android 10, las barras del sistema se ven claras y con iconos oscuros desde el primer momento (F4 de la revisión V002 de J001).
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, `alm_api29` y `alm_api37`: llamadas simuladas de cada modo, detalle desde la notificación en los tres casos y girar la pantalla.
  - Capturas antes y después: historial vacío y con llamadas de hoy, ayer y otro día; detalle de silenciada, colgada, avisada y desconocida; con letra normal y al 200 %.
- Selected methods and required evidence: isswf-writing: aplicación anotada en el registro.
- Methodology considered:
  - isswf-writing: selected: actualiza el documento de pantallas y el del lienzo
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: textos y casos cerrados; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, los dos ficheros del lienzo citados y el plan de I0004 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. El revisor mira las capturas además del código. Riesgos: decir algo que no pasó, agrupar mal cerca de medianoche o con cambio de hora, y texto cortado.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): e347ed3188df01f0f7c4ef1c8fe55f7c19d4db7b
- Referenced input paths: `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, los dos ficheros del lienzo citados y el plan de I0004 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0004/plan.md`.
- Grounding or prior evidence:
  - `docs/lienzo/README.md`, "Textos de la fase 1".
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0004`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0004`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
