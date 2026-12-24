# Job brief

## Identity and authorization

- Job ID and brief revision: I0004 / J001, r1.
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

- Observable outcome: El usuario entiende qué hace la app y activa el filtrado desde la bienvenida.
- Why this work is needed: sin el rol de filtrado la app no hace nada, y su público son personas mayores: activarla tiene que ser fácil.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: fija el tema, los componentes y la navegación que usan todas las pantallas.
- Indicative time: unos 45 minutos, estimado a partir de I0003/J001 (dos emuladores). Es una guía, no un límite.

## Scope and acceptance

- Impact map: sustituye `ui/PantallaInicio.kt`. Crea el tema con los tokens de la paleta, los componentes comunes y la navegación que usarán J002 y J003. Usa el contenedor de dependencias y los permisos del manifiesto de I0003.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `androidApp/` (tema, componentes, navegación, bienvenida, textos), `gradle/libs.versions.toml` (navegación, lifecycle y pruebas de Compose ya aprobadas), `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: historial, detalle, ajustes y acerca de (J002 y J003): basta un destino provisional tras "Continuar"; tema oscuro; "Ayudar a otras personas".
- Design:
  - Medidas, orden y textos del lienzo (`docs/lienzo/Bienvenida.dc.html`) y de Decisions del plan de I0004. Donde el lienzo da 52 dp, manda el mínimo de 56 dp del documento de pantallas.
  - Tokens de la paleta con los nombres del documento, en un objeto de tema que la fase 2 pueda duplicar para el oscuro; ningún color literal en las pantallas. El lienzo usa además un verde para "Hecho" y el color del botón final: añadirlos como tokens a la tabla del documento.
  - Letra Roboto del sistema, siempre en `sp`, sin alturas fijas en lo que lleva texto; la pantalla se desplaza cuando no cabe.
  - Pasos: filtrar (rol `ROLE_CALL_SCREENING`), contactos, avisos y llamadas contestadas. Cada uno muestra su estado real, que se vuelve a leer al volver a la app. En Android 10 a 12, "Avisos" refleja si las notificaciones están activadas.
  - Un permiso que Android ya no deja preguntar lleva a los ajustes de la app. Ningún botón se queda sin efecto.
  - "Continuar" se activa con el rol. La bienvenida sale la primera vez y siempre que falte el rol; con el rol concedido y la bienvenida terminada se abre el historial.
  - Si el móvil no ofrece el rol, se dice con palabras en vez de fallar.
  - Accesibilidad: títulos marcados como encabezado, estado de cada paso anunciado por TalkBack, orden de lectura natural y nada que dependa solo del color.
  - Componentes comunes solo si los usan dos sitios de este trabajo o los fija el lienzo para las demás pantallas (botón "Volver", tarjeta, botón principal).
- Acceptance criteria:
  1. La bienvenida sigue el lienzo, con un cuarto paso para el estado del teléfono, y cada paso muestra su estado real, también al volver de los ajustes del sistema.
  2. "Continuar" solo exige el rol de filtrado; la bienvenida reaparece si se pierde el rol.
  3. Se muestra el aviso de no bloquear los 400 en la operadora ni en el teléfono.
  4. Los colores salen de los tokens de la paleta y los textos de `strings.xml`.
  5. Las zonas táctiles miden al menos 56 dp y la pantalla se puede usar con la letra al 200 %.
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, `alm_api29` y `alm_api37`: conceder, rechazar una y dos veces, conceder desde los ajustes del sistema y perder el rol.
  - Capturas antes y después: pantalla inicial actual; bienvenida sin nada concedido, con todo concedido y con un permiso bloqueado; con letra normal y al 200 %.
  - Zonas táctiles de 56 dp y textos comprobados con pruebas de Compose o con el árbol de `uiautomator`.
- Selected methods and required evidence: design principles: explicar en el registro los límites entre tema, componentes y pantallas. isswf-writing: aplicación anotada en el registro.
- Methodology considered:
  - isswf-writing: selected: actualiza el documento de pantallas y el del lienzo
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: tema, componentes y navegación que heredan las demás pantallas
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: pantalla fijada por el lienzo; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Bienvenida.dc.html`, `docs/02-fase1-especificacion.md` ("Permisos y rol") y el plan de I0004 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. El revisor mira las capturas además del código. Riesgos: quedarse atrapado en la bienvenida, un estado que no se actualiza, texto cortado con letra grande y colores literales.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 712a8c8340ac59b1c65516c9a5152fead4b48522
- Referenced input paths: `CLAUDE.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `docs/lienzo/Bienvenida.dc.html`, `docs/02-fase1-especificacion.md` ("Permisos y rol") y el plan de I0004 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0004/plan.md`.
- Grounding or prior evidence:
  - Permisos y rol: `docs/02-fase1-especificacion.md`; lo medido, en `docs/notas-estados-llamada.md`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: I0003 cerrada.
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
