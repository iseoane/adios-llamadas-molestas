# I0004: Fase 1: pantallas

Type: enhancement

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md), [pantallas](../../../docs/03-pantallas-fase1.md) y [lienzo](../../../docs/lienzo/README.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

Resultado: la fase 1 completa, lista para instalarla en el móvil del autor.

Empieza cuando [I0003](../I0003/plan.md) esté cerrada.

## Decisions

- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 1 pasa a cuatro iniciativas, cada una con un resultado que se puede probar e integrar por separado.
- 2026-12-24: Inicio. El autor escribió: "ok!, tienes autorizadas todas las iniciativas de la fase 1!". Inicia I0001, I0002, I0003 e I0004, en ese orden, y cubre integrarlas en `main` con la CI en verde.
- 2026-12-24: Lienzo. El autor eligió incorporar al repositorio público "Textos y pantallas". Sus textos prevalecen sobre los bocetos de `docs/03-pantallas-fase1.md`.
- 2026-12-24: Aprobación previa. El autor escribió: "Si a las 4 y esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado que es repo nuevo". El coordinador toma las decisiones abiertas de la fase 1 con la opción que recomienda y las anota aquí. No cubre gasto, publicar versiones ni salir de la fase 1.

Decisión que se presentará al autor con una propuesta antes de J001:

- La especificación añade a la bienvenida el permiso de estado del teléfono, que no está en el lienzo. Recomendación: pedirlo solo si la prueba técnica de I0003 demuestra que la medición es fiable.

## J001

- Status: blocked
- Size: M: fija el tema, los componentes y la navegación que usan todas las pantallas.
- Objective: El usuario entiende qué hace la app y activa el filtrado desde la bienvenida.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0003.
- Next step: Cuando I0003 esté cerrada, preparar el brief.

### Acceptance

- La bienvenida sigue el lienzo, sin el paso de contactos, y cada paso muestra su estado real, también al volver de los ajustes del sistema.
- "Continuar" solo exige el rol de filtrado; la bienvenida reaparece si se pierde el rol.
- Se muestra el aviso de no bloquear los 400 en la operadora ni en el teléfono.
- Los colores salen de los tokens de la paleta y los textos de `strings.xml`.
- Las zonas táctiles miden al menos 56 dp y la pantalla se puede usar con la letra al 200 %.

### Evidence

- None.

## J002

- Status: pending
- Size: M: dos pantallas con agrupación, resumen y estados vacíos.
- Objective: El usuario ve qué números le han llamado, qué hizo la app y por qué.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El historial agrupa por día, con la llamada más reciente arriba, y resume los 400 de los últimos siete días.
- Cada fila distingue la categoría con icono y palabra, no solo con color.
- El detalle muestra número, momento, qué hizo la app, por qué y otras llamadas del mismo número; un tiempo de timbre nulo dice "No disponible".
- Sin llamadas se muestra el texto de historial vacío.
- No aparecen los elementos del lienzo que son de las fases 2 y 3.
- Al tocar una notificación se abre el detalle de esa llamada.

### Evidence

- None.

## J003

- Status: pending
- Size: S: una pantalla de opciones sobre repositorios ya existentes y otra de texto fijo.
- Objective: El usuario cambia el modo, revisa sus permisos y consulta la licencia de la app.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- El modo elegido se guarda y se aplica a la siguiente llamada.
- Un permiso denegado se indica con palabras y lleva a donde se puede conceder.
- "Acerca de la app" muestra la versión, la GPLv3 con enlace al repositorio y el aviso de Fluent Emoji, sin conexión.
- No aparece "Ayudar a otras personas", que es de la fase 3.

### Evidence

- None.

## J004

- Status: pending
- Size: M: recorre todos los criterios de la fase en dos versiones de Android.
- Objective: Demostrar que la fase 1 cumple su especificación y dejarla lista para el móvil del autor.
- Depends on: J002, J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Todos los criterios de aceptación de la fase 1 se comprueban en el emulador, en Android 10 y en la última versión, con su resultado anotado.
- `docs/pruebas-manuales.md` permite repetir las pruebas y explica cómo instalar la app en un móvil real y hacer las dos semanas de uso.
- Las pantallas se recorren con TalkBack y con la letra al máximo, sin textos cortados ni acciones inaccesibles.
- El `README.md` describe lo que la app hace realmente.

### Evidence

- None.
