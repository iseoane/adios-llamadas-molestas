# Threat model: Adiós Llamadas Molestas
<!-- threat-model-format: 1 -->

> **Borrador: falta que lo lea el autor.** Lo que lleva `(assumed)` es una suposición por confirmar.
>
> Dice quién podría atacar el sistema, qué se protege y qué tiene que cumplirse siempre. Lo lee la herramienta que revisa la seguridad de cada cambio: por eso el nombre del fichero, los títulos y algunas marcas están en inglés. Cada hito añade aquí las reglas de lo que construye; lo que aún no existe no figura como protegido.

## System

App de Android, gratuita y de código abierto, que detecta llamadas comerciales. La decisión sobre cada llamada se toma en el móvil. En la fase 3, quien quiere comparte sus llamadas de números desconocidos con un servidor en Cloudflare Workers y D1, y todos bajan una lista de números marcados. El mismo Worker sirve una web de páginas estáticas: la presentación, la política de privacidad y cómo reclamar un número.

El autor mantiene la app y el servidor. El servidor es público, sin cuentas de usuario ni panel de administración, y todavía no está publicado. No se distribuyen `herramientas/`, `docs/`, `.isswf/`, `contrato/casos/` ni las pruebas.

## Principals

- P1 Quien llama: cualquiera, también un operador de publicidad o un estafador. Controls: el número que se muestra, que puede ser falso, y cuándo y cuántas veces llama. Trusted for: nada.
- P2 Cualquiera en internet: Controls: todas las peticiones al servidor. Conoce el código y el contrato, que son públicos. Trusted for: nada.
- P3 Quien comparte con mala intención: tiene un secreto válido y una app modificada. Controls: todo lo que envía con su secreto. Trusted for: corregir y borrar lo que envió él.
- P4 Otra app instalada en el mismo móvil. Controls: lo que Android le deja mandar a esta. Trusted for: nada.
- P5 Quien abre un pull request. Controls: su código, que la CI ejecuta. Trusted for: nada.
- P6 El servidor visto desde el móvil: puede estar equivocado o en manos de otro. Controls: la lista y las respuestas. Trusted for: avisar de números, no para decidir por la persona.
- P7 La persona que usa la app. Trusted for: todo lo suyo.
- P8 El autor, con su cuenta de Cloudflare y de GitHub. Trusted for: todo.

## Assets

- A1 Las llamadas de quien usa la app: dicen quién le llama, cuándo y si habla. Suelen ser personas mayores.
- A2 La agenda y a quién conoce la persona: no salen nunca del móvil.
- A3 Que suene lo que tiene que sonar: perder la llamada de un médico o de un familiar hace más daño que oír un anuncio.
- A4 La fama de quien llama: marcar a un inocente le perjudica ante todos los usuarios.
- A5 Los secretos de los dispositivos: con uno se borran o se cambian las llamadas de otra persona.
- A6 El servicio gratuito: sus límites diarios se agotan si alguien abusa.

## Wanted

- W1 Que salga del móvil algo de un contacto, de alguien que la persona dijo que conoce o de un número que silenció a mano. Where: S1. Why: es la promesa principal de la pantalla de permiso.
- W2 Que salga algo sin permiso, o un dato que la pantalla de permiso no cuenta. Where: S1. Why: lo mismo.
- W3 Que alguien sin el secreto de un dispositivo lea, cambie o borre sus llamadas, o que se pueda saber de quién son. Where: S2. Why: A1 y A5.
- W4 Que un solo dispositivo cuente como varias personas, o que se salte los límites. Where: S2. Why: A4.
- W5 Que un contacto, o un número que la persona dejó sonar, no suene por algo que diga el servidor o quien llama. Where: S2, S3. Why: A3.
- W6 Que una petición barata sin secreto agote el servicio (assumed). Where: S2. Why: A6.
- W7 Secretos o números de teléfono en un registro, en un error o en el repositorio. Where: S1, S2, S4. Why: A1 y A5.
- W8 Que la web siga a quien la abre, ejecute algo, deje consultar si un número está en la lista o mande una reclamación a quien no es. Where: S5. Why: A1 y A4.

## Not wanted

- N1 Que la lista de números marcados la pueda bajar cualquiera. Reason: riesgo aceptado, se analiza en la evaluación de impacto. Source: `docs/05-fase3-especificacion.md`, «Privacidad».
- N2 Que Cloudflare vea la dirección IP de cada petición. Reason: riesgo aceptado; el servidor no la guarda. Source: `docs/05-fase3-especificacion.md`, «Privacidad».
- N3 Que no se compruebe que quien envía es la app oficial. Reason: en esta fase solo se entra con código de invitación. Source: `docs/05-fase3-especificacion.md`, «Contra el abuso».
- N4 Que varias personas con código de invitación se pongan de acuerdo para marcar un número. Reason: se trata en la fase 4. Source: `docs/05-fase3-especificacion.md`, «Contra el abuso».
- N5 Que `orden` deje ver que hubo otra llamada en la misma hora, o que `SILENCIADA` deje ver que la persona había silenciado ese número. Reason: riesgo aceptado (assumed). Source: `contrato/README.md`.
- N6 Que alguien con una app modificada marque un número antes y después de renovar su secreto, y cuente como dos personas. Reason: evitarlo obligaría a guardar qué secreto sustituye a cuál; la app oficial no lo hace (assumed). Source: `docs/05-fase3-especificacion.md`, «Identificador de quien comparte».

## Validation

- V1 Un fallo dice quién lo provoca, qué manda y por qué camino del código llega al daño.
- V2 Un fallo de privacidad nombra el dato exacto que sale y la llamada de ejemplo que lo provoca.
- V3 Un abuso del servicio dice cuántas peticiones hacen falta y si exigen un secreto.
- V4 Las pruebas del servidor son `npm run comprobar --prefix backend`; las de la app, `./gradlew :shared:allTests`. Solo se usan números de ejemplo (`400123456`, `612345678`).

## Surfaces

### S1 Qué sale del móvil

- paths: `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/envio/**`, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/datos/**`, `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/envio/**`, `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/ui/avisar/**`, `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/ui/ajustes/**`, `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/Dependencias.kt`, `androidApp/src/*/res/xml/configuracion_red.xml`, `androidApp/build.gradle.kts`
- reached by: P1, P6, P7
- input: el número y las horas de las llamadas, que elige quien llama; las respuestas de la persona; las respuestas del servidor.
- invariants:
  - I1 Sin permiso, sin poder mirar la agenda o con una llamada anterior al permiso, no se envía ninguna llamada. Las bajas sí salen. Enforced: `SelectorEnvio.kt` `SelectorEnvio.decidir`.
  - I2 De un número de la agenda, que la persona dice que conoce o que silenció a mano no se envía nada, y lo enviado antes se da de baja mientras su secreto sirva. La agenda de lo ya enviado se mira en cada envío, también sin permiso para compartir o sin secreto en vigor; si no se puede mirar, no se borra ni se envía nada por ello. Sin permiso no se mira la de lo que no se ha enviado. Enforced: `SelectorEnvio.kt` `seComparte`; `datos/RepositorioEnvios.kt` `leerNumero`.
  - I3 Una llamada sin respuesta espera 24 horas antes de salir. Enforced: `SelectorEnvio.kt` `enPlazo`.
  - I4 Solo salen los campos de `LlamadaCompartida`, y nunca una respuesta que no sea publicidad o estafa. Enforced: `LlamadaCompartida.kt` `aJson`; `SelectorEnvio.kt` `respuestaACompartir`.
  - I5 No se envía nada que cuente que la persona devolvió la llamada, habló antes con ese número o ya lo había marcado: ni en `senales` ni a través de `puntuacion`. Tampoco vuelve lo que vino del servidor: una llamada avisada por la lista va sin `puntuacion`, y un fijo sin marcar con ese aviso no se comparte. Enforced: `SelectorEnvio.kt` `cuentaLoQueNoSeComparte`, `contoLaLista`, `avisoPropio`.
  - I24 Una marca retirada que no se puede corregir se borra del servidor con su llamada. Enforced: `SelectorEnvio.kt` `retirarMarca`.
  - I25 Sin un secreto en vigor solo salen bajas. Apagar compartir o pedir el borrado mientras el encendido espera a una pasada, o a mitad del alta, no lo deja encendido. Si todavía no se había creado el secreto, no se crea; tampoco se renueva después de pedir el borrado. El permiso retirado y el borrado pedido se guardan a la vez. Enforced: `Sincronizador.kt` `enviar`, `activar`, `renovar`; `datos/AjustesCompartir.kt` `retirarPermisoYPedirBorrado`.
  - I26 El secreto no aparece en ningún texto ni excepción de la app, y solo va en la cabecera o en la renovación. Enforced: `datos/EstadoIdentificador.kt` `Secreto`; `ClienteServidor.kt` `PeticionHttp`.
  - I27 Un secreto se guarda antes de mandarlo y cada envío antes de hacerlo: si se pierde la respuesta, nada queda en el servidor sin poder borrarse. Enforced: `datos/RepositorioIdentificadores.kt` `pendiente`; `datos/RepositorioEnvios.kt` `anotar`.
  - I28 De la lista se comprueban el tamaño, el formato y el tipo de cada número; con algo inesperado se conserva la anterior. Una respuesta muy anidada, a la lista o a un envío, no vale: la biblioteca de JSON corta a una profundidad fija, sin agotar la pila. Enforced: `ListaRemota.kt` `ListaRemota.deJson`; `ClienteServidor.kt` `pedir`; `kotlinx.serialization` `maxNestingDepth`.
  - I29 La versión publicable solo habla con HTTPS: no se compila con otra dirección y su manifiesto no admite tráfico sin cifrar. La de depuración admite además HTTP, solo a `127.0.0.1`. Enforced: `androidApp/build.gradle.kts` `comprobarDireccionPublicable`; `res/xml/configuracion_red.xml`.
  - I30 La conexión no sigue redirecciones, no guarda caché ni cookies, no dice el modelo del móvil, no admite respuestas de más de 6 MiB ya descomprimidas y no espera sin fin. Enforced: `envio/ConexionHttp.kt`.
  - I31 De un fallo al conectar o al enviar solo se registra su tipo: ni la dirección, ni el cuerpo, ni el secreto, ni un número. Enforced: `Dependencias.kt` `anotarFalloConexion`; `envio/TareasEnvio.kt` `TrabajoSincronizar`.
  - I32 El secreto son 32 bytes de `SecureRandom` y está en la base privada de la app, fuera de las copias (I10). Enforced: `Dependencias.kt` `compartir`.
  - I33 Sin dirección al compilar no hay peticiones ni tareas programadas, tampoco las que dejara una versión anterior. Enforced: `Dependencias.kt` `prepararEnvios`; `envio/TareasEnvio.kt` `sincronizarLaApp`.
  - I37 Compartir solo se pide con «Sí, compartir» o con «Compartir», en Ajustes. «Ahora no» y apagar lo dejan apagado siempre, se pidiera desde donde se pidiera; «Atrás» o salir de la pantalla, si se esperaba respuesta. Salir del apartado de Ajustes no cancela lo pedido. Con un borrado pedido entretanto no se pide otro código. El código de invitación no va a ningún registro. Enforced: `ui/avisar/ModeloAvisar.kt`; `shared` `envio/Compartir.kt`.
  - I38 Lo compartido solo se borra desde la pantalla con «Sí, borrar», y no antes de un segundo desde que se abre: dos pulsaciones seguidas sobre el enlace no borran, tampoco sin animaciones. Apagar no pide el borrado. «Borrado.» solo sale sin ningún secreto por borrar y tras ver guardada la petición; si no se puede guardar, se dice. Enforced: `ui/ajustes/RutaAjustes.kt` `ConfirmacionDeBorrado`; `shared` `envio/Compartir.kt` `borrarLoCompartido`, `estado`.
- sinks: el cuerpo y la cabecera de las peticiones al servidor; la base de datos del móvil.

### S2 Lo que recibe el servidor

- paths: `backend/src/**`, `backend/migraciones/**`, `backend/wrangler.jsonc`, `contrato/README.md`
- reached by: P2, P3
- input: dirección, cabeceras y cuerpo de cada petición.
- invariants:
  - I6 Toda llamada recibida pasa por `leerLote` antes de usarse. Un campo de más, un valor desconocido o un número que no se comparte se rechaza. Enforced: `backend/src/contrato.ts` `leerLote`, `leerLlamada`.
  - I7 Un lote tiene como mucho 100 elementos y 20 respuestas, sin identificadores repetidos. Enforced: `backend/src/contrato.ts` `leerLote`.
  - I13 Salvo la lista, toda petición exige un secreto de 64 cifras hexadecimales; del secreto y del código de invitación solo se guarda el SHA-256. Enforced: `backend/src/peticion.ts` `resumenDelSecreto`; `backend/src/dispositivos.ts` `autenticar`.
  - I14 Un dispositivo solo cambia, da de baja o borra sus propias llamadas, y la respuesta a una baja no le dice si existe la de otro. Enviar una llamada con el `id` de otro sí se rechaza con `ID`: son 128 bits al azar y no se pueden adivinar. Enforced: `backend/src/llamadas.ts` `LA_MISMA`, `guardar`; `backend/src/dispositivos.ts` `borrar`.
  - I15 Un código de invitación vale para un solo secreto, y un secreto no se renueva antes de 85 días. Enforced: `backend/src/dispositivos.ts` `darDeAlta`, `renovar`.
  - I16 El límite diario, y qué llamada es nueva o corregida, se deciden en la misma transacción que escribe. Enforced: `backend/src/llamadas.ts` `guardar`, `contar`.
  - I17 Del cuerpo no se leen más de 64 KiB. Enforced: `backend/src/peticion.ts` `leerJson`.
  - I18 Los valores llegan a la base como parámetros, nunca dentro del texto de la consulta. Enforced: `backend/src/llamadas.ts` `guardar`; `backend/src/dispositivos.ts`.
  - I19 Ningún error explica qué ha fallado, y no se escribe nada en los registros. Enforced: `backend/src/indice.ts` `fetch`.
  - I20 Un número entra en la lista solo si lo marcaron suficientes dispositivos distintos, y solo un móvil puede quedar para silenciar. Un 400 no entra nunca. Enforced: `backend/src/reputacion.ts` `recontar`.
  - I21 Un número excluido por una reclamación sale de la lista en la pasada que lo recuenta y no vuelve mientras siga excluido, lo marque quien lo marque. La lista completa puede llevarlo hasta que se rehace, una vez al día; los cambios que la app pide después lo quitan. Enforced: `backend/src/reputacion.ts` `recontar`; `backend/migraciones/0003_lista.sql` `al_excluir`.
  - I22 De un número sin llamadas no se guarda recuento, y ninguna llamada dura más de 90 días. Enforced: `backend/src/reputacion.ts` `caducar`, `recontar`.
  - I23 La lista no dice cuántas personas marcaron un número, ni quiénes. Enforced: `backend/src/lista.ts` `darLista`.
  - I8 Las vistas previas y los registros automáticos están apagados. Enforced: `backend/wrangler.jsonc` `preview_urls`, `observability`.
- sinks: consultas a D1; la lista que bajan todos los móviles.

### S3 La llamada que entra

- paths: `androidApp/src/main/kotlin/io/github/iseoane/adiosllamadas/filtrado/**`, `androidApp/src/main/AndroidManifest.xml`, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/FiltroLlamadas.kt`, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/NormalizadorTelefono.kt`, `shared/src/commonMain/kotlin/io/github/iseoane/adiosllamadas/MotorReglas.kt`
- reached by: P1, P4, P6
- input: el número que se muestra; los avisos que otra app pueda mandar a los componentes abiertos; la lista de números marcados.
- invariants:
  - I9 Solo el sistema puede usar el servicio de filtrado. Enforced: `androidApp/src/main/AndroidManifest.xml` `BIND_SCREENING_SERVICE`.
  - I10 Los datos de la app no entran en las copias de seguridad ni en el paso a otro móvil. Enforced: `androidApp/src/main/AndroidManifest.xml` `allowBackup`, `dataExtractionRules`.
  - I34 La app no declara ningún permiso que no esté en la lista escrita, tampoco los que traiga una biblioteca. Enforced: `androidApp/build.gradle.kts` `ComprobarPermisos`.
  - I35 Una llamada que entra no prepara WorkManager ni espera al servidor. Enforced: `androidApp/src/main/AndroidManifest.xml` `WorkManagerInitializer`; `AplicacionAdiosLlamadas.kt`.
  - I36 La lista de números marcados solo cambia el aviso: se mira después de responder, así que no silencia ni cuelga. No cuenta sobre un número que la persona dijo que conoce o que marcó, ni pasados 14 días sin bajarla bien. Si no se puede mirar, la llamada se trata como sin lista. Enforced: `FiltroLlamadas.kt` `puntuado`; `MotorReglas.kt` `evaluar`; `datos/RepositorioLista.kt` `estaEnLista`; `datos/ContextoHistorial.kt` `enLista`.
- sinks: silenciar o rechazar la llamada; el historial; los avisos.

### S4 El repositorio y la CI

- paths: `.github/**`, `backend/package.json`, `backend/package-lock.json`, `gradle/**`, `build.gradle.kts`
- reached by: P5
- input: el código de un pull request y los paquetes que instala.
- invariants:
  - I11 La CI corre con permiso de solo lectura y sin secretos. Enforced: `.github/workflows/ci.yml` `permissions`.
  - I12 Las acciones se fijan por su huella y los paquetes de npm se instalan desde el fichero de bloqueo, sin ejecutar sus guiones. Enforced: `.github/workflows/ci.yml` `npm ci --ignore-scripts`.
- sinks: lo que se publica a partir de `main`.

### S5 La web

- paths: `web/publico/**`, `herramientas/comprobar-web.py`, `backend/wrangler.jsonc`
- reached by: P2, P5
- input: la ruta y las cabeceras de cada petición; las páginas que cambie un pull request.
- invariants:
  - I41 La web no tiene guiones, formularios ni campos, y no carga nada de otro dominio; su carpeta solo lleva los ficheros de una lista, y todos sus enlaces de correo van a la misma dirección, que es la que se lee: no deja cookies ni guarda nada en el navegador, ni permite consultar un número. Enforced: `herramientas/comprobar-web.py`; `web/publico/_headers` `Content-Security-Policy`.
  - I42 Ningún fichero de la web se puede meter en otra página, dice desde dónde se sale por sus enlaces ni deja adivinar su tipo. Enforced: `web/publico/_headers`.
  - I43 Un fichero de la web se contesta sin ejecutar el programa ni tocar la base. Enforced: `backend/wrangler.jsonc` `assets`, sin `run_worker_first`.
- sinks: el navegador de quien la abre; el correo de reclamación.

## Global invariants

- G1 Ni claves, ni secretos, ni números reales en el repositorio. Enforced: `.gitignore`.
