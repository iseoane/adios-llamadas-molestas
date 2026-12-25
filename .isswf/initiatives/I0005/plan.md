# I0005: Fase 2: preparar los datos

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: una base de datos que admite lo que necesita la fase 2.

La fase 2 se reparte en cinco iniciativas: I0005 (preparar los datos), [I0006](../I0006/plan.md) (silenciar números), [I0007](../I0007/plan.md) (¿quién era?), [I0008](../I0008/plan.md) (avisar de números sospechosos) e [I0009](../I0009/plan.md) (exportar, tema oscuro, ayuda según la marca y comprobación final). Se hacen en ese orden.

## Decisions

- 2026-12-24: Origen. El autor pidió preparar el proyecto y sus iniciativas. `CLAUDE.md` impide empezar esta fase hasta que el autor lo pida y la fase 1 cumpla su criterio de salida.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-25: Añadidos a la fase 2. El autor pidió dos: la relación con los fijos, en [I0008](../I0008/plan.md) y en el J002 de [I0007](../I0007/plan.md), y la ayuda según la marca del móvil, en el J004 de [I0009](../I0009/plan.md). Sus palabras están en esos planes. No ha pedido empezar la fase 2.
- 2026-12-25: Inicio. El autor escribió: "Coordinador, autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009. Hazlas en orden e integra en fase-2 con la CI en verde, nunca en main. Las dos semanas de uso son condición para pasar a main, no para empezar. Deja fuera la señal del buzón y prueba solo en emulador." Sustituye a la condición anterior de esperar a la fase 1. La base de esta iniciativa es `fase-2`.
- 2026-12-25: J001 (coordinador). La confirmación de las dos semanas de uso era el J001 de este plan. Pasa a [I0013](../I0013/plan.md), porque ya no condiciona el trabajo, solo la llegada a `main`. El identificador J001 no se reutiliza.
- 2026-12-25: Duración (coordinador). No hace falta `READ_CALL_LOG` para las llamadas entrantes: el receptor `PHONE_STATE` ya midió la conversación con un error de menos de 0,1 s en Android 10 y de hasta 1,5 s en Android 17 (`docs/notas-estados-llamada.md`).
- Coordinator 2026-12-25: retrospective skipped at close (no answer). Se propuso al autor al abrir el PR #13.

## J002

- Status: completed
- Size: M: primera migración de datos reales del usuario.
- Objective: La base de datos admite respuestas, números silenciados y duración sin perder el historial de la fase 1.
- Depends on: None
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: None.

### Acceptance

- La migración `1.sqm` conserva todos los eventos y ajustes de una base de la fase 1, comprobado con una prueba.
- Las tablas y columnas coinciden con la especificación de la fase 2; `colaborar` queda en falso.
- `Plazos` reúne todos los plazos y `ContextoRegla` lee el historial con un reloj inyectado.

### Evidence

- Build con sello en la punta; actualización desde la fase 1 en Android 10 y 17 conserva historial y ajustes; 30/30 llamadas 400 sin sonar, máximo 318 ms; V001 y V002 aprobadas.
- merge risk: medium (V002)

## J003

- Status: completed
- Size: M: depende del ciclo de vida del proceso y de la fiabilidad medida en la fase 1.
- Objective: La app sabe si una llamada entrante se contestó y cuánto duró.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Una llamada contestada guarda su duración; una no contestada o no medible la deja nula.
- La app no pide `READ_CALL_LOG`: usa el receptor de estados de la fase 1 y funciona sin el permiso del teléfono.

### Evidence

- Revisión V001 aprobada sobre f915bf3413a5ac439b56b2a0e1f1aecd31cddd58. PR #13 integrado en `fase-2` (12f94267e254093fdca07f49ee4111ec33cb1969) con la CI verde en 726d370fc986c19cac1f7620eb6bc38dbecf76f0 (run 51833748751). Duración medida en Android 10 y 17; 30/30 llamadas 400 sin sonar.
- merge risk: low (V001)
