# I0013: Fase 2: pasar de fase-2 a main

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md).

Resultado: la fase 2 llega a `main` cuando la fase 1 ha demostrado que funciona en el uso real.

Iniciada el 2026-12-29, con la autorización del autor para integrar en `main`.

## Decisions

- 2026-12-25: Origen. El autor escribió: "Las dos semanas de uso son condición para pasar a main, no para empezar." J001 recoge el antiguo J001 de [I0005](../I0005/plan.md).
- 2026-12-25: Pendiente de móvil real (coordinador). La fase 2 se prueba solo en emulador, por decisión del autor. Las imágenes usadas no traen TalkBack: lo que no se haya podido probar se reúne en J002.
- 2026-12-25: Empieza el uso real. El autor escribió: "la fase 1 ya esta instalada dese hace 1 horas aprox..". Las dos semanas se cumplen el 2027-01-08. El autor sabe que la condición es de prudencia, no técnica, y que puede cambiarla.
- 2026-12-29: Paso a `main`. El autor escribió: "vale pues haz merge de la fase 2 con main, autorizado!". Lo decidió sin completar las dos semanas y sabiendo que siguen pendientes TalkBack, el tema oscuro y las llamadas reales en su móvil; se repasan después.
- Coordinator 2026-12-30: retrospective skipped at close (no answer). No consta que se propusiera al cerrar; era solo el paso a `main` de la fase 2, que ya tiene la suya.

## J001

- Status: completed
- Size: S: no cambia código; reúne y valora el uso real.
- Objective: Confirmar que la fase 1 funciona en el móvil del autor durante dos semanas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: None. Cerrado por decisión del autor el 2026-12-29, sin cumplir las dos semanas (ver `Decisions`).

### Acceptance

- El autor confirma dos semanas de uso sin fallos y con todos los 400 registrados.
- Los fallos encontrados tienen su corrección o una decisión del autor.
- No se suben al repositorio números ni datos reales de llamadas.

### Evidence

- Criterio de las dos semanas: no cumplido. Uso real desde el 2026-12-25 y cierre el 2026-12-29 por decisión del autor, que lo sustituye (ver `Decisions`).
- En el móvil del autor, el 2026-12-29: la fase 2 instalada y las 187 pruebas automáticas pasan, una de ellas al repetirla. Sin comprobar: llamadas reales, TalkBack y tema oscuro.

## J002

- Status: completed
- Size: M: integra toda la fase y repasa lo que el emulador no demuestra.
- Objective: `main` contiene la fase 2, sin perder el historial de quien actualiza.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: None.

### Acceptance

- El autor autoriza la integración en `main`.
- Lo que la fase 2 dejó sin probar en emulador está probado o tiene una decisión del autor.
- Actualizar desde la fase 1 conserva el historial y los ajustes.
- Cada fila de la tabla de comprobación cita su fichero de salida guardado o dice «No probado», y se entrega con un commit por versión de Android.

### Evidence

- Integrada en `main` con el PR #20 (6c15356) el 2026-12-29, con la CI y `./gradlew build` en verde y la autorización del autor (ver `Decisions`). Se hizo sin brief ni revisión aparte: el contenido ya se había revisado al llegar a `fase-2`, salvo los tres últimos commits.
- Actualizar desde la fase 1 conserva historial y ajustes en Android 10 y 17: evidencia de I0009/J003.
- No probado: llamadas reales, TalkBack y tema oscuro en un móvil. El autor decidió repasarlos después.
