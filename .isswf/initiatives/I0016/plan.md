# I0016: Fase 3: avisos de otras personas y pantallas de compartir

Type: enhancement

Integration: initiative-branch

Especificación: [fase 3](../../../docs/05-fase3-especificacion.md), hito 5, y [principios de las pantallas](../../../docs/03-pantallas-fase1.md). La base es `fase-3`, nunca `main`.

Resultado: la app avisa de los números que marcaron otras personas, y cada persona decide en sus pantallas si comparte, si recibe avisos y si borra lo compartido.

No entra el silencio automático (hito 6), la web con la política de privacidad (7) ni la puesta en marcha (8).

## Decisions

- 2026-12-30: Origen. Al cerrar I0015 el coordinador preguntó: "¿Preparo la siguiente iniciativa, avisos y pantallas de compartir? Te enseñaría antes el plan y el gasto, y después las capturas." El autor respondió: "Ok". Vale para preparar este plan; el inicio está pendiente.
- 2026-12-30: Reparto (coordinador). Cuatro trabajos. Borrar lo compartido va aparte de Ajustes, porque la [retrospectiva de I0015](../../retrospectives/fase-3-i0015.md) señala que su J003 era casi demasiado grande y agotó el tiempo.
- 2026-12-30: Heredado de I0015 (coordinador). J001 comprueba que una respuesta del servidor muy anidada no tumba la app. J002 no pide código si se pidió borrar mientras `activar` esperaba. J004 permite saber si queda un borrado pendiente. El reinicio en Android 10 se comprobará en un móvil real antes de abrir la fase 3.
- 2026-12-30: Borrar lo compartido. El autor escribió: "Ese borrar no lo quiero, perderíamos lo que ayudo a generar la información para los demas". El coordinador propuso no ofrecerlo al apagar y dejarlo como una línea discreta al final de «Otras personas», porque el permiso se puede retirar y solo la app de cada persona puede encontrar sus datos; preguntó: "¿Te vale la línea discreta, o lo quieres fuera del todo?". El autor respondió: "Discreta". Cambia «Dejar de compartir» de la especificación, que pedía preguntar al apagar: J003 la corrige.
- 2026-12-30: Inicio. El coordinador enseñó este plan y preguntó: "¿Empiezo la I0016?", con unas 16 ejecuciones de agentes previstas y 22 como tope. Tras aclarar qué es el código de invitación y dónde se crean, propuso: "Con un «sí a todo» apunto el guion, empiezo la I0016 (unas 16 ejecuciones, 22 como tope), te preparo el boceto y aplico las tres normas." El autor respondió: "Si a todo!". Vale para los cuatro trabajos: se hacen seguidos y se integran en `fase-3` con la CI en verde, nunca en `main`.
- 2026-12-30: Códigos de invitación. El autor preguntó dónde los generará. Se crean en su ordenador con un guion, `herramientas/crear-codigos.sh <cuántos>`, que los enseña una sola vez y guarda en el servidor solo su resumen, con su sesión de Cloudflare. Sin web para crearlos. Se construye en la puesta en marcha (hito 8). J003 lo añade a la especificación.
- 2026-12-30: J001 (coordinador). Lo que sube la lista no vuelve al servidor como si lo dedujera el móvil: si cuenta la lista, la llamada va sin puntuación, y un fijo sin marcar no se comparte por un aviso que venga de ella. Si no, la lista se alimentaría de sí misma.
- 2026-12-30: Boceto de las pantallas. El autor lo corrigió en cinco pasos: "Estas metiendo unos textos enormes, ya habíamos quedado que no escribíamos paja ni verborrea"; "estas plantando demasiado la. Especificación interna en las páginas que el usuario no va a querer saber"; "No entiendo que es otras personas..."; "Recibir avisos no debería ser opcional, si no perdemos uno de los grandes valores de la app"; y que lo compartido se borra "solo si el usuario lo pide". El coordinador preguntó: "¿Con esto te vale el boceto?". Respondió: "Ok". Vale [el boceto](diseno/boceto.png), también para sus textos. Queda así:
    - «Otras personas» pasa a «Avisar a otros usuarios», con un solo interruptor, «Avisar a otros». La pregunta es «¿Avisamos a otros usuarios?», con «Sí, avisar» y «Ahora no» iguales.
    - Todo el mundo recibe los avisos de otros usuarios, comparta o no. Desaparece «recibir avisos». La política de privacidad dirá que la app se conecta en todos los móviles para bajar la lista (hito 7).
    - Una frase por pantalla como mucho. Lo que se comparte, resumido en la pregunta y completo en «Qué se comparte». Sin última conexión ni otros detalles internos.
    - Apagar no borra. Solo borra «Borrar lo que compartí», después de confirmar.
    - Sustituye a los textos de la especificación y a los nombres de las decisiones anteriores. J002 y J003 la corrigen.
- 2026-12-30: Una línea del boceto cambia (coordinador). En «Qué se comparte», «Cuánto sonó y si contestaste» pasa a «Cuánto sonó y si hablaste poco o mucho»: la app también envía si la conversación fue corta o larga, y la línea aprobada no lo decía. Se le dice al autor, que lo confirma con las capturas de J002.
- 2026-12-30: J001, tras la revisión V001 (coordinador). El motivo del aviso ya dice aquí «Otros usuarios marcaron este número como publicidad o estafa», el nombre del boceto, y no en J002, para que ninguna llamada guarde el texto anterior. El trabajo corrige también la frase de `contrato/README.md` sobre cuándo se omite la puntuación.
- 2026-12-30: J001, llamadas 400 (coordinador). En `alm_api29`, con el equipo cargado por otra sesión, no sonó ninguna de 500, pero el tiempo varía mucho de una tanda a otra. Respuestas de 500 ms o más, con la versión anterior y con la nueva: 11 y 13 de 60; 3 y 10 de 90, una de ellas de 1.233 ms; y, alternando las dos cada 10 llamadas, 3 y 0 de 100, con medianas de 122 y 115 ms. Lo que se ejecuta antes de responder a un 400 no ha cambiado, y los 400 no se puntúan ni miran la lista. Se acepta por la medida alternada. [Capturas](jobs/J001/capturas/): el teléfono suena, los dos avisos y el motivo en el detalle.
- 2026-12-30: Otra sesión en el equipo. El coordinador preguntó si empezaba J002 con otra sesión del autor (isSWF) trabajando, unos 5 GB libres y el riesgo de repetir una ejecución. El autor respondió: "Sí, empieza ya". Vale para J002.
- 2026-12-30: J002 (coordinador). Las pantallas aprobadas ya no explican el identificador aleatorio ni que, tras desinstalar, no se puede borrar. Los explicará la política de privacidad (hito 7).
- 2026-12-30: J002, tras la revisión V001 (coordinador). Si la persona sale de la pregunta mientras espera, por ejemplo al tocar un aviso, compartir queda apagado y se le vuelve a preguntar. «Ahora no» apaga siempre. J004 lo comprueba con un aviso real en su recorrido.
- 2026-12-30: Capturas de J002 (coordinador). Enseñadas al autor en una sola página, con la pregunta «¿Te parecen bien?», también por la línea cambiada. A la vez se le preguntó si J003 podía empezar con otra sesión suya en el equipo. El autor respondió: "Ok y ok". [Copia](jobs/J002/capturas/).
- 2026-12-30: J003 (coordinador). El boceto no dibuja qué pasa si el código deja de valer. Se dice en la misma tarjeta, sin otra pantalla ni otro botón: «Tu código ya no vale. Enciende para poner otro.». El autor lo ve en las capturas de J003.
- 2026-12-30: J003 (coordinador). Las filas de Ajustes van más juntas cuando sale la nueva, para que las seis quepan en un móvil pequeño. El reintento de un envío ya no hereda la espera de otro: salió al repetir las pruebas de pantalla con el emulador cargado.
- 2026-12-30: Capturas de J003 (coordinador). Enseñadas al autor en una sola página, con dos preguntas: "¿Te parecen bien las pantallas de Ajustes?" y "¿Empiezo J004 (borrar lo compartido) con tu otra sesión abierta en el equipo?". Respuesta, abajo. [Copia](jobs/J003/capturas/).
- 2026-12-30: Respuesta a las capturas de J003. El autor respondió: "Avisar a otros usuarios?? Es compartir con ellos no?? Por lo demás ok". Las pantallas quedan aprobadas y J004 empieza con su otra sesión abierta. J004 cambia el nombre a compartir en todas las pantallas (coordinador): «Compartir con otros usuarios», el interruptor «Compartir», «¿Compartes con otros usuarios?», «Sí, compartir» y «Gracias por compartir». La frase de la pregunta añade «para avisarles», para no perder el motivo. En la lista de Ajustes, «Compartir con otros», que cabe en una línea.
- 2026-12-30: J004 (coordinador). El boceto no dice qué se ve cuando el borrado termina. La tarjeta que decía que estaba pedido pasa a «Borrado.» hasta salir. El autor lo ve en las capturas de J004.
- 2026-12-30: J004, tras la revisión V001 (coordinador). Con las animaciones del móvil apagadas, dos toques seguidos sobre la línea borraban lo compartido, visto en el emulador. «Sí, borrar» no cuenta durante el primer segundo desde que se abre su pantalla.
- 2026-12-30: Capturas de J004 (coordinador). Enseñadas al autor en una sola página, con la pregunta "¿Te parecen bien estas pantallas?". El autor respondió "Ok" a un mensaje posterior sobre la marcha de la integración. El coordinador le dijo que lo tomaba también como visto bueno a estas pantallas y que lo corrigiera si no lo era. [Copia](jobs/J004/capturas/).
- 2026-12-30: Revisión de seguridad del cambio completo (coordinador, con la herramienta `security-audit` en modo de cambio, sobre 536ae95095109a3e3ff34b77763818ffd649bf4e). Ningún fallo medio, alto ni crítico. Uno bajo, que se acepta: en Android 10 y 11, otra app con permiso para mostrarse encima podría tapar los botones de compartir y borrar. Android 12 y posteriores lo impiden si la ventana de encima tapa casi del todo (opacidad de más de 0,8), exige que la persona haya dado ese permiso, y descartar esos toques dejaría la app sin responder a quien usa un filtro de pantalla.
- 2026-12-30: Llamadas 400 con el código final, 92a33a4b07fbc7719c01a85729c667dc658288ec (coordinador). En `alm_api29`, 200 llamadas alternando cada 10 la versión anterior y la nueva: no sonó ninguna. Medianas de 97 y 79 ms, máximos de 521 y 409 ms, y 1 y 0 de 100 de 500 ms o más. Este cambio no las retrasa.
- Operator 2026-12-30: retrospective accepted. Registro: `.isswf/retrospectives/fase-3-i0016.md`. El autor respondió "Ok"; también autorizó con eso borrar la carpeta y las ramas de trabajo de esta iniciativa, ya borradas, y preparar el plan del silencio automático.

## Before the start

- 2026-12-30 asked: ¿Empiezo la I0016, con unas 16 ejecuciones de agentes y 22 como tope? Answer: "Si a todo!"
- 2026-12-30 asked: ¿Boceto de las pantallas antes de programarlas? Recomendado. Answer: "Si a todo!"
- 2026-12-30 asked: ¿El código de invitación, solo después de pulsar «Sí, quiero ayudar»? Recomendado. Answer: "Si a todo!"
- 2026-12-30 asked: ¿Apruebas las tres normas de la retrospectiva de I0015? Recomendado. Answer: "Si a todo!"
- 2026-12-30 assumed: «Silenciar lo que marcan muchas personas» no aparece todavía en Ajustes; llega con el hito 6.
- 2026-12-30 assumed: el enlace a la política de privacidad se añade en el hito 7, cuando exista la página.
- 2026-12-30 assumed: una app compilada sin dirección del servidor no enseña nada de esto. La del móvil del autor sigue igual.
- 2026-12-30 assumed: al borrar lo compartido, volver a compartir pide otro código de invitación, como dice el contrato. La app lo avisa antes de borrar.
- 2026-12-30 assumed: todo se prueba en el emulador, con el servidor en el ordenador y números de ejemplo.

## J001

- Status: completed
- Size: M: una regla nueva en `shared` y su motivo en el aviso y el detalle; cuidado con no retrasar la respuesta a la llamada.
- Objective: Un número marcado por varias personas suena y recibe su aviso, con el motivo delante.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Cada fila de «Efecto de la lista en el aviso» tiene su prueba: móvil, rojo; con conversación o fijo, amarillo; conocido, sin aviso; marcado por la persona, manda su respuesta.
- Ningún número de la lista deja de sonar por estar en ella.
- Con una lista de más de 14 días no se avisa por ella; se prueba justo antes y justo después.
- Consultar la lista no retrasa la respuesta: las 30 llamadas 400 de prueba, comparadas con la versión anterior en el mismo emulador.
- Lo que sube la lista no se envía al servidor: ni la puntuación, ni un fijo que solo tenga aviso por ella.
- Una respuesta del servidor con miles de listas anidadas no tumba la app.

### Evidence

- V002 pass; isswf-verify job pasa en 6e8d2a9; avisos y detalle vistos en alm_api29; 500 llamadas 400 sin que suene ninguna
- merge risk: low (V002)

## J002

- Status: completed
- Size: M: una pantalla con dos entradas, bienvenida y «Mis llamadas», y el código de invitación; los textos los juzga el autor.
- Objective: Cada persona ve qué se comparte y decide si ayuda, sin que ninguna opción venga elegida.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El último paso de la bienvenida y la tarjeta de «Mis llamadas», que sale una sola vez, llevan a la misma decisión.
- Una prueba falla si se envía un dato que «Qué se comparte» no cuenta.
- Las pantallas y sus textos son los del boceto aprobado.
- Sin pulsar «Sí, avisar» no se comparte nada.
- Un código que no vale, la falta de conexión y un borrado pedido a la vez dicen qué ha pasado y qué hacer.
- Ningún texto de la app sigue diciendo que no envía nada cuando ya puede compartir.
- Se lee bien en oscuro y con la letra al 200 %. TalkBack lee cada control y cada resultado.
- El autor ve las capturas en una sola página antes de que empiece J003.

### Evidence

- V002 pass; isswf-verify job pasa en dd384fd; 225 pruebas de pantalla en 888d222 y las de avisar en dd384fd; recorrido con servidor local en alm_api37 y compartir de punta a punta en alm_api29
- merge risk: low (V002)

## J003

- Status: completed
- Size: M: un apartado de Ajustes con su interruptor, y retirar el ajuste de recibir la lista; se cruza con el envío en segundo plano.
- Objective: En Ajustes, «Avisar a otros usuarios» permite encender y apagar compartir, y todo el mundo recibe los avisos.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Encender y apagar se prueba con un envío en marcha, con uno esperando un reintento y sin ninguno: vale siempre lo último que pidió la persona.
- Apagar «Avisar a otros» deja de enviar y no pregunta por borrar: lo ya compartido sigue hasta caducar, a los 90 días. La especificación dice lo mismo.
- Los avisos de otros usuarios llegan a todo el mundo, comparta o no: desaparece el ajuste `recibir_lista`, y quien lo tuviera apagado vuelve a recibirlos.
- Si el servidor deja de admitir el código, Ajustes lo dice y permite poner otro.
- «Más» deja de decir que la app no envía nada.
- Se lee bien en oscuro y con la letra al 200 %. TalkBack lee cada control y cada resultado.

### Evidence

- V001 y V002 pass; isswf-verify job pasa en 6c4141c; 229 pruebas de pantalla y probar-compartir pasan en alm_api29; recorrido de Ajustes con capturas en alm_api37
- merge risk: medium (V002)

## J004

- Status: completed
- Size: S: un solo recorrido, borrar lo compartido, con su aviso previo y su estado pendiente.
- Objective: Cada persona puede borrar lo que compartió y sabe si ya está borrado o sigue pendiente.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- «Borrar lo que compartí» es una línea discreta al final de «Compartir con otros usuarios», sin botón destacado, y solo sale mientras quede algo. Con TalkBack y con la letra al 200 % se encuentra y se lee igual que lo demás.
- Antes de borrar se dice que ya no servirá para avisar a otros y que volver pedirá otro código. Apagar nunca borra.
- Sin conexión, el borrado queda pendiente y se dice; al volver la red se completa y deja de salir.
- Se prueba con un envío en marcha, con uno esperando un reintento y sin ninguno.
- En el emulador, contra el servidor local, funciona el recorrido entero desde las pantallas: compartir, recibir un aviso, quedarse sin conexión y borrar.
- `docs/notas-tiendas.md` recoge el resultado de `app-store-compliance`, y `docs/threat-model.md` está al día.

### Evidence

- V002 pass sobre 536ae95095109a3e3ff34b77763818ffd649bf4e; isswf-verify job pasa en f12e6cf
- PR #27 integrado en `fase-3` (af7cdee9d2d0c604986fcc3957c9fafb5ccedcc5) con la CI en verde en 92a33a4b07fbc7719c01a85729c667dc658288ec
- 234 pruebas de pantalla (7 saltadas, piden servidor) y `herramientas/probar-compartir.sh` pasan en alm_api29; recorrido de borrar con capturas en alm_api37
- Sin comprobar: TalkBack y un móvil real
- merge risk: medium (V002)
