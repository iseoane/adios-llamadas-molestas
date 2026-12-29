# Job brief

## Identity and authorization

- Job ID and brief revision: I0015 / J001, r1.
- Source issue or request: revisión independiente que faltó en los hitos 0 a 3 de `docs/05-fase3-especificacion.md` (PR #22 a #25).
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0015, `## Decisions`, 2026-12-29 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "Si. Abre iniciativa y atacala" (2026-12-29).
- Operation ownership: el coordinador se encarga de push, PR y CI; el reviewer solo lee; el worker corrige y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/reviewer.md` y `.agents/roles/worker.md` de isSWF.
- Coordinator-assigned ID; do not reuse it: V001 para la primera revisión; A001 para la primera corrección.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: un agente que no lo escribió ha revisado el servidor, el contrato y la selección de llamadas ya integrados, y lo que encontró está corregido o anotado con su motivo.
- Why this work is needed: esos cambios los revisó quien los escribió, y son los que tratan datos de otras personas.
- Operator sees or pays: yes: no cambia nada que vea; paga las ejecuciones de agentes que aceptó en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: cuatro pull requests ya integrados, casi todo servidor, con sus pruebas; se comprueba sin emulador.
- Job kind: ordinary
- Indicative time: unknown: no hay trabajos parecidos medidos en este proyecto. Es una guía, no un límite.

## Scope and acceptance

- Impact map: entrada del servidor en `backend/src/indice.ts:21`; autenticación y alta en `backend/src/dispositivos.ts:22,28,53,88`; validación en `backend/src/contrato.ts:77,99` y `backend/src/peticion.ts:16,33`; guardado y límites en `backend/src/llamadas.ts:30,88,149`; recuento, umbrales y caducidad en `backend/src/reputacion.ts:22,47,78,141`; lista en `backend/src/lista.ts:14,34`; tablas y disparadores en `backend/migraciones/0001_ajustes.sql` a `0003_lista.sql`. En la app, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/envio/SelectorEnvio.kt:74,92,146,154,179,186` y `LlamadaCompartida.kt:40,63`. Consumidores: J002, que implementa el cliente sobre `contrato/README.md`. Pruebas: `backend/pruebas/*.test.ts`, `SelectorEnvioTest.kt` y `CasosContratoTest.kt`, que comparten `contrato/casos/*.json`.
- Quality inventory: lint, ktlint, detekt y Android Lint en `./gradlew build`; el servidor no tiene lint, solo TypeScript estricto. Pruebas, `npm run comprobar --prefix backend` y `./gradlew :shared:allTests`. Compilación, `./gradlew build`. Código muerto, detekt y las opciones de `backend/tsconfig.json`, que no lo cubren todo. Lógica duplicada, sin herramienta: la mira la revisión.
- Included paths or behavior: todo el cambio de `b34c6fb2` a `10cd198e`: `backend/`, `contrato/`, `shared/.../envio/`, `docs/05-fase3-especificacion.md`, `docs/threat-model.md`, `docs/notas-servidor.md`, `.github/workflows/ci.yml`, `build.gradle.kts` y `CLAUDE.md`.
- Explicit exclusions: `backend/package-lock.json` línea a línea; la app Android; publicar en Cloudflare; dependencias nuevas; cambiar umbrales, plazos o datos que decidió el autor. El límite de peticiones por origen ya está anotado para el hito 8, y contar dos veces al renovar está aceptado como N6 en `docs/threat-model.md`.
- Acceptance criteria:
  1. La revisión cubre todos los cambios del rango frente a `docs/05-fase3-especificacion.md` (hitos 0 a 3), `contrato/README.md` y `docs/threat-model.md`.
  2. Ningún fallo que bloquee queda abierto; los demás se corrigen o se anotan con su motivo.
  3. Cada fallo de comportamiento corregido tiene una prueba que falla sin la corrección.
  4. El contrato, el servidor y `shared` dicen lo mismo: campos, valores, límites y respuestas.
- Checks and expected evidence:
  - `npm run comprobar --prefix backend`
  - `./gradlew :shared:allTests --console=plain`
  - Además, `./gradlew build` una vez sobre el candidato final, que lanza el coordinador con `isswf-verify --tier job`.
- Selected methods and required evidence: isswf-security: revisión limitada a las fronteras S1 y S2 de `docs/threat-model.md` y a las llamadas que salen de la app; cada invariante, con la línea que lo cumple o el caso que lo rompe. verification principles: cada corrección, con su prueba vista fallar antes.
- Methodology considered:
  - isswf-writing: not selected: los documentos solo cambian si una corrección los contradice
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: los hechos técnicos se comprueban en el código y en las pruebas
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: se revisa un contrato ya decidido
  - execution principles: selected: reintentos, transacciones y tareas que se repiten son la parte con más riesgo
  - verification principles: selected: las pruebas existentes las escribió la misma persona que el código
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: las pruebas se escriben a la vez que el código, según CLAUDE.md
  - isswf-e2e: not selected: trigger does not apply
  - isswf-security: selected: el servidor recibe datos de desconocidos y guarda datos personales
  - isswf-performance: not selected: ya está medido en docs/notas-servidor.md
  - isswf-observability: not selected: el servidor no registra peticiones, a propósito
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto" y "Código abierto"; `docs/threat-model.md`, S1 y S2.
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, `docs/notas-servidor.md`, y de `.agents/skills/isswf-security/SKILL.md`, `.agents/roles/references/execution-principles.md` y `.agents/roles/references/verification-principles.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. Las pruebas existentes cubren cada petición, umbral y caducidad, pero las escribió quien escribió el código: no bastan como juicio independiente. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los cuatro criterios). Riesgos concretos que hay que intentar romper:
  - contar a una persona dos veces, o no descontarla, al repetir, corregir, borrar o renovar, también con peticiones simultáneas o cortadas a medias;
  - tocar, borrar o averiguar llamadas de otro dispositivo;
  - que salga del móvil una llamada que la tabla «Qué llamadas se comparten» excluye;
  - números o fechas límite que `shared` acepta y el servidor rechaza, o al revés;
  - que un número excluido o caducado siga en la lista completa o en los cambios, o que un móvil atrasado se quede con uno ya quitado;
  - secretos, números o detalles internos en errores o registros.
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none. La ronda 1 revisa código ya integrado, sin intento previo.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): b34c6fb84ec6386f55050c9b1cf6d08cfd5e7d14
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `contrato/README.md`, `docs/threat-model.md`, `docs/notas-servidor.md`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0015/plan.md`.
- Grounding or prior evidence:
  - 159 pruebas del servidor y las de `shared` pasaban en `10cd198e` (CI del PR #25).
  - Medido en local: 6 filas escritas por llamada y 0 al repetir un lote (`docs/notas-servidor.md`).
- Pending decisions: None.
- Context gaps, when relevant: no se ha probado en Cloudflare, solo con su motor en local.

## Dependencies and ownership

- Dependencies: None.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`, creado cuando haya algo que corregir.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: reviewer `opus` / `medium`; worker `sonnet` / `medium`.
- Checkpoint cadence or stopping point: commits pequeños, uno por fallo o grupo de fallos relacionados.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0015`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda. El worker puede usar el agente `web-fetch` para leer documentación oficial y ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
