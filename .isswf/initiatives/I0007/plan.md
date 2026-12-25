# I0007: Fase 2: ¿quién era?

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: el usuario dice quién le llamó, desde la notificación o desde el detalle, y la app lo recuerda.

Empieza cuando [I0006](../I0006/plan.md) esté cerrada.

## Decisions

- 2026-12-25: Inicio. El autor escribió: "Coordinador, autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009. Hazlas en orden e integra en fase-2 con la CI en verde, nunca en main. Las dos semanas de uso son condición para pasar a main, no para empezar. Deja fuera la señal del buzón y prueba solo en emulador." Sustituye a la condición anterior de esperar a la fase 1. La base de esta iniciativa es `fase-2`.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-24: Textos (coordinador). Donde la especificación y el lienzo difieren, mandan los del lienzo, como dice la propia especificación. Por ejemplo, al responder "Publicidad": "Lo hemos silenciado: tu móvil no sonará cuando llame."
- 2026-12-25: Fijos. El autor escribió: "Añade a la fase 2 que la relación con un 400 anterior incluya también los fijos españoles, con aviso como máximo amarillo. No digas en la app que un fijo incumple la norma sin confirmarlo antes." El bloque «Esto no está permitido» del lienzo habla solo de móviles: no puede salir al marcar un fijo como publicidad.

## J001

- Status: completed
- Size: M: reglas de validación con plazos y efectos sobre el motor.
- Objective: El usuario puede decir quién era con las opciones y los plazos correctos, y la app lo tiene en cuenta.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- `opcionesPermitidas` cumple la tabla de la especificación, también justo antes y justo después de 24 horas.
- Publicidad y estafa dan puntuación 100; un conocido no vuelve a generar avisos; "No lo sé" no influye.
- Cambiar la respuesta dentro del plazo sustituye la anterior.
- Publicidad y estafa silencian el número por defecto; responder que es un conocido lo deshace.
- Un 400 señalado como "no era publicidad" vuelve a sonar.

### Evidence

- Build con sello; 158 pruebas de shared; marcados, conocidos y extranjeros comprobados con llamadas; 30/30 llamadas 400 sin sonar, máximo 144 ms; V001 con un fallo corregido, V002 y V003 aprobadas.
- merge risk: medium (V003)

## J002

- Status: completed
- Size: M: una pantalla con varios estados y un cambio en otra.
- Objective: El usuario responde y cambia de opinión desde el detalle de la llamada.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El detalle de un desconocido cubre los estados del lienzo: pregunta, respuesta, cambio, caducada y silenciado.
- Una llamada no contestada solo ofrece "Alguien que conozco".
- El detalle de un 400 tiene "¿No era publicidad? Avísanos" y su confirmación.
- «Esto no está permitido» solo sale si llamó un móvil. Con un fijo, la confirmación no dice ni da a entender que incumple la norma, salvo que el autor lo haya confirmado antes.

### Evidence

- Build con sello; recorrido con llamadas; V001 con cuatro mejoras hechas y V002 aprobada. Sin Android 10 ni TalkBack.
- Pruebas de pantalla en Android 17: la tanda completa sobre el candidato dio 71 de 73, y el coordinador lo integró por error sin verlo. Los dos fallos venían de un número silenciado a mano antes en el emulador; con la app limpia, y el mismo código ya integrado, pasan las 73.
- merge risk: medium (V002)

## J003

- Status: in-progress
- Size: M: acciones en segundo plano con efectos sobre los datos.
- Objective: El usuario responde "¿Quién te ha llamado?" desde la notificación, sin abrir la app.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: Despachar el worker A001 y, con su candidato, preparar la revisión.

### Acceptance

- Aparece una sola vez tras una llamada de 5 segundos o más de un desconocido y desaparece a los 30 minutos.
- "Publicidad" y "Alguien conocido" guardan la respuesta sin abrir la app; "Otra respuesta" abre el detalle.

### Evidence

- None.
