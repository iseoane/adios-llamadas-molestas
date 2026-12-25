# Retrospective

## Review identity

- Trigger: initiative whose proposed retrospective the operator accepted. El autor escribió el 2026-12-24: "Si y una vez arreglado todo la retro".
- Initiative or session label: I0001, I0002, I0003 e I0004 (fase 1). I0010 entra solo como arreglo posterior de un fallo de I0003.
- Analyst: `isswf-researcher`, dispatch id=078eb07f-849f-4409-a616-a97064d8266a, registro `.isswf/retrospectives/fase-1.md` en el checkpoint 7854720e0477477b188b243a7152dbcf9d7095a2
- Reviewed interval, from the previous retrospective when applicable: 2026-12-24, de 10:54 a 22:37, hora de España. No hay retrospectiva anterior.
- Grant and authorized project: `iseoane/adios-llamadas-molestas`; plan de [I0010](../initiatives/I0010/plan.md), `## Decisions`, "Inicio". Solo análisis: no cubre cambiar reglas, skills ni crear incidencias.
- Retrospective status: complete
- If pending, reason: not applicable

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
| I0003/J004 | S | 3 | 2 | fail |
| I0004/J001 | M | 2 | 2 | fail |
| I0004/J002 | M | 2 | 2 | pass |
| I0004/J003 | S | 2 | 2 | pass |
| I0004/J004 | M | 3 | 3 | fail |

Las cuatro iniciativas están integradas en `main`. Riesgos abiertos: nada probado en un móvil real, ni en Android 11 a 16, ni con TalkBack.

## Findings

Copiados del analista, sin cambios. `I0003/J003/A002` significa `.isswf/initiatives/I0003/jobs/J003/A002.md`.

| Finding | Evidence | Impact | Fact, inference, or unknown |
| --- | --- | --- | --- |
| **P1. Primer aviso: poco margen.** En I0003/J002, 1 de 10 llamadas en frío tardó 491 ms, con un plazo de 500. Se dejó para medirlo en un móvil real. | `I0003/J002/A001`, `V001` (F3), `V002` (F6, 582 ms con perfil de trabajo) | Aplazarlo entonces era razonable: solo era margen. | Hecho |
| **P1. En I0003/J003 ya sonaban los 400.** A001: sonaron 3 de 10, una respuesta de 1007 ms (supera el límite de 1 s de `CLAUDE.md`). V001 pidió medir más y puso la condición de tratarlo como defecto si fallaba con el proceso vivo. | `I0003/J003/A001`, `V001` (F1) | La condición dejó fuera el caso que de verdad fallaba: el proceso parado. | Hecho; el efecto de la condición es inferencia |
| **P1. El mejor momento para investigar fue I0003/J003 A002.** En frío y con avisos sonaron 5 de 24; con el código anterior, 0 de 24. En caliente, 0 de 24. Era un empeoramiento comparado y se cerró como «la causa no está demostrada». | `I0003/J003/A002`, `V002` | El fallo siguió hasta I0010. | Hecho |
| **P1. Las reglas ya existían.** `isswf-debug` y los principios de verificación («causa antes que parche») cubrían el caso, también al recibir un resultado. `isswf-performance` se dispara con un límite explícito, y lo había. Los briefs los descartaron con «trigger does not apply». Además, ningún criterio de aceptación decía cuántas veces puede sonar un 400. | Tabla de disparadores y sección del ciclo de vida del coordinador (`isswf-coordinator/SKILL.md`); `I0003/J003`, `I0003/J004/brief-r1`; «Methodology usage» del registro | No hace falta otra instrucción, sino una comprobación con umbral. | Hecho. Que un diagnóstico entonces hubiera dado con la compilación de depuración es inferencia |
| **P1. Después se aplazó al móvil con la versión equivocada.** La guía de I0004/J004 mandaba instalar la de depuración. La revisión vio que se prometía que el 400 no sonaba mientras la guía decía que a veces sonaba; se resolvió con una frase. | `I0004/J004/brief-r1`, `A001`, `V001` (F5); plan de I0010 | La persona usuaria habría probado dos semanas con la versión lenta. | Hecho |
| **La guía del emulador aún instala la de depuración** para los casos de llamada, y la misma guía anota que con ella sonaron 2 de 14. | `docs/pruebas-manuales.md`, «Preparación de las llamadas» y «Tiempo de respuesta» | Un caso que espera `SKIP_RINGING` puede fallar a ratos. | Hecho el texto; el fallo en esos casos es inferencia |
| **P2. Cinco defectos bloqueantes.** (1) Conclusión sobre el timbre sin medida que la apoyara: ya la cazó la revisión, no veo arreglo previo barato. (2) Se apuntaban contactos del perfil de trabajo: un brief que nombrara ese caso, o atender el riesgo que A001 ya declaró. (3) Una segunda llamada quedaba como contestada: una prueba de secuencia. (4) Cerrar el diálogo de permiso contaba como negativa: el caso en el brief y una prueba de la regla. (5) La guía no permitía cumplir un criterio: que cada fila diga qué anotar. | `I0003/J001/V001`, `I0003/J002/V001`, `I0003/J004/V001`, `I0004/J001/V001`, `I0004/J004/V001` | Una ronda de corrección cada uno. | Defectos: hecho. Lo que los habría evitado: inferencia |
| **P2. La clase más repetida entre los no bloqueantes son textos que afirman más de lo medido o quedan desfasados.** Otras: comprobaciones que no cubren su regla (`MagicNumber`, `.sq`), casos sin prueba (vecinos del 400, guardados seguidos), detalles de plataforma (canal de avisos, TalkBack) y licencias. Dos huecos se cerraron de forma estructural. | `I0001/J001/V001` (F1), `I0001/J002/V001` (F1, F3), `I0003/J001/V001`–`V002`, `I0004/J001/V001` (F2), `I0004/J002/V001` (F1, F3), `I0010/J001/V001` (F1); `I0002/J001/V001`, `I0002/J003/V001`, `I0004/J003/V001` | La revisión fue la única red para los textos. | Hecho; la agrupación es mía |
| **P3 (isSWF). La guarda de commits rechaza mientras el registro del intento tiene huecos,** aunque no entre en el commit: 11 intentos. **El sello se retiene con el registro sin seguimiento,** y se apartó o se confirmó antes: 6 intentos. | Guarda: A001 de `I0001/J002`, `I0002/J001`–`J003`, `I0003/J002`–`J004`, `I0004/J001`–`J004`. Sello: A001 de `I0001/J002`, `I0002/J001`–`J003`, `I0004/J001`, `J003` | Registros provisionales y órdenes repetidas. Es la fricción más repetida. | Hecho |
| **P3 (isSWF). La revisión recibe el diff con binarios:** 4 revisiones lo anotan y en I0004/J004 hubo que reducir las capturas. **La lista de consumidores toma `val` y `class` como símbolos** (4 revisiones) o sale recortada (5). | `I0001/J001/V001`, `I0004/J003/V001`, `V002`, `I0004/J004/V001`, `A002`; `I0002/J001`–`J003/V001`, `I0003/J002/V001`, `J003/V001`, `J004/V001`, `I0004/J001`–`J003/V001` | Capturas y partes sin abrir; lista sin valor. | Hecho |
| **P3 (isSWF y coordinación). Menores:** el brief decía Engram disponible y 7 intentos no lo tenían; las comprobaciones de revisión omiten `./gradlew build` (`not-eligible`); «Next step» del plan quedó desfasado (J003, J004 de I0003); `git diff --stat` sin base (2 revisiones). | A001 de `I0002/J003`, `I0003/J001`–`J004`, `I0004/J002`, `J003`; `I0003/J001/V001`, `V002`; `I0003/J004/V001`, `V002` | Coste bajo. | Hecho |
| **P3 (proyecto).** Medir tiempos en el emulador exige separar las llamadas y depende de la carga. Nada se ha probado en un móvil real, Android 11 a 16 ni TalkBack. | `I0003/J003/A001`; límites de casi todos los V*.md | Las medidas de tiempo son frágiles. | Hecho |
| **P4. Las tallas acertaron en general:** todo entró en el presupuesto. Solo I0004/J004 (M) tuvo dos rondas de corrección, y la segunda fue para dos sugerencias de la guía. Quedaron partes sin abrir en I0001/J001 (V001), I0004/J002 e I0004/J003 (S), por capturas, binarios o acceso. | `I0004/J004/V001`–`V003`; `I0001/J001/V001`; `I0004/J002/V001`, `V002`; `I0004/J003/V001` | No hay base para cambiar la escala. I0004/J003 pudo quedarse corto como S. | Hecho; lo de J003 es inferencia |
| **P5. Conviene mantener:** la revisión independiente (privacidad, estados, diálogos); los controles negativos (destaparon que `build` pasaba con una prueba rota); convertir un hallazgo en comprobación (cabeceras `.sq`); comparar con el código anterior; declarar lo no medido; el diagnóstico de I0010 con tandas alternas. | `I0003/J002/V001`; `I0001/J002/A001`; `I0002/J003/V001`; `I0003/J003/A002`; plan de I0010 | Es lo que detectó o cerró los fallos. | Hecho |

## Misses

- Kind: later-fix
- Observer and evidence: el coordinador, el 2026-12-24, `late-recorded`. Plan de I0010, "Causa".
- Candidate SHA that passed and passing review (verdict quoted): 69b62e7adcac4bf9e3f89237b04a49882cdaf1a7, I0003/J003 V002, "pass"; 191af0cbf10783627fd065711d89470b54e50bdc, I0004/J004 V003, "pass"
- Local checks on that candidate: `./gradlew build` con sello en los dos. Las 24 llamadas en frío en `alm_api37`, de las que 5 sonaron, son de I0003/J003 A002, no del candidato de la guía
- Missed defect (path:line, class, origin): `docs/pruebas-manuales.md`, «En tu móvil», mandaba instalar la compilación de depuración, con la que algún 400 suena en frío; el texto de la guía es introduced en I0004/J004, y el síntoma se veía desde I0003/J003
- Why not caught: se vio el síntoma en I0003/J003 y se anotó como límite, "la causa no está demostrada", sin investigarla, aunque la comparación con el código anterior daba 5 frente a 0 de 24. Ningún criterio de aceptación fijaba un umbral. Todas las mediciones se hicieron con la compilación de depuración y nadie planteó que fuera la causa.
- Attribution: none
- Fix and regression, with status: I0010, variante `release` instalable y guía corregida; 0 de 30 en Android 17. No hay prueba automática.

## Open effect checks

None.

## Methodology usage

- `isswf-misses methodology` sobre I0001 a I0004: en 13 briefs, seleccionados isswf-writing 7, design principles 5, isswf-security 3, execution principles 2 y verification principles 2. Con 0: isswf-interview, researcher, planner, isswf-debug, isswf-tdd, isswf-e2e, isswf-performance, isswf-observability e isswf-handoff. Motivo más repetido: "trigger does not apply". Los de isswf-debug e isswf-performance se descartaron así en los 13.
- `isswf-misses ledger`: `ledger` vacío, porque el fallo de arriba no se había registrado como tal.
- `isswf-misses detect`: no ejecutable después de integrar, `empty-range` en las cuatro.

## Improvement proposals

Copiadas del analista. El coordinador solo añade su decisión.

| Proposal and destination | Evidence and impact, including the `isswf-misses ledger` count that justifies it | Existing source or duplicate check | Structural fix considered first | Effect check | Coordinator decision | Operator decision | Scope: current grant or new grant required |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1. **Proyecto:** un guion que instale `release`, haga 30 llamadas 400 en frío y termine en error si alguna da `PERMITIR` o pasa de 1000 ms. Una fila en «Comprobaciones» de `AGENTS.md` para cambios en el filtrado, los avisos o el arranque. | Ledger 0. **Un solo caso** (I0003/J003 a I0010): no justifica una regla general. Se propone por ser la función principal de la app. | La guía tiene las órdenes a mano en «Tiempo de respuesta», sin umbral. `AGENTS.md` no tiene fila de rendimiento. | Es el guion. No propongo más reglas de diagnóstico: ya existen. | En el siguiente trabajo que toque ese camino, el intento anota la salida: 30 llamadas, 0 `PERMITIR`, máximo por debajo de 1000 ms. Sin otro later-fix de este tipo. | adopt: es la función principal de la app, cuesta unos dos minutos por ejecución y la fase 2 leerá más datos dentro del mismo plazo | accepted 2026-12-25, con el límite en 500 ms en vez de 1000 ("Ok" a la propuesta del director). I0011 | Permiso nuevo |
| 2. **Proyecto:** en la guía del emulador, usar `installRelease` en los casos de llamada, o avisar de que con depuración un 400 puede sonar. Comprobar antes que las órdenes con `adb root` siguen valiendo. | Ledger 0. Un caso; es terminar el arreglo de I0010. | «Tiempo de respuesta» ya lo dice, pero solo para medir. | No hay: es una guía manual. | En `docs/pruebas-manuales.md`, «Preparación de las llamadas» instala `release` o lleva el aviso. | adopt: termina el arreglo de I0010; en I0010 ya se vio que `release` admite `adb root` y `sqlite3` en `alm_api37` | accepted 2026-12-25. I0011 | Permiso nuevo |
| 3. **DRAFT isSWF:** que la guarda de commits y el sello no tengan en cuenta el registro sin seguimiento del intento en curso, o que se cree con valores provisionales válidos. | Ledger 0 (es fricción, no un fallo). 11 intentos con la guarda y 6 con el sello. | Ya lo sugieren los intentos de I0002/J001, I0004/J002 y J003. No pude comprobar el código ni si 1.14.1 lo cambió. | Es un cambio en la guarda y el sello. | En la siguiente iniciativa, ningún A*.md anota rechazo por huecos ni registro apartado. | reject: ya está resuelto en isSWF 1.14.1. El coordinador leyó `isswf-plan-commit-guard-core.mjs` e `isswf-verify.mjs`: los dos dejan aparte el intento en curso sin seguimiento | not applicable: no pasa al autor | Permiso nuevo |
| 4. **DRAFT isSWF:** entregar al revisor un diff sin binarios, con la lista de sus rutas aparte. | Ledger 0. 4 revisiones con fricción y partes sin leer. | Propuesto en V001 de I0001/J001 y en las revisiones de I0004/J003. No pude buscar en isSWF. | Es un cambio en la herramienta que prepara el diff. | El siguiente diff con capturas no tiene bloques binarios y la revisión no anota esa fricción. | adopt: sigue igual en 1.14.1, que prepara el diff con `--binary`. Es un borrador local; no se ha creado ninguna incidencia | accepted 2026-12-25: crear la incidencia en isSWF, sin datos de este proyecto | Permiso nuevo |
| 5. **DRAFT isSWF:** excluir las palabras reservadas al extraer símbolos consumidores. | Ledger 0. 4 revisiones con la lista inservible. | Sugerido en `I0002/J003/V001`. No pude buscar en isSWF. | Es un cambio en la herramienta. | El siguiente fichero de consumidores no contiene `val` ni `class` como símbolos. | adopt: reproducido en 1.14.1 con un diff de Kotlin de ejemplo, que devuelve los símbolos `val` y `class`. Es un borrador local; no se ha creado ninguna incidencia | accepted 2026-12-25: crear la incidencia en isSWF, sin datos de este proyecto | Permiso nuevo |

- Actual tracker issue created or updated: sí, el 2026-12-25, tras aceptarlas el autor: [isSWF #117](https://github.com/iseoane/isSWF/issues/117) (propuesta 4) y [isSWF #116](https://github.com/iseoane/isSWF/issues/116) (propuesta 5). Las propuestas 1 y 2 se hicieron en I0011.
- Policy, `AGENTS.md`, or skill edited: no.

## Session-close safety

- Active work left untouched: no aplica; no hay trabajos activos.
- Pinned briefs and inputs left unchanged: yes.
- Last known states and evidence; unknown states remain unknown: I0005/J001 espera las dos semanas de uso del autor; I0006 a I0009, sin empezar.

## Limits and next action

- Sizing misses, según el analista: I0004/J004 (M), por dos rondas de corrección; I0001/J001 (M), I0004/J002 (M) e I0004/J003 (S), por partes sin inspeccionar. No propone cambiar las tallas.
- Missing or inaccessible evidence: los registros en bruto de los emuladores no se conservan en el repositorio. El analista solo podía leer ficheros: no comprobó con Git los SHA, los pull requests, la CI ni las horas, y no abrió capturas. Se le denegó leer `docs/durable-work.md` de isSWF. Tomó algunas cifras de sus notas, hechas tras leer las fuentes.
- Analysis failure, if any: None.
- Delivery impact: retrospective pending does not block an otherwise verified delivery.
- Proposed next action and whether it needs a new grant: el autor decide sobre las propuestas 1, 2, 4 y 5; todas necesitan un permiso nuevo.
