# Adiós Llamadas Molestas

App gratuita y de código abierto que detecta llamadas comerciales en España: el prefijo 400 (obligatorio desde el 17/10/2026) y, en fases posteriores, los móviles y fijos que llaman después de un 400 sin contestar. La decisión se toma siempre en el móvil.

## Documentación

- `docs/01-diseno-general.md`: diseño completo (contexto legal, arquitectura, motor de puntuación, backend, privacidad, plan por fases).
- `docs/02-fase1-especificacion.md`: la fase 1, ya construida, y sus criterios de aceptación.
- `docs/03-pantallas-fase1.md`: pantallas, principios de accesibilidad, paleta de colores y qué manda en los textos.
- `docs/04-fase2-especificacion.md`: la fase 2, ya construida, y sus criterios de aceptación.
- `docs/05-fase3-especificacion.md`: la fase 3, aprobada: **lo que hay que construir ahora**, solo en la rama `fase-3`.
- `contrato/README.md`: qué se dicen la app y el servidor. Sus casos los prueban Kotlin y TypeScript.
- `docs/threat-model.md`: quién puede atacar, qué se protege y qué tiene que cumplirse. Se corrige con cada cambio que lo altere.
- `docs/privacidad/`: borradores de la política de privacidad, la evaluación de impacto y las declaraciones para Google.

Si algo de la especificación es ambiguo o choca con el diseño general, pregunta antes de decidir.

## Fase actual: 2 (correlación local), ya en `main`

Solo lo que está en `docs/04-fase2-especificacion.md`, sobre lo que ya hace la fase 1. No implementes nada de fases posteriores (backend, compartir datos, iOS), aunque el diseño general lo describa. Usa los tokens de color de la paleta, nunca colores literales.

La fase 2 pasó de la rama `fase-2` a `main` el 29/12/2026, por decisión del autor. Falta su repaso en un móvil real: TalkBack, tema oscuro y si los avisos aciertan. La fase 3 se construye en la rama `fase-3` y se integra allí por pull request, nunca en `main` sin su autorización. Solo lo que está en `docs/05-fase3-especificacion.md`; prevalece sobre las reglas de abajo que hablan de las fases 1 y 2 (`INTERNET`, silencio por lo que marcan otros). Los cambios en el servidor, la conexión o la web pasan antes por la revisión de seguridad que pide esa especificación.

## Estructura

```
shared/       Kotlin Multiplatform: normalización, reglas, modelos, SQLDelight
androidApp/   Android: CallScreeningService, notificaciones, UI en Compose
backend/      servidor de la fase 3: TypeScript sobre Cloudflare Workers y D1
web/          páginas estáticas (inicio, privacidad y reclamar un número) que sirve el mismo servidor
contrato/     lo que se dicen la app y el servidor, con ejemplos que prueban los dos lados
docs/         diseño y especificaciones
herramientas/ guiones de comprobación, en el emulador y en los documentos
recursos/     icono de la app ya generado (ver recursos/icono/README.md)
```

`iosApp/` llegará en la fase 5. La lógica de negocio va siempre en `shared`, nunca en `androidApp`.

## Reglas del proyecto

- **Privacidad**: en las fases 1 y 2 la app no declara el permiso `INTERNET`; en `fase-3` sí, y solo se conecta si se compila con `direccionServidor`, que va vacía. Nunca se leen ni se guardan datos de los contactos más allá de comprobar si un número está en la agenda. Nunca se registran las llamadas de contactos, con una excepción: si la agenda no se puede comprobar (sin permiso, con error o sin tiempo), un 400 que esté en ella se trata y se registra como publicidad.
- **Nunca bloquear automáticamente** números que no sean 400. La única excepción, desde la fase 2: los números que el propio usuario marcó como publicidad o estafa, o silenció a mano, no suenan, y él puede dejarlos sonar. Los desconocidos suenan por defecto.
- `CallScreeningService` debe responder en menos de 1 segundo y una sola vez. Nada de E/S que bloquee el hilo antes de `respondToCall`.
- Sin `READ_CALL_LOG` ni `SYSTEM_ALERT_WINDOW` (la fase 2 permite `READ_CALL_LOG` como opcional, según su especificación).
- Pide confirmación antes de añadir dependencias que no estén en la especificación.
- **Todo en castellano**: la app es solo para el mercado español. Nombres de clases, funciones, variables, tablas y columnas, comentarios, mensajes de commit, documentación y textos de interfaz, en castellano y sin tildes ni eñes en los identificadores (`numeroNacional`, `TipoNumero.MOVIL`). Solo quedan en inglés las palabras del lenguaje, las APIs de Android y las librerías.
- Los nombres de `docs/02-fase1-especificacion.md` y `docs/04-fase2-especificacion.md` prevalecen sobre los del diseño general, que conserva algunos nombres en inglés.
- Textos de interfaz en `strings.xml`, nunca escritos en el código.
- **Accesibilidad para personas mayores**: es el público principal. Sigue los principios de `docs/03-pantallas-fase1.md` (letra grande en `sp`, contraste alto, zonas táctiles de 56 dp, lenguaje llano, nada que dependa solo del color).

## Código abierto

El repositorio será público en GitHub:

- Nada de secretos en el repositorio: ni claves, ni `keystore`, ni `local.properties`, ni `google-services.json`. Todo eso va en `.gitignore`.
- No subir datos reales de llamadas, ni números reales en las pruebas salvo los de ejemplo (`400123456`, `612345678`...).
- Licencia: GPLv3 o posterior (fichero `LICENSE`, que se queda en inglés porque es el texto oficial). Cada fichero de código empieza con la cabecera:
  ```kotlin
  // SPDX-License-Identifier: GPL-3.0-or-later
  ```
  En los guiones `.sh` y `.py` es un comentario con `#`, en la primera línea o tras la del intérprete (`#!`).
- Solo se añaden dependencias con licencia compatible con la GPLv3 (Apache 2.0, MIT, BSD, LGPL, GPL).
- Evita dependencias propietarias de Google en las fases 1 y 2, para no cerrar la puerta a F-Droid.

## Comandos

```bash
./gradlew build                        # compila, prueba y comprueba todo; es lo que ejecuta la CI
./gradlew check                        # pruebas, ktlint, detekt, Android Lint, permisos y cabeceras
./gradlew ktlintCheck detekt           # solo estilo y análisis estático
./gradlew ktlintFormat                 # corrige el estilo
./gradlew comprobarPermisos            # falla con un permiso que no esté en su lista, en el manifiesto combinado
./gradlew comprobarCabeceras           # cabecera SPDX en los .kt, .kts, .sq, .sqm, .sh, .py, .ts, .sql y .jsonc con seguimiento en Git
./gradlew :shared:allTests             # pruebas de shared (hoy equivale a :shared:testAndroidHostTest)
./gradlew :androidApp:installDebug     # instala en el emulador
./gradlew :androidApp:installRelease   # instala en un móvil, o en el emulador para probar llamadas: la de depuración responde más despacio
herramientas/pruebas-de-pantalla.sh todos    # pruebas de pantalla en Android 10 y en Android 17, con emuladores que arranca y para él; admite un solo emulador y una clase
herramientas/buscar-textos-retirados.sh <versión>  # al cambiar strings.xml: textos de esa versión, ya retirados, que siguen en los documentos
herramientas/probar-llamadas-400.sh    # 30 llamadas 400 en el emulador; falla si alguna suena o tarda 500 ms o más
mise exec -- herramientas/probar-compartir.sh alm_api29   # compartir de punta a punta: su servidor, su base y su emulador
npm ci --prefix backend --ignore-scripts   # herramientas del servidor, desde el fichero de bloqueo
npm run comprobar --prefix backend     # tipos y pruebas del servidor; no necesita cuenta de Cloudflare
npm run local --prefix backend         # servidor, web y base en el ordenador, en http://localhost:8787
python3 herramientas/comprobar-web.py  # comprueba web/publico; con --publicar falla además si queda un hueco o «Borrador»
./gradlew :androidApp:installDebug -PdireccionServidor=http://127.0.0.1:8787   # la app contra él, con «adb reverse tcp:8787 tcp:8787»
adb emu gsm call 400123456             # simula una llamada entrante en el emulador
```

Requieren JDK 17 o posterior y `ANDROID_HOME` (o `local.properties`). Si la shell no carga `mise`, antepón `mise exec --`. `adb` está en `$ANDROID_HOME/platform-tools/`.

Actualiza esta sección si los comandos cambian.

## Forma de trabajar

1. Antes de escribir código, propón un plan por hitos y espera la aprobación.
2. Avanza por hitos pequeños y comprobables, con un commit por hito.
3. Las pruebas de `shared` se escriben a la vez que el código.
4. Al terminar cada hito, di qué has probado y cómo, y qué queda pendiente.
