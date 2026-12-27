# I0013: Fase 2: pasar de fase-2 a main

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md).

Resultado: la fase 2 llega a `main` cuando la fase 1 ha demostrado que funciona en el uso real.

No está iniciada. Necesita la confirmación del autor y una autorización aparte para integrar en `main`.

## Decisions

- 2026-12-25: Origen. El autor escribió: "Las dos semanas de uso son condición para pasar a main, no para empezar." J001 recoge el antiguo J001 de [I0005](../I0005/plan.md).
- 2026-12-25: Pendiente de móvil real (coordinador). La fase 2 se prueba solo en emulador, por decisión del autor. Las imágenes usadas no traen TalkBack: lo que no se haya podido probar se reúne en J002.
- 2026-12-25: Empieza el uso real. El autor escribió: "la fase 1 ya esta instalada dese hace 1 horas aprox..". Las dos semanas se cumplen el 2027-01-08. El autor sabe que la condición es de prudencia, no técnica, y que puede cambiarla.

## J001

- Status: awaiting-human
- Size: S: no cambia código; reúne y valora el uso real.
- Objective: Confirmar que la fase 1 funciona en el móvil del autor durante dos semanas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: En uso desde el 2026-12-25. Falta que el autor comunique el resultado, a partir del 2027-01-08 o cuando él decida.
- Next step: Cuando el autor confirme el uso, registrar el resultado.

### Acceptance

- El autor confirma dos semanas de uso sin fallos y con todos los 400 registrados.
- Los fallos encontrados tienen su corrección o una decisión del autor.
- No se suben al repositorio números ni datos reales de llamadas.

### Evidence

- None.

## J002

- Status: pending
- Size: M: integra toda la fase y repasa lo que el emulador no demuestra.
- Objective: `main` contiene la fase 2, sin perder el historial de quien actualiza.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando J001 termine, I0005 a I0009 estén cerradas y el autor autorice integrar en `main`.

### Acceptance

- El autor autoriza la integración en `main`.
- Lo que la fase 2 dejó sin probar en emulador está probado o tiene una decisión del autor.
- Actualizar desde la fase 1 conserva el historial y los ajustes.
- Cada fila de la tabla de comprobación cita su fichero de salida guardado o dice «No probado», y se entrega con un commit por versión de Android.

### Evidence

- None.
