# Job brief

## Identity and authorization

- Job ID and brief revision: I0018 / J002, r1.
- Source issue or request: hito 7 de `docs/05-fase3-especificacion.md`, la web.
- Trusted authorization reference (operator conversation or record ID, or external path; if tracked in Git, full Git SHA): plan de I0018, `## Decisions`, 2027-01-02 ("Inicio").
- Request mode: inicio de iniciativa.
- Repository and permitted side effects: `iseoane/adios-llamadas-molestas`; commits en la rama del trabajo; push, PR e integración son del coordinador. Se integra en `fase-3`, nunca en `main`. No se publica ni se despliega nada.
- Current explicit start or other authorization source; bounded action scope and explicit overrides: "ok a la web" (2027-01-02).
- Operation ownership: el coordinador se encarga de push, PR y CI; el worker edita y hace commits en su rama.
- Profile path and applicable skills: `.agents/roles/worker.md` de isSWF, con `isswf-writing` e `isswf-security`.
- Coordinator-assigned ID; do not reuse it: A001 para el primer intento.
- Memory and index: Engram project `adios-llamadas-molestas`; Engram available: yes; Codegraph available: yes, sobre el checkout principal; el worktree no tiene índice.

## Objective

- Observable outcome: la presentación de la app, la política de privacidad y la forma de reclamar un número se leen en una web sencilla, en el ordenador del autor.
- Why this work is needed: la política tiene que estar en una dirección pública antes de que entre la primera persona real; publicarla es del hito 8.
- Operator sees or pays: yes: ve las capturas antes del cierre; el gasto está aceptado en `## Before the start`.
- Size (XS/S/M/L) and one-line reason, copied from the plan (the plan is the source): M: tres páginas accesibles y sus comprobaciones; los textos los juzga el autor.
- Job kind: ordinary
- Indicative time: unknown: no hay trabajos parecidos en el proyecto.

## Scope and acceptance

- Impact map: el texto de la política, `docs/privacidad/politica-de-privacidad.md`, manda y la página lo copia; los colores, `docs/03-pantallas-fase1.md:27-48`; el icono, `recursos/icono/icono-redondeado-512.png`; el servidor que servirá los ficheros, `backend/wrangler.jsonc` y `backend/src/indice.ts` (solo atiende cinco rutas `/v1/...` y responde 404 a lo demás), con sus pruebas en `backend/pruebas/indice.test.ts`; la CI, `.github/workflows/ci.yml`, trabajo «servidor», de la que `.isswf/verification.json` guarda el SHA-256; las cabeceras, `build.gradle.kts:55-100` (los `.py` la llevan, los `.html` y `.css` no se miran); documentos que describen la estructura y las órdenes, `CLAUDE.md` y `docs/05-fase3-especificacion.md` («Desarrollo moderno», «Servidor»); reglas del servidor, `docs/threat-model.md`.
- Quality inventory: lint, no hay para HTML ni CSS y no se añade dependencia; pruebas, `npm run comprobar --prefix backend` cubre el servidor y la web tendrá su guion; compilación, no cambia; código muerto, ninguna regla CSS sin usar; lógica duplicada, el texto de la política está en dos sitios y una comprobación exige que sea el mismo. `isswf-verify --stale`: al día antes del trabajo.
- Included paths or behavior: `web/publico/` (`index.html`, `privacidad.html`, `reclamar.html`, `estilo.css`, el icono reducido y `_headers`), `herramientas/comprobar-web.py`, `backend/wrangler.jsonc` (servir `../web/publico` como ficheros estáticos), una prueba en `backend/pruebas/` si hace falta, un paso en `.github/workflows/ci.yml`, `.isswf/verification.json` (solo su SHA), y las líneas que correspondan de `CLAUDE.md`, `docs/05-fase3-especificacion.md` y `docs/threat-model.md`.
- Explicit exclusions: la app (`androidApp/`, `shared/`), el texto de la política (si algo no encaja, se anota), publicar, y cualquier dependencia nueva. I0017 cambia a la vez `docs/05-fase3-especificacion.md` («Silencio automático») y `docs/threat-model.md`: toca solo lo de la web.
- Design, decidido por el coordinador:
  - HTML y CSS escritos a mano, sin JavaScript, sin generador y sin librerías. Un solo `estilo.css`. Letra del sistema, nada de tipografías descargadas.
  - Antes de escribir cada página se consulta la skill `modern-web-guidance:modern-web-guidance`; si no está disponible en la sesión, se dice en el informe y se sigue. Solo funciones que ya admiten todos los navegadores actuales.
  - Inicio: el nombre, el icono, una frase de qué hace, una frase de privacidad («La app solo comparte llamadas si tú quieres.») y dos enlaces, «Privacidad» y «¿Tu número está mal marcado?». No hay botón para descargar: todavía no se publica. Nada de relleno ni de cómo funciona por dentro.
  - Reclamar: qué pasa y qué hacer, en tres o cuatro frases cortas, con el contacto como enlace de correo. Dice que no hace falta dar el nombre, que el número sale de la lista mientras se revisa y que un móvil sin internet puede tardar hasta 14 días. Sin formulario y sin forma de saber si un número está en la lista.
  - Los mismos principios que la app: letra de cuerpo de 1,125rem o más, contraste 6,3:1 o más, zonas táctiles de 56 px en los enlaces de navegación, nada que dependa solo del color. Los colores son los de la paleta, como variables de CSS con los nombres de los tokens; claro y oscuro según el sistema.
  - `[RESPONSABLE]` y `[CONTACTO]` siguen como huecos visibles, escritos igual. Las páginas dicen que son un borrador mientras los tengan.
  - Se sirve con el mismo Worker, como ficheros estáticos: Cloudflare los contesta sin ejecutar el programa y las rutas `/v1/...` siguen igual. `_headers` pone una política de contenido que no deja cargar nada de fuera ni ejecutar guiones, `Referrer-Policy: no-referrer`, `X-Content-Type-Options: nosniff` y prohíbe meter la página en otra.
  - `herramientas/comprobar-web.py`, solo con la biblioteca estándar de Python, falla si una página: tiene guiones, estilos en línea, formularios o campos; carga algo de otro dominio (los enlaces normales sí valen); enlaza a un fichero que no existe; no tiene idioma, título, un solo `h1` o `viewport`, o impide ampliar; o dice «anónim» o «avisar a otros». También si el texto de `privacidad.html` no es, palabra por palabra, el de la política en Markdown. Con `--publicar` falla además si queda algún hueco o la palabra «Borrador». La CI lo ejecuta sin `--publicar`.
- Acceptance criteria:
  1. Las tres páginas se ven en `http://localhost:8787/`, `/privacidad` y `/reclamar` con `npm run local --prefix backend`, sin que cambie ninguna respuesta de `/v1/...` ni el 404 de lo desconocido. Una petición a una página no toca la base.
  2. No hay JavaScript, cookies, almacenamiento ni peticiones a terceros, y las cabeceras de seguridad salen en las tres.
  3. Cumplen WCAG 2.2 AA en claro y en oscuro: estructura de títulos, foco visible, orden de lectura, enlaces que se entienden solos, contraste medido. A 320 px de ancho, y con la letra al 200 %, no hay desplazamiento horizontal ni texto cortado, tampoco en las tablas.
  4. La comprobación falla por cada motivo de la lista, visto al menos una vez estropeando una copia, y `--publicar` falla hoy por los huecos. Pasa en la CI en su forma normal.
  5. El texto de la política en la web es el de `docs/privacidad/politica-de-privacidad.md`. Los textos nuevos tienen lo justo y no prometen que la app detecte toda la publicidad ni dicen que un número marcado incumpla la ley.
  6. En el informe hay una captura de cada página, en claro y oscuro, a 320 px y a 1280 px, y una con la letra al 200 %.
- Checks and expected evidence:
  - `python3 herramientas/comprobar-web.py` pasa; `python3 herramientas/comprobar-web.py --publicar` falla por los huecos.
  - `npm run comprobar --prefix backend` pasa.
  - `git diff --check 73be4176e4e60bba1c5652cb0b208eae8272ba58` sin salida.
  - `isswf-verify --stale` al día tras cambiar la CI.
  - Las capturas, con `chromium --headless` desde `web/capturas` fuera de Git o una carpeta temporal; no se guardan en el repositorio más que las que pida el coordinador.
- Selected methods and required evidence: isswf-writing: para quién es cada página y qué se ha quitado. isswf-security: qué añade servir páginas al modelo de amenazas y qué lo reduce.
- Methodology considered:
  - isswf-writing: selected: hay textos para personas
  - isswf-interview: not selected: see Before the start
  - researcher: not selected: las técnicas salen de Modern Web Guidance, dentro del trabajo
  - planner: not selected: la iniciativa ya está dividida en trabajos
  - design principles: not selected: el reparto con el servidor ya está decidido aquí
  - execution principles: not selected: trigger does not apply
  - verification principles: not selected: bastan el guion y las capturas
  - isswf-debug: not selected: trigger does not apply
  - isswf-tdd: not selected: el guion se prueba estropeando una copia, criterio 4
  - property tests: not selected: trigger does not apply
  - isswf-e2e: not selected: son tres páginas sin recorrido ni estado
  - isswf-security: selected: la web es pública y comparte dirección con el servidor
  - isswf-performance: not selected: trigger does not apply
  - isswf-observability: not selected: trigger does not apply
  - isswf-handoff: not selected: lo aplica el coordinador al preparar la revisión
- Required engineering references and application evidence: `CLAUDE.md`, "Reglas del proyecto".
- Required-resource consumption evidence: registrar la lectura de `CLAUDE.md`, `docs/05-fase3-especificacion.md` («Servidor», «Seguridad», «Desarrollo moderno»), `docs/03-pantallas-fase1.md` (principios y paleta), `docs/threat-model.md`, y de `.agents/skills/isswf-writing/SKILL.md` y `.agents/skills/isswf-security/SKILL.md` de isSWF.

## Independent review

- Required: yes
- Mode: combinada. El guion cubre los criterios 2 y 5 y parte del 3; los textos, la accesibilidad y las cabeceras piden una mirada. Se para cuando no queda ningún fallo que bloquee o se agotan las rondas.
- Criteria: Standards (`CLAUDE.md`) y Spec (los seis criterios).
- Constraints: `isswf-reviewer`, modelo y esfuerzo de `.isswf/dispatch-selection.json`, solo lectura, sobre el candidato exacto.
- Review round in this job, and prior review IDs with their candidate identities: none.

## Inputs and bases

- Document-input checkpoint (full Git SHA): va en el encargo del despacho, porque un documento no puede contener el SHA de su propio commit.
- Target codebase base (full Git SHA): 73be4176e4e60bba1c5652cb0b208eae8272ba58
- Referenced input paths (relative paths resolve at the input checkpoint by default): `CLAUDE.md`, `docs/05-fase3-especificacion.md`, `docs/03-pantallas-fase1.md`, `docs/threat-model.md`, `docs/privacidad/politica-de-privacidad.md`, `backend/wrangler.jsonc`, `.github/workflows/ci.yml`.
- Current plan path and revision, if applicable: `.isswf/initiatives/I0018/plan.md`.
- Grounding or prior evidence: ficheros leídos por el coordinador el 2027-01-02; cómo sirve Cloudflare los ficheros estáticos se comprueba en el servidor local.
- Pending decisions: el responsable y su contacto, del autor. No frena este trabajo.
- Context gaps, when relevant: None.
- Machine limits: otro agente compila a la vez. Aquí no se ejecuta Gradle ni ningún emulador.

## Dependencies and ownership

- Dependencies: J001, con la revisión aprobada (V003); esta rama sale de la suya.
- Exclusive writable checkout or worktree: un worktree propio en la ubicación de `isswf.worktreeRoot`.
- Coordinator owns the plan and this brief revision. The worker owns its attempt artifact.
- Block if an input, authorization, dependency, or checkout is unknown. Do not resolve to latest.

## Execution and checkpoints

- Requested model and effort: `sonnet` / `medium`.
- Checkpoint cadence or stopping point: un commit por bloque: páginas, comprobación, servidor y CI, documentos.
- Setup readiness reference and current preflight evidence: `.isswf/project-setup.md`.
- Delivery destination: rama del trabajo hacia `initiative/I0018`, y esta hacia `fase-3` por pull request.
- Finite cumulative actor/correction-call and cost limits: 3 review rounds y 2 correction cycles como máximo; un worker y un reviewer por ronda; 16 ejecuciones en toda la iniciativa. Ningún otro subagente. Sin gasto de pago adicional.
- Commit policy and required checkpoint evidence: mensajes en castellano y sin líneas de atribución a herramientas (`Co-Authored-By`, `Claude-Session`, `Generated with`), aunque el sistema las sugiera.
- Concrete wait: None.
- Integration decision: cubierta por el inicio de la iniciativa, con la CI en verde y solo en `fase-3`.
- Return artifact paths, changed paths, checks and observed results, risks, and blockers.
