<img src="recursos/icono/icono-redondeado-512.png" width="120" align="right" alt="Icono de la app: un auricular azul y una mano que dice adiós">

# Adiós Llamadas Molestas

[![Licencia: GPL v3](https://img.shields.io/badge/licencia-GPLv3-blue.svg)](LICENSE)
![Estado: en desarrollo](https://img.shields.io/badge/estado-fase%201%20en%20desarrollo-orange.svg)
![Plataforma: Android](https://img.shields.io/badge/plataforma-Android%2010%2B-green.svg)

App Android gratuita y de código abierto que detecta las llamadas comerciales en España y te avisa, las silencia o las rechaza. Todo se decide en tu móvil: la app no sube tu agenda ni tus llamadas a ningún sitio.

> **Estado:** en desarrollo (fase 1). Todavía no hay versión publicada.

## Por qué

Desde el **17 de octubre de 2026**, las llamadas comerciales en España deben hacerse desde números que empiezan por **400**, y está prohibido usar móviles para ellas. En la práctica:

- Los 400 siguen llamando a quien no ha dado su consentimiento.
- Cuando no contestas a un 400, a menudo empiezan a llamarte **móviles desconocidos** con la misma insistencia.

Las apps existentes detectan números sueltos por reportes. Esta app se centra en el caso español: identifica los 400 y, en próximas versiones, **relaciona los móviles que llaman después de un 400** para avisarte de que probablemente es la misma campaña.

## Qué hace

**Fase 1 (en desarrollo):**

- Detecta las llamadas del prefijo 400 antes de que suenen.
- Tres modos para los 400:
  - **Silenciar y registrar**: suena sin sonido y queda como perdida (recomendado).
  - **Rechazar y registrar**: corta la llamada al instante.
  - **Solo avisar**: suena y te avisa de que es publicidad.
- Registra en el móvil las llamadas de números que no están en tu agenda, con hora, número y qué hizo la app. Las de número oculto no se registran.
- Explica siempre por qué ha actuado.
- No toca las llamadas de tus contactos si le das permiso para comprobarlo.

**Próximas fases:**

- Avisar de los móviles que llaman después de un 400, con un nivel de confianza y los motivos.
- Pregunta "¿Quién era?" tras las llamadas contestadas de números desconocidos, para afinar los avisos.
- Exportar fechas, horas y números para denunciar ante la AEPD.
- Opcional, con tu consentimiento: compartir eventos de forma anónima para detectar campañas entre muchos usuarios.
- Versión para iPhone, con las limitaciones que impone iOS.

## Privacidad

- La versión actual **no tiene permiso de internet**: no puede enviar nada fuera del móvil. Puedes comprobarlo en el [manifiesto](androidApp/src/main/AndroidManifest.xml).
- La app pide permiso de contactos solo para saber si quien llama está en tu agenda. No lee nombres ni guarda nada de ella.
- Las llamadas de tus contactos no se registran.
- Sin ese permiso, la app solo filtra, registra y avisa de los números 400, porque no puede saber si otro número es de un contacto.
- La app nunca bloquea automáticamente un número que no sea 400.

## Requisitos

- Android 10 o posterior.
- Elegir la app como **app de identificación de llamadas y spam** del teléfono.

Consejo: no bloquees los 400 en tu operadora ni en la lista de bloqueados del teléfono. Si lo haces, las llamadas no llegan a la app y no puede registrarlas.

## Compilar

Necesitas el JDK 17 o posterior y el Android SDK (lo más sencillo es instalar Android Studio), con la plataforma 37.2 y las Build-Tools 37.0.0. Indica dónde está el SDK con la variable `ANDROID_HOME` o con un fichero `local.properties`.

```bash
git clone https://github.com/Iseoane/adios-llamadas-molestas.git
cd adios-llamadas-molestas
./gradlew build                      # compila, pasa las pruebas y comprueba el código
./gradlew :shared:allTests           # solo las pruebas de shared
./gradlew :androidApp:installDebug   # instala en el emulador o en un móvil conectado
```

Para probar sin esperar a que te llamen, simula una llamada en el emulador:

```bash
adb emu gsm call 400123456
```

## Estructura

```
shared/       Kotlin Multiplatform: normalización de números, reglas, base de datos
androidApp/   App Android: filtrado de llamadas, notificaciones, pantallas
docs/         Diseño y especificaciones
```

La lógica está en Kotlin Multiplatform para poder reutilizarla en la versión de iPhone y en el futuro servidor.

## Documentación

- [Diseño general](docs/01-diseno-general.md): contexto legal, arquitectura, motor de puntuación, privacidad y plan por fases.
- [Especificación de la fase 1](docs/02-fase1-especificacion.md)
- [Pantallas de la fase 1](docs/03-pantallas-fase1.md)
- [Pruebas manuales](docs/pruebas-manuales.md)

## Hoja de ruta

| Fase | Contenido | Estado |
| --- | --- | --- |
| 1 | Prototipo Android: detección del 400, modos y registro local | En desarrollo |
| 2 | Correlación 400 → móvil, "¿Quién era?", modo oscuro, exportación para denunciar | Pendiente |
| 3 | Servidor opcional para detectar campañas entre usuarios | Pendiente |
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

Esta app no es un servicio oficial ni ofrece asesoramiento legal. Los avisos son estimaciones y pueden equivocarse: revisa siempre el historial antes de denunciar. Para denunciar una llamada comercial, acude a la [Agencia Española de Protección de Datos](https://sede.aepd.gob.es).

## Licencia

Copyright (C) 2026 [Iseoane](https://github.com/Iseoane)

Este programa es software libre: puedes redistribuirlo y modificarlo bajo los términos de la [Licencia Pública General de GNU](LICENSE), versión 3 o (a tu elección) cualquier versión posterior, publicada por la Free Software Foundation. El texto de la licencia está en inglés porque es la única versión con validez legal; hay [traducciones no oficiales](https://www.gnu.org/licenses/translations.es.html) al castellano.

Este programa se distribuye con la esperanza de que sea útil, pero **sin ninguna garantía**, ni siquiera la garantía implícita de comerciabilidad o idoneidad para un propósito particular. Consulta la Licencia Pública General de GNU para más detalles.

El icono usa los emojis [Fluent Emoji](https://github.com/microsoft/fluentui-emoji) de Microsoft, con licencia MIT ([aviso](recursos/icono/fuente/LICENSE-fluent-emoji.txt)). El engranaje y el teléfono de las pantallas parten de [Feather](https://github.com/feathericons/feather), también con licencia MIT ([aviso](androidApp/src/main/res/raw/licencia_feather.txt)). «Acerca de la app» muestra los avisos de todo lo que incluye.
