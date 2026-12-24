# Job brief

## Identity and authorization

- Job ID and brief revision: I0003 / J002, r1.
- Source issue or request: fase 1, `docs/02-fase1-especificacion.md`.
- Trusted authorization reference: plan de I0003, `## Decisions`, 2026-12-24 ("Inicio" y "Aprobación previa").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador.
- Current explicit start or other authorization source: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1" y "esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado" (2026-12-24).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: La app aplica a cada llamada 400 el modo elegido y registra las llamadas de desconocidos.
- Why this work is needed: es la función de la app: frenar los 400 sin tocar ninguna otra llamada.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: une reglas, base de datos y sistema con un límite de tiempo estricto.
- Indicative time: unos 45 minutos, estimado a partir de I0003/J001 (dos emuladores). Es una guía, no un límite.

## Scope and acceptance

- Impact map: primer uso real de `NormalizadorTelefono`, `MotorReglas`, `RepositorioLlamadas`, `RepositorioAjustes` y `crearDriver`. Cambia el manifiesto (servicio y permiso `READ_CONTACTS`), que vigila `comprobarPermisos`. J003 (notificaciones) y J004 (timbre y resultado) se apoyan en lo que quede guardado. La cabecera de los `.sq` afecta a `comprobarCabeceras` en `build.gradle.kts`.
- Quality inventory: lint, ktlint y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/` (decisión, sin Android), `androidApp/` (servicio, agenda, contenedor de dependencias, manifiesto), `build.gradle.kts` y los dos `.sq` (cabecera SPDX), `docs/01-diseno-general.md`, `docs/02-fase1-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/lienzo/README.md`, `README.md` y `docs/pruebas-manuales.md`.
- Explicit exclusions: notificaciones (J003), receptor `PHONE_STATE` y `READ_PHONE_STATE` (J004), pantallas y petición de permisos (I0004); el esquema de la base no cambia.
- Design:
  - La decisión es lógica pura en `shared`: con el número, el instante, si está en la agenda, y el modo, devuelve la respuesta (permitir, silenciar, colgar) y el evento que se guarda, o ninguno. El servicio solo traduce a `CallResponse`.
  - Agenda con tres valores: en la agenda, fuera, sin comprobar (sin permiso, error o plazo agotado). En la agenda: suena y no se registra, aunque sea un 400. Sin comprobar: se trata y registra solo si es un 400; el resto suena y no se registra.
  - Número oculto o nulo: suena y no se registra.
  - `READ_CONTACTS` en el manifiesto; `ContactsContract.PhoneLookup` pidiendo solo `_ID`. No se lee ni se guarda ningún otro dato.
  - `RECHAZAR`, `SILENCIAR` y `AVISAR` con las respuestas de la tabla de la especificación; silenciar vale también en Android 10. Si no se puede leer el modo, la llamada suena y se guarda con `NINGUNO`.
  - La agenda y el modo se leen fuera del hilo principal, en paralelo y con un plazo común que deja margen de sobra bajo 1 segundo (500 ms como referencia); agotado, se responde con lo que haya. `respondToCall` se llama exactamente una vez, también si algo lanza una excepción. Las salientes se ignoran con una respuesta neutra.
  - El evento se guarda después de responder, en un ámbito de la aplicación que no se cancela al destruirse el servicio; un fallo al guardar no cierra la app.
  - `resultado` al guardar: `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO`; `timbre_ms` nulo. J004 los completa. `instante_ms` es `Call.Details.creationTimeMillis`.
  - Dependencias a mano, en un contenedor creado por la clase `Application`; la base se abre en segundo plano.
  - Nada de números en logcat.
  - Cabecera `-- SPDX-License-Identifier: GPL-3.0-or-later` en los `.sq`; `comprobarCabeceras` la exige.
  - Documentos: aplicar las decisiones del plan de I0003 (contactos, Android 10, número oculto, receptor `PHONE_STATE`) allí donde los ficheros incluidos digan otra cosa, incluido el apartado "Estados de la llamada" de la especificación. `docs/pruebas-manuales.md` nuevo, con los pasos para repetir las llamadas simuladas.
- Acceptance criteria:
  1. Una llamada simulada desde un 400 se silencia, se rechaza o suena según el modo, con la respuesta de la especificación.
  2. Un móvil desconocido suena con normalidad y se registra con categoría `NINGUNA`.
  3. Una llamada de un contacto suena con normalidad y no se registra, con el permiso `READ_CONTACTS` concedido. Sin él, solo se tratan y registran los 400.
  4. La especificación, el diseño general, las pantallas y el README dicen lo mismo que las decisiones de este plan.
  5. `respondToCall` se llama una sola vez y en menos de 1 segundo, también si falla la base de datos; ante un fallo, la llamada suena.
  6. El evento se guarda después de responder y sin bloquear la respuesta.
  7. El evento guarda `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO` y `timbre_ms` nulo; J004 los completa.
  8. Los ficheros `.sq` llevan la cabecera SPDX y `comprobarCabeceras` falla si falta (F1 de la revisión V001 de I0002/J003).
- Checks and expected evidence:
  - `./gradlew build`
  - Emulador, en `alm_api29` y en `alm_api37`: 400 en cada modo, móvil desconocido, contacto con permiso, contacto sin permiso, 400 sin permiso de contactos y app nunca abierta. Para cada caso: estado de Telecom (`START_RINGER` o `SKIP_RINGING`), respuesta y fila guardada.
  - Tiempo entre `onScreenCall` y `respondToCall`, en frío, en 5 llamadas por versión.
  - Prueba de que una agenda o una base que fallan o tardan dejan sonar la llamada y hay una sola respuesta.
  - Control negativo: `comprobarCabeceras` falla con un `.sq` sin cabecera.
- Selected methods and required evidence: isswf-security: acotado a la agenda, los números y el servicio exportado. execution principles: demostrar la respuesta única y el plazo. design principles e isswf-writing: aplicación anotada en el registro.
- Methodology considered:
  - isswf-writing: selected: actualiza la especificación, el diseño, el README y crea las pruebas manuales
  - isswf-interview: not selected: las dudas de producto están resueltas en Decisions 2026-12-24
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: separa la decisión pura del servicio de Android
  - execution principles: selected: plazo común, respuesta única y guardado posterior
  - verification principles: not selected: trigger does not apply
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: la tabla de decisión está cerrada; las pruebas van con el código
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: maneja la agenda y números de teléfono: revisar qué se lee, se guarda y se escribe en el registro del sistema
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `docs/notas-estados-llamada.md` y el plan de I0003 ("Decisions").

## Independent review

- Required: yes
- Mode: combinada. Las pruebas unitarias cubren la decisión y el emulador, el sistema. Riesgos: silenciar o colgar una llamada que no es 400, registrar un contacto, no responder o responder dos veces, y perder el evento.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): af31f8bc40d8d7c584535f144a47232aab8fe80e
- Referenced input paths: `CLAUDE.md`, `docs/02-fase1-especificacion.md`, `docs/notas-estados-llamada.md` y el plan de I0003 ("Decisions").
- Current plan path and revision, if applicable: `.isswf/initiatives/I0003/plan.md`.
- Grounding or prior evidence:
  - `docs/notas-estados-llamada.md`: qué llega a la app en cada versión y cuánto tarda la agenda.
  - F1 de V001 de I0002/J003: faltan las cabeceras de los `.sq`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0003`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0003`, y esta hacia `main` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
