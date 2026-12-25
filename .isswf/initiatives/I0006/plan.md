# I0006: Fase 2: silenciar números

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: el usuario silencia un número desde su detalle, deja de sonar y puede deshacerlo.

Empieza cuando [I0005](../I0005/plan.md) esté cerrada.

## Decisions

- 2026-12-25: Inicio. El autor escribió: "Coordinador, autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009. Hazlas en orden e integra en fase-2 con la CI en verde, nunca en main. Las dos semanas de uso son condición para pasar a main, no para empezar. Deja fuera la señal del buzón y prueba solo en emulador." Sustituye a la condición anterior de esperar a la fase 1. La base de esta iniciativa es `fase-2`.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- Coordinator 2026-12-25: retrospective skipped at close (no answer). Se propuso al autor al abrir el PR #14.

## J001

- Status: completed
- Size: M: cambia la decisión en directo sobre si suena una llamada.
- Objective: Los números que el usuario decide silenciar dejan de sonar, y solo esos.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Un número silenciado no suena en su siguiente llamada y queda registrado con su motivo.
- Al dejar de silenciarlo vuelve a sonar y no se silencia solo otra vez.
- Ninguna puntuación silencia un número.
- La respuesta al sistema sigue por debajo de 1 segundo.

### Evidence

- Build con sello; número silenciado sin sonar y contacto sonando en Android 10 y 17; 30/30 llamadas 400 sin sonar, máximo 150 ms; V001 aprobada.
- merge risk: low (V001)

## J002

- Status: completed
- Size: S: una pantalla de detalle con una sola acción nueva.
- Objective: El usuario silencia un número desconocido desde su detalle, lo haya contestado o no.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El detalle de un desconocido muestra "Silenciar este número" o "Silenciado" con "Dejar de silenciar", como en el lienzo.
- No se ofrece para números sin identificar.

### Evidence

- Build con sello; 40 pruebas de pantalla en Android 17; silenciar y dejar de silenciar desde el detalle comprobado con llamadas; V001 aprobada.
- merge risk: low (V001)

## J003

- Status: completed
- Size: S: una lista en una pantalla existente.
- Objective: El usuario revisa y deshace en Ajustes los números que silencia.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- "Números que silencias" lista los activos y permite dejar de silenciar cada uno.

### Evidence

- V001 y V002 aprobadas; 49 pruebas de pantalla en Android 17 y doble pulsación real que solo quita un número. PR #14 integrado en `fase-2` (418c1b0920045b899a053d50863f6799aa03c5c1) con la CI verde en cf187ff2095cc010c9046ada5266dc543f53b84e (run 51846360636).
- merge risk: low (V002)
