# Job brief

## Identity and authorization

- Job ID and brief revision: I0007 / J002, r1.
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

- Observable outcome: El usuario responde y cambia de opinión desde el detalle de la llamada.
- Why this work is needed: es donde se explican las cuatro respuestas y donde se deshace una equivocación.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: una pantalla con varios estados y un cambio en otra.
- Indicative time: entre 20 y 100 minutos, según las horas de despacho de la fase 1 en `.isswf/retrospectives/fase-1.md`. Es una guía, no un límite.

## Scope and acceptance

- Impact map: `androidApp/.../ui/llamadas/` (`PantallaDetalle.kt`, `Modelos.kt`, `Rutas.kt`, `Textos.kt`), `androidApp/.../ui/ajustes/Silenciados.kt` y su modelo, `strings.xml`, iconos y pruebas de pantalla del detalle.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; pruebas, `./gradlew :shared:allTests` y las de `androidApp`; compilación, `./gradlew build`; código muerto, detekt, que no cubre todo; lógica duplicada, sin herramienta, la mira la revisión.
- Included paths or behavior: El detalle de un desconocido y el de un 400, su modelo, textos, iconos y pruebas de pantalla; el texto de cada número en «Números que silencias» de Ajustes; `docs/03-pantallas-fase1.md` si describe el detalle; `docs/pruebas-manuales.md`.
- Explicit exclusions: La notificación (J003); los motivos de los sospechosos (I0008); compartir respuestas; el tema oscuro (I0009).
- Design:
  - Estados de `docs/lienzo/DetalleDesconocido.dc.html`: pregunta con las opciones de `opcionesPermitidas` y "Puedes responder hasta …"; respuesta con su confirmación y "Cambiar respuesta"; "Ya no se puede responder"; y siempre el silencio de I0006. Los textos son los del lienzo; "Tu respuesta se queda solo en tu móvil." es cierto en esta fase.
  - "Hablaste …" o "No contestaste." solo se dicen si se sabe. Sin duración medida, no se afirma ninguna de las dos.
  - "Lo hemos silenciado…" solo sale si el número ha quedado silenciado.
  - «Esto no está permitido» solo sale si llamó un móvil. Con un fijo o un extranjero no aparece, ni nada que lo dé a entender.
  - En un 400, "¿No era publicidad? Avísanos" y, después, "Gracias. No volveremos a silenciar este número.", con el texto adaptado al modo si el lienzo no fuera cierto en «Colgarlas» o «Solo avisarme».
  - Si el plazo vence con la pantalla abierta, no se guarda la respuesta y la pantalla lo dice. Si falla el guardado, también.
  - En «Números que silencias», cada número dice por qué está ahí: lo silenció a mano, lo marcó como publicidad o lo marcó como posible estafa. Hoy los dos últimos comparten texto.
  - TalkBack anuncia la confirmación. Zonas táctiles de 56 dp y texto legible al 200 %.
- Acceptance criteria:
  1. El detalle de un desconocido cubre los estados del lienzo: pregunta, respuesta, cambio, caducada y silenciado.
  2. Una llamada no contestada solo ofrece "Alguien que conozco".
  3. El detalle de un 400 tiene "¿No era publicidad? Avísanos" y su confirmación.
  4. «Esto no está permitido» solo sale si llamó un móvil. Con un fijo, la confirmación no dice ni da a entender que incumple la norma, salvo que el autor lo haya confirmado antes.
  5. Los estados se conservan al girar el móvil y al volver a abrir la app.
- Checks and expected evidence:
  - `./gradlew build`, una vez, sobre el candidato final
  - Todas las pruebas de pantalla en `alm_api37`, con los APK ya compilados y `am instrument`, sin Gradle y emulador a la vez
  - Emulador: contestar `612345678` más de 5 s, responder cada opción, cambiarla y volver a llamar; lo mismo con un fijo de ejemplo y un 400
  - Capturas de 360 px de cada estado, y de la pregunta y la confirmación más larga con la letra al 200 %
- Selected methods and required evidence: Capturas y pruebas de pantalla de cada estado. verification principles: móvil frente a fijo y plazo vencido, como controles negativos.
- Methodology considered:
  - isswf-writing: not selected: trigger does not apply
  - isswf-interview: not selected: el autor fijó el alcance en Decisions 2026-12-25
  - researcher: not selected: los hechos técnicos se comprueban en el propio trabajo
  - planner: not selected: la fase ya está dividida en trabajos
  - design principles: not selected: usa los contratos que deja J001
  - execution principles: not selected: no hay migraciones ni propiedad en paralelo
  - verification principles: selected: varios estados dependen de plazos y del tipo de número
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: not selected: trigger does not apply
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Respuesta del usuario" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/DetalleDesconocido.dc.html`, `docs/lienzo/Detalle.dc.html`.

## Independent review

- Required: yes
- Mode: combinada. Riesgos: decir algo falso de un fijo, prometer un silencio que no hay, y ofrecer respuestas que no se pueden guardar.
- Criteria: Standards (`CLAUDE.md`) y Spec (todos los criterios de aceptación).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 9a1fe7979d68e551ffea5049473685a9a9c467f2
- Referenced input paths: `CLAUDE.md`, `AGENTS.md`, `docs/04-fase2-especificacion.md` ("Respuesta del usuario" y "Pantallas"), `docs/03-pantallas-fase1.md`, `docs/lienzo/DetalleDesconocido.dc.html`, `docs/lienzo/Detalle.dc.html`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0007/plan.md`.
- Grounding or prior evidence:
  - Donde la especificación y el lienzo difieren, mandan los textos del lienzo (Decisions 2026-12-24).
  - I0006/J002 dejó en el detalle el botón de silenciar y su estado.
  - J001 deja en `shared`: `RepositorioRespuestas.responder` (`Guardada(silenciado)` o `NoPermitida`), `noEraPublicidad` y `respuestaDe(eventoId)`, que vuelve a emitir al cambiar; `RepositorioSilenciados.silenciar` conserva el motivo si la última respuesta es publicidad o estafa.
  - El detalle de una llamada de un número marcado dice hoy «Silenciaste este número»: tiene que decir por qué, como el aviso.
  - Un número extranjero se puede responder, pero no silenciar.
- Pending decisions: None.
- Context gaps, when relevant: `adb` y `emulator` no están en el `PATH`: usar `$ANDROID_HOME/platform-tools/adb` y `$ANDROID_HOME/emulator/emulator`. Si la shell no carga `mise`, usar `mise exec --`. Las imágenes del emulador no traen TalkBack: lo que dependa de él se anota como no probado.
- Machine limits: 15 GB de memoria compartidos con otros trabajos. Una sola compilación de Gradle y un solo emulador a la vez, sin ventana. Emulador y daemons propios parados al terminar. No instalar nada en un móvil real: solo en `alm_api29` y `alm_api37`.

## Dependencies and ownership

- Dependencies: J001, integrado en `initiative/I0007`.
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
