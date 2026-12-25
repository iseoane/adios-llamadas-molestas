# I0012: Fase 1: frenar los 400 sin esperar a la base

Type: bug

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md). Origen: hallazgo de [I0011](../I0011/plan.md).

Resultado: el autor empieza las dos semanas de uso con una app que frena los 400 también cuando el móvil está ocupado.

## Decisions

- 2026-12-25: Inicio. El director propuso al autor: "1. Sí, arréglalo con el fichero. Acepto que con la base estropeada un 400 se silencie. Pruébalo también con el ordenador muy cargado, en Android 17 y 10. / 2. Sin retrospectiva. / Autorizo integrarlo en main con la CI en verde." También le avisó de que el ajuste queda en dos sitios, de que esto no resuelve la fase 2 y de que la prueba a favor era limitada. El autor respondió: "Ok".
- 2026-12-25: Diseño (coordinador). La base sigue mandando y el fichero es una copia del modo. El filtro lee la copia; si falta o no se entiende, lee la base y rellena la copia. Al guardar, primero se borra la copia, después se guarda en la base y al final se escribe la copia, para que un corte a mitad no deje un modo antiguo. La copia se revisa además al abrir la app.
- 2026-12-25: Medida (coordinador), fijada antes de medir. En Android 17 y en Android 10, con la misma carga creada en el equipo, se alternan la versión actual de `main` y la nueva, 60 llamadas de cada una. Si con la nueva suena alguna, no se integra y se pregunta al autor. Una respuesta de entre 500 y 1000 ms que silencia la llamada se anota, pero no es una llamada que sonó: el filtro también espera a la agenda.
- 2026-12-25: Primera medida (coordinador), candidato 602e5f6, sin revisar todavía. Con seis bucles de procesador (carga de 10 a 17), en Android 17 sonaron 2 de 60 con la versión de `main` y 1 de 60 con la nueva: no cumple el criterio. Una versión instrumentada, con diez bucles, midió que leer la copia tarda unos pocos milisegundos, pero que su hilo puede esperar hasta 370 ms a arrancar, y el plazo se gasta ahí. Se corrige en el brief r2: el filtro lee la copia en el hilo que ya está decidiendo, y el plazo queda para la agenda y para la base cuando no hay copia. El criterio de la medida no cambia y se repite entera.
- 2026-12-25: Medida final (coordinador), candidato 7c1003f. Con el ordenador muy cargado, 0 de 180 en Android 17 (466 ms) y 0 de 120 en Android 10 (352 ms): cumple el criterio. Como `main` tampoco falló en esas tandas, se añadió una carga dentro del emulador: `main` 4 de 60 y 1 de 60, la nueva 0 de 60 y 0 de 60. En Android 17, tardaron 500 ms o más 16 de 60 respuestas con `main` (5 y 11 por tanda) y 23 de 60 con la nueva (9 y 14). En esa carga añadida una respuesta tardó 1150 ms en Android 17, sin sonar: es un límite conocido que se cuenta al autor.
- 2026-12-25: Consecuencia (V001, F1). La especificación ya dice que, si la agenda no contesta a tiempo, se tratan solo los 400. Al conocerse ahora el modo, un 400 guardado en la agenda puede silenciarse o colgarse con el móvil muy ocupado, cuando antes solía sonar. Se documenta y se cuenta al autor al cerrar.
- Operator 2026-12-25: retrospective skipped at close. El autor respondió "Ok" a la propuesta del director "2. Sin retrospectiva."
- 2026-12-25: Preguntas al cerrar (coordinador). 1. ¿Se anota como tarea futura que la fase 2 lea los números silenciados sin esperar a la base? 2. ¿Vale que un 400 guardado en la agenda se trate como publicidad, y se guarde en el historial, si la agenda no contesta a tiempo? `CLAUDE.md` dice "Nunca se registran las llamadas de contactos"; la especificación ya preveía el caso, y ahora se da más. La alternativa es que esos 400 suenen, y entonces volverían a sonar 400 con el móvil ocupado.
- 2026-12-25: Respuesta. El director propuso al autor: "1. Sí, anótalo. / 2. Sí, anota la excepción en CLAUDE.md y ajusta los dos textos de la app. / 3. Borra las ramas y carpetas de trabajo de I0011 e I0012. / Autorizo integrarlo en main con la CI en verde." El autor respondió: "Ok". Los textos y las notas van en un cambio aparte, con su propio pull request.

## Proposals

- Accepted 2026-12-25 by the operator as a future action: "Ok" (a la propuesta del director "1. Sí, anótalo."): la fase 2 leerá de la base los números silenciados con el mismo plazo de 500 ms y puede tener el mismo fallo. Se anota en `docs/04-fase2-especificacion.md`.

## J001

- Status: completed
- Size: M: un riesgo acotado, el de los tiempos y el dato en dos sitios, con cambios en `shared`, `androidApp` y la especificación.
- Objective: El modo elegido para los 400 se conoce a tiempo aunque la base tarde o falle.
- Depends on: None
- Brief: [brief-r2.md](jobs/J001/brief-r2.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Con la copia guardada, el filtro decide con el modo elegido sin abrir ni esperar a la base, también si la base falla o no responde.
- Si la copia falta o no se entiende, el modo sale de la base, no de un valor supuesto, y la copia se rellena. Quien actualiza con «Colgarlas» o «Solo avisarme» conserva su modo desde la primera llamada.
- Un cambio de modo vale desde la llamada siguiente. Ningún fallo al guardar, ni un corte a mitad, deja en la copia un modo distinto del de la base.
- Sin carga añadida, `herramientas/probar-llamadas-400.sh` pasa en Android 17 y en Android 10.
- Con el equipo muy cargado, en Android 17 y en Android 10, no suena ninguna de al menos 60 llamadas y todas se responden en menos de 1000 ms, medido en tandas alternas con la versión actual de `main`.
- La especificación, la guía de pruebas y el `README.md` dicen lo que hace la app ahora, también con la base estropeada, y la guía explica cómo cambiar el modo en las pruebas con `sqlite3`.

### Evidence

- V003 pass sobre ef57b69; PR #9 integrado en `main` (d8d9acc) con la CI en verde sobre c55ee13 (run 51765210623); cierre comprobado en este equipo ([close-verification.json](close-verification.json)).
- Medidas en A001, sobre 7c1003f, con el mismo código de la app: con el ordenador muy cargado, 0 de 180 llamadas sonaron en Android 17 (466 ms) y 0 de 120 en Android 10 (352 ms). Con el procesador del emulador ocupado, 0 de 60 en cada uno, frente a 4 y 1 de 60 con la versión anterior.
- merge risk: low (V003). Límites: sin medir en un móvil real; con el procesador del emulador ocupado, una respuesta tardó 1150 ms.
