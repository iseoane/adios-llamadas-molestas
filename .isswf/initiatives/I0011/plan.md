# I0011: Fase 1: comprobar que los 400 no suenan

Type: maintenance

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md). Origen: propuestas 1 y 2 de la [retrospectiva de la fase 1](../../retrospectives/fase-1.md).

Resultado: una orden dice en unos minutos si algún 400 suena por llegar tarde, y la guía del emulador prueba las llamadas con la versión que se usa a diario.

## Decisions

- 2026-12-25: Inicio. El director propuso al autor: "1. Una prueba automática de 30 llamadas 400 que falle si alguna suena o tarda más de 1 segundo. 2. Usar la versión final también en las pruebas de llamada con emulador de la guía. 3. Abrir dos issues en isSWF […] Recomiendo las tres. En la primera pondría el límite en 500 ms, que es el plazo real de la app, en vez de 1 segundo. […] Autorizo hacerlo e integrarlo en main con la CI en verde." El autor respondió: "Ok". Las incidencias se crean aparte, sin datos de este proyecto.
- 2026-12-25: La prueba es un guion que se lanza a mano con un emulador en marcha (coordinador). No entra en `./gradlew build` ni en la CI: necesita un emulador y mide tiempos, que dependen de la carga del equipo.
- 2026-12-25: Hallazgo (coordinador). La versión `release` también puede dejar sonar un 400: 4 de 60 en Android 17 con el equipo muy cargado y 1 de 30 en Android 10, sin la carga anotada. Se corrige así lo que decía I0010. Cambiar la app queda fuera de esta iniciativa y se pregunta al autor.
- Operator 2026-12-25: retrospective skipped at close.

## J001

- Status: completed
- Size: S: un guion y los documentos que lo citan; una sola revisión.
- Objective: Una orden instala la versión de uso diario en el emulador, hace 30 llamadas 400 con la app parada y falla si alguna suena o tarda 500 ms o más.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El guion hace por defecto 30 llamadas desde `400123456`, con el proceso parado antes de cada una y los avisos activos, sobre la variante `release` recién instalada.
- Termina con error si alguna llamada suena, si alguna respuesta tarda 500 ms o más o si falta la respuesta de alguna llamada, y dice cuál de las tres cosas ha pasado.
- Solo funciona con un emulador: con un móvil conectado se niega antes de instalar o cambiar nada.
- Se demuestra que pasa con la versión `release` en Android 17 y en Android 10, y que falla cuando una llamada suena.
- En la guía, los casos de llamada del emulador se preparan con `installRelease`, y se ha comprobado que las órdenes con `adb root` y `sqlite3` siguen valiendo con esa versión.
- `AGENTS.md` pide ejecutar el guion cuando cambian el filtrado, los avisos o el arranque de la app, y `CLAUDE.md` recoge la orden.

### Evidence

- V003 pass sobre b5d5588; PR #8 integrado en `main` (9f87f40) con la CI en verde sobre 9170f3e (run 51698864320); cierre comprobado en este equipo ([close-verification.json](close-verification.json)). Con el guion final, 0 de 30 llamadas sonaron en Android 17 y 0 de 30 en Android 10.
- merge risk: low (V003). El guion no está en la CI y su resultado depende de la carga del equipo.
