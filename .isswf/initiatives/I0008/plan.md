# I0008: Fase 2: avisar de móviles sospechosos

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: un móvil que llama después de un 400 suena, con un aviso que explica el motivo.

Empieza cuando [I0007](../I0007/plan.md) esté cerrada.

## Decisions

- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.

Duda para antes del brief de J001:

- La señal 6 (mensaje en el buzón) no tiene fuente de datos en la especificación. Recomendación: dejarla fuera hasta que se demuestre cómo medirla.

## J001

- Status: blocked
- Size: M: muchas señales con pesos, pero en funciones puras.
- Objective: La app puntúa los móviles desconocidos según su relación con los 400 recientes y explica por qué.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0007.
- Next step: Cuando I0007 esté cerrada y el autor inicie esta iniciativa, preparar el brief.

### Acceptance

- Cada señal incluida tiene su prueba, además de la suma limitada a 100, el decaimiento y el caso sin 400 previo.
- El nivel rojo exige más de 60 puntos y al menos tres señales a favor.
- Los motivos se leen en lenguaje llano y los pesos son constantes con nombre.

### Evidence

- None.

## J002

- Status: pending
- Size: M: dos tipos de aviso con caducidad y agrupación, visibles también en el historial.
- Objective: El usuario recibe avisos de los móviles sospechosos y ninguna notificación queda para siempre.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Un móvil que llama tras un 400 perdido en la misma franja suena y muestra nivel y motivo.
- Si el cálculo no llega a tiempo, la llamada suena y el aviso sale después.
- Los avisos de llamadas silenciadas caducan a las 2 horas y se agrupan.
- El historial muestra el nivel con icono y texto, y el detalle explica los motivos en frases completas.

### Evidence

- None.

## J003

- Status: blocked
- Size: M: el resultado es incierto y compara dos mecanismos de Android.
- Objective: Saber si la app puede reconocer que el usuario devolvió una llamada sospechosa y qué pasó.
- Depends on: None
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0007.
- Next step: Cuando I0007 esté cerrada y el autor inicie esta iniciativa, preparar el brief.

### Acceptance

- `docs/notas-salientes.md` compara `CallRedirectionService` y `READ_CALL_LOG` con mediciones repetibles.
- El autor recibe una recomendación con los permisos que exige cada opción y decide.

### Evidence

- None.

## J004

- Status: pending
- Size: S: aplica un mecanismo ya elegido en la prueba técnica.
- Objective: La devolución de llamadas a números sospechosos cuenta en la puntuación.
- Depends on: J002, J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Solo se registran salientes a números del historial con aviso; las demás no dejan rastro.
- El resultado de la devolución activa la señal 10 o la señal en contra que corresponda.

### Evidence

- None.
