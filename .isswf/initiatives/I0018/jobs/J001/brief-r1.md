# Job brief

## Identity and authorization

- Job ID and brief revision: I0018 / J001, r1.
- Source issue or request: hito 7 de `docs/05-fase3-especificacion.md`, los textos.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0018, `## Decisions`, 2027-01-02 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "ok a la web" (2027-01-02).
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF, con `isswf-writing`.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: quien use la app, o a quien marquen el número, puede leer qué se guarda, para qué, cuánto tiempo y cómo reclamar; y el autor tiene en borrador la evaluación de impacto y lo que pide Google.
- Why this work is needed: tiene que estar antes de que entre la primera persona real.
- Operator sees or pays: yes: lee los textos; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: tres borradores que tienen que coincidir con lo que hacen la app y el servidor.
- Job kind: ordinary
- Indicative time: unknown: no hay trabajos parecidos en el proyecto.

## Scope and acceptance

- Impact map: qué sale del móvil, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/envio/LlamadaCompartida.kt` (`aJson`) y `SelectorEnvio.kt`; qué se guarda y cuándo se borra, `backend/migraciones/`, `backend/src/reputacion.ts` (`caducar`, `recontar`) y `backend/src/dispositivos.ts`; qué ve la persona, `androidApp/src/main/res/values/strings.xml` (`se_comparte_*`, `nunca_*`); permisos, `androidApp/build.gradle.kts`; las reglas ya decididas, `docs/05-fase3-especificacion.md` («Qué se comparte», «Servidor», «Privacidad»), `docs/threat-model.md`, `contrato/README.md` y `docs/01-diseno-general.md:433-540`; avisos de las tiendas, `docs/notas-tiendas.md`. Consumidor de la política: la página de I0018/J002.
- Quality inventory: lint, no hay para Markdown; pruebas, no aplican a textos; compilación, no cambia; código muerto, no aplica; lógica duplicada, que un dato se explique en un solo documento y los demás lo enlacen. `isswf-verify --stale`: al día.
- Included paths or behavior: `docs/privacidad/politica-de-privacidad.md`, `docs/privacidad/evaluacion-de-impacto.md` y `docs/privacidad/declaraciones-google.md`, nuevos; el enlace a ellos en `docs/05-fase3-especificacion.md` y una línea en la lista de documentos de `CLAUDE.md`.
- Explicit exclusions: la web (J002), la app (J003), `docs/notas-tiendas.md` (J003), cualquier fichero de código y publicar nada. I0017 cambia a la vez `docs/05-fase3-especificacion.md` («Silencio automático») y `docs/threat-model.md`: no los toques fuera de ese enlace.
- Design, decidido por el coordinador:
  - Castellano llano y corto: el público son personas mayores. La política se entiende sin saber de informática y cabe en una lectura de unos tres minutos. La evaluación y las declaraciones son para el autor y pueden ser más técnicas.
  - El responsable y su contacto van como `[RESPONSABLE]` y `[CONTACTO]`, siempre escritos igual, para que una comprobación los encuentre.
  - Se dice «compartir con otros usuarios», nunca «avisar a otros».
  - La base legal se propone con su razón y se marca como pendiente de revisión por alguien que sepa de protección de datos. Distingue a quien comparte, que da permiso, de quien llama, que no lo ha dado.
- Acceptance criteria:
  1. La política dice: quién es el responsable; qué se comparte, para qué y con qué base legal; qué no se comparte nunca; cuánto se guarda cada cosa; que los datos se guardan en la UE con Cloudflare como encargado, que atiende la petición donde le pilla más cerca y ve la dirección IP, que el servidor no guarda; que la app se conecta en todos los móviles para bajar la lista, también sin compartir; el identificador aleatorio; cómo dejar de compartir y borrar, y que al desinstalar ya no se puede localizar lo compartido y caduca a los 90 días; los derechos y la reclamación ante la AEPD; y cómo reclama quien cree que su número está mal marcado.
  2. Cada campo de `LlamadaCompartida` está en la política con palabras corrientes, y ninguno que no exista. Cada plazo coincide con el código o la especificación. El informe del intento lleva la tabla campo → frase → fuente.
  3. La evaluación de impacto describe el tratamiento, su necesidad y proporción, los riesgos con su gravedad y probabilidad, lo que los reduce (con la regla de `docs/threat-model.md` que lo cumple) y lo que queda por decidir. Analiza al menos los cuatro puntos de «Privacidad» de la especificación y el silencio automático que puede activar cada persona.
  4. Las declaraciones para Google son tres: seguridad de los datos, permiso de contactos y borrado. Cada una lleva la dirección oficial y la fecha de consulta, y la tercera dice si Google exige una vía web cuando la app no crea cuentas. Lo que no se haya podido leer en la página oficial se marca `[POR COMPROBAR]`; no se escribe de memoria.
  5. Ningún texto dice que los datos sean anónimos, que la app detecte toda la publicidad, ni que un número marcado incumpla la ley.
- Checks and expected evidence:
  - `git diff --check 6c3d2ef7cffc01d12be41b2f3efae74fea6b8380` sin salida.
  - `grep -rniE "anónim|avisar a otr" docs/privacidad` y una mirada a cada resultado.
  - `grep -rnE "\[(RESPONSABLE|CONTACTO|POR COMPROBAR)\]" docs/privacidad`, con la lista en el informe.
- Selected methods and required evidence: isswf-writing: para quién es cada documento y qué se ha quitado por sobrar. isswf-security: la evaluación y la política no contradicen `docs/threat-model.md`; las diferencias se listan.
- Methodology considered:
  - isswf-writing: selected: el trabajo son tres documentos para personas
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: las normas de Google se leen en tres páginas oficiales, dentro del mismo trabajo
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: no cambia datos ni contratos
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: basta contrastar cada dato con su fuente, criterio 2
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: son textos
  - property tests: not selected: trigger does not apply
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: describe datos personales y los riesgos de tratarlos
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `contrato/README.md`, `docs/01-diseno-general.md` («Privacidad y RGPD» y «Alojamiento elegido»), y de `.agents/skills/isswf-writing/SKILL.md` y `.agents/skills/isswf-security/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los cinco criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 6c3d2ef7cffc01d12be41b2f3efae74fea6b8380
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `contrato/README.md`, `docs/01-diseno-general.md`, `docs/notas-tiendas.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0018/plan.md`.
- Grounding or prior evidence: documentos leídos por el coordinador en la base; las normas de Google, sin comprobar.
- Pending decisions: el responsable y su contacto, del autor. No frena este trabajo.
- Context gaps, when relevant: None.
- Machine limits: otro agente compila a la vez. Aquí no se ejecuta Gradle ni ningún emulador.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: un commit por documento.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0018`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda; 16 ejecuciones en toda la iniciativa. Ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
