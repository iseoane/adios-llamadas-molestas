# Retrospective

## Review identity

- Trigger: initiative whose proposed retrospective the operator accepted. El autor escribió el 2026-12-25: "retrospectiva igual mejor cuando estén todas las iniciativas todas de una no??".
- Initiative or session label: I0005, I0006, I0007, I0008 e I0009 (fase 2), integradas en `fase-2`, no en `main`.
- Analyst: `isswf-researcher`, pendiente de despacho
- Reviewed interval, from the previous retrospective when applicable: del 2026-12-25 al 2026-12-27. La anterior es [fase-1.md](fase-1.md).
- Grant and authorized project: `iseoane/adios-llamadas-molestas`; plan de [I0009](../initiatives/I0009/plan.md), `## Decisions`, "Retrospectiva". Solo análisis: no cubre cambiar reglas, skills ni crear incidencias.
- Retrospective status: pending
- If pending, reason: falta el análisis

## Evidence reviewed

| Source | Revision or time | What it supports |
| --- | --- | --- |
| `.isswf/initiatives/I0005` a `I0009`: `plan.md`, `jobs/*/brief-r*.md`, `A*.md`, `V*.md` | el checkpoint de este registro | objetivos, decisiones, intentos, veredictos, límites y fricciones |
| `.isswf/initiatives/I0009/jobs/J011/evidencia/criterios.md` | el checkpoint de este registro | qué se ha demostrado de la fase 2 y qué no |
| [fase-1.md](fase-1.md) e `.isswf/initiatives/I0011` | el checkpoint de este registro | propuestas anteriores y qué se hizo con ellas |
| `docs/pruebas-manuales.md`, `CLAUDE.md`, `AGENTS.md`, `.isswf/project-setup.md` | el checkpoint de este registro | reglas y guías vigentes |

El coordinador observó además lo siguiente, que no está en los registros de los trabajos:

- El 2026-12-27, tras escribir la corrección de I0009/J010, una orden suya en segundo plano se quedó esperando una entrada que no llegaba, de las 06:41 a las 14:27, hora de España. No tenía límite de tiempo ni la entrada cerrada, y no comprobó que las pruebas hubieran arrancado. Se dio cuenta por un mensaje del autor: "Lleva 7h!!!".
- Ese día, el emulador `alm_api37` se cerró solo al arrancar una vez, y el guion esperó cinco minutos a un dispositivo que ya no existía. Ahora lo detecta y reintenta.
- El 2026-12-26, el intento A001 de I0009/J008 se interrumpió por falta de memoria del equipo, con un emulador que seguía abierto.
- El autor pidió el 2026-12-26 un diseño con menos texto, con la fase ya comprobada en I0009/J003: "Creo que tenemos demasiado texto y la idea es que la app fuera sencilla de entender y usar..". Costó cinco trabajos más (J007 a J011).

## Work and outcomes

| Trabajo | Talla | Intentos | Revisiones | Veredictos, en orden |
| --- | --- | --- | --- | --- |
| I0005/J002 | M | 2 | 2 | pass, pass |
| I0005/J003 | M | 1 | 1 | pass |
| I0006/J001 | M | 1 | 1 | pass |
| I0006/J002 | S | 1 | 1 | pass |
| I0006/J003 | S | 2 | 2 | pass, pass |
| I0007/J001 | M | 3 | 3 | fail, pass, pass |
| I0007/J002 | M | 2 | 2 | pass, pass |
| I0007/J003 | M | 4 | 3 | pass, pass, pass |
| I0008/J001 | M | 2 | 2 | fail, pass |
| I0008/J002 | M | 3 | 4 | pass, pass, inconclusive, pass |
| I0008/J003 | M | 2 | 2 | fail, pass |
| I0008/J004 | M | 2 | 2 | pass, pass |
| I0008/J005 | S | 1 | 1 | pass |
| I0009/J001 | M | 2 | 2 | fail, pass |
| I0009/J002 | S | 2 | 2 | pass, pass |
| I0009/J003 | M | 3 | 2 | fail, pass |
| I0009/J004 | M | 3 | 3 | pass, pass, pass |
| I0009/J005 | S | 2 | 2 | pass, pass |
| I0009/J006 | S | 1 | 1 | pass |
| I0009/J007 | M | 2 | 2 | fail, pass |
| I0009/J008 | M | 3 | 2 | fail, pass |
| I0009/J009 | M | 2 | 2 | pass, pass |
| I0009/J010 | M | 2 | 2 | pass, pass |
| I0009/J011 | S | 2 | 2 | fail, pass |

Riesgos abiertos: nada de la fase 2 se ha probado en un móvil real ni con TalkBack, y el autor aún no la ha usado.

## Findings

Pendiente del analista.

## Misses

Pendiente del analista.

## Open effect checks

- Proposal and source retrospective: propuesta 1 de [fase-1.md](fase-1.md), el guion de 30 llamadas 400. Hecha en I0011.
- Effect check: en el siguiente trabajo que toque ese camino, el intento anota 30 llamadas sin que suene ninguna.
- Result now (with evidence): pendiente del analista.
- Status: open

- Proposal and source retrospective: propuesta 2 de [fase-1.md](fase-1.md), usar `release` en las llamadas del emulador. Hecha en I0011.
- Effect check: «Preparación de las llamadas» instala `release` o lleva el aviso.
- Result now (with evidence): pendiente del analista.
- Status: open

- Proposal and source retrospective: propuesta 4 de [fase-1.md](fase-1.md), diff sin binarios para el revisor (isSWF #117).
- Effect check: el diff con capturas no tiene bloques binarios y la revisión no anota esa fricción.
- Result now (with evidence): pendiente del analista.
- Status: open

- Proposal and source retrospective: propuesta 5 de [fase-1.md](fase-1.md), palabras reservadas fuera de los símbolos consumidores (isSWF #116).
- Effect check: el fichero de consumidores no contiene `val` ni `class` como símbolos.
- Result now (with evidence): pendiente del analista.
- Status: open

## Methodology usage

- `isswf-misses methodology` sobre I0005 a I0009, en 24 briefs. Seleccionados: verification principles 21, design principles 10, execution principles 9, isswf-writing 5, isswf-e2e 2 e isswf-security 1. Con 0: isswf-interview, researcher, planner, isswf-debug, isswf-tdd, isswf-performance, isswf-observability e isswf-handoff.
- `isswf-misses ledger`: `ledger` vacío. Trabajos con una revisión no aprobada: I0007/J001, I0008/J001, I0008/J003, I0009/J001, J003, J007, J008 y J011, una cada uno.

## Run waste

- Runs measured: 76 directorios de despacho de la fase 2, incluidos los que no figuran en una línea `Run:`. No se han buscado los que falten.
- `isswf-run-waste`: 179 llamadas fallidas (97 lecturas de rutas inexistentes, todas de revisores; 48 órdenes con error; 20 rechazos de guardas; 8 permisos denegados; 4 por tamaño; 2 canceladas) y 85 repetidas. Los que más: I0009/J008 V001 (21 rutas inexistentes), I0009/J002 V001 (20) e I0007/J001 V001 (16).

## Improvement proposals

Pendiente del analista.

- Actual tracker issue created or updated: no.
- Policy, `AGENTS.md`, or skill edited: no.

## Session-close safety

- Active work left untouched: no aplica; no hay trabajos activos.
- Pinned briefs and inputs left unchanged: yes.
- Last known states and evidence; unknown states remain unknown: I0013/J001 espera las dos semanas de uso de la fase 1 y la decisión del autor.

## Limits and next action

- Missing or inaccessible evidence: pendiente del analista.
- Analysis failure, if any: None.
- Delivery impact: retrospective pending does not block an otherwise verified delivery.
- Proposed next action and whether it needs a new grant: pendiente del analista.
