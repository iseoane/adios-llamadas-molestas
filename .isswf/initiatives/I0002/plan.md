# I0002: Fase 2: correlación local y respuesta del usuario

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Es una planificación provisional: los briefs se preparan cuando la fase 1 cumpla su criterio de salida, y los tamaños y dependencias se revisan entonces con el código y las notas reales.

## Decisions

- 2026-12-24: Origen. El autor pidió preparar el proyecto y sus iniciativas. `CLAUDE.md` impide empezar esta fase hasta que el autor lo pida y la fase 1 cumpla su criterio de salida.
- 2026-12-24: Textos (coordinador). Donde la especificación y el lienzo difieren, mandan los del lienzo, como dice la propia especificación. Por ejemplo, al responder "Publicidad": "Lo hemos silenciado: tu móvil no sonará cuando llame."

Dudas para antes de los briefs:

- J005: la señal 6 (mensaje en el buzón) no tiene fuente de datos en la especificación. Recomendación: dejarla fuera hasta que se demuestre cómo medirla.
- J004: si la medición de estados no es fiable, usar `READ_CALL_LOG` como permiso opcional exige revisar la política vigente de Google Play.

## J001

- Status: awaiting-human
- Size: S: no cambia código; reúne y valora el uso real.
- Objective: Confirmar que la fase 1 funciona en el móvil del autor durante dos semanas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0001 y que el autor use la app dos semanas y comunique el resultado.
- Next step: Cuando el autor confirme el uso y pida la fase 2, registrar el resultado y revisar este plan.

### Acceptance

- El autor confirma dos semanas de uso sin fallos y con todos los 400 registrados.
- Los fallos encontrados tienen su corrección o una decisión del autor.
- No se suben al repositorio números ni datos reales de llamadas.

### Evidence

- None.

## J002

- Status: pending
- Size: M: el resultado es incierto y compara dos mecanismos de Android.
- Objective: Saber si la app puede reconocer que el usuario devolvió una llamada sospechosa y qué pasó.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- `docs/notas-salientes.md` compara `CallRedirectionService` y `READ_CALL_LOG` con mediciones repetibles.
- El autor recibe una recomendación con los permisos que exige cada opción y decide.

### Evidence

- None.

## J003

- Status: pending
- Size: M: primera migración de datos reales del usuario.
- Objective: La base de datos admite respuestas, números silenciados y duración sin perder el historial de la fase 1.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- La migración `1.sqm` conserva todos los eventos y ajustes de una base de la fase 1, comprobado con una prueba.
- Las tablas y columnas coinciden con la especificación de la fase 2; `colaborar` queda en falso.
- `Plazos` reúne todos los plazos y `ContextoRegla` lee el historial con un reloj inyectado.

### Evidence

- None.

## J004

- Status: pending
- Size: M: depende del ciclo de vida del proceso y de la fiabilidad medida en la fase 1.
- Objective: La app sabe si una llamada entrante se contestó y cuánto duró.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Una llamada contestada guarda su duración; una no contestada o no medible la deja nula.
- Si hace falta `READ_CALL_LOG`, es opcional, se explica al pedirlo y la app funciona sin él.

### Evidence

- None.

## J005

- Status: pending
- Size: M: muchas señales con pesos, pero en funciones puras.
- Objective: La app puntúa los móviles desconocidos según su relación con los 400 recientes y explica por qué.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J005/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Cada señal incluida tiene su prueba, además de la suma limitada a 100, el decaimiento y el caso sin 400 previo.
- El nivel rojo exige más de 60 puntos y al menos tres señales a favor.
- Los motivos se leen en lenguaje llano y los pesos son constantes con nombre.

### Evidence

- None.

## J006

- Status: pending
- Size: M: reglas de validación con plazos y efectos sobre el motor.
- Objective: El usuario puede decir quién era con las opciones y los plazos correctos, y la app lo tiene en cuenta.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J006/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- `opcionesPermitidas` cumple la tabla de la especificación, también justo antes y justo después de 24 horas.
- Publicidad y estafa dan puntuación 100; un conocido no vuelve a generar avisos; "No lo sé" no influye.
- Cambiar la respuesta dentro del plazo sustituye la anterior.

### Evidence

- None.

## J007

- Status: pending
- Size: M: cambia la decisión en directo sobre si suena una llamada.
- Objective: Los números que el usuario decide silenciar dejan de sonar, y solo esos.
- Depends on: J004, J006
- Brief: [brief-r1.md](jobs/J007/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Un número marcado o silenciado a mano no suena en su siguiente llamada y queda registrado con su motivo.
- Tras "Dejar de silenciar" vuelve a sonar y no se silencia solo otra vez.
- Un 400 señalado como "no era publicidad" vuelve a sonar.
- Un móvil con aviso rojo que el usuario no ha marcado suena; ninguna puntuación silencia.
- La respuesta al sistema sigue por debajo de 1 segundo.

### Evidence

- None.

## J008

- Status: pending
- Size: M: dos tipos de aviso con caducidad y agrupación.
- Objective: El usuario recibe avisos de los móviles sospechosos y ninguna notificación queda para siempre.
- Depends on: J005, J007
- Brief: [brief-r1.md](jobs/J008/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Un móvil que llama tras un 400 perdido en la misma franja suena y muestra nivel y motivo.
- Si el cálculo no llega a tiempo, la llamada suena y el aviso sale después.
- Los avisos de llamadas silenciadas caducan a las 2 horas y se agrupan.

### Evidence

- None.

## J009

- Status: pending
- Size: M: acciones en segundo plano con efectos sobre los datos.
- Objective: El usuario responde "¿Quién te ha llamado?" desde la notificación, sin abrir la app.
- Depends on: J007
- Brief: [brief-r1.md](jobs/J009/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Aparece una sola vez tras una llamada de 5 segundos o más de un desconocido y desaparece a los 30 minutos.
- "Publicidad" y "Alguien conocido" guardan la respuesta sin abrir la app; "Otra respuesta" abre el detalle.

### Evidence

- None.

## J010

- Status: pending
- Size: M: una pantalla nueva con varios estados y cambios en dos existentes.
- Objective: El usuario responde, cambia de opinión y silencia desde el detalle, y ve por qué se le avisó.
- Depends on: J005, J007
- Brief: [brief-r1.md](jobs/J010/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El detalle de un desconocido cubre los estados del lienzo: pregunta, respuesta, cambio, caducada y silenciado.
- Una llamada no contestada solo ofrece "Alguien que conozco".
- El detalle de un 400 tiene "¿No era publicidad? Avísanos" y su confirmación.
- El historial muestra el nivel con icono y texto.

### Evidence

- None.

## J011

- Status: pending
- Size: S: aplica un mecanismo ya elegido en la prueba técnica.
- Objective: La devolución de llamadas a números sospechosos cuenta en la puntuación.
- Depends on: J002, J005
- Brief: [brief-r1.md](jobs/J011/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Solo se registran salientes a números del historial con aviso; las demás no dejan rastro.
- El resultado de la devolución activa la señal 10 o la señal en contra que corresponda.

### Evidence

- None.

## J012

- Status: pending
- Size: S: una lista en una pantalla existente.
- Objective: El usuario revisa y deshace en Ajustes los números que silencia.
- Depends on: J007
- Brief: [brief-r1.md](jobs/J012/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- "Números que silencias" lista los activos y permite dejar de silenciar cada uno.

### Evidence

- None.

## J013

- Status: pending
- Size: M: dos formatos de fichero con datos personales que se comparten fuera de la app.
- Objective: El usuario exporta sus llamadas para denunciarlas.
- Depends on: J006
- Brief: [brief-r1.md](jobs/J013/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El usuario elige periodo y formato, y comparte un CSV o un PDF con el selector del sistema.
- El CSV se abre bien en una hoja de cálculo en español y neutraliza el contenido que parezca una fórmula.
- El contenido coincide con la especificación y no incluye contactos.
- La app no deja copias accesibles a otras apps más allá del permiso concedido al compartir.

### Evidence

- None.

## J014

- Status: pending
- Size: S: añade una columna de colores a los tokens existentes.
- Objective: La app sigue el tema claro u oscuro del sistema.
- Depends on: J009, J010, J012, J013
- Brief: [brief-r1.md](jobs/J014/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Las pantallas usan la paleta oscura sin colores literales ni color dinámico.
- Los textos y los bordes cumplen el contraste indicado en la paleta.

### Evidence

- None.

## J015

- Status: pending
- Size: M: recorre todos los criterios de la fase.
- Objective: Demostrar que la fase 2 cumple su especificación.
- Depends on: J008, J011, J014
- Brief: [brief-r1.md](jobs/J015/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Todos los criterios de aceptación de la fase 2 se comprueban y se anota su resultado.
- `docs/pruebas-manuales.md` incluye las pruebas de la fase 2.
- Las pantallas se comprueban con TalkBack, letra al 200 % y tema oscuro.
- El manifiesto sigue sin `INTERNET`.

### Evidence

- None.
