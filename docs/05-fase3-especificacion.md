# Fase 3 — Especificación: compartir entre usuarios

**Estado: aprobada por el autor el 29/12/2026.** Queda una decisión por tomar, en [Decisiones del autor](#decisiones-del-autor).

Objetivo: que quien quiera comparta sus llamadas de números desconocidos y que todos reciban avisos de los números que otras personas marcaron como publicidad o estafa. La decisión sobre cada llamada se sigue tomando en el móvil, y la app funciona igual sin conexión.

Se construye en la rama `fase-3`. `main` conserva la fase 2, sin el permiso `INTERNET`, hasta que el autor autorice la integración. Casi todo se desarrolla con el servidor en el ordenador y datos inventados.

La forma exacta de lo que se dicen la app y el servidor está en `contrato/README.md`.

Contexto: `docs/01-diseno-general.md`, secciones «Backend», «Privacidad y RGPD», «Antiabuso» e «Infraestructura». Donde este documento se aparta de él, manda este y lo dice en [Cambios sobre el diseño general](#cambios-sobre-el-diseño-general).

## Decisiones del autor

Del 29/12/2026, sobre el borrador:

| # | Decisión |
| --- | --- |
| 1 | Se comparten también las llamadas sin marcar, con los límites de [Qué llamadas se comparten](#qué-llamadas-se-comparten) |
| 2 | Recibe los avisos de otros también quien no comparte |
| 3 | El grupo de prueba instala un fichero de la app con un código de invitación, sin Google Play |
| 4 | **Pendiente:** quién figura como responsable de los datos y con qué contacto, que será público. Hace falta antes de tener datos de personas reales, no para programar |
| 5 | La seguridad se revisa con la skill de Cloudflare, la web se hace con técnicas modernas y se vigilan las normas de las tiendas. Ver [Seguridad](#seguridad), [Desarrollo moderno](#desarrollo-moderno) y [Normas de las tiendas](#normas-de-las-tiendas) |

## Alcance

Incluido:

- Permiso para compartir («Compartir con otros usuarios»), apagado hasta que la persona lo acepta.
- Envío de las llamadas nuevas de quien acepta, y borrado de lo compartido.
- Servidor: alta, recepción, reputación por número y lista de números marcados.
- Descarga de la lista y avisos «Otros usuarios marcaron este número».
- Silencio automático opcional de los móviles que marcó mucha gente.
- Datos que necesitará la fase 4, sin calcular nada con ellos.
- Web con la política de privacidad, el contacto y cómo reclamar un número mal marcado.
- Evaluación de impacto (EIPD), en borrador.

Excluido:

- Relacionar números entre sí, campañas, reputación de quien informa y ajuste de los pesos (fase 4).
- iPhone y publicación en las tiendas (fase 5).
- Preguntar al servidor por un número durante la llamada (ver «Cambios sobre el diseño general»).
- Cualquier página o consulta pública donde buscar un número.
- `READ_CALL_LOG` y detectar llamadas salientes.

## Qué se comparte

### Qué llamadas se comparten

Solo con el permiso dado, y solo las llamadas **posteriores** a darlo. Si se apaga y se vuelve a encender, cuentan desde la última vez.

| Llamada | ¿Se comparte? |
| --- | --- |
| Un 400 | Sí, salvo que la persona dijera «No era publicidad» |
| Un móvil marcado como publicidad o estafa | Sí |
| Un móvil sin marcar | Sí, salvo que hablaran más de un minuto |
| Un fijo marcado | Sí |
| Un fijo sin marcar, con aviso de sospechoso | Sí, salvo que hablaran más de un minuto |
| Otro fijo | No: muchos son de médicos, colegios o administraciones |
| Alguien que la persona dijo que conoce | Nunca |
| Un número de la agenda, o que no se pudo comprobar | Nunca |
| Un número silenciado a mano | Nunca, como ya decía la fase 2 |
| Ocultos, extranjeros, 800, 900 y tarificación especial | Nunca |

- La agenda se comprueba **otra vez justo antes de enviar**. Sin permiso de contactos, o si la consulta falla, no se envía nada: tampoco los 400.
- Las exclusiones miran el número, no solo esa llamada: si la persona dijo que lo conoce, o habló con él más de un minuto y no lo marcó, no sale ninguna de sus llamadas. Lo del minuto no vale para los 400, que no se pueden marcar: se comparten según la tabla.
- Si una llamada ya enviada deja de cumplir la tabla, se pide borrarla. Eso se hace también sin permiso para compartir o sin poder mirar la agenda: es borrar, no enviar.
- Al servidor no vuelve lo que vino de él: una llamada avisada por la lista de números marcados va sin `puntuacion`, y un fijo sin marcar que tenga ese aviso no se comparte, aunque el móvil también sospechara de él.
- La selección vive en `shared` y es una función sin efectos, con una prueba por fila de la tabla.

### Cuándo se envía

- Una llamada **sin marcar** espera a que pasen las 24 horas de `Plazos.RESPUESTA`. Así, quien contesta «Alguien que conozco» dentro del plazo no la ha compartido antes.
- Una llamada **marcada** sale en el siguiente envío. Si la respuesta cambia, se manda la corrección con el mismo identificador; si pasa a «Alguien que conozco», se pide borrarla. Si se retira la marca y no se puede mandar la corrección, porque no hay permiso o no se puede mirar la agenda, se pide borrar la llamada: la marca no se queda en el servidor.
- Los envíos se intentan cada 12 horas con conexión. Lo que no salga en 7 días desde que se podía enviar se descarta.

### Qué datos lleva cada llamada

| Dato | Ejemplo | Para qué | Fase |
| --- | --- | --- | --- |
| `id` | aleatorio | No contar dos veces un reintento | 3 |
| `numero` | `612345678` | Saber quién llama | 3 |
| `hora` | `2026-12-20T10` | Caducidad; relación con los 400. Redondeada a la hora, en UTC | 3 y 4 |
| `orden` | `2` | Qué llamada fue antes dentro de la misma hora | 4 |
| `resultado` | `PERDIDA` | Llamadas que nadie coge; `CONTESTADA`, `PERDIDA`, `SILENCIADA`, `RECHAZADA` o, si no se pudo medir, `DESCONOCIDO` | 3 y 4 |
| `conversacion` | `CORTA` | `NINGUNA` (menos de 5 s), `CORTA` (hasta 60 s) o `LARGA`. No se envía la duración | 3 |
| `timbre_s` | `12` | Reconocer el mismo marcador automático | 4 |
| `respuesta` | `PUBLICIDAD` | `PUBLICIDAD`, `ESTAFA` o nada | 3 |
| `puntuacion` y `senales` | `45`, `MISMA_FRANJA` | Medir qué señales aciertan. Sin `DEVOLUCION_SIN_EXITO` ni `CONVERSACION_REAL`, que cuentan algo que hizo la persona; si alguna sumó o restó, o si ya había marcado el número, tampoco va la puntuación | 4 |

Nunca se envían: el número o el nombre de la persona, su agenda, el modelo del móvil, la ubicación, la duración exacta ni lo que dijo sobre devolver una llamada.

El número de quien llama es un dato personal aunque sea de una empresa. Ningún texto dice que los datos sean anónimos: quien los envía va con un identificador aleatorio, y así lo explica la política de privacidad (hito 7).

### Identificador de quien comparte

- Al aceptar, el móvil genera un secreto aleatorio y lo da de alta. El servidor solo conserva su resumen criptográfico (SHA-256). Lo genera el móvil para que repetir un alta o una renovación cuya respuesta se perdió no deje a nadie fuera. No sale de ningún dato del móvil.
- Se renueva cada 90 días, y el servidor no lo admite antes de 85: si no, un solo móvil contaría como varias personas. No guarda qué identificador sustituye a cuál.
- El móvil conserva los secretos anteriores mientras duren sus llamadas en el servidor, para poder borrarlas.
- Para que nadie cuente dos veces tras una renovación, la app no vuelve a mandar la respuesta sobre un número que ya marcó en los últimos 90 días con otro identificador.

### Dejar de compartir

- Apagar el interruptor para los envíos al momento y descarta lo pendiente.
- Apagar no borra ni pregunta: lo ya compartido sigue hasta caducar. «Borrar lo que compartí» está en Ajustes mientras quede algo.
- El borrado quita las llamadas y los identificadores del servidor, y rehace la reputación de los números afectados. Sin conexión, queda pendiente y se dice.
- Desinstalar la app borra los secretos: lo compartido ya no se puede localizar y caduca a los 90 días. Lo advierte la política de privacidad (hito 7).

## Servidor

Carpeta `backend/`: TypeScript sobre Cloudflare Workers y D1, sin librerías en ejecución. Las reglas de «Alojamiento elegido» del diseño general siguen vigentes: datos en la UE, sin registros de peticiones, sin guardar direcciones IP y cálculo por partes.

El mismo Worker sirve la web, en `web/publico/`: inicio, `/privacidad` y `/reclamar`. Son ficheros que se contestan sin ejecutar el programa ni tocar la base. `herramientas/comprobar-web.py` los comprueba en la CI, y la política de la página es, palabra por palabra, la de [`privacidad/`](privacidad/politica-de-privacidad.md).

### API

Todo bajo `/v1`, con JSON. El secreto va en `Authorization: Bearer`.

| Petición | Qué hace |
| --- | --- |
| `POST /v1/alta` | Con un código de invitación, da de alta un secreto. Cada código vale una vez |
| `POST /v1/renovar` | Con un secreto en vigor, da de alta otro y retira el anterior |
| `POST /v1/llamadas` | Recibe hasta 100 llamadas, correcciones o bajas |
| `POST /v1/borrar` | Borra todo lo de ese secreto y el propio secreto |
| `GET /v1/lista?desde=<versión>` | Da los cambios desde esa versión, o la lista completa. Sin secreto |

- **Reintentos.** Repetir un lote no duplica nada: manda el `id` de cada llamada. Un `id` de otro dispositivo se rechaza.
- **Respuesta a un lote.** Dice qué llamadas acepta y cuáles rechaza para siempre, con el motivo. La app no reintenta las rechazadas.
- **Errores.** `400`: el lote está mal y se descarta. `401`: el secreto no vale; la app deja de enviar y lo dice en Ajustes. `429` y `503`, también cuando se agota el límite diario de D1: se reintenta respetando `Retry-After`.
- **Comprobaciones.** Número español válido y de un tipo admitido, hora de los últimos 9 días y no futura (con 5 minutos de margen), valores conocidos y respuesta solo con `conversacion` `CORTA` o `LARGA`. Un campo de más se rechaza.
- **Límites por identificador.** 200 llamadas y 20 respuestas al día.
- **Compatibilidad.** Un cambio que rompa el contrato va en `/v2`.

### Tablas

| Tabla | Contenido | Se borra |
| --- | --- | --- |
| `dispositivo` | Resumen del secreto, día de alta, día de retirada y contadores del día | Al borrar sus datos, o 90 días después de retirarse |
| `invitacion` | Resumen del código y si se ha usado | Al cerrar la prueba |
| `llamada` | Los datos de arriba y su dispositivo | A los 90 días |
| `reputacion_numero` | Personas que lo recibieron, que contestaron y que lo marcaron, última marca y estado | Al quedarse sin llamadas: como mucho, a los 90 días de la última |
| `version_lista` | Altas y bajas de cada versión | A los 30 días; quien venga de antes recibe la lista completa |
| `lista` | La lista completa, ya preparada, y la versión en vigor | Se sustituye una vez al día |
| `numero_excluido` | Números retirados tras una reclamación | A los 24 meses |
| `ajuste_servidor` | Los umbrales | No caduca |

Al empezar la fase 4 habrá, como mucho, los últimos 90 días de llamadas. Basta para campañas que duran días, y ampliar el plazo exigiría una razón que hoy no hay.

### Cuándo se marca un número

| Umbral | Valor inicial |
| --- | --- |
| Personas distintas que lo marcaron en 90 días | 5 |
| De quienes contestaron, cuántas lo marcaron | 20 % |
| Personas distintas para el silencio automático, solo móviles | 20 |
| Última marca, para seguir en la lista | 90 días |
| Última marca, para el silencio automático | 30 días |

- Publicidad y estafa suman juntas.
- Son valores de partida y viven en `ajuste_servidor`. El entorno de prueba usa 2 y 3 personas, y la app lo dice en esa versión: con un grupo pequeño nunca se llegaría a 5.
- Los 400 no entran en la lista: la app ya los trata.
- Una tarea programada rehace unos pocos números cada vez y prepara la lista. Servirla no recalcula nada.

### Contra el abuso

- Grupo de prueba: solo se comparte con un código de invitación.
- Antes de abrirla a cualquiera hace falta otra barrera. Play Integrity queda detrás de una interfaz y **no se construye en esta fase**: con la app instalada fuera de Google Play no reconoce la versión o la licencia, y la librería es propietaria.
- Las defensas contra campañas coordinadas y por reputación de quien informa son de la fase 4.

## Módulo `shared`

### Envío y lista

- `SelectorEnvio`: decide qué llamadas salen, cuándo y con qué datos.
- `ClienteServidor`: las cinco peticiones y lo que significa cada respuesta. Cada plataforma implementa solo `Conexion`, que manda una petición, no lanza errores ni sigue redirecciones.
- `Sincronizador`: envía, corrige, borra, renueva el identificador y baja la lista. No sabe nada de Android.
- Los plazos nuevos van en `Plazos`: `ENVIO_REINTENTOS` (7 días), `RENOVAR_IDENTIFICADOR` (90 días) y `SINCRONIZAR` (12 horas).

### Efecto de la lista en el aviso

`MotorReglas` suma las reglas. La lista no es una regla más: se aplica después de sumar, para que no se mezcle con lo que deduce el móvil.

| Situación | Resultado |
| --- | --- |
| Móvil en la lista | Rojo, puntuación mínima de 80 |
| Móvil en la lista con el que ya hubo una conversación de más de un minuto | Amarillo |
| Fijo en la lista, con o sin un 400 anterior | Amarillo |
| Número que la persona dijo que conoce | Sin aviso |
| Número que la persona marcó | Como en la fase 2: manda su respuesta |

- La puntuación es la mayor entre la del móvil y 80. Si la del móvil ya daba aviso por sí sola, suma 10, hasta 100.
- El motivo va el primero: «Otros usuarios marcaron este número como publicidad o estafa».
- La app nunca dice cuántas personas ni que el número incumple la norma.
- Con la lista de hace más de 14 días no se avisa ni se silencia por ella.

### Silencio automático

Interruptor «Silenciar lo que marcan muchas personas», apagado. Antes de activarlo se explica que **se pueden perder llamadas válidas**, dónde verlas y cómo deshacerlo; el aviso sigue junto al interruptor.

Una llamada se silencia por este camino solo si se cumple todo:

1. El interruptor está encendido y el número es un móvil marcado para silenciar.
2. La agenda se ha comprobado y el número no está. **Si no se pudo comprobar, suena**, al contrario que lo que silenció la propia persona.
3. La persona no dijo que lo conoce ni pulsó «Dejar de silenciar» en ese número.

La llamada se registra como silenciada, con su motivo, y su detalle ofrece «Dejar de silenciar». El aviso dice «Llamada silenciada: la marcaron otros usuarios».

El filtro no puede esperar a la base. Los números para silenciar van en una copia compacta en `filesDir`, como `numeros_silenciados`, que solo existe con el interruptor encendido. Si no se puede leer a tiempo, la llamada suena. Se mide con 50.000 números.

### Base de datos

Migración `3.sqm`, que conserva el historial, las respuestas y los números silenciados.

| Cambio | Notas |
| --- | --- |
| `evento_llamada.senales` | Las señales que se cumplieron; vacío en las llamadas anteriores |
| `envio` | Llamada, identificador del envío, estado, cuándo se envió y secreto usado |
| `numero_remoto` | Número, si es para silenciar y versión |
| `identificador` | Secreto, desde cuándo, si está retirado y hasta cuándo se conserva |

Ajustes nuevos: `colaborar_desde_ms`, `silencio_colectivo` (falso), `version_lista` y `lista_bajada_ms`, cuándo se bajó bien la lista por última vez. `colaborar` ya existe. `etiqueta_usuario.enviada` queda sin uso: el estado está en `envio`.

## App Android

### Permisos

- Entra `INTERNET`. `comprobarPermisos` deja de prohibirlo y sigue prohibiendo los demás.
- WorkManager puede añadir permisos que no se piden a la persona: ver la red, arrancar tras un reinicio y mantener el móvil despierto. El hito 4 los anota tal como salgan en el manifiesto combinado.
- Solo HTTPS. La versión de depuración admite HTTP hacia el ordenador, para el emulador.
- La dirección del servidor se elige al compilar. Sin ella, la app no se conecta y esconde lo de esta fase.

### Pantallas

Con los principios de `docs/03-pantallas-fase1.md`. Los textos definitivos se deciden con las capturas delante.

**«¿Compartes con otros usuarios?»** Es el último paso de la bienvenida. Lo que dice y en qué orden está en `docs/03-pantallas-fase1.md`, «Compartir con otros usuarios».

La lista de «Qué se comparte» y los datos que se envían se comprueban juntos: cada línea declara sus campos (`DatoCompartido`) y una prueba falla si el envío lleva uno que ninguna cuenta. El `id`, que es al azar, se exceptúa.

| Dónde | Cambio |
| --- | --- |
| Mis llamadas | A quien terminó la bienvenida sin que se le preguntara le sale una tarjeta, hasta que decide |
| Detalle | El motivo nuevo y, si se silenció por la lista, por qué y cómo deshacerlo |
| Ajustes, «Compartir con otros» | Apartado nuevo: compartir o no, silenciar lo que marcan muchos y borrar lo compartido |
| Ajustes, «Más» | «La app solo comparte llamadas si tú quieres.», con un enlace a la política de privacidad |

## Privacidad

- **Antes de que entre la primera persona real**, también en el grupo cerrado, tienen que estar terminadas la política de privacidad, la EIPD y la forma de reclamar, con el responsable identificado. Conviene que las revise alguien que sepa de protección de datos: estos borradores no lo sustituyen. Están en [`privacidad/`](privacidad/): la [política](privacidad/politica-de-privacidad.md), con la forma de reclamar, la [EIPD](privacidad/evaluacion-de-impacto.md) y las [declaraciones para Google](privacidad/declaraciones-google.md).
- La EIPD analiza al menos: los datos de quien llama, que no ha dado permiso; que la lista con números viaja a todos los móviles y que cualquiera que conozca la dirección puede bajarla; que Cloudflare atiende la petición fuera de donde guarda los datos; y que Cloudflare ve la dirección IP aunque el servidor no la guarde.
- Reclamar: un correo. Mientras se revisa, el número sale de la lista.
- Hasta entonces solo se usan números inventados o los de ejemplo del proyecto.

## Seguridad

Se usa la skill `security-audit`, de Cloudflare.

- **Modelo de amenazas:** `docs/threat-model.md`, con el formato que lee esa skill. Se escribe en el hito 1 y se corrige cuando cambia lo que protege. Dice quién puede atacar, qué se protege y qué tiene que cumplirse siempre.
- **En cada pull request** que toque el servidor, la conexión, los datos que se envían o la web: revisión del cambio. No se integra con un fallo confirmado de gravedad alta o crítica; los demás se corrigen o se anotan con su motivo.
- **Antes de la primera persona real:** auditoría completa del servidor y de la conexión de la app. Usa muchos agentes, así que se avisa al autor antes de lanzarla.

Reglas del servidor:

- Consultas a la base siempre con parámetros. Tamaño máximo del cuerpo y de cada campo, comprobado antes de procesarlo.
- Solo existen las cinco peticiones y los ficheros de la web, que solo se pueden pedir para verlos; lo demás responde `404`. Sin permisos para otras webs (CORS).
- Los errores no cuentan nada interno. Ni secretos ni números en los registros.
- Direcciones de vista previa apagadas (`preview_urls = false`): ejecutan el mismo código fuera de las reglas de la principal.
- Los secretos se guardan con `wrangler secret`, nunca en el repositorio. El entorno de prueba y el real no comparten base.
- Dependencias con versión exacta y fichero de bloqueo, instaladas sin ejecutar sus guiones.

Reglas de la app:

- Lo que manda el servidor no es de fiar: se comprueban tamaño, formato y tipo de cada número. Una lista manipulada no puede silenciar a un contacto ni a alguien que la persona dijo que conoce.
- El secreto vive en el almacenamiento privado de la app, fuera de las copias de seguridad, y nunca aparece en un registro ni en un aviso de error.

## Desarrollo moderno

- **Servidor:** TypeScript en modo estricto, módulos ES y lo que trae la plataforma (`fetch`, `URL`, `crypto.subtle`), sin librerías en ejecución. Las pruebas corren en el mismo motor que Cloudflare, no en una imitación.
- **Web:** se consulta Modern Web Guidance, de Google, antes de cada página. HTML y CSS del navegador, sin librerías, sin seguimiento, sin cookies y sin pedir nada a terceros. JavaScript, solo si algo no se puede hacer sin él. Se usan funciones que ya admiten todos los navegadores actuales.
- **Accesibilidad de la web:** WCAG 2.2 nivel AA, claro y oscuro, letra ampliable al 200 % y los mismos principios que la app.
- **App:** sigue con Compose y Kotlin. No se rehace nada de la fase 2 por modernizarlo.

## Normas de las tiendas

La app se publica en la fase 5, pero lo que piden las tiendas condiciona ya la fase 3. El plugin `app-store-compliance` se pasa al cerrar los hitos 4, 5 y 7. `docs/notas-tiendas.md` lleva el resultado y separa lo real de los falsos positivos.

| Norma | Qué hace la fase 3 |
| --- | --- |
| Avisar antes de recoger datos y pedir permiso expreso | La pregunta «¿Compartes con otros usuarios?» |
| La ficha de seguridad de los datos coincide con lo que hace la app | Sale de la tabla de [Qué datos lleva cada llamada](#qué-datos-lleva-cada-llamada) |
| Política de privacidad, también dentro de la app | Hito 7 |
| Poder borrar los datos | «Borrar lo que compartí». En el hito 7 se comprueba si Google exige además una vía web, aunque la app no crea cuentas |
| Justificar el permiso de contactos | Hito 7: se redacta la declaración. El selector de contactos de Android no sirve, porque hay que mirar la agenda con cada llamada |
| Código optimizado con R8 | Hito 8, junto con la firma |
| Verificación de desarrolladores de Android | Hito 8, ver [Hitos](#hitos) |

## Dependencias

Aprobadas con este documento. Se usa la última versión estable al añadirlas y queda fijada.

| Dependencia | Para qué | Licencia |
| --- | --- | --- |
| `androidx.work` (WorkManager) | Enviar y bajar la lista en segundo plano, con reintentos | Apache 2.0 |
| `wrangler` | Ejecutar el servidor en el ordenador y publicarlo. Solo desarrollo | MIT o Apache 2.0 |
| `typescript` | Lenguaje del servidor. Solo desarrollo | Apache 2.0 |
| `vitest` y `@cloudflare/vitest-plugin` | Pruebas del servidor. Solo desarrollo | MIT |

Para las conexiones se usa `HttpURLConnection`, que ya está en Android, en vez de Ktor: son cinco peticiones sencillas. El iPhone implementará la misma interfaz con lo que trae iOS.

## Cambios sobre el diseño general

Corregidos en `docs/01-diseno-general.md` el 29/12/2026.

| Diseño general | Fase 3 | Por qué |
| --- | --- | --- |
| Consulta al servidor durante la llamada, 500 ms | No se hace | Contaría al servidor quién llama a cada persona, también a quien no comparte. La lista descargada da el mismo aviso con unas horas de retraso |
| El evento lleva buzón, duración, tiempo de respuesta y devolución | Se quitan | Android no da el buzón; los demás no hacen falta para lo que se calcula |
| `respuesta_usuario` puede ser `conocido` | Nunca se envía | La pantalla promete no compartir las llamadas de quien conoces |
| El servidor comprueba el plazo de 24 horas para responder | Lo comprueba el móvil | El dato lo mandaría el propio móvil, así que no probaría nada |
| Ktor Client en `shared` | Interfaz propia | Una dependencia menos |
| Play Integrity en cada lote | Códigos de invitación | No sirve fuera de Google Play |
| La reputación de un número se conserva 12 meses después de la última actividad | Se borra al quedarse sin llamadas: como mucho, a los 90 días de la última | Sin llamadas no hay nada que contar, y guardar el número solo diría que alguien lo compartió |
| El servidor reutiliza `shared` compilado a JavaScript | TypeScript propio; los dos lados pasan los mismos casos de prueba | El servidor necesita muy poco de `shared`: ver `docs/notas-servidor.md` |

## Hitos

Cada uno se integra en `fase-3` con su pull request y la CI en verde.

| Hito | Qué deja hecho |
| --- | --- |
| 0. Prueba corta | Si el servidor y su base funcionan en el ordenador sin cuenta de Cloudflare, y si compensa compilar `shared` a JavaScript. Resultado en `docs/notas-servidor.md` |
| 1. Contrato | Modelo de amenazas, selección de llamadas, datos y casos de prueba en JSON que pasan igual Kotlin y TypeScript |
| 2. Servidor: recibir | Alta, renovación, llamadas y borrado |
| 3. Servidor: lista | Reputación, umbrales, caducidades y lista por versiones |
| 4. App: conexión | Migración, envío, borrado y lista, contra el servidor del ordenador |
| 5. App: avisos y pantallas | Efecto de la lista, permiso y Ajustes. Capturas al autor |
| 6. Silencio automático | Copia rápida, aviso previo y medida de tiempos |
| 7. Web y privacidad | Páginas, borradores de la política y la EIPD, y declaraciones para Google |
| 8. Puesta en marcha | Auditoría de seguridad completa, cuenta de Cloudflare, firma propia, `herramientas/crear-codigos.sh <cuántos>` (se ejecuta en el ordenador del autor con su sesión de Cloudflare, enseña los códigos una sola vez y guarda en el servidor solo su resumen), R8, medidas reales y grupo de prueba. **Necesita al autor** |

Tareas de preparación, dentro del primer hito que las necesite:

- La guarda de paquetes de isSWF pide declarar `lockedInstalls` antes de instalar nada con `npm`.
- `comprobarCabeceras` mira también los `.ts`, y la CI prueba `backend/`.
- La app de otras personas no puede ir firmada con la clave de depuración de un ordenador. Hace falta una clave propia, fuera del repositorio. **Al cambiar de firma, Android obliga a desinstalar la app anterior y se pierde su historial**, también en el móvil del autor: se decide cómo hacerlo en el hito 8.
- Google empieza en enero de 2027 a exigir que las apps sean de un desarrollador verificado, también fuera de su tienda y de forma gradual por países. Lo instalado por cable queda fuera. Para el grupo de prueba basta la [cuenta gratuita de distribución limitada](https://developer.android.com/developer-verification/guides/limited-distribution), hasta 50 móviles; la abre el autor en el hito 8.

## Pruebas

- `commonTest`: una por fila de las tablas de «Qué llamadas se comparten» y «Efecto de la lista en el aviso»; los plazos justo antes y justo después, con reloj falso; la renovación sin contar dos veces.
- Migración desde las bases de las versiones 1, 2 y 3.
- Servidor: repetir un lote, corregir, borrar, exceder límites, cada umbral por debajo y en su valor, caducidades y lista completa o por cambios.
- Emulador contra el servidor local: compartir, marcar desde varios móviles simulados, recibir el aviso, quedarse sin conexión y borrar.
- `herramientas/probar-llamadas-400.sh` con la lista cargada y el silencio automático encendido.

## Criterios de aceptación

- [ ] Sin dar permiso no sale ninguna llamada del móvil, comprobado mirando lo que recibe el servidor.
- [ ] Al dar permiso solo se envían llamadas posteriores.
- [ ] Una llamada de alguien que la persona dijo que conoce, de la agenda o silenciada a mano no se envía nunca.
- [ ] Sin poder comprobar la agenda no se envía nada.
- [ ] Todo lo que se envía aparece en la pantalla de permiso.
- [ ] Repetir un envío no cambia ningún recuento.
- [ ] «Borrar lo que compartí» deja el servidor sin nada de esa persona y corrige los números afectados.
- [ ] Un número marcado por 4 personas no sale en la lista; con 5 y la proporción mínima, sí.
- [ ] Un móvil de la lista **suena** y recibe aviso rojo con su motivo; un fijo, amarillo.
- [ ] Con el silencio automático apagado, ningún número de la lista se silencia.
- [ ] Encendido, un número para silenciar no suena, sale en «Mis llamadas» y se puede deshacer; si no se pudo comprobar la agenda, suena.
- [ ] Con 50.000 números en la lista, el filtro responde en menos de 500 ms en las 30 llamadas de prueba.
- [ ] Sin conexión, o con el servidor caído, la app filtra y avisa como en la fase 2.
- [ ] Actualizar desde la fase 2 conserva historial, respuestas, silenciados y ajustes.
- [ ] Las pantallas nuevas se leen bien en oscuro, con la letra al 200 % y con TalkBack.
- [ ] Ningún pull request se integró con un fallo de seguridad confirmado alto o crítico, y la auditoría completa está hecha antes de la primera persona real.
- [ ] La web no carga nada de terceros ni guarda cookies, y cumple WCAG 2.2 AA.
- [ ] `docs/notas-tiendas.md` no deja sin resolver ninguna norma que dependa de esta fase.
- [ ] La política de privacidad, la EIPD y la forma de reclamar están terminadas antes de la primera persona real.

Criterio de salida de la fase: un grupo cerrado de personas compartiendo sus llamadas.
