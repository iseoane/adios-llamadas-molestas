# Retrospective

## Review identity

- Trigger: initiative whose proposed retrospective the operator accepted. El autor escribió el 2026-12-24: "Si y una vez arreglado todo la retro".
- Initiative or session label: I0001, I0002, I0003 e I0004 (fase 1). I0010 entra solo como arreglo posterior de un fallo de I0003.
- Analyst: pendiente de despachar un `isswf-researcher`
- Reviewed interval, from the previous retrospective when applicable: 2026-12-24, de 10:54 a 22:37. No hay retrospectiva anterior.
- Grant and authorized project: `iseoane/adios-llamadas-molestas`; plan de [I0010](../initiatives/I0010/plan.md), `## Decisions`, "Inicio". Solo análisis: no cubre cambiar reglas, skills ni crear incidencias.
- Retrospective status: pending
- If pending, reason: falta el análisis.

## Evidence reviewed

| Source | Revision or time | What it supports |
| --- | --- | --- |
| `.isswf/initiatives/I0001` a `I0004`: `plan.md`, `jobs/*/brief-r*.md`, `A*.md`, `V*.md` | el checkpoint de este registro | objetivos, decisiones, intentos, veredictos, límites y fricciones |
| `.isswf/initiatives/I0010/plan.md` y `jobs/J001/` | el checkpoint de este registro | causa y arreglo del 400 que sonaba |
| Pull requests 3 a 7 y su CI | 2026-12-24 | integraciones; las CI consultadas terminaron en verde |
| `docs/pruebas-manuales.md`, `CLAUDE.md`, `.isswf/project-setup.md` | el checkpoint de este registro | reglas y guías vigentes |

Los resultados de los despachos están fuera del repositorio. El coordinador copia aquí lo único que se usa de ellos, la hora de inicio de cada uno (UTC):

- I0001: J001 A001 10:05, V001 10:35, V002 10:41; J002 A001 10:56, V001 11:27, V002 11:31.
- I0002: J001 A001 11:40, V001 11:44; J002 A001 11:46, V001 11:50; J003 A001 11:52, V001 12:07.
- I0003: J001 A001 12:14, V001 13:48, V002 13:52; J002 A001 13:54, V001 14:40, V002 14:56; J003 A001 14:57, V001 15:34, V002 15:53; J004 A001 15:55, V001 16:36, V002 16:48.
- I0004: J001 A001 16:54, V001 17:36, V002 17:48; J002 A001 17:50, V001 18:39, V002 18:52; J003 A001 18:54, V001 19:30, V002 19:58; J004 A001 20:01, V001 21:16, V002 21:29, V003 21:31.

## Work and outcomes

| Trabajo | Talla | Intentos | Revisiones | Resultado de la primera revisión |
| --- | --- | --- | --- | --- |
| I0001/J001 | M | 2 | 2 | inconclusive |
| I0001/J002 | S | 2 | 2 | pass |
| I0002/J001 | S | 1 | 1 | pass |
| I0002/J002 | S | 1 | 1 | pass |
| I0002/J003 | M | 1 | 1 | pass |
| I0003/J001 | M | 2 | 2 | fail |
| I0003/J002 | M | 2 | 2 | fail |
| I0003/J003 | S | 2 | 2 | pass |
| I0003/J004 | S | 2 | 2 | fail |
| I0004/J001 | M | 2 | 2 | fail |
| I0004/J002 | M | 2 | 2 | pass |
| I0004/J003 | S | 2 | 2 | pass |
| I0004/J004 | M | 3 | 3 | fail |

Las cuatro iniciativas están integradas en `main`. Riesgos abiertos: nada probado en un móvil real, ni en Android 11 a 16, ni con TalkBack.

## Findings

Pendiente del análisis.

| Finding | Evidence | Impact | Fact, inference, or unknown |
| --- | --- | --- | --- |

## Misses

- Kind: later-fix
- Observer and evidence: el coordinador, el 2026-12-24, `late-recorded`. Plan de I0010, "Causa".
- Candidate SHA that passed and passing review (verdict quoted): el candidato de I0003/J003 V002, "pass"; la guía de I0004/J004, V003, "pass"
- Local checks on that candidate: `./gradlew build` con sello; 24 llamadas en frío en `alm_api37`, 5 sonaron
- Missed defect (path:line, class, origin): `docs/pruebas-manuales.md`, «En tu móvil», mandaba instalar la compilación de depuración, con la que algún 400 suena en frío; introduced en I0004/J004
- Why not caught: se vio el síntoma en I0003/J003 y se anotó como límite, "la causa no está demostrada", sin investigarla. Todas las mediciones se hicieron con la compilación de depuración y nadie planteó que fuera la causa.
- Attribution: none
- Fix and regression, with status: I0010, variante `release` instalable y guía corregida; 0 de 30 en Android 17. No hay prueba automática.

## Open effect checks

None.

## Methodology usage

- `isswf-misses methodology` sobre I0001 a I0004: en 13 briefs, seleccionados isswf-writing 7, design principles 5, isswf-security 3, execution principles 2 y verification principles 2. Con 0: isswf-interview, researcher, planner, isswf-debug, isswf-tdd, isswf-e2e, isswf-performance, isswf-observability e isswf-handoff. Motivo más repetido: "trigger does not apply". Los de isswf-debug e isswf-performance se descartaron así en los 13.
- `isswf-misses ledger`: `ledger` vacío, porque el fallo de arriba no se había registrado como tal.
- `isswf-misses detect`: no ejecutable después de integrar, `empty-range` en las cuatro.

## Improvement proposals

Pendiente del análisis.

| Proposal and destination | Evidence and impact, including the `isswf-misses ledger` count that justifies it | Existing source or duplicate check | Structural fix considered first | Effect check | Coordinator decision | Operator decision | Scope: current grant or new grant required |
| --- | --- | --- | --- | --- | --- | --- | --- |

- Actual tracker issue created or updated: no.
- Policy, `AGENTS.md`, or skill edited: no.

## Session-close safety

- Active work left untouched: no aplica; no hay trabajos activos.
- Pinned briefs and inputs left unchanged: yes.
- Last known states and evidence; unknown states remain unknown: I0005/J001 espera las dos semanas de uso del autor; I0006 a I0009, sin empezar.

## Limits and next action

- Missing or inaccessible evidence: los registros en bruto de los emuladores no se conservan en el repositorio.
- Analysis failure, if any: None.
- Delivery impact: retrospective pending does not block an otherwise verified delivery.
- Proposed next action and whether it needs a new grant: despachar el análisis; cubierto.
