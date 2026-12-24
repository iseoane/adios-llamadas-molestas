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
- 2026-12-24: Permisos de la bienvenida (coordinador, con la aprobación previa). Las mediciones de I0003 cambian dos cosas: vuelve el paso "Contactos" del lienzo y se añade un cuarto, el estado del teléfono, porque saber si se contestó es fiable. Solo el primer paso es obligatorio.
- 2026-12-24: Textos que faltan en el lienzo (coordinador, con la aprobación previa). El autor los verá en su móvil al final de la fase y puede cambiarlos.
  - Bienvenida, paso 4: "Llamadas contestadas", "Para saber si contestaste. La app nunca llama por ti.", botón "Permitir". Bajo los pasos: "Solo el primer paso es obligatorio." Aviso: "No bloquees los números 400 en tu móvil ni con tu operadora: la app no podría verlos."
  - Permiso que Android ya no deja preguntar: "Permítelo en los ajustes del móvil.", botón "Abrir ajustes".
  - Resultado en las filas: "No sonó" (silenciada), "La app colgó" (rechazada), "Contestaste", "No contestaste" (perdida) y "Sonó" (sin dato).
  - Resumen semanal: "1 llamada de publicidad frenada" en singular; "Ninguna llamada de publicidad" si no hubo; la segunda línea es "No ha sonado ninguna." solo si es verdad y, si alguna sonó, "1 sonó." o "2 sonaron."
  - Detalle: "La app colgó esta llamada: tu móvil no sonó.", "La app te avisó y dejó sonar esta llamada.", "La app no pudo frenar esta llamada: tu móvil sonó." y, para un desconocido, "Este número no está en tus contactos. La app dejó sonar la llamada."
  - Detalle, "Cuánto sonó": "Unos 27 segundos" o "No disponible"; no aparece si el móvil no sonó. El valor es aproximado y el texto lo dice.
  - Detalle, otras llamadas: "Es la primera vez que llama este número." si no hay más.
  - Historial vacío: "Aún no hay llamadas de números desconocidos."
  - Ajustes: "Protección desactivada", "La app no puede frenar llamadas.", botón "Activar", sin el rol; "Falta algún permiso", con una fila por cada uno y su efecto: Contactos, "Solo se guardan las llamadas 400."; Avisos, "No verás lo que frena la app."; Llamadas contestadas, "No sabrás si contestaste."
- 2026-12-24: Detalles del historial (coordinador, con la aprobación previa), propuestos en el intento A001 de J002. Con 400 que sonaron y ninguno frenado, el resumen dice "Ninguna llamada de publicidad frenada". Sin ningún 400 no hay segunda línea y con el historial vacío no hay resumen. "Esta semana" son hoy y los seis días anteriores. El pie va al final de la lista. Un segundo se escribe "Alrededor de 1 segundo". El botón "Ajustes" llega con J003.
- 2026-12-24: Textos que afirmaban de más (coordinador, con la aprobación previa; F1 y F2 de la revisión V001 de J002). Sustituyen a los de arriba: "La app dejó sonar esta llamada, como elegiste.", "Este número no estaba en tus contactos. La app dejó sonar la llamada." y "No hay más llamadas de este número en la app." Si la base no se puede leer: "No se han podido leer tus llamadas. Cierra la app y vuelve a abrirla."
- 2026-12-24: Detalles de Ajustes (coordinador, con la aprobación previa), propuestos en el intento A001 de J003. Al volver a la app sin el rol sigue mandando la bienvenida, que ya explica cómo activarlo; "Protección desactivada" queda para cuando el rol se pierde con Ajustes delante. "No te avisará: …" explica qué falta para avisar de desconocidos. Si los ajustes no se pueden leer: "No se han podido leer tus ajustes. Cierra la app y vuelve a abrirla."; si un cambio no se guarda: "No se ha podido guardar el cambio."
- 2026-12-24: Avisos y licencias (coordinador, con la aprobación previa; revisión V001 de J003). "Avisos" cuenta como pendiente también si está bloqueado su canal, en Ajustes y en la bienvenida. "Acerca de la app" muestra además los avisos de Feather (de donde parten el engranaje y el teléfono del lienzo), de ThreeTen (dentro de Kotlin) y el texto completo de la GPLv3.
- 2026-12-24: Número oculto en Android 17 (coordinador, con la aprobación previa). El emulador de Android 17 entrega el texto `#` en lugar de un número nulo y la app lo guarda como desconocido, como dice la tabla de la especificación. No se cambia: hay que ver antes qué entrega un móvil real, y la guía lo incluye.
- Operator 2026-12-24: retrospective accepted. Registro: `.isswf/retrospectives/fase-1.md`. Al cierre se había propuesto sin respuesta.

## J001

- Status: completed
- Size: M: fija el tema, los componentes y la navegación que usan todas las pantallas.
- Objective: El usuario entiende qué hace la app y activa el filtrado desde la bienvenida.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- La bienvenida sigue el lienzo, con un cuarto paso para el estado del teléfono, y cada paso muestra su estado real, también al volver de los ajustes del sistema.
- "Continuar" solo exige el rol de filtrado; la bienvenida reaparece si se pierde el rol.
- Se muestra el aviso de no bloquear los 400 en la operadora ni en el teléfono.
- Los colores salen de los tokens de la paleta y los textos de `strings.xml`.
- Las zonas táctiles miden al menos 56 dp y la pantalla se puede usar con la letra al 200 %.

### Evidence

- V002 pass; ./gradlew build con sello; bienvenida probada en Android 10 y 17 con capturas
- merge risk: medium (V002)

## J002

- Status: completed
- Size: M: dos pantallas con agrupación, resumen y estados vacíos.
- Objective: El usuario ve qué números le han llamado, qué hizo la app y por qué.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El historial agrupa por día, con la llamada más reciente arriba, y resume los 400 de los últimos siete días.
- Cada fila distingue la categoría con icono y palabra, no solo con color.
- El detalle muestra número, momento, qué hizo la app, por qué y otras llamadas del mismo número; si sonó y no se pudo medir cuánto, dice "No disponible".
- Sin llamadas se muestra el texto de historial vacío.
- No aparecen los elementos del lienzo que son de las fases 2 y 3.
- Al tocar una notificación se abre el detalle de esa llamada.
- Si el aviso no trae identificador, o esa llamada no existe en la base, la app se abre en el historial y no falla (F2 de la revisión V001 de I0003/J003).
- Al abrir la app en Android 10, las barras del sistema se ven claras y con iconos oscuros desde el primer momento (F4 de la revisión V002 de J001).

### Evidence

- V002 pass; ./gradlew build con sello; historial, detalle y avisos probados en Android 10 y 17 con capturas
- merge risk: medium (V002)

## J003

- Status: completed
- Size: S: una pantalla de opciones sobre repositorios ya existentes y otra de texto fijo.
- Objective: El usuario cambia el modo, revisa sus permisos y consulta la licencia de la app.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El modo elegido se guarda y se aplica a la siguiente llamada.
- Un permiso denegado se indica con palabras y lleva a donde se puede conceder.
- "Acerca de la app" muestra la versión, la GPLv3 con enlace al repositorio y el aviso de Fluent Emoji, sin conexión.
- No aparece "Ayudar a otras personas", que es de la fase 3.

### Evidence

- V002 pass; ./gradlew build con sello; 30 pruebas de pantalla en Android 10 y 17; ajustes y permisos recorridos con capturas
- merge risk: medium (V002)

## J004

- Status: completed
- Size: M: recorre todos los criterios de la fase en dos versiones de Android.
- Objective: Demostrar que la fase 1 cumple su especificación y dejarla lista para el móvil del autor.
- Depends on: J002, J003
- Brief: [brief-r1.md](jobs/J004/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Todos los criterios de aceptación de la fase 1 se comprueban en el emulador, en Android 10 y en la última versión, con su resultado anotado.
- `docs/pruebas-manuales.md` permite repetir las pruebas y explica cómo instalar la app en un móvil real y hacer las dos semanas de uso.
- Las pruebas en un móvil real incluyen medir cuánto tarda la respuesta en frío, también con perfil de trabajo si lo hay y con dos 400 seguidos y avisos activos (límite F3 de la revisión V001 de I0003/J002: el plazo se queda en 500 ms).
- Las pantallas se recorren con TalkBack y con la letra al máximo, sin textos cortados ni acciones inaccesibles.
- El `README.md` describe lo que la app hace realmente.
- "Base que falla", en `docs/pruebas-manuales.md`, comprueba también el mensaje del historial y del detalle, y cierra la app con `am force-stop` (F6 de la revisión V002 de J002).

### Evidence

- V003 pass sobre 191af0c; PR #6 integrado en `main` (53692d8) con la CI en verde sobre d20c615 (run 51670743389); cierre comprobado en este equipo ([close-verification.json](close-verification.json)); criterios de la fase 1 comprobados en Android 10 y 17; 31 pruebas de pantalla
- merge risk: low (V003). Sin probar en un móvil real, ni en Android 11 a 16, ni con TalkBack: queda para el autor, con la guía de `docs/pruebas-manuales.md`.
