# Job brief

## Identity and authorization

- Job ID and brief revision: I0007 / J001, r1.
- Source issue or request: fase 2, `docs/04-fase2-especificacion.md`.
- Trusted authorization reference: plan de I0007, `## Decisions`, 2026-12-25 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. La fase 2 se integra en `fase-2`, nunca en `main`.
- Current explicit start or other authorization source: "autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009" (2026-12-25).
- Network: autorizada solo para documentación oficial y las descargas de la compilación. Nada de `sudo`, de instalar en el equipo ni de configuración global.
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: El usuario puede decir quién era con las opciones y los plazos correctos, y la app lo tiene en cuenta.
- Why this work is needed: el detalle (J002) y la notificación (J003) solo enseñan y guardan lo que decide esta lógica.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: reglas de validación con plazos y efectos sobre el motor.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `datos/EtiquetaUsuario.kt` y `EtiquetaUsuario.sq`, `ContextoRegla.kt` y `datos/ContextoHistorial.kt` (`respuestaPara`), `MotorReglas.kt` y `Regla.kt` (`Categoria`, `gravedad`), `DecisionFiltrado.kt` (hoy decide el modo de los 400 por la categoría), `FiltroLlamadas.kt` (`avisar`), `Aviso.kt`, `Motivos.kt`, `datos/RepositorioSilenciados.kt` y su copia, `historial/`, `notificaciones/Notificaciones.kt`, textos y lugares que recorren `Categoria`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: `shared/`: `ValidadorRespuesta`, guardar y cambiar respuestas, su efecto en los silenciados y en los 400, `ReglaRespuestaUsuario` y `Categoria.ESTAFA`, con sus pruebas. En `androidApp/`, dependencias, avisos y textos necesarios. `docs/04-fase2-especificacion.md` ("Reglas nuevas", "Respuesta del usuario" y "Silenciar un número") y `docs/pruebas-manuales.md`.
- Explicit exclusions: Las pantallas de la pregunta (J002) y su notificación (J003); evaluar el motor completo en cada llamada y los avisos de sospechosos (I0008); enviar nada fuera del móvil.
- Design:
  - `opcionesPermitidas(evento, ahora)` sigue la tabla de la especificación. Justo a las 24 horas todavía se puede; un milisegundo después, no. Se valida también al guardar, con el reloj inyectado, no solo al pintar la pantalla.
  - Una respuesta por llamada: cambiarla sustituye la anterior. La respuesta y su efecto en `numero_silenciado` se guardan en la misma transacción, y la copia en fichero se rehace como en I0006/J001.
  - `PUBLICIDAD` y `ESTAFA` silencian el número con origen `MARCADO` y su `etiqueta_id`. Si el usuario dejó de silenciarlo y solo cambia entre esas dos respuestas en la misma llamada, no se vuelve a silenciar. `CONOCIDO` lo deja de silenciar, fuera cual fuera el origen. `NO_LO_SE` no toca el silencio.
  - Un número sin `numero_nacional` se puede responder, pero no silenciar: quien guarda recibe si quedó silenciado, para no prometerlo en pantalla.
  - `respuestaPara` ignora `NO_LO_SE`: no cuenta para el motor y no tapa una respuesta anterior. `CONOCIDO` descarta el número entero (puntuación 0, sin motivos ni aviso), aunque otras reglas sumen. `ESTAFA` es la categoría más grave y solo sale de una respuesta del usuario; `PUBLICIDAD` da `SOSPECHOSA`, y `COMERCIAL` sigue siendo solo de los 400.
  - El modo de los 400 se decide por el tipo de número, no por una categoría que una respuesta pueda cambiar.
  - "¿No era publicidad?" guarda `CONOCIDO` con `solo_local`, sin plazo, solo en los 400. Ese 400 suena, sin aviso de publicidad, y no cuenta como publicidad frenada. Se tiene que saber sin esperar a la base: la copia de I0006/J001 pasa a decir, para cada número, si está silenciado a mano, por publicidad, por estafa o si es un 400 que no es publicidad. Una copia con el formato anterior vale como no tenerla.
  - La llamada silenciada de un número marcado lleva el motivo y el aviso "Lo marcaste como publicidad" o "Lo marcaste como posible estafa". Si la respuesta cambió a `NO_LO_SE`, vale "Silenciaste este número".
  - Un número con `CONOCIDO` no recibe tampoco el aviso opcional de desconocidos. La consulta va después de responder al sistema.
  - `solo_local` es verdadero en `CONOCIDO` de una llamada no contestada o de un 400. `enviada` queda en falso.
- Acceptance criteria:
  1. `opcionesPermitidas` cumple la tabla de la especificación, también justo antes y justo después de 24 horas.
  2. Publicidad y estafa dan puntuación 100; un conocido no vuelve a generar avisos; "No lo sé" no influye.
  3. Cambiar la respuesta dentro del plazo sustituye la anterior.
  4. Publicidad y estafa silencian el número por defecto; responder que es un conocido lo deshace.
  5. Un 400 señalado como "no era publicidad" vuelve a sonar.
  6. Un corte a mitad de guardar no deja la respuesta sin su efecto ni el efecto sin su respuesta.
  7. `herramientas/probar-llamadas-400.sh` pasa: ninguna de las 30 llamadas 400 suena ni tarda 500 ms o más.
- Checks and expected evidence:
  - `./gradlew :shared:allTests`
  - `./gradlew build`, una vez, sobre el candidato final
  - Emulador `alm_api37` y `alm_api29`, con la base preparada a mano: un móvil marcado no suena y su aviso dice por qué; un 400 marcado como que no era publicidad suena, también con la app recién muerta, y otro 400 no suena
  - `herramientas/probar-llamadas-400.sh` en `alm_api37`
- Selected methods and required evidence: design principles: dónde vive cada decisión y por qué `androidApp` no la repite. execution principles: cortes probados. verification principles: cada fila de la tabla y cada cambio de respuesta tiene su prueba y su control negativo.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: selected: contratos nuevos entre respuestas, silencio y motor
  - execution principles: selected: una respuesta escribe en dos tablas y en un fichero
  - verification principles: selected: hay plazos y combinaciones que las pruebas actuales no cubren
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Reglas nuevas", "Respuesta del usuario", "Silenciar un número" y "Pruebas"), `docs/lienzo/DetalleDesconocido.dc.html`, `docs/pruebas-manuales.md`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: que un 400 ajeno deje de silenciarse, prometer un silencio que no existe, volver a silenciar lo que el usuario deshizo, y que una respuesta caducada se guarde.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): f72b27473c655c3d231a44bafdae003ddc9b4e1d
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Reglas nuevas", "Respuesta del usuario", "Silenciar un número" y "Pruebas"), `docs/lienzo/DetalleDesconocido.dc.html`, `docs/pruebas-manuales.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0007/plan.md`.
- Grounding or prior evidence:
  - `MotorReglas` suma puntuaciones: con sumas no se puede expresar que `CONOCIDO` descarta un número.
  - `DecisionFiltrado` aplica el modo de los 400 cuando la categoría es `COMERCIAL`.
  - `respuestaPara` devuelve hoy la más reciente, también si es `NO_LO_SE`.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: I0006, cerrada e integrada en `fase-2`.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, cada uno con el proyecto compilando.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0007`, y esta hacia `fase-2` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-2`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
