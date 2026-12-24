# I0010: Fase 1: que un 400 no suene por llegar tarde

Type: bug

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

Resultado: el autor empieza las dos semanas de uso con una versión que responde a tiempo.

## Decisions

- 2026-12-24: Inicio. Pregunta al autor: "Te recomiendo investigar lo del 400 que suena antes de empezar las dos semanas, para no arrastrar ese fallo. ¿Lo encargo? El coordinador también ofrece una retrospectiva corta de las cuatro iniciativas." Respondió: "Si y una vez arreglado todo la retro". Cubre investigar el fallo, arreglarlo, integrarlo en `main` con la CI en verde y hacer después la retrospectiva.
- 2026-12-24: Causa (coordinador, medida en `alm_api37` con una copia instrumentada). Con el proceso en frío, preparar y abrir la base para leer el modo agota a veces el plazo de 500 ms, y entonces la llamada suena. En las llamadas que sonaron, el modo no llegó hasta 640 a 1372 ms después de la llamada, mientras que la agenda llegó casi siempre a tiempo. Pasa con la compilación de depuración, que Android no optimiza: en tandas alternadas sonaron 7 de 22. Con la misma lógica compilada como no depurable, 0 de 39, con 400 ms como máximo.
- 2026-12-24: Arreglo (coordinador). Para usar la app a diario se instala la variante `release`, firmada con la clave de depuración del propio equipo: no hay claves en el repositorio, no se publica nada y se instala encima de la de depuración sin perder el historial. El filtrado no cambia.
- 2026-12-24: Alternativas descartadas (coordinador). Adelantar la lectura al arrancar el proceso no ayuda: también sonó 1 de 6. Guardar una copia del modo en un fichero pequeño sí ayuda (0 de 24 con la compilación de depuración), pero duplica el dato, cambia lo que la especificación dice de una base que falla y no sirve para la fase 2, que también leerá de la base los números silenciados. Se retoma si en el móvil del autor alguna respuesta se acerca al plazo.

## J001

- Status: in-progress
- Size: S: un ajuste de compilación y los documentos que dicen cómo instalar la app.
- Objective: La versión que se instala en el móvil responde a los 400 antes de que venza el plazo.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: Integrar en la rama de la iniciativa y abrir el pull request.

### Acceptance

- `./gradlew :androidApp:installRelease` instala una versión no depurable, sin claves en el repositorio, también encima de la de depuración y sin perder las llamadas guardadas.
- Con esa versión, el proceso en frío, los avisos activos y un 400 cada 4 segundos, ninguna de al menos 24 llamadas suena en el emulador de Android 17, y todas se responden en menos de 1 segundo.
- En Android 10 se comprueba lo mismo con al menos 10 llamadas.
- La guía de pruebas, el `README.md` y `CLAUDE.md` dicen qué versión instalar en cada caso y por qué, y la guía cuenta la causa medida y sus límites.

### Evidence

- None.
