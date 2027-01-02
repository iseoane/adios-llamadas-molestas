# I0017: Fase 3: silenciar lo que marcan muchas personas

Type: enhancement

Integration: initiative-branch

Especificación: [fase 3](../../../docs/05-fase3-especificacion.md), «Silencio automático» (hito 6), y [principios de las pantallas](../../../docs/03-pantallas-fase1.md). La base es `fase-3`, nunca `main`.

Resultado: quien lo encienda deja de oír las llamadas de los móviles que marcó mucha gente, las ve en «Mis llamadas» y puede hacer que vuelvan a sonar. Viene apagado.

No entra la web con la política de privacidad (hito 7), la puesta en marcha (8) ni ningún cambio en el servidor: la lista ya dice qué números son para silenciar.

## Decisions

- 2026-12-30: Origen. Al cerrar I0016 el coordinador preguntó: "¿Preparo el plan de lo siguiente, que es silenciar solo lo que marcan muchas personas? Te lo enseño antes de empezar." El autor respondió: "Ok". Vale para preparar este plan; el inicio está pendiente.
- 2026-12-30: Reparto (coordinador). Dos trabajos: primero la decisión y su velocidad, sin pantallas; después lo que ve la persona. Hasta el segundo nadie puede encenderlo.
- 2026-12-30: Dejar de silenciar (coordinador). `numero_silenciado` ya guarda los números que la persona dejó de silenciar, con `activo` a 0. J001 comprueba si basta para que la lista no los vuelva a silenciar; si basta, no hace falta otra migración.
- 2026-12-30: Preguntas del coordinador: "¿Aplico las tres mejoras?", "¿Empiezo con ese gasto?" (8 ejecuciones previstas y 12 como tope, con un boceto antes de programar las pantallas) y "¿Pongo el interruptor en Ajustes, dentro de «Silenciados»?". El autor respondió: "Aplica las 3 mejoras, no implementes de momento otras cosas que apagar el equipo, y ok a lo del. Interruptor".
- 2026-12-30: Sitio del interruptor (autor). Va en Ajustes, dentro de «Silenciados», y no en «Compartir con otros usuarios», porque sirve también a quien no comparte. J002 corrige la especificación, que dice lo contrario.
- 2026-12-30: Inicio (autor). Aplazado: no se empieza hasta que lo diga. El gasto y el boceto previo siguen sin respuesta.
- 2027-01-02: Inicio. El autor escribió: "continua hasta que sea obligatorio cloudfare". El coordinador le recordó las 8 ejecuciones de agentes previstas, 12 como tope, y que las pantallas de J002 piden su visto bueno a un boceto. El autor respondió: "sigue y si puedes paralelizar ya sabes..". Vale para los dos trabajos, con ese gasto, y se integra en `fase-3` con la CI en verde.
- 2027-01-02: En paralelo (coordinador). J002 depende de J001. Mientras J001 programa, el coordinador hace el boceto de J002 y el plan de la web y la privacidad, que no compilan Android. Sigue habiendo una sola compilación a la vez.
- 2027-01-02: Dos copias (coordinador). Lo que la persona dijo de un número va en la copia pequeña de marcas que ya existe, con una marca nueva de «suena». La copia nueva lleva solo los números de la lista. Así, responder no reescribe 50.000 números ni compite con una bajada, y sin las marcas no se silencia por la lista.
- 2027-01-02: Dejar de silenciar (coordinador). Hoy no basta: solo cambia un número que ya tenía fila, y los de la lista no la tienen. Se añade la fila con `activo` a 0. No hace falta migración.
- 2027-01-02: Qué se envía (coordinador). Una llamada silenciada por la lista se comparte como `SILENCIADA`, que es lo que pasó, y sin puntuación. El servidor no usa ese dato para la reputación.
- 2027-01-02: Boceto de J002. El coordinador lo enseñó y preguntó: "¿Te vale el boceto de silenciar?". El autor respondió: "cuando los vea" y, tras abrírselo en pantalla, "Ok". Vale [el boceto](diseno/boceto.png), también para sus textos; los iconos son provisionales.
- 2027-01-02: Se dice «compartir» (autor). "Y dale con avisar, que quiero el término compartir!!". Quedaban dos textos de I0016, «para avisarles» y «para avisar a otros». J002 los cambia como dice el boceto (9 y 10) y cambia también `avisar` por `compartir` en los nombres del código de esas pantallas. «Avisarme», de las llamadas que entran, no cambia.
- 2027-01-02: Textos del silencio (autor). "Silenciar lo que marcan muchos usuarios no parece muy claro". El coordinador propuso «Silenciar números marcados por otros», con «Varios usuarios dijeron que son publicidad o estafa, pero puedes perder alguna llamada válida.» debajo; la pregunta «¿Silenciar números marcados por otros?», con «Varios usuarios dijeron que son publicidad o estafa, pero puedes perder alguna llamada válida: la verás en «Mis llamadas».»; y la fila «Marcados por otros». Preguntó: "¿Te valen?". El autor respondió: "Si". Sustituyen a los del boceto.

## Before the start

- 2026-12-30 assumed: una app compilada sin dirección del servidor no enseña nada de esto. La del móvil del autor sigue igual.
- 2026-12-30 assumed: todo se prueba en el emulador, con el servidor en el ordenador y números de ejemplo.
- 2026-12-30 assumed: los números que silencia la lista no salen uno a uno en «Silenciados», porque pueden ser miles. Cada uno se deja de silenciar desde su llamada.

## J001

- Status: in-progress
- Size: M: una copia rápida de los números y una condición más en el filtro de llamadas; lo delicado es no retrasar la respuesta ni silenciar a quien no toca.
- Objective: Con el ajuste encendido, un móvil marcado por muchas personas no suena, y ninguna duda deja a nadie sin oír una llamada.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: Primer intento, A001.

### Acceptance

- Con el ajuste apagado, ningún número de la lista se silencia y la copia no existe.
- Encendido, suena siempre un número si está en la agenda, si no se pudo comprobar la agenda, si la persona dijo que lo conoce, si pulsó «Dejar de silenciar», si no es un móvil, si solo es para avisar o si la copia no se puede leer a tiempo. Cada caso tiene su prueba.
- Con una lista de más de 14 días no se silencia; se prueba justo antes y justo después.
- La copia cambia al encender, al apagar, al bajar una lista nueva, al decir que se conoce a alguien y al dejar de silenciar. Se prueba con una bajada en marcha, con una esperando un reintento y sin ninguna: vale siempre lo último que pidió la persona.
- Lo que la persona silenció o marcó sigue mandando, con su propio motivo.
- La llamada se guarda como silenciada, con el motivo de la lista, y no devuelve al servidor nada que venga de él.
- Con 50.000 números, las llamadas 400 no suenan ni tardan más que con la versión anterior, midiendo las dos alternadas en el mismo emulador; se repite con el código final de la iniciativa.
- Con 50.000 números y la app parada, un móvil para silenciar no suena y se responde en menos de 500 ms en 30 llamadas.

## J002

- Status: pending
- Size: M: un interruptor con su advertencia, un aviso y un motivo nuevo en el detalle; los textos los juzga el autor.
- Objective: Cada persona decide si silencia lo que marcan muchos sabiendo que puede perder una llamada, y sabe deshacerlo.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: Falta J001.
- Next step: Preparar el encargo al cerrar J001.

### Acceptance

- Las pantallas son las del boceto aprobado, con los textos que el autor cambió después, y una frase por pantalla como mucho.
- Ningún texto ni nombre del código llama «avisar» a compartir con otros usuarios.
- El interruptor está en Ajustes, dentro de «Silenciados», y viene apagado. Antes de encenderlo se dice que puede perderse una llamada válida, y se sigue diciendo junto al interruptor.
- Una llamada silenciada así tiene su aviso, sale en «Mis llamadas» y su detalle dice por qué. «Dejar de silenciar» hace que ese número vuelva a sonar.
- En el emulador, contra el servidor local, funciona el recorrido entero: encender, no oír la llamada, verla, dejar de silenciar y oír la siguiente.
- Se lee bien en oscuro y con la letra al 200 %. TalkBack lee cada control y cada resultado.
- Las pruebas de pantalla pasan con `herramientas/pruebas-de-pantalla.sh todos`.
- El autor ve las capturas en una sola página antes del cierre.
- `docs/threat-model.md`, `docs/03-pantallas-fase1.md` y la especificación están al día.
