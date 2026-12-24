# I0003: Fase 1: filtrar llamadas

Type: enhancement

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md), [pantallas](../../../docs/03-pantallas-fase1.md) y [lienzo](../../../docs/lienzo/README.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

Resultado: la app silencia, cuelga o avisa de una llamada 400 simulada y muestra la notificación, aunque todavía no tenga sus pantallas.

Empieza cuando [I0002](../I0002/plan.md) esté cerrada.

## Decisions

- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 1 pasa a cuatro iniciativas, cada una con un resultado que se puede probar e integrar por separado.
- 2026-12-24: Inicio. El autor escribió: "ok!, tienes autorizadas todas las iniciativas de la fase 1!". Inicia I0001, I0002, I0003 e I0004, en ese orden, y cubre integrarlas en `main` con la CI en verde.
- 2026-12-24: Orden (coordinador). La prueba técnica de estados deja de ser el último hito y pasa a J001, antes del filtrado y de las pantallas, porque decide permisos, datos y textos de los dos.
- 2026-12-24: Contactos. Según la documentación de Android, sin `READ_CONTACTS` el sistema no entrega a la app las llamadas de los contactos. El coordinador recomendó no pedir el permiso. El autor preguntó cómo se sabría entonces si la llamada es de un contacto y, tras la explicación, respondió: "si lo hace ya android lo de los contactos de la agenda entonces me parece bien tu propuesta!". J001 lo comprueba en el emulador; si no se cumple, se vuelve a pedir el permiso, como en la especificación original.
- 2026-12-24: Aprobación previa. El autor escribió: "Si a las 4 y esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado que es repo nuevo". El coordinador toma las decisiones abiertas de la fase 1 con la opción que recomienda y las anota aquí. No cubre gasto, publicar versiones ni salir de la fase 1.
- 2026-12-24: Textos de la notificación. El autor respondió "Sí" a la propuesta. Colgar: "Llamada de publicidad colgada" y "400 123 456 · La app colgó por ti". Avisar: "Llamada de publicidad" y "400 123 456 · Puedes no cogerla", mientras suena. Los dos con el botón "Ver llamada".
- 2026-12-24: "Avisarme también de ellos". El autor respondió "Sí": apagado por defecto; al activarlo, la llamada de un número que no está en la agenda suena con normalidad y muestra "Número desconocido" y "612 345 678 · No está en tus contactos".
- 2026-12-24: Contactos, tras medir J001. En Android 10 las llamadas de los contactos sí llegan a la app sin permiso (10 de 10); en Android 17 no (0 de 5). Se aplica lo que el autor ya aceptó para este caso: la app pide `READ_CONTACTS` y solo comprueba si el número está en la agenda. Lo pide en todas las versiones, porque Android 11 a 16 no se han medido.
- 2026-12-24: Sin permiso de contactos (coordinador, con la aprobación previa). La app filtra, registra y avisa solo de los 400: no puede saber si otro número es de un contacto, y el proyecto prohíbe registrar contactos. Ajustes lo explica.
- 2026-12-24: Android 10 (coordinador, con la aprobación previa). Silenciar funciona igual que en las demás versiones: J001 lo midió. Desaparece el caso especial de la especificación y de Ajustes.
- 2026-12-24: Tiempo de timbre y resultado (coordinador, con la aprobación previa). Se miden con un receptor `PHONE_STATE` del manifiesto (10 de 10 en las dos versiones), no con la escucha registrada desde el servicio, que en Android 17 se congela. Usa `READ_PHONE_STATE`, opcional y pedido en la bienvenida. `READ_CALL_LOG` sigue sin usarse. El timbre empieza cuando llega `RINGING`; en Android 17 el valor es aproximado (J004 midió hasta 2,6 s de más, sin que sea un máximo) y la pantalla no debe presentarlo como exacto.
- 2026-12-24: Número oculto (coordinador, con la aprobación previa). Si llega un número nulo, la llamada suena y no se registra ni se avisa. Mantiene la decisión del autor de dejarlo fuera de la fase 1.
- 2026-12-24: División de J002 (coordinador). La medición del timbre y del resultado pasa a J004: necesita guardar estado entre procesos y se revisa mejor aparte.
- 2026-12-24: Documentos (coordinador). J002 actualiza la especificación, el diseño general, las pantallas y el README del lienzo con estas decisiones.
- Operator 2026-12-24: retrospective accepted. Registro: `.isswf/retrospectives/fase-1.md`. Al cierre se había propuesto sin respuesta.

## J001

- Status: completed
- Size: M: el resultado es incierto y exige medir en dos versiones de Android.
- Objective: Saber, con mediciones en el emulador, qué puede observar la app de cada llamada y con qué permisos.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- `docs/notas-estados-llamada.md` dice si el proceso vive hasta el final de la llamada y si `timbre_ms` y `resultado` son fiables, en Android 10 y en la última versión.
- Las notas confirman o desmienten que, sin `READ_CONTACTS`, una llamada de un contacto suena y no llega a la app, en las dos versiones.
- Las notas dicen si `setSilenceCall` silencia en Android 10 y confirman qué ocurre con un número oculto.
- Cada conclusión lleva los pasos para repetirla y lo que el emulador no permite demostrar.
- El código de prueba no queda en la app; el autor recibe las decisiones abiertas con una recomendación.

### Evidence

- V002 pass tras corregir F1 a F7; sello de ./gradlew build en la punta de la rama; merge risk: medium (V002)
- merge risk: medium (V002)

## J002

- Status: completed
- Size: M: une reglas, base de datos y sistema con un límite de tiempo estricto.
- Objective: La app aplica a cada llamada 400 el modo elegido y registra las llamadas de desconocidos.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Una llamada simulada desde un 400 se silencia, se rechaza o suena según el modo, con la respuesta de la especificación.
- Un móvil desconocido suena con normalidad y se registra con categoría `NINGUNA`.
- Una llamada de un contacto suena con normalidad y no se registra, con el permiso `READ_CONTACTS` concedido. Sin él, solo se tratan y registran los 400.
- La especificación, el diseño general, las pantallas y el README dicen lo mismo que las decisiones de este plan.
- `respondToCall` se llama una sola vez y en menos de 1 segundo, también si falla la base de datos; ante un fallo, la llamada suena.
- El evento se guarda después de responder y sin bloquear la respuesta.
- El evento guarda `SILENCIADA`, `RECHAZADA` o `DESCONOCIDO` y `timbre_ms` nulo; J004 los completa.
- Los ficheros `.sq` llevan la cabecera SPDX y `comprobarCabeceras` falla si falta (F1 de la revisión V001 de I0002/J003).

### Evidence

- V002 pass; ./gradlew build con sello; emuladores Android 10 y 17 en todos los modos; contacto del perfil de trabajo 3 de 3 sin registrar
- merge risk: medium (V002)

## J003

- Status: completed
- Size: S: una notificación sobre un flujo ya resuelto.
- Objective: El usuario recibe un aviso claro de lo que hizo la app con cada llamada de publicidad.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Cada modo muestra su notificación, con el número formateado y los textos aprobados, en el canal "Llamadas comerciales".
- Sin permiso de notificaciones, la app sigue filtrando y registrando.
- "Avisarme también de ellos" cambia los avisos de desconocidos según la decisión del autor.
- Al tocarla se abre la app; el detalle de la llamada llega en I0004.

### Evidence

- V002 pass; ./gradlew build con sello; avisos comprobados en Android 10 y 17 con capturas
- merge risk: medium (V002)

## J004

- Status: completed
- Size: S: una máquina de estados pequeña sobre un receptor ya medido.
- Objective: El historial sabe si cada llamada se contestó y cuánto sonó, sin asignar nunca el dato de otra llamada.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- `timbre_ms` y `resultado` se completan con el receptor `PHONE_STATE`, en Android 10 y 17, también si el proceso muere mientras suena.
- Un estado de otra llamada, incluida la de un contacto, nunca cambia un evento guardado.
- Sin `READ_PHONE_STATE`, la app filtra, registra y avisa igual, con `timbre_ms` nulo.
- Si la respuesta al sistema falla, la llamada se guarda como una que sonó, igual que dice el aviso (F4 de la revisión V001 de J003).

### Evidence

- V002 pass sobre 1c9bda9; PR #5 integrado en `main` (bd0246b) con la CI en verde sobre dd925ad (run 51628516478); cierre comprobado en este equipo ([close-verification.json](close-verification.json)).
- merge risk: medium (V002). Sin probar en un móvil real ni en Android 11 a 16; dos llamadas sonando a la vez no se han podido reproducir en el emulador (F4 de V001).
