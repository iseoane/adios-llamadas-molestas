# I0005: Fase 2: preparar los datos

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: la fase 1 validada en uso real y una base de datos que admite lo que necesita la fase 2.

La fase 2 se reparte en cinco iniciativas: I0005 (preparar los datos), [I0006](../I0006/plan.md) (silenciar números), [I0007](../I0007/plan.md) (¿quién era?), [I0008](../I0008/plan.md) (avisar de números sospechosos) e [I0009](../I0009/plan.md) (exportar, tema oscuro, ayuda según la marca y comprobación final). Se hacen en ese orden.

## Decisions

- 2026-12-24: Origen. El autor pidió preparar el proyecto y sus iniciativas. `CLAUDE.md` impide empezar esta fase hasta que el autor lo pida y la fase 1 cumpla su criterio de salida.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-25: Añadidos a la fase 2. El autor pidió dos: la relación con los fijos, en [I0008](../I0008/plan.md) y en el J002 de [I0007](../I0007/plan.md), y la ayuda según la marca del móvil, en el J004 de [I0009](../I0009/plan.md). Sus palabras están en esos planes. No ha pedido empezar la fase 2.

Duda para antes del brief de J003:

- Si la medición de estados no es fiable, usar `READ_CALL_LOG` como permiso opcional exige revisar la política vigente de Google Play.

## J001

- Status: awaiting-human
- Size: S: no cambia código; reúne y valora el uso real.
- Objective: Confirmar que la fase 1 funciona en el móvil del autor durante dos semanas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0004 y que el autor use la app dos semanas y comunique el resultado.
- Next step: Cuando el autor confirme el uso y pida la fase 2, registrar el resultado y revisar los planes I0005 a I0009.

### Acceptance

- El autor confirma dos semanas de uso sin fallos y con todos los 400 registrados.
- Los fallos encontrados tienen su corrección o una decisión del autor.
- No se suben al repositorio números ni datos reales de llamadas.

### Evidence

- None.

## J002

- Status: pending
- Size: M: primera migración de datos reales del usuario.
- Objective: La base de datos admite respuestas, números silenciados y duración sin perder el historial de la fase 1.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- La migración `1.sqm` conserva todos los eventos y ajustes de una base de la fase 1, comprobado con una prueba.
- Las tablas y columnas coinciden con la especificación de la fase 2; `colaborar` queda en falso.
- `Plazos` reúne todos los plazos y `ContextoRegla` lee el historial con un reloj inyectado.

### Evidence

- None.

## J003

- Status: pending
- Size: M: depende del ciclo de vida del proceso y de la fiabilidad medida en la fase 1.
- Objective: La app sabe si una llamada entrante se contestó y cuánto duró.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Una llamada contestada guarda su duración; una no contestada o no medible la deja nula.
- Si hace falta `READ_CALL_LOG`, es opcional, se explica al pedirlo y la app funciona sin él.

### Evidence

- None.
