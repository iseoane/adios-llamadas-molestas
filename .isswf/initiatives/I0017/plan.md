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

## Before the start

- 2026-12-30 assumed: una app compilada sin dirección del servidor no enseña nada de esto. La del móvil del autor sigue igual.
- 2026-12-30 assumed: todo se prueba en el emulador, con el servidor en el ordenador y números de ejemplo.
- 2026-12-30 assumed: los números que silencia la lista no salen uno a uno en «Silenciados», porque pueden ser miles. Cada uno se deja de silenciar desde su llamada.

## J001

- Status: pending
- Size: M: una copia rápida de los números y una condición más en el filtro de llamadas; lo delicado es no retrasar la respuesta ni silenciar a quien no toca.
- Objective: Con el ajuste encendido, un móvil marcado por muchas personas no suena, y ninguna duda deja a nadie sin oír una llamada.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: Falta el inicio del autor.
- Next step: Preparar el encargo cuando el autor inicie la iniciativa.

### Acceptance

- Con el ajuste apagado, ningún número de la lista se silencia y la copia no existe.
- Encendido, suena siempre un número si está en la agenda, si no se pudo comprobar la agenda, si la persona dijo que lo conoce, si pulsó «Dejar de silenciar», si no es un móvil, si solo es para avisar o si la copia no se puede leer a tiempo. Cada caso tiene su prueba.
- Con una lista de más de 14 días no se silencia; se prueba justo antes y justo después.
- La copia cambia al encender, al apagar, al bajar una lista nueva, al decir que se conoce a alguien y al dejar de silenciar. Se prueba con una bajada en marcha, con una esperando un reintento y sin ninguna: vale siempre lo último que pidió la persona.
- Lo que la persona silenció o marcó sigue mandando, con su propio motivo.
- La llamada se guarda como silenciada, con el motivo de la lista, y no devuelve al servidor nada que venga de él.
- Con 50.000 números, las llamadas 400 no suenan ni tardan más que con la versión anterior, midiendo las dos alternadas en el mismo emulador; se repite con el código final de la iniciativa.

## J002

- Status: pending
- Size: M: un interruptor con su advertencia, un aviso y un motivo nuevo en el detalle; los textos los juzga el autor.
- Objective: Cada persona decide si silencia lo que marcan muchos sabiendo que puede perder una llamada, y sabe deshacerlo.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: Falta el inicio del autor.
- Next step: Preparar el encargo al cerrar J001.

### Acceptance

- Las pantallas y sus textos son los del boceto aprobado, con una frase por pantalla como mucho.
- El interruptor está en Ajustes, dentro de «Silenciados», y viene apagado. Antes de encenderlo se dice que puede perderse una llamada válida, y se sigue diciendo junto al interruptor.
- Una llamada silenciada así tiene su aviso, sale en «Mis llamadas» y su detalle dice por qué. «Dejar de silenciar» hace que ese número vuelva a sonar.
- En el emulador, contra el servidor local, funciona el recorrido entero: encender, no oír la llamada, verla, dejar de silenciar y oír la siguiente.
- Se lee bien en oscuro y con la letra al 200 %. TalkBack lee cada control y cada resultado.
- Las pruebas de pantalla pasan con `herramientas/pruebas-de-pantalla.sh todos`.
- El autor ve las capturas en una sola página antes del cierre.
- `docs/threat-model.md`, `docs/03-pantallas-fase1.md` y la especificación están al día.
