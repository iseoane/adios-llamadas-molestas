# I0002: Fase 1: reconocer y guardar llamadas

Type: enhancement

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md), [pantallas](../../../docs/03-pantallas-fase1.md) y [lienzo](../../../docs/lienzo/README.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

Resultado: la lógica compartida clasifica un número, decide si es publicidad y guarda la llamada, todo con pruebas y sin pantallas.

Empieza cuando [I0001](../I0001/plan.md) esté cerrada.

## Decisions

- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 1 pasa a cuatro iniciativas, cada una con un resultado que se puede probar e integrar por separado.
- 2026-12-24: Inicio. El autor escribió: "ok!, tienes autorizadas todas las iniciativas de la fase 1!". Inicia I0001, I0002, I0003 e I0004, en ese orden, y cubre integrarlas en `main` con la CI en verde.
- 2026-12-24: Número oculto. El coordinador explicó que Android no entrega esas llamadas a `CallScreeningService` y preguntó qué hacer con el criterio. El autor eligió "Quitarlo de la fase 1".
- 2026-12-24: Aprobación previa. El autor escribió: "Si a las 4 y esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado que es repo nuevo". El coordinador toma las decisiones abiertas de la fase 1 con la opción que recomienda y las anota aquí. No cubre gasto, publicar versiones ni salir de la fase 1.
- 2026-12-24: Dependencias de J003 (coordinador, con la aprobación previa). Se usa `coroutines-extensions`, módulo del propio SQLDelight (Apache 2.0), para leer como `Flow`. No hacen falta `kotlinx-datetime` ni el plugin de serialización.
- Operator 2026-12-24: retrospective accepted. Registro: `.isswf/retrospectives/fase-1.md`. Al cierre se había propuesto sin respuesta.

## J001

- Status: completed
- Size: S: función pura con una tabla de casos cerrada.
- Objective: `NormalizadorTelefono` en `shared` limpia y clasifica los números españoles según la especificación.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Hay pruebas para cada fila de la tabla de tipos, con y sin prefijo internacional y con separadores.
- Las entradas nulas o vacías dan `OCULTO`; las que llevan letras dan `DESCONOCIDO`, sin excepciones.
- Los números de otros países dan `INTERNACIONAL` y conservan el número completo.

### Evidence

- V001 pass; sello de ./gradlew build en la punta de la rama; merge risk: medium (V001)
- merge risk: medium (V001)

## J002

- Status: completed
- Size: S: contratos pequeños y una sola regla, sin entrada ni salida.
- Objective: `MotorReglas` evalúa reglas extensibles y `ReglaPrefijoComercial` reconoce los 400.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Un 400 da puntuación 100, categoría `COMERCIAL` y el motivo de la especificación.
- Cualquier otro tipo de número da puntuación 0 y categoría `NINGUNA`.
- La suma de varias reglas se limita a 100 y junta los motivos, probado con reglas de prueba.
- `ContextoRegla` existe como interfaz de solo lectura para la fase 2.

### Evidence

- V001 pass sin hallazgos; sello de ./gradlew build en la punta de la rama; merge risk: low (V001)
- merge risk: low (V001)

## J003

- Status: completed
- Size: M: define el esquema persistente que heredará la fase 2.
- Objective: El historial y los ajustes se guardan en el móvil con SQLDelight, detrás de repositorios de `shared`.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Las tablas, las columnas, los índices y los valores por defecto coinciden con la especificación.
- Los motivos se guardan y se leen como lista JSON sin pérdida, también con tildes y comillas.
- Las consultas dan el historial reciente, un evento, las llamadas del mismo número y los 400 de los últimos siete días.
- Las pruebas usan una base real en memoria y el esquema queda preparado para verificar migraciones.

### Evidence

- V001 pass sobre 62a717c; PR #4 integrado en `main` (53c8ec5) con la CI en verde sobre 56023cb (run 51582142415); cierre comprobado en este equipo ([close-verification.json](close-verification.json)).
- merge risk: medium (V001); F1 se corrige en I0003/J002.
