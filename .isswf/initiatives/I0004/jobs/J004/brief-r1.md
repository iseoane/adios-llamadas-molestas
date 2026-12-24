# Job brief

## Identity and authorization

- Job ID and brief revision: I0004 / J004, r1.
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

- Observable outcome: Demostrar que la fase 1 cumple su especificación y dejarla lista para el móvil del autor.
- Why this work is needed: el autor va a instalar la app en su móvil y necesita saber qué está comprobado y qué falta por comprobar.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: recorre todos los criterios de la fase en dos versiones de Android.
- Indicative time: unos 45 minutos, estimado a partir de I0003/J001. Es una guía, no un límite.

## Scope and acceptance

- Impact map: recorre toda la app en los dos emuladores. Los documentos son el resultado principal; el código solo cambia para corregir defectos pequeños que aparezcan.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `docs/pruebas-manuales.md`, `README.md`, casillas de `docs/02-fase1-especificacion.md` ("Criterios de aceptación"), y en `androidApp/` y `shared/` solo correcciones pequeñas de defectos encontrados.
- Explicit exclusions: funciones nuevas, cambios de textos ya decididos, publicar versiones, firma de publicación y fase 2.
- Design:
  - "Base que falla", en `docs/pruebas-manuales.md`: comprobar también «No se han podido leer tus llamadas…» en historial y detalle, y usar `am force-stop` (F6 de V002 de J002).
  - Cada criterio de la especificación se marca solo si se ha comprobado en este trabajo, en Android 10 y en Android 17. El registro da para cada uno la orden o el recorrido y lo observado.
  - Lo que solo se puede comprobar en un móvil real no se marca ni se da por hecho: queda en una lista para el autor, con pasos cortos.
  - La guía para el móvil real explica en lenguaje llano: compilar e instalar, dar cada permiso, qué mirar durante las dos semanas y cómo anotarlo sin subir números reales al repositorio.
  - La lista del móvil real incluye: cuánto tarda la respuesta en frío (también con perfil de trabajo si lo hay), si el nombre "Adiós Llamadas" se lee entero bajo el icono, si llegan los avisos con el móvil bloqueado y si contestar o no contestar queda bien anotado.
  - Los pasos con `adb` que cambian datos o usan `root` se marcan como solo para el emulador.
  - El `README.md` dice lo que la app hace y lo que no hace; no promete nada de fases posteriores como si existiera.
  - Un defecto grande, o que exija decidir algo del producto, no se corrige: se devuelve con su evidencia.
- Acceptance criteria:
  1. Todos los criterios de aceptación de la fase 1 se comprueban en el emulador, en Android 10 y en la última versión, con su resultado anotado.
  2. `docs/pruebas-manuales.md` permite repetir las pruebas y explica cómo instalar la app en un móvil real y hacer las dos semanas de uso.
  3. Las pruebas en un móvil real incluyen medir cuánto tarda la respuesta en frío, también con perfil de trabajo si lo hay y con dos 400 seguidos y avisos activos (límite F3 de la revisión V001 de I0003/J002: el plazo se queda en 500 ms).
  4. Las pantallas se recorren con TalkBack y con la letra al máximo, sin textos cortados ni acciones inaccesibles.
  5. El `README.md` describe lo que la app hace realmente.
  6. "Base que falla", en `docs/pruebas-manuales.md`, comprueba también el mensaje del historial y del detalle, y cierra la app con `am force-stop` (F6 de la revisión V002 de J002).
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final.
  - Emulador, `alm_api29` y `alm_api37`: instalación limpia, bienvenida completa, los tres modos, contacto, desconocido, número oculto, historial, detalle, ajustes y acerca de.
  - TalkBack: recorrer cada pantalla y anotar lo que se anuncia. Si la imagen no trae TalkBack, no se instala: se revisa el árbol de accesibilidad con `uiautomator dump` y se dice que TalkBack queda para el móvil real.
  - Android 10: apagar solo el canal «Llamadas comerciales», volver a Ajustes, abrirlo desde «Abrir ajustes» y activarlo (límite de V002 de J003).
  - Con TalkBack, provocar «No se ha podido guardar el cambio.» y ver si se anuncia (límite de V002 de J003).
  - Letra del sistema al máximo y tamaño de pantalla pequeño: capturas de todas las pantallas, mirando cortes y zonas táctiles de 56 dp.
  - Permisos del APK final con `aapt2 dump permissions`: sin `INTERNET`, `READ_CALL_LOG` ni `SYSTEM_ALERT_WINDOW`.
  - Seguir `docs/pruebas-manuales.md` desde el principio, tal como está escrito.
- Selected methods and required evidence: isswf-writing: guía y `README.md` pensados para su lector. verification principles: cada criterio con su observación directa y sus límites.
- Methodology considered:
  - isswf-writing: selected: reescribe la guía de pruebas manuales y el `README.md`
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: trigger does not apply
  - execution principles: not selected: trigger does not apply
  - verification principles: selected: la aceptación necesita evidencia que las pruebas automáticas no dan
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: es una verificación; si aparece un defecto, su prueba va con la corrección
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`, `docs/notas-estados-llamada.md`, `README.md` y los planes de I0003 e I0004 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. El revisor contrasta cada casilla marcada con su evidencia y mira las capturas. Riesgos: marcar algo que no se comprobó, una guía que no se puede seguir y un `README.md` que promete de más.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): d65f8508abfec0b6b2ffce11e9e6029e89cd7c3d
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/pruebas-manuales.md`, `docs/notas-estados-llamada.md`, `README.md` y los planes de I0003 e I0004 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0004/plan.md`.
- Grounding or prior evidence:
  - Límite F3 de V001 y F6 de V002 de I0003/J002: tiempos en frío por medir en un móvil real.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J002 y J003, integrados en `initiative/I0004`.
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
