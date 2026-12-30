# I0015: Fase 3: la app se conecta al servidor

Type: enhancement

Integration: initiative-branch

Especificación: [fase 3](../../../docs/05-fase3-especificacion.md), hito 4, y [contrato](../../../contrato/README.md). La base es `fase-3`, nunca `main`.

Resultado: la app envía, corrige y borra lo compartido y baja la lista contra el servidor del ordenador, y otro agente ha revisado lo que se integró sin revisión independiente.

Las demás partes de la fase 3 van en iniciativas propias, cada una con su inicio: avisos y pantallas (hito 5), silencio automático (6), web y privacidad (7) y puesta en marcha (8).

## Decisions

- 2026-12-29: Origen (coordinador). Los hitos 0 a 3 se integraron en `fase-3` con los PR #22 a #25, fuera de iniciativa, y las revisiones de seguridad las hizo quien escribió el código. El autor escribió: "Me mosquea que hablas de hitos y no de jobs..". El coordinador propuso volver a los jobs y revisar lo integrado, y preguntó: "¿Abro I0015 así, o prefieres seguir con hitos?". El autor activó el coordinador y escribió: "te estas encargando tu verdad??". Vale para preparar este plan; el inicio está pendiente.
- 2026-12-29: Reparto (coordinador). Una iniciativa por parte de la fase, y no una sola, porque el autor pidió iniciativas más pequeñas el 2026-12-24 (I0009, «División»).

- 2026-12-29: Inicio. El coordinador enseñó este plan y preguntó: "¿Doy por iniciada la I0015?" y "¿Te parece bien el gasto?", con unas 6 ejecuciones de agentes previstas y 18 como tope. El autor respondió: "Si. Abre iniciativa y atacala". Vale para los tres trabajos: se hacen seguidos y se integran en `fase-3` con la CI en verde, nunca en `main`.
- 2026-12-29: J001 (coordinador). V001 aprueba lo integrado, con nueve hallazgos y ninguno que bloquee. F1 a F7 se corrigen en J001. F8 y F9 tocan `shared` y pasan a J002, para que dos trabajos no escriban los mismos ficheros. Sobre las preguntas del revisor: un 400 con conversación larga se comparte, como dice la tabla que aprobó el autor; quitar una respuesta no gasta el límite diario; y retirar una marca cuando ya no se puede enviar borra la llamada del servidor, porque la especificación permite borrar siempre. El autor puede cambiar las tres.
- 2026-12-29: Orden (coordinador). J002 ya no espera a J001: lo que cambia el contrato se conoce y va en su encargo.
- 2026-12-29: Memoria (coordinador). El equipo se quedó sin memoria con dos agentes a la vez y el sistema los paró; no se perdió trabajo. Desde entonces van de uno en uno, y A001 de J002 y la revisión V002 de J001 se lanzaron una segunda vez.
- 2026-12-29: J001 (coordinador). V002 aprueba las correcciones. F10, tres frases antiguas de `docs/01-diseno-general.md`, pasa a J003.
- 2026-12-29: J002 (coordinador). Respuestas a las tres dudas de A001. Con compartir apagado también se mira la agenda de lo ya enviado: la especificación pide borrarlo si pasa a contactos, y se corrige tras la revisión. Mirar la agenda al empezar cada pasada vale como «justo antes de enviar»: una pasada dura poco y la siguiente borra lo que haya cambiado. `contrato/README.md` dirá que un código fuera de su tabla cuenta como falta de respuesta.
- 2026-12-29: J002 (coordinador). V001 no aprueba: compartir podía quedar encendido si se apagaba durante una pasada (F1). A002 corrige F1 a F5 y F7; F6 queda como `not-material`.
- 2026-12-29: J002 (coordinador). V002 aprueba la corrección. J003 tiene que usar un solo `Sincronizador` en todo el proceso: sus cerrojos no protegen entre dos.
- 2026-12-29: Para la iniciativa de pantallas (coordinador). Falta poder saber si queda un borrado pendiente, que la especificación pide decir. Y `activar` puede contestar que hace falta código si se pidió borrar mientras esperaba: la pantalla no debe pedirlo entonces.
- 2026-12-29: Memoria (coordinador). El sistema paró también la primera ejecución de A001 de J003, con otra sesión del autor trabajando en el mismo equipo. No se perdió trabajo. Se retoma sin procesos residentes de Gradle.
- 2026-12-30: J003 (coordinador). La segunda ejecución de A001 se quedó sin tiempo con el código ya confirmado; el coordinador terminó su registro. Repetido por el coordinador: el recorrido pasa en Android 10 y 17 en d46fc231febdc3dbc006bfa3bb9c93c46efd0b55, e `isswf-verify --tier job` pasa en c9c5f1040f613e36db2a1ad7d84b8b564ef04532.
- 2026-12-30: J003, llamadas 400 (coordinador). Con el equipo cargado, algunas respuestas pasan de 500 ms también en la versión anterior a J003: 4 de 120 en ella y 3 de 120 en la nueva, alternadas en el mismo emulador, con medianas de 109 y 91 ms. No sonó ninguna. Se da por cumplido que J003 no las retrasa. La nueva se midió en 1e46fec0580daedfdcb24284c13600cafd14c378, que solo difiere del candidato en una línea sobre registros.
- 2026-12-30: Android 10 (coordinador). En el emulador, al actualizar desde una versión sin `INTERNET`, la app no puede conectarse hasta reiniciar el móvil. Sigue filtrando. Se comprobará en un móvil real antes de abrir la fase 3 y, si pasa, la pantalla de compartir tendrá que decirlo.
- 2026-12-30: J003 (coordinador). V001 no aprueba: una petición de borrar podía esperar horas detrás de un reintento (F1). A002 corrige F1 a F5; los reintentos tendrán su propia tarea, para que lo que pide la persona salga en cuanto haya red. F6 y F7 quedan como `not-material`.
- 2026-12-30: J003 (coordinador). V002 aprueba la corrección. F8 y F9 quedan como `not-material`. Sin probar por nadie: un servidor HTTPS real, un móvil real y los reintentos con las esperas de verdad; se mirarán al poner en marcha el servidor.
- 2026-12-30: Seguridad (coordinador). La revisión del cambio completo con la skill `security-audit` no encuentra fallos; está en un comentario del PR #26. La hizo el coordinador, que no escribió el código del cambio salvo el borrador del que partió J002.
- 2026-12-30: Pendiente para el siguiente trabajo que toque `envio/` (coordinador). Comprobar con una prueba que una respuesta con listas anidadas miles de veces, que solo mandaría un servidor en malas manos, no tumba el proceso que filtra las llamadas: `ConexionHttp` y `TareasEnvio` recogen `Exception`, no `Error`. Sin comprobar; gravedad baja, porque hoy no hay servidor.
- Operator 2026-12-30: retrospective accepted. Registro: `.isswf/retrospectives/fase-3-i0015.md`. El autor respondió "Ok"; también autorizó con eso borrar las dos carpetas y ramas de trabajo de esta iniciativa, y ya están borradas.

## Before the start

- 2026-12-29 asked: ¿Doy por iniciada la I0015, con los tres trabajos seguidos e integrados en `fase-3`? Answer: "Si. Abre iniciativa y atacala"
- 2026-12-29 asked: ¿Te parece bien el gasto, unas 6 ejecuciones de agentes y 18 como tope? Answer: "Si. Abre iniciativa y atacala"
- 2026-12-29 assumed: el borrador de la rama local `feat/fase3-h4-conexion` es el punto de partida de J002. Compila, pero no está probado ni revisado.
- 2026-12-29 assumed: la revisión de J001 empieza por el servidor y los datos que se envían, y sus correcciones van en el mismo trabajo.
- 2026-12-29 assumed: todo se prueba en el emulador, con el servidor en el ordenador y números de ejemplo. Nada en el móvil del autor ni en Cloudflare.

## J001

- Status: completed
- Size: M: cuatro pull requests ya integrados, casi todo servidor, con sus pruebas; se comprueba sin emulador.
- Objective: Un agente que no lo escribió revisa lo integrado en los hitos 0 a 3 y se corrige lo que encuentre.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- La revisión cubre todos los cambios de `b34c6fb` a `10cd198`, frente a la especificación, el contrato y el modelo de amenazas.
- Ningún fallo que bloquee queda abierto; los demás se corrigen o se anotan con su motivo.
- Cada fallo corregido tiene una prueba que antes fallaba.

### Evidence

- V002 pass; isswf-verify --tier job en verde; 166 pruebas del servidor en verde en d47c39b
- merge risk: medium (V002)

## J002

- Status: completed
- Size: M: migración, envío y lista en `shared`; se comprueba con pruebas, sin emulador.
- Objective: `shared` guarda lo necesario y sabe enviar, corregir, borrar, renovar y bajar la lista, con la conexión simulada.
- Depends on: None
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Las bases de las versiones 1, 2 y 3 se actualizan sin perder historial, respuestas, silenciados ni ajustes.
- Sin permiso no se envía ninguna llamada, y sin poder comprobar la agenda tampoco; las bajas sí salen.
- Repetir un envío cuya respuesta se perdió no crea llamadas nuevas ni cambia ningún recuento.
- Borrar lo compartido sin conexión queda pendiente y se completa después.
- Una lista con un dato no válido se descarta entera y se conserva la anterior.
- El secreto no aparece en registros ni en mensajes de error.

### Evidence

- V002 pass; isswf-verify --tier job en verde; 352 pruebas de shared en verde en 31e2472
- merge risk: medium (V002)

## J003

- Status: completed
- Size: M: conexión, tarea en segundo plano y permisos de Android; necesita emulador y servidor local.
- Objective: La app se conecta de verdad al servidor del ordenador, en segundo plano, y solo por HTTPS fuera de la versión de depuración.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- En el emulador, contra el servidor local: compartir, corregir, bajar la lista, quedarse sin conexión y borrar.
- Sin dirección del servidor al compilar, la app no se conecta.
- Entra `INTERNET`; `comprobarPermisos` sigue prohibiendo los demás, y los que añade WorkManager quedan anotados.
- La versión publicable rechaza HTTP.
- Las llamadas 400 de prueba siguen respondiéndose en menos de 500 ms.
- `docs/notas-tiendas.md` recoge el resultado de `app-store-compliance`, y `docs/threat-model.md` está al día.
- `docs/01-diseno-general.md` deja de contradecir la especificación: «Alguien que conozco» nunca se comparte, la fase 3 no lleva consultas durante la llamada ni Play Integrity, y los umbrales están en el repositorio (J001/V002, F10).

### Evidence

- V002 pass sobre 660f4d72d925ca79401a3baeceafd257ada49c67; isswf-verify --tier job en verde
- PR #26 integrado en `fase-3` (ae501587a9bc77d52b62daab90d80efdfa3e7cee) con la CI en verde en cd5c395b06306fe366a4fcea99156b5752e62404
- `herramientas/probar-compartir.sh` pasa en Android 17 sobre 660f4d7 y en Android 10 sobre d3c66f4; entre los dos solo cambia un registro
- Llamadas 400: el criterio de 500 ms no se cumple siempre en el emulador (3 de 120 lo pasan), pero tampoco antes de J003 (4 de 120); ver «J003, llamadas 400» en Decisions
- merge risk: medium (V002)
