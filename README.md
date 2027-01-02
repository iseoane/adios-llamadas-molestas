<img src="recursos/icono/icono-redondeado-512.png" width="120" align="right" alt="Icono de la app: un auricular azul y una mano que dice adiós">

# Adiós Llamadas Molestas

[![Licencia: GPL v3](https://img.shields.io/badge/licencia-GPLv3-blue.svg)](LICENSE)
![Estado: en desarrollo](https://img.shields.io/badge/estado-fase%202%20en%20pruebas-orange.svg)
![Plataforma: Android](https://img.shields.io/badge/plataforma-Android%2010%2B-green.svg)

App Android gratuita y de código abierto que reconoce las llamadas comerciales en España por el prefijo 400 y las silencia, las cuelga o te avisa. Todo se decide en tu móvil: la app no sube tu agenda ni tus llamadas a ningún sitio.

> **Estado:** en pruebas (fase 2). Todavía no hay versión publicada. Las pruebas automáticas pasan en emuladores de Android 10 y 17 y en un móvil real; falta comprobar con llamadas reales si los avisos aciertan.

## Por qué

Desde el **17 de octubre de 2026**, las llamadas comerciales en España deben hacerse desde números que empiezan por **400**, y está prohibido usar móviles para ellas. En la práctica:

- Los 400 siguen llamando a quien no ha dado su consentimiento.
- Cuando no contestas a un 400, a menudo empiezan a llamarte **móviles desconocidos** con la misma insistencia.

Las apps existentes detectan números sueltos por reportes. Esta app se centra en el caso español: identifica los 400 y **relaciona los móviles que llaman después de un 400** para avisarte de que probablemente es la misma campaña.

## Qué hace

**Con los números 400:**

- Reconoce las llamadas del prefijo 400 antes de que suenen.
- Tres formas de tratarlas, a elegir en «Ajustes»:
  - **Silenciarlas** (recomendada): el móvil no suena y la llamada queda como perdida.
  - **Colgarlas**: se cortan al momento.
  - **Solo avisarme**: suenan y sale un aviso de que es publicidad.
- Si alguna vez no llega a tiempo de frenar un 400, la llamada suena y la app te lo dice.
- Te cuenta con un aviso lo que ha hecho. Si quieres, también avisa cuando llama un número que no está en tus contactos.
- Guarda en el móvil las llamadas de publicidad y las de números que no están en tu agenda, y las muestra por días, con un resumen de la semana. Las de número oculto no se guardan.
- Explica en cada llamada qué hizo y, en los 400, por qué es publicidad.
- Si le das permiso, apunta si contestaste y cuánto sonó, aproximadamente.
- Con el permiso de contactos, no toca las llamadas de tus contactos. Hay una excepción: si tienes guardado un número 400 y el móvil está tan ocupado que la agenda no contesta a tiempo, la app lo trata como publicidad.

**Con los demás números:**

- Avisa de los móviles y fijos desconocidos que llaman después de un 400, con un nivel de confianza y los motivos.
- Pregunta «¿Quién era?» tras las llamadas contestadas de números desconocidos, para afinar los avisos.
- Suenan siempre, salvo los que tú marques como publicidad o estafa o silencies a mano. Puedes volver a dejarlos sonar.

**Además:**

- Exporta fechas, horas y números para denunciar ante la AEPD.
- Explica, según la marca de tu móvil, cómo evitar que el sistema pare la app.
- Tiene tema claro y oscuro, según el del móvil.

**Próximas fases:**

- Opcional, con tu consentimiento: compartir eventos de forma anónima para detectar campañas entre muchos usuarios.
- Versión para iPhone, con las limitaciones que impone iOS.

## Privacidad

- La versión de la rama `main` **no tiene permiso de internet**: no puede enviar nada por su cuenta. Puedes comprobarlo en su [manifiesto](https://github.com/Iseoane/adios-llamadas-molestas/blob/main/androidApp/src/main/AndroidManifest.xml).
- En la rama `fase-3`, en construcción, la app ya tiene ese permiso, pero **solo se conecta si se compila con la dirección de un servidor**, y de serie va vacía. Con dirección, baja la lista de números marcados; para compartir llamadas hará falta aceptarlo, y esa pantalla todavía no existe.
- La app pide permiso de contactos solo para saber si quien llama está en tu agenda. No lee nombres ni guarda nada de ella.
- El permiso del estado del teléfono es opcional y solo sirve para saber si contestaste y cuánto sonó. La app no lee tu registro de llamadas ni puede llamar.
- Las llamadas de tus contactos no se registran, salvo la de un 400 que tengas guardado, si la agenda no contesta a tiempo.
- El historial se guarda en el móvil: la app pide a Android que no lo incluya en las copias de seguridad. Solo sale si exportas tus llamadas y compartes el fichero.
- Sin el permiso de contactos, la app solo filtra, registra y avisa de los números 400, porque no puede saber si otro número es de un contacto.
- La app nunca silencia ni bloquea por su cuenta un número que no sea 400: solo los que tú marques o silencies.

## Requisitos

- Android 10 o posterior.
- Elegir la app como **app de identificación de llamadas y spam** del teléfono. Los permisos de contactos, avisos y estado del teléfono se pueden rechazar: la app sigue funcionando con menos funciones.

Consejo: no bloquees los 400 en tu operadora ni en la lista de bloqueados del teléfono. Si lo haces, las llamadas no llegan a la app y no puede registrarlas.

## Compilar

Necesitas el JDK 17 o posterior y el Android SDK (lo más sencillo es instalar Android Studio), con la plataforma 37.2 y las Build-Tools 37.0.0. Indica dónde está el SDK con la variable `ANDROID_HOME` o con un fichero `local.properties`.

```bash
git clone https://github.com/Iseoane/adios-llamadas-molestas.git
cd adios-llamadas-molestas
./gradlew build                      # compila, pasa las pruebas y comprueba el código
./gradlew :shared:allTests           # solo las pruebas de shared
./gradlew :androidApp:installDebug   # instala en el emulador
./gradlew :androidApp:installRelease # instala la de uso diario: en un móvil, o en el emulador para probar llamadas
```

En un móvil usa `installRelease`: la versión de depuración es más lenta. Se firma con la clave de depuración de tu equipo, así que no sirve para publicar.

Para probar sin esperar a que te llamen, simula una llamada en el emulador:

```bash
adb emu gsm call 400123456
```

### Con el servidor de la fase 3 (rama `fase-3`)

Todo ocurre en tu ordenador, sin cuenta de Cloudflare. Hace falta Node.js.

```bash
npm ci --prefix backend --ignore-scripts
npm run local --prefix backend                       # servidor, web y base, en http://localhost:8787
adb reverse tcp:8787 tcp:8787                        # el emulador llega a él por 127.0.0.1
./gradlew :androidApp:installDebug -PdireccionServidor=http://127.0.0.1:8787
herramientas/probar-compartir.sh alm_api29           # el recorrido entero, con su propio servidor y emulador
```

HTTP solo lo admite la versión de depuración, y solo hacia `127.0.0.1`. La de uso diario no se compila con una dirección que no empiece por `https://`.

## Estructura

```
shared/       Kotlin Multiplatform: normalización de números, reglas, base de datos
androidApp/   App Android: filtrado de llamadas, notificaciones, pantallas
backend/      Servidor de la fase 3: TypeScript sobre Cloudflare Workers y D1
web/          Páginas de la web: inicio, privacidad y reclamar un número
contrato/     Lo que se dicen la app y el servidor
herramientas/ Guiones para probar en el emulador
docs/         Diseño y especificaciones
```

La lógica está en Kotlin Multiplatform para poder reutilizarla en la versión de iPhone y en el futuro servidor.

## Documentación

- [Diseño general](docs/01-diseno-general.md): contexto legal, arquitectura, motor de puntuación, privacidad y plan por fases.
- [Especificación de la fase 1](docs/02-fase1-especificacion.md)
- [Especificación de la fase 2](docs/04-fase2-especificacion.md)
- [Pantallas](docs/03-pantallas-fase1.md)
- [Pruebas manuales](docs/pruebas-manuales.md): pruebas en el emulador, instalación en un móvil real y qué comprobar en él.

## Hoja de ruta

| Fase | Contenido | Estado |
| --- | --- | --- |
| 1 | Prototipo Android: detección del 400, modos y registro local | Hecha |
| 2 | Correlación 400 → móvil, "¿Quién era?", modo oscuro, exportación para denunciar | Hecha, en pruebas con llamadas reales |
| 3 | Servidor opcional para detectar campañas entre usuarios | En construcción, en la rama `fase-3` |
| 4 | Grafo de campañas y calibración de los avisos | Pendiente |
| 5 | iPhone y publicación en las tiendas | Pendiente |

## Contribuir

Las sugerencias y los avisos de errores son bienvenidos en la pestaña [Issues](../../issues) de GitHub. Antes de proponer un cambio grande (*pull request*), abre primero una incidencia para comentarlo.

Reglas básicas:

- Todo en castellano: código, comentarios, mensajes de commit y documentación.
- La lógica de negocio va en `shared`, con pruebas.
- Nada de datos reales de llamadas ni números reales en el código o en las pruebas.
- Nada de secretos en el repositorio.

## Aviso

Esta app no es un servicio oficial ni ofrece asesoramiento legal. Hoy la app solo reconoce como publicidad los números 400: no detecta la que llegue desde otros números. Revisa siempre el historial antes de denunciar. Para denunciar una llamada comercial, acude a la [Agencia Española de Protección de Datos](https://sede.aepd.gob.es).

## Licencia

Copyright (C) 2026 [Iseoane](https://github.com/Iseoane)

Este programa es software libre: puedes redistribuirlo y modificarlo bajo los términos de la [Licencia Pública General de GNU](LICENSE), versión 3 o (a tu elección) cualquier versión posterior, publicada por la Free Software Foundation. El texto de la licencia está en inglés porque es la única versión con validez legal; hay [traducciones no oficiales](https://www.gnu.org/licenses/translations.es.html) al castellano.

Este programa se distribuye con la esperanza de que sea útil, pero **sin ninguna garantía**, ni siquiera la garantía implícita de comerciabilidad o idoneidad para un propósito particular. Consulta la Licencia Pública General de GNU para más detalles.

El icono usa los emojis [Fluent Emoji](https://github.com/microsoft/fluentui-emoji) de Microsoft, con licencia MIT ([aviso](recursos/icono/fuente/LICENSE-fluent-emoji.txt)). El engranaje, el teléfono y el altavoz tachado de las pantallas parten de [Feather](https://github.com/feathericons/feather), también con licencia MIT ([aviso](androidApp/src/main/res/raw/licencia_feather.txt)). «Acerca de la app» muestra los avisos de todo lo que incluye.
