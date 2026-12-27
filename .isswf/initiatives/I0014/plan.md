# I0014: Mejoras de la retrospectiva de la fase 2

Type: maintenance

Integration: initiative-branch

Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md). Origen: propuestas 1 y 2 y hallazgo 12 de la [retrospectiva de la fase 2](../../retrospectives/fase-2.md).

Resultado: las pruebas de pantalla se lanzan con una orden que siempre acaba, los textos de la app mandan desde un solo sitio y los guiones llevan la cabecera de licencia comprobada.

## Decisions

- 2026-12-27: Inicio. El coordinador propuso cinco mejoras, y ampliar a los guiones la comprobación de la cabecera de licencia. Preguntó: "¿Apruebas las mejoras? Puedes decir «todas», incluida la de las licencias, o darme los números." El autor respondió: "Apruebo las mejoras, probar no porque no estoy delante del ordenador". Vale como inicio de esta iniciativa. Se integra en `fase-2` con la CI en verde, nunca en `main`.
- 2026-12-27: Reparto (coordinador). Las propuestas 1 y 2 y la cabecera son J001 y J002. La 3 y la 5 no necesitan código: se anotan en `.isswf/project-setup.md`, «Acuerdos para los próximos trabajos», y la 5 también en I0013/J002. La 4 es la incidencia [isSWF #132](https://github.com/iseoane/isSWF/issues/132).
- 2026-12-27: Qué manda en los textos (propuesta 2, aprobada por el autor). `strings.xml` tiene el texto exacto y `docs/03-pantallas-fase1.md` dice qué lleva cada pantalla y cuándo. El lienzo queda como histórico.
- Operator 2026-12-27: retrospective skipped at close. "Retro fuera".

## J001

- Status: completed
- Size: S: una tarea de Gradle, un guion pequeño y las frases de los documentos que dicen qué manda.
- Objective: Lo que manda en los textos se dice una vez, una orden encuentra en los documentos los textos retirados y los guiones llevan la cabecera de licencia comprobada.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Solo un documento dice qué manda en los textos: `strings.xml` y `docs/03-pantallas-fase1.md`. Los demás lo enlazan, y el lienzo se presenta como histórico.
- Nada que solo estuviera en el lienzo y siga vigente se pierde: está en `docs/03-pantallas-fase1.md` o en la especificación.
- Una orden compara `strings.xml` con una versión anterior y dice en qué fichero y línea de los documentos sigue un texto retirado. Con el cambio de I0009/J008 encuentra el botón antiguo de `docs/01-diseno-general.md`.
- `comprobarCabeceras` falla si a un `.sh` o `.py` con seguimiento le falta la cabecera, y admite que la primera línea sea la del intérprete.
- `AGENTS.md` y `CLAUDE.md` recogen las órdenes.

### Evidence

- V002 pass sobre 2283801a3f8d4d5a1555e355923f834108afc648; el buscador encuentra el caso histórico de docs/01 y comprobarCabeceras falla sin cabecera en .sh, .py y .kt. merge risk: medium (V002), por el cambio en build.gradle.kts.
- merge risk: medium (V002)

## J002

- Status: completed
- Size: S: un guion y los documentos que lo citan; se prueba en dos emuladores.
- Objective: Una orden arranca el emulador, ejecuta las pruebas de pantalla y acaba siempre, con error si alguna falla o no se ha podido medir.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El guion compila, arranca el emulador que se le pide, deja la app limpia con sus permisos, ejecuta las pruebas y para lo que él arrancó.
- Sale con error si falla una prueba, si no se ejecuta ninguna o si no se ha podido medir, y distingue los tres casos.
- Todas las esperas tienen límite. Si el emulador se cierra al arrancar, lo repite.
- No usa nunca un móvil conectado ni un emulador que ya estuviera en marcha.
- Se demuestra que la tanda completa pasa en Android 10 y en Android 17, y que una prueba que falla da error.
- `AGENTS.md`, `CLAUDE.md` y `docs/pruebas-manuales.md` recogen la orden.

### Evidence

- V002 pass; PR 19 integrado en `fase-2` con la CI en verde (run 52163037360); 180 de 180 pruebas de pantalla en Android 10 y 17 antes de las últimas correcciones y una clase en cada uno después; cada código de salida, provocado a propósito
- merge risk: low (V002)
