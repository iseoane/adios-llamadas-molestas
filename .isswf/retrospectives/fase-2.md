# Retrospective

## Review identity

- Trigger: initiative whose proposed retrospective the operator accepted. El autor escribió el 2026-12-25: "retrospectiva igual mejor cuando estén todas las iniciativas todas de una no??".
- Initiative or session label: I0005, I0006, I0007, I0008 e I0009 (fase 2), integradas en `fase-2`, no en `main`.
- Analyst: `isswf-researcher`, dispatch id=411397f9-c85e-4584-8b3e-9e3ab1e8d0cf, registro `.isswf/retrospectives/fase-2.md` en el checkpoint 437c7eb0ac680884b68d5f677ccd01851740b8f8. Terminó como `finished-with-refusal`: se le denegaron dos lecturas de isSWF, que constan en los límites; el informe llegó completo
- Reviewed interval, from the previous retrospective when applicable: del 2026-12-25 al 2026-12-27. La anterior es [fase-1.md](fase-1.md).
- Grant and authorized project: `iseoane/adios-llamadas-molestas`; plan de [I0009](../initiatives/I0009/plan.md), `## Decisions`, "Retrospectiva". Solo análisis: no cubre cambiar reglas, skills ni crear incidencias.
- Retrospective status: complete
- If pending, reason: not applicable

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

Copiados del analista, sin cambios. `I000N/J00N/…` significa `.isswf/initiatives/I000N/jobs/J00N/…`.

| Finding | Evidence | Impact | Fact, inference, or unknown |
| --- | --- | --- | --- |
| **1. Los bloqueantes los cazó la revisión, no la compilación ni las pruebas.** Hubo 8 trabajos de 24 con un `fail` y uno más con `inconclusive`. Se repiten reglas sin un caso que combine situaciones y textos que dicen más de lo cierto. | `I0007/J001/V001` (F1), `I0008/J001/V001` (F1–F4), `I0008/J003/V001`, `I0009/J001/V001` (F1, F2), `J007/V001` (F1), `J008/V001` (F1), `J011/V001` (F1, F2) | Sin revisión habrían llegado a `fase-2`. | Hecho; la agrupación es mía |
| **2. Documentos que siguen describiendo pantallas o botones antiguos:** 6 hallazgos entre J008 y J011. La regla «manda el lienzo salvo en…» está copiada en tres sitios, y J008, J009 y J010 tuvieron hallazgos sobre ella o sus textos. | `I0009/J008/V001` (F4), `J008/V002` (F6), `J009/V001` (F1), `J010/V001` (F1), `J011/V001` (F2), `J011/V002` (F9); `docs/03-pantallas-fase1.md:17`, `docs/04-fase2-especificacion.md:7`, `docs/lienzo/README.md:7` | Rondas y correcciones repetidas; un bloqueante. | Hecho. Que una sola fuente lo evite es inferencia |
| **3. Textos de la app, documentos o tablas de evidencia que afirman más de lo que hace el código o lo que se guardó.** Es la clase que la fase 1 ya señaló como la más repetida. | `I0007/J002/V001` (F2, F3), `I0008/J004/V001` (F1), `I0009/J001/V001` (F1, F2), `J003/V001` (F1, F4, F5), `J011/V001` (F1, F4–F7) | Bloqueó J001, J003 y J011. | Hecho; la agrupación es mía |
| **4. Botones o mensajes que se mueven o quedan fuera de la vista.** La doble pulsación se corrigió en Ajustes y reapareció en el detalle. Un anuncio solo se había medido con una pantalla de 720×5000. | `I0006/J003/V001` (F1), `I0007/J002/V001` (F1), `I0009/J003/V001` (F1); segundo «Miss» | Riesgo de silenciar a un conocido o de no ver la confirmación. | Hecho |
| **5. «Demasiado texto» llegó con la fase ya comprobada.** Los textos venían del lienzo del 23/12. Ningún plan de I0006 a I0008 anota que el autor viera una pantalla en marcha. Se le podía haber enseñado al cerrar I0007/J002, que ya tenía las capturas del detalle. El rediseño probablemente se habría hecho igual; lo evitable era repetir la comprobación (J011) y rehacer lo construido después. | `docs/lienzo/README.md:3`; `I0007/J002/A001`; plan de I0009, `Decisions` 2026-12-26 «Diseño más sencillo» | Cinco trabajos más, no todos desperdiciados. | Hecho lo registrado; el momento y lo evitable son inferencia; lo hablado fuera de los planes, desconocido |
| **6. Coste del proyecto: pruebas de pantalla y emulador.** La tanda dura unos 11 min y un límite menor la cortó 2 veces. El estado sobrante entre pruebas rompió tandas 3 veces; una revisión lo había avisado y se cerró como `not-material`. `alm_api37` se cayó al arrancar en 2 trabajos. La memoria interrumpió J008/A001. | Límite: `I0009/J004/A001`, `I0008/J004/A001`. Estado: plan de I0007 (J002), `I0007/J002/A001`, `I0008/J004/A001`; aviso: `I0006/J002/V001` (F3). Arranque: `I0009/J002/A001`, `J006/A001`. Memoria: `J008/A001` | Tandas e intentos repetidos. | Hecho |
| **7. Coste de coordinación.** Una orden sin límite esperó de 06:41 a 14:27 (7 h 46 min). I0007/J002 se integró con 71 de 73 pruebas. I0009/J003/A001 llegó al límite de 3 horas sin commit ni registro. Unas capturas dadas por innecesarias costaron una cuarta revisión. Dos encargos fijaron un texto o una regla que no cumplía la norma o la especificación. | Registro, «El coordinador observó»; plan de I0007 (J002); `I0009/J003/A001`; plan de I0008, `Decisions` 2026-12-26 «Revisión de J002»; `I0009/J001/V001` (F1), `J007/V001` (F1) | Es el mayor tiempo perdido que consta. | Hecho; las 7 h solo constan en la observación del coordinador |
| **8. Coste de isSWF.** 97 de 179 llamadas fallidas fueron revisores leyendo rutas inexistentes, y las listas de consumidores salían recortadas. La guarda de commits volvió a rechazar con el registro en plantilla (4 intentos). El comprobador corta `isswf-e2e` en `isswf-e`. J011 necesitó otro despacho del revisor solo para rellenar `Defect classes swept`. | Registro, «Run waste»; `I0007/J001/V001`, `I0009/J002/V001`, `J006/V001`; guarda: `I0007/J001/A001`, `J002/A001`, `I0008/J002/A001`, `I0009/J003/A002`; `I0009/J003/A002`, `J011/A001`, `J011/A002` | Llamadas, commits y un despacho de más. | Hecho; si la guarda falla o actúa como debe, desconocido |
| **9. Cuatro trabajos tuvieron dos ciclos de corrección:** I0007/J001, I0007/J003, I0008/J002 (con ronda extra) e I0009/J004. La tercera ronda de J004 fue para quitar tres palabras, aunque V002 decía que bastaba una comprobación mecánica. | Planes; `I0009/J004/V002` y `V003` | Rondas caras para cambios mínimos. | Hecho |
| **10. Las tallas S y M acertaron en general; las comprobaciones finales, no.** J003 (M) superó las 3 horas y J011 (S) suspendió con 2 bloqueantes y 6 sugerencias. Quedaron muchas capturas sin abrir: J008/V002 vio 11 de 52, J009/V001 21 de 102, J010/V001 21 de 71, y J011/V001 dejó 152 de 180. | `I0009/J003/A001`, `J011/V001`; límites de las revisiones citadas | Evidencia visual revisada por muestreo. | Hecho; que las tallas quedaran cortas es inferencia |
| **11. Conviene mantener:** la revisión independiente; las pruebas que fallan con el código anterior; las correcciones pequeñas con revisión solo del cambio; preguntar al autor con opciones; enseñar una propuesta antes de rediseñar; el guion de los 400; y medir a 360×640. | `I0009/J008/V002`; plan de I0008 («Llamadas devueltas»); plan de I0009 («Diseño más sencillo»); `I0009/J003/V001` | Es lo que detectó o evitó fallos. La propuesta se aprobó cambiando solo el fondo oscuro. | Hecho |
| **12. Guiones de evidencia sin cabecera SPDX en 2 trabajos.** `comprobarCabeceras` no mira `.sh` ni `.py`. El arreglo barato es ampliarlo. | `I0009/J003/V001` (F2), `J011/V001` (S1) | Incumple `CLAUDE.md`; no afecta a la app. | Hecho |

## Misses

Copiados del analista. El coordinador los anotó el 2026-12-27, como `late-recorded`, en `I0009/J008/V002` e `I0007/J002/V002`.

- Kind: later-fix
- Observer and evidence: revisor de I0009/J011, `J011/V001` F2, el 2026-12-27.
- Candidate SHA that passed and passing review (verdict quoted): 82811aae5e1251e3912fe7a5c5fb5c0674db6154, I0009/J008 V002, "pass".
- Local checks on that candidate: `./gradlew build` correcto en 5a943bd5ec3d1651fd7e36f7375af77095e26689, según A003.
- Missed defect (path:line, class, origin): `docs/01-diseno-general.md:176` nombraba «¿No era publicidad? Avísanos». Documento con un botón retirado. Introducido por J008, que le cambió el nombre (inferencia; J011 lo da como `pre-existing` respecto a su base).
- Why not caught: el encargo de J008 pedía poner al día `docs/03`, `docs/04` y la guía, no `docs/01`; el revisor no podía buscar.
- Attribution: review-round
- Fix and regression, with status: corregido; la línea 176 dice hoy «No era publicidad». No hay comprobación automática.

- Kind: later-fix
- Observer and evidence: la comprobación de I0009/J003 (`J003/V001`, `Defect classes swept`) y el coordinador, el 2026-12-26 (plan de I0009, «Título tapado»).
- Candidate SHA that passed and passing review (verdict quoted): 5cb023a0cc0430675e136358f3af9d05f38b3f38, I0007/J002 V002, "pass".
- Local checks on that candidate: según A002, `./gradlew build` con sello y 28 pruebas del detalle en 03cfa769e6437356aa7fdcd13ba2c580c1c7542a; la tanda completa dio 72 de 73 antes del último ajuste.
- Missed defect (path:line, class, origin): confirmación del detalle (`ui/llamadas/Confirmacion.kt`, línea no localizada): con la letra al 200 %, el título queda tapado tras responder. Confirmación fuera de la vista. Origen en I0007/J002 (inferencia).
- Why not caught: las capturas al 200 % eran páginas desplazadas a mano; ninguna prueba miraba el título justo después de pulsar.
- Attribution: none
- Fix and regression, with status: corregido en I0009/J008, con una prueba que el encargo exigía que fallara con el código anterior.

## Open effect checks

- Proposal and source retrospective: propuesta 1 de `fase-1.md`, guion de 30 llamadas 400.
- Effect check: el siguiente trabajo que toque ese camino anota 30 llamadas sin que suene ninguna.
- Result now (with evidence): `I0005/J002/A001` anota 30, ninguna sonó, máximo 318 ms; los trabajos posteriores que leí tampoco anotan ninguna que sonara. Aviso: dos tandas pasaron de 500 ms con el equipo cargado y se repitieron. Fueron `I0008/J004/A001` (970 ms) e `I0009/J001/A001` (1523 ms, por encima del límite de 1 s de `CLAUDE.md`).
- Status: helped

- Proposal and source retrospective: propuesta 2 de `fase-1.md`, usar `release` en las llamadas del emulador.
- Effect check: «Preparación de las llamadas» instala `release` o lleva el aviso.
- Result now (with evidence): `docs/pruebas-manuales.md:127-130` pide `installRelease` y explica por qué.
- Status: helped

- Proposal and source retrospective: propuesta 4 de `fase-1.md`, diff sin binarios (isSWF #117).
- Effect check: el diff con capturas no tiene bloques binarios y la revisión no anota esa fricción.
- Result now (with evidence): ninguna revisión que leí anota bloques binarios como fricción, y `I0009/J011/V001` usa una lista aparte de 180 binarios. `J008/V001` aún saltó un tramo de avisos de ficheros binarios. No vi ningún diff.
- Status: helped

- Proposal and source retrospective: propuesta 5 de `fase-1.md`, sin palabras reservadas entre los símbolos (isSWF #116).
- Effect check: el fichero de consumidores no contiene `val` ni `class`.
- Result now (with evidence): no pude leer ningún fichero de consumidores. Las revisiones que leí no se quejan de ello, pero eso no lo demuestra. Comprobado después por el coordinador: de las 48 revisiones de la fase 2, 39 tuvieron lista de consumidores; se conservan las 39 y ninguna tiene como símbolo `val`, `class` ni otra palabra reservada de las buscadas.
- Status: helped (el analista lo dejó en `open`; lo cambia la comprobación del coordinador)

## Methodology usage

- `isswf-misses methodology` sobre I0005 a I0009, en 24 briefs. Seleccionados: verification principles 21, design principles 10, execution principles 9, isswf-writing 5, isswf-e2e 2 e isswf-security 1. Con 0: isswf-interview, researcher, planner, isswf-debug, isswf-tdd, isswf-performance, isswf-observability e isswf-handoff.
- `isswf-misses ledger`: `ledger` vacío. Trabajos con una revisión no aprobada: I0007/J001, I0008/J001, I0008/J003, I0009/J001, J003, J007, J008 y J011, una cada uno.

## Run waste

- Runs measured: 76 directorios de despacho de la fase 2, incluidos los que no figuran en una línea `Run:`. No se han buscado los que falten.
- `isswf-run-waste`: 179 llamadas fallidas (97 lecturas de rutas inexistentes, todas de revisores; 48 órdenes con error; 20 rechazos de guardas; 8 permisos denegados; 4 por tamaño; 2 canceladas) y 85 repetidas. Los que más: I0009/J008 V001 (21 rutas inexistentes), I0009/J002 V001 (20) e I0007/J001 V001 (16).

## Improvement proposals

Copiadas del analista. El coordinador solo añade su decisión.

| Proposal and destination | Evidence and impact (ledger) | Existing source or duplicate check | Structural fix considered first | Replaces or removes | Effect check | Coordinator decision | Operator decision | Scope |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| **1. Proyecto:** guion `herramientas/pruebas-de-pantalla.sh`: arranque con `-gpu swiftshader_indirect`, entrada cerrada y límites de tiempo; `pm clear` y permisos; `am instrument`; error si no sale `OK (`. | Ledger 0. Límite, 2 casos; estado sobrante, 3; arranque, 2; integración con 2 fallos, 1; orden colgada, 1 (afín). | La guía solo da `connectedDebugAndroidTest`; `AGENTS.md` no tiene fila para pruebas de pantalla. | Es un guion, no una instrucción. | La receta manual de «Pruebas de pantalla». | En los 3 siguientes trabajos con pantallas, el intento anota la salida del guion y ninguna repetición por estado, límite o arranque. | adopt: habría evitado las tandas repetidas por límite, estado sobrante y arranque | accepted 2026-12-27: "Apruebo las mejoras". I0014/J002 | Permiso nuevo |
| **2. Proyecto:** dejar en un solo sitio qué manda (`docs/03` y `strings.xml`; el lienzo, histórico) y, al cambiar textos, buscar en `docs/` los valores retirados de `strings.xml`. | Ledger 0 (1 si se anota el primer «Miss»). 6 hallazgos en 4 trabajos. La búsqueda habría visto `J011` F2, pero no las frases que no citan textos. | No hay comprobación. La precedencia está repetida en tres ficheros. | Una fuente única y un guion pequeño. Comparar todo lo entrecomillado daría muchas falsas alarmas. | Las tres listas de excepciones. | En el siguiente cambio de textos, ninguna revisión halla un texto retirado en `docs/`. | adopt: es la causa de un bloqueante y de uno de los dos fallos que pasaron la revisión | accepted 2026-12-27: "Apruebo las mejoras". I0014/J001 | Permiso nuevo; cambiar qué manda lo decide el autor |
| **3. Proyecto:** al cerrar el primer trabajo de pantallas de una fase, enseñar al autor sus capturas en una sola página, sin frenar lo demás. | Ledger 0. **Un solo caso**: no justifica una regla general. Se propone porque es casi gratis y el caso costó cinco trabajos. | La propuesta HTML de I0009 funcionó; no vi que se pidiera antes. | Ponerlo como criterio de aceptación de ese trabajo, no como regla. | not applicable | En la fase 3, `Decisions` anota qué vio el autor antes del segundo trabajo de pantallas. | adopt: es un solo caso, pero cuesta muy poco y no crea ninguna regla | accepted 2026-12-27: "Apruebo las mejoras". `.isswf/project-setup.md`, «Acuerdos para los próximos trabajos» | Permiso nuevo |
| **4. DRAFT isSWF:** dar al revisor la lista de ficheros del repositorio en el candidato. | Ledger 0. 97 lecturas fallidas en la fase; fricciones en `I0007/J001`, `I0009/J002` y `J006`. | La #116 no lo cubre. No pude comprobar el código ni otras incidencias. | Es un cambio de herramienta. | not applicable | En la siguiente iniciativa, las lecturas de rutas inexistentes bajan claramente y ninguna revisión anota que no pudo listar. | adopt: el paquete de la revisión no lleva hoy la lista de ficheros. Es un borrador local; no se ha creado ninguna incidencia | accepted 2026-12-27: "Apruebo las mejoras". [isSWF #132](https://github.com/iseoane/isSWF/issues/132) | Permiso nuevo |
| **5. Proyecto:** en la comprobación final, cada fila de `criterios.md` cita el fichero de salida guardado (si no, «No probado»), y se entrega con un commit por versión de Android. | Ledger 0. 2 casos: J003 (cortado y `fail`) y J011 (`fail`). | `J011/evidencia/criterios.md` ya es una tabla; faltó exigir la salida y los commits. | Un guion que valide las citas; para una vez por fase basta con el criterio en el encargo. | not applicable | La próxima comprobación final no suspende por una fila sin salida ni se corta sin commit. | adopt: basta con ponerlo en el encargo de la próxima comprobación final | accepted 2026-12-27: "Apruebo las mejoras". `.isswf/project-setup.md`, «Acuerdos para los próximos trabajos», e I0013/J002 | Permiso nuevo |

- Actual tracker issue created or updated: sí, el 2026-12-27, tras aceptarla el autor: [isSWF #132](https://github.com/iseoane/isSWF/issues/132) (propuesta 4).
- Policy, `AGENTS.md`, or skill edited: no.

## Session-close safety

- Active work left untouched: no aplica; no hay trabajos activos.
- Pinned briefs and inputs left unchanged: yes.
- Last known states and evidence; unknown states remain unknown: I0013/J001 espera las dos semanas de uso de la fase 1 y la decisión del autor.

## Limits and next action

- Missing or inaccessible evidence, según el analista:
  - **Lecturas denegadas:** `CHANGELOG.md` e `isswf-plan-commit-guard-core.mjs` del factory. No las rodeé. No sé si #116 y #117 están resueltas ni si la guarda tiene un fallo. La fase 1 rechazó esa propuesta como ya resuelta; conviene comprobarlo antes de darlo por cerrado.
  - **Revisiones sin abrir (7 de 48):** `I0005/J002/V002`, `I0006/J003/V002`, `I0007/J001/V002` y `V003`, `I0008/J001/V002`, `J003/V002`, `J004/V002`. Varias de las demás las leí en parte.
  - **Intentos y encargos:** abrí solo parte, y ningún trabajo de I0011. De las fricciones de los no abiertos solo conozco el resumen de `isswf-misses ledger`, y no lo cuento como hecho.
  - No abrí capturas ni comprobé Git, pull requests o CI. Las cifras de `isswf-run-waste` y la observación de las 7 h salen del registro.
  - **Posible tercer «Miss», sin anotar:** el texto de la fase 1 «solo pueden llamar con publicidad desde números 400», corregido el 2026-12-26 (plan de I0008). No localicé la revisión que lo aprobó.
  - **Riesgos abiertos:** nada de la fase 2 se ha probado en un móvil real ni con TalkBack, y el autor aún no la ha usado.
- Comprobado después por el coordinador: las incidencias [#116](https://github.com/iseoane/isSWF/issues/116) y [#117](https://github.com/iseoane/isSWF/issues/117) están cerradas desde el 2026-12-25 y resueltas en isSWF 1.14.2. El recorte de `isswf-e2e` en `isswf-e` ya está corregido en isSWF, pendiente de publicar. Sigue sin saberse si los 4 rechazos de la guarda de commits son un fallo.
- Analysis failure, if any: None.
- Delivery impact: retrospective pending does not block an otherwise verified delivery.
- Proposed next action and whether it needs a new grant: ninguna decisión pendiente. El autor aceptó el 2026-12-27 las cinco propuestas y ampliar `comprobarCabeceras` a los `.sh` y `.py` (hallazgo 12). Se hacen en [I0014](../initiatives/I0014/plan.md).
