# Fase 3 — Especificación: compartir entre usuarios

**Estado: borrador del 29/12/2026, sin aprobar.** No se programa nada hasta que el autor lo apruebe. Lo que falta por decidir está en [Decisiones pendientes](#decisiones-pendientes); el resto está escrito con la opción recomendada en cada una.

Objetivo: que quien quiera comparta sus llamadas de números desconocidos y que todos reciban avisos de los números que otras personas marcaron como publicidad o estafa. La decisión sobre cada llamada se sigue tomando en el móvil, y la app funciona igual sin conexión.

Se construye en la rama `fase-3`. `main` conserva la fase 2, sin el permiso `INTERNET`, hasta que el autor autorice la integración. Casi todo se desarrolla con el servidor en el ordenador y datos inventados.

Contexto: `docs/01-diseno-general.md`, secciones «Backend», «Privacidad y RGPD», «Antiabuso» e «Infraestructura». Donde este documento se aparta de él, manda este y lo dice en [Cambios sobre el diseño general](#cambios-sobre-el-diseño-general).

## Decisiones pendientes

| # | Pregunta | Recomendación |
| --- | --- | --- |
| 1 | ¿Se comparten también llamadas sin marcar, o solo las que la persona marca? | También sin marcar, con los límites de [Qué llamadas se comparten](#qué-llamadas-se-comparten). Sin ellas, la fase 4 no tiene con qué relacionar los números |
| 2 | ¿Recibe los avisos de otros también quien no comparte? | Sí, y puede apagarlo |
| 3 | ¿Cómo instala la app el grupo de prueba? | Con un fichero de la app y un código de invitación, sin Google Play |
| 4 | ¿Quién figura como responsable de los datos y con qué contacto? | Sin recomendación: lo decide el autor y será público. Hace falta antes de tener datos de personas reales, no para programar |

La 1 condiciona el servidor, el envío y la pantalla de permiso: se contesta antes de empezar el hito 1.

## Alcance

Incluido:

- Permiso para compartir («Ayudar a otras personas»), apagado hasta que la persona lo acepta.
- Envío de las llamadas nuevas de quien acepta, y borrado de lo compartido.
- Servidor: alta, recepción, reputación por número y lista de números marcados.
- Descarga de la lista y avisos «Varias personas marcaron este número».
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
| Un fijo marcado, o con aviso de sospechoso | Sí |
| Otro fijo | No: muchos son de médicos, colegios o administraciones |
| Alguien que la persona dijo que conoce | Nunca |
| Un número de la agenda, o que no se pudo comprobar | Nunca |
| Un número silenciado a mano | Nunca, como ya decía la fase 2 |
| Ocultos, extranjeros, 800, 900 y tarificación especial | Nunca |

- La agenda se comprueba **otra vez justo antes de enviar**. Sin permiso de contactos, o si la consulta falla, no se envía nada: tampoco los 400.
- Las exclusiones miran el número, no solo esa llamada: si la persona dijo que lo conoce, no sale ninguna de sus llamadas.
- La selección vive en `shared` y es una función sin efectos, con una prueba por fila de la tabla.

### Cuándo se envía

- Una llamada **sin marcar** espera a que pasen las 24 horas de `Plazos.RESPUESTA`. Así, quien contesta «Alguien que conozco» dentro del plazo no la ha compartido antes.
- Una llamada **marcada** sale en el siguiente envío. Si la respuesta cambia, se manda la corrección con el mismo identificador; si pasa a «Alguien que conozco», se pide borrarla.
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
| `puntuacion` y `senales` | `45`, `MISMA_FRANJA` | Medir qué señales aciertan. Sin `DEVOLUCION_SIN_EXITO`, que cuenta algo que hizo la persona | 4 |

Nunca se envían: el número o el nombre de la persona, su agenda, el modelo del móvil, la ubicación, la duración exacta ni lo que dijo sobre devolver una llamada.

El número de quien llama es un dato personal aunque sea de una empresa. Ningún texto dice que los datos sean anónimos: quien los envía va con un identificador aleatorio, y así se explica.

### Identificador de quien comparte

- Al aceptar, el servidor da un secreto aleatorio. El móvil lo guarda y el servidor solo conserva su resumen criptográfico (SHA-256). No sale de ningún dato del móvil.
- Se renueva cada 90 días. El servidor no guarda qué identificador sustituye a cuál.
- El móvil conserva los secretos anteriores mientras duren sus llamadas en el servidor, para poder borrarlas.
- Para que nadie cuente dos veces tras una renovación, la app no vuelve a mandar la respuesta sobre un número que ya marcó en los últimos 90 días con otro identificador.

### Dejar de compartir

- Apagar el interruptor para los envíos al momento y descarta lo pendiente.
- La app pregunta entonces si se borra también lo ya compartido. «Borrar lo que compartí» sigue en Ajustes mientras quede algo.
- El borrado quita las llamadas y los identificadores del servidor, y rehace la reputación de los números afectados. Sin conexión, queda pendiente y se dice.
- Desinstalar la app borra los secretos: lo compartido ya no se puede localizar y caduca a los 90 días. La pantalla de permiso lo advierte.

## Servidor

Carpeta `backend/`: TypeScript sobre Cloudflare Workers y D1, sin librerías en ejecución. Las reglas de «Alojamiento elegido» del diseño general siguen vigentes: datos en la UE, sin registros de peticiones, sin guardar direcciones IP y cálculo por partes.

### API

Todo bajo `/v1`, con JSON. El secreto va en `Authorization: Bearer`.

| Petición | Qué hace |
| --- | --- |
| `POST /v1/alta` | Con un código de invitación, da un secreto. Cada código vale una vez |
| `POST /v1/renovar` | Con un secreto en vigor, da otro nuevo y retira el anterior |
| `POST /v1/llamadas` | Recibe hasta 100 llamadas, correcciones o bajas |
| `POST /v1/borrar` | Borra todo lo de ese secreto y el propio secreto |
| `GET /v1/lista?desde=<versión>` | Da los cambios desde esa versión, o la lista completa. Sin secreto |

- **Reintentos.** Repetir un lote no duplica nada: manda el `id` de cada llamada. Un `id` de otro dispositivo se rechaza.
- **Respuesta a un lote.** Dice qué llamadas acepta y cuáles rechaza para siempre, con el motivo. La app no reintenta las rechazadas.
- **Errores.** `400`: el lote está mal y se descarta. `401`: el secreto no vale; la app deja de enviar y lo dice en Ajustes. `429` y `503`, también cuando se agota el límite diario de D1: se reintenta respetando `Retry-After`.
- **Comprobaciones.** Número español válido y de un tipo admitido, hora de los últimos 9 días y no futura, valores conocidos y respuesta solo con `conversacion` `CORTA` o `LARGA`. Un campo de más se rechaza.
- **Límites por identificador.** 200 llamadas y 20 respuestas al día.
- **Compatibilidad.** Un cambio que rompa el contrato va en `/v2`.

### Tablas

| Tabla | Contenido | Se borra |
| --- | --- | --- |
| `dispositivo` | Resumen del secreto, alta, retirada y contadores del día | Al borrar sus datos, o 90 días después de retirarse |
| `invitacion` | Resumen del código y si se ha usado | Al cerrar la prueba |
| `llamada` | Los datos de arriba y su dispositivo | A los 90 días |
| `reputacion_numero` | Personas que lo recibieron, que contestaron y que lo marcaron, última marca y estado | A los 12 meses sin actividad |
| `version_lista` | Altas y bajas de cada versión | A los 30 días; quien venga de antes recibe la lista completa |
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
- `ClienteServidor`: interfaz con las cinco peticiones. La implementa cada plataforma.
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
- El motivo va el primero: «Varias personas marcaron este número como publicidad o estafa».
- La app nunca dice cuántas personas ni que el número incumple la norma.
- Con la lista de hace más de 14 días no se avisa ni se silencia por ella.

### Silencio automático

Interruptor «Silenciar lo que marcan muchas personas», apagado. Antes de activarlo se explica que **se pueden perder llamadas válidas**, dónde verlas y cómo deshacerlo; el aviso sigue junto al interruptor.

Una llamada se silencia por este camino solo si se cumple todo:

1. El interruptor está encendido y el número es un móvil marcado para silenciar.
2. La agenda se ha comprobado y el número no está. **Si no se pudo comprobar, suena**, al contrario que lo que silenció la propia persona.
3. La persona no dijo que lo conoce ni pulsó «Dejar de silenciar» en ese número.

La llamada se registra como silenciada, con su motivo, y su detalle ofrece «Dejar de silenciar». El aviso dice «Llamada silenciada: la marcaron varias personas».

El filtro no puede esperar a la base. Los números para silenciar van en una copia compacta en `filesDir`, como `numeros_silenciados`, que solo existe con el interruptor encendido. Si no se puede leer a tiempo, la llamada suena. Se mide con 50.000 números.

### Base de datos

Migración `3.sqm`, que conserva el historial, las respuestas y los números silenciados.

| Cambio | Notas |
| --- | --- |
| `evento_llamada.senales` | Las señales que se cumplieron; vacío en las llamadas anteriores |
| `envio` | Llamada, identificador del envío, estado, cuándo se envió y secreto usado |
| `numero_remoto` | Número, si es para silenciar y versión |
| `identificador` | Secreto, desde cuándo, si está retirado y hasta cuándo se conserva |

Ajustes nuevos: `colaborar_desde_ms`, `recibir_lista` (verdadero), `silencio_colectivo` (falso) y `version_lista`. `colaborar` ya existe. `etiqueta_usuario.enviada` queda sin uso: el estado está en `envio`.

## App Android

### Permisos

- Entra `INTERNET`. `comprobarPermisos` deja de prohibirlo y sigue prohibiendo los demás.
- WorkManager puede añadir permisos que no se piden a la persona: ver la red, arrancar tras un reinicio y mantener el móvil despierto. El hito 4 los anota tal como salgan en el manifiesto combinado.
- Solo HTTPS. La versión de depuración admite HTTP hacia el ordenador, para el emulador.
- La dirección del servidor se elige al compilar. Sin ella, la app no se conecta y esconde lo de esta fase.

### Pantallas

Con los principios de `docs/03-pantallas-fase1.md`. Los textos definitivos se deciden con las capturas delante.

**Bienvenida, último paso: «¿Quieres ayudar a otras personas?»**

- Para qué: «Tus llamadas de números desconocidos ayudan a avisar a otras personas.»
- Qué se comparte:
    - El número que te llamó
    - El día y la hora, aproximada
    - Si sonó, cuánto, y si contestaste
    - Si la app sospechó y por qué
    - Si nos dijiste que era publicidad o estafa
- Qué no se comparte nunca: «Tu número ni tu nombre», «Tus contactos» y «Las llamadas de quien nos dices que conoces».
- «Solo las llamadas a partir de ahora. Puedes dejarlo cuando quieras.»
- Que dejar pasar los 400 a la app, en vez de bloquearlos antes, también ayuda.
- Dos botones del mismo tamaño: «Sí, quiero ayudar» y «Ahora no». Ninguno viene elegido.

La lista de la pantalla y los datos que se envían se comprueban juntos: una prueba falla si el envío lleva un campo que la pantalla no cuenta.

| Dónde | Cambio |
| --- | --- |
| Mis llamadas | Quien ya usaba la fase 2 ve una vez una tarjeta que ofrece ayudar, con «Ahora no» |
| Detalle | El motivo nuevo y, si se silenció por la lista, por qué y cómo deshacerlo |
| Ajustes, «Otras personas» | Apartado nuevo: recibir avisos, ayudar, silenciar lo que marcan muchos, borrar lo compartido y cuándo se conectó la app por última vez |
| Ajustes, «Más» | «La app no envía nada por su cuenta.» pasa a «La app solo comparte llamadas si tú quieres.», con un enlace a la política de privacidad |

## Privacidad

- **Antes de que entre la primera persona real**, también en el grupo cerrado, tienen que estar terminadas la política de privacidad, la EIPD y la forma de reclamar, con el responsable identificado. Conviene que las revise alguien que sepa de protección de datos: estos borradores no lo sustituyen.
- La EIPD analiza al menos: los datos de quien llama, que no ha dado permiso; que la lista con números viaja a todos los móviles y que cualquiera que conozca la dirección puede bajarla; que Cloudflare atiende la petición fuera de donde guarda los datos; y que Cloudflare ve la dirección IP aunque el servidor no la guarde.
- Reclamar: un correo. Mientras se revisa, el número sale de la lista.
- Hasta entonces solo se usan números inventados o los de ejemplo del proyecto.

## Dependencias

Para aprobar junto con este documento. Se usa la última versión estable al añadirlas y queda fijada.

| Dependencia | Para qué | Licencia |
| --- | --- | --- |
| `androidx.work` (WorkManager) | Enviar y bajar la lista en segundo plano, con reintentos | Apache 2.0 |
| `wrangler` | Ejecutar el servidor en el ordenador y publicarlo. Solo desarrollo | MIT o Apache 2.0 |
| `typescript` | Lenguaje del servidor. Solo desarrollo | Apache 2.0 |
| `vitest` y `@cloudflare/vitest-plugin` | Pruebas del servidor. Solo desarrollo | MIT |

Para las conexiones se usa `HttpURLConnection`, que ya está en Android, en vez de Ktor: son cinco peticiones sencillas. El iPhone implementará la misma interfaz con lo que trae iOS.

## Cambios sobre el diseño general

Al aprobar este documento se corrige `docs/01-diseno-general.md`.

| Diseño general | Fase 3 | Por qué |
| --- | --- | --- |
| Consulta al servidor durante la llamada, 500 ms | No se hace | Contaría al servidor quién llama a cada persona, también a quien no comparte. La lista descargada da el mismo aviso con unas horas de retraso |
| El evento lleva buzón, duración, tiempo de respuesta y devolución | Se quitan | Android no da el buzón; los demás no hacen falta para lo que se calcula |
| `respuesta_usuario` puede ser `conocido` | Nunca se envía | La pantalla promete no compartir las llamadas de quien conoces |
| El servidor comprueba el plazo de 24 horas para responder | Lo comprueba el móvil | El dato lo mandaría el propio móvil, así que no probaría nada |
| Ktor Client en `shared` | Interfaz propia | Una dependencia menos |
| Play Integrity en cada lote | Códigos de invitación | No sirve fuera de Google Play |

## Hitos

Cada uno se integra en `fase-3` con su pull request y la CI en verde.

| Hito | Qué deja hecho |
| --- | --- |
| 0. Prueba corta | Si el servidor y su base funcionan en el ordenador sin cuenta de Cloudflare, y si compensa compilar `shared` a JavaScript. Resultado en `docs/notas-servidor.md` |
| 1. Contrato | Selección de llamadas, datos y casos de prueba en JSON que pasan igual Kotlin y TypeScript |
| 2. Servidor: recibir | Alta, renovación, llamadas y borrado |
| 3. Servidor: lista | Reputación, umbrales, caducidades y lista por versiones |
| 4. App: conexión | Migración, envío, borrado y lista, contra el servidor del ordenador |
| 5. App: avisos y pantallas | Efecto de la lista, permiso y Ajustes. Capturas al autor |
| 6. Silencio automático | Copia rápida, aviso previo y medida de tiempos |
| 7. Web y privacidad | Páginas y borradores de la política y la EIPD |
| 8. Puesta en marcha | Cuenta de Cloudflare, medidas reales y grupo de prueba. **Necesita al autor** |

Tareas de preparación, dentro del primer hito que las necesite:

- La guarda de paquetes de isSWF pide declarar `lockedInstalls` antes de instalar nada con `npm`.
- `comprobarCabeceras` mira también los `.ts`, y la CI prueba `backend/`.
- La app de otras personas no puede ir firmada con la clave de depuración de un ordenador. Hace falta una clave propia, fuera del repositorio. **Al cambiar de firma, Android obliga a desinstalar la app anterior y se pierde su historial**, también en el móvil del autor: se decide cómo hacerlo en el hito 8.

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
- [ ] La política de privacidad, la EIPD y la forma de reclamar están terminadas antes de la primera persona real.

Criterio de salida de la fase: un grupo cerrado de personas compartiendo sus llamadas.
