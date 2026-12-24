# I0001: Fase 1: base del proyecto

Type: enhancement

Integration: initiative-branch

Especificación: [fase 1](../../../docs/02-fase1-especificacion.md), [pantallas](../../../docs/03-pantallas-fase1.md) y [lienzo](../../../docs/lienzo/README.md). Reglas del proyecto: [CLAUDE.md](../../../CLAUDE.md).

Resultado: la app se compila, se instala y cada cambio se comprueba en GitHub.

La fase 1 se reparte en cuatro iniciativas, en este orden: I0001 (base del proyecto), [I0002](../I0002/plan.md) (reconocer y guardar llamadas), [I0003](../I0003/plan.md) (filtrar llamadas) e [I0004](../I0004/plan.md) (pantallas). Las dos semanas de uso propio se comprueban al empezar la fase 2, en [I0005](../I0005/plan.md).

## Decisions

- 2026-12-24: Origen. El autor aportó la definición y pidió: "¿preparas el proyecto y sus iniciativas?". Autoriza la preparación, no el inicio de ningún trabajo.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 1 pasa a cuatro iniciativas, cada una con un resultado que se puede probar e integrar por separado.
- 2026-12-24: Inicio. El autor escribió: "ok!, tienes autorizadas todas las iniciativas de la fase 1!". Inicia I0001, I0002, I0003 e I0004, en ese orden, y cubre integrarlas en `main` con la CI en verde.
- 2026-12-24: Aviso previo. El autor escribió: "antes de arrancar avisame porfa..". El coordinador le avisa y espera su confirmación antes de despachar J001.
- 2026-12-24: Confirmación. El autor escribió: "Sí, activa isSWF y lleva adelante las iniciativas I0001 a I0004 de la fase 1 de adios-llamadas-molestas, integrándolas en main con la CI en verde (ademas como todo es nuevo nno podemos romper nada)". Cumple el aviso previo, inicia todos los trabajos de I0001 a I0004 y es la decisión de integración de cada iniciativa.
- 2026-12-24: Dependencias. El autor aprobó los cuatro grupos propuestos: corrutinas y serialización, AndroidX básicas, pruebas de Android y calidad de código (ktlint y detekt). Están en la especificación de la fase 1.
- 2026-12-24: Entorno. El coordinador preguntó: "¿Puedo instalar el entorno de Android en este equipo?". El autor respondió "2 si claro!" y autorizó aceptar en su nombre las licencias del SDK ("Sí, acéptalas"). Quedaron instalados Java 21, el SDK 37.2, `adb` y dos emuladores (Android 10 y 17), que arrancan.
- 2026-12-24: Copias de seguridad (coordinador). La app desactiva la copia automática de Android: por defecto está activa y subiría el historial a la nube, en contra de "Nada sale de tu móvil".
- 2026-12-24: Alcance de J001 (coordinador). V001 señala que la especificación cita una tarea de pruebas que no existe; se corrige esa línea de `docs/02-fase1-especificacion.md` dentro de J001.
- 2026-12-24: Preguntas al autor (pendientes). J001 pasa la revisión V002, pero integrarlo exige `.isswf/verification.json`, que solo se escribe con su aprobación. Se le pregunta en un solo mensaje: (1) comprobación obligatoria `./gradlew build`, superficies visuales, rutas de calidad y cierre en local, con recomendación de aprobarlas; (2) textos de la notificación al colgar y al avisar, para I0003; (3) qué muestra "Avisarme también de ellos", para I0003; (4) si mantiene el nombre corto "Adiós Llamadas", que los lanzadores de cinco columnas recortan, con recomendación de mantenerlo.
- 2026-12-24: Aprobación previa. El autor escribió: "Si a las 4 y esta aprobada todas las iniciativas de la fase 1 y todo pre aprobado que es repo nuevo". El coordinador toma las decisiones abiertas de la fase 1 con la opción que recomienda y las anota aquí. No cubre gasto, publicar versiones ni salir de la fase 1.
- 2026-12-24: Comprobaciones. A la pregunta 1 el autor respondió "Sí": `./gradlew build` es la comprobación obligatoria de cada trabajo, los cambios de pantalla llevan capturas del emulador, se vigilan las rutas de configuración de ktlint y detekt, y el cierre se comprueba en este equipo además de en la CI. Cubre las huellas que añada J002.
- 2026-12-24: Nombre corto. A la pregunta 4 el autor respondió "Sí": se mantiene "Adiós Llamadas"; se mira en su móvil al final de la fase.
- 2026-12-24: Alcance de J002 (coordinador, con la aprobación previa). La corrección de V001 incluye el comentario de `./gradlew build` del `README.md` y añade los `build.gradle.kts` a `qualityPaths` de `.isswf/project-guards.json`, porque ahí viven las comprobaciones.
- Operator 2026-12-24: retrospective accepted. Registro: `.isswf/retrospectives/fase-1.md`. Al cierre se había propuesto sin respuesta.

## J001

- Status: completed
- Size: M: crea la estructura de compilación de la que depende todo lo demás y elige versiones compatibles entre sí.
- Objective: Proyecto Kotlin Multiplatform con `shared` y `androidApp` que compila, se instala en el emulador y abre una pantalla mínima con el nombre y el icono de la app.
- Depends on: None
- Brief: [brief-r2.md](jobs/J001/brief-r2.md)
- Blocker: None.
- Next step: None.

### Acceptance

- `./gradlew build` termina sin errores desde un clon limpio y ejecuta al menos una prueba de `shared`.
- La app se instala en el emulador, se abre y muestra su nombre y su icono; el lanzador la llama "Adiós Llamadas".
- Identidad, SDK y herramientas cumplen las tablas de la especificación de la fase 1, con las versiones en `libs.versions.toml`.
- El manifiesto combinado no declara `INTERNET` y la copia de seguridad y la transferencia entre dispositivos excluyen los datos de la app.
- `.gitignore` excluye secretos, `local.properties`, almacenes de claves y resultados de compilación.
- `CLAUDE.md` y `README.md` citan los comandos reales, incluido el de las pruebas de `shared`.

### Evidence

- Integrado en initiative/I0001; V002 pass; sello de ./gradlew build en 5136a9f; app abierta en Android 10 y 17
- merge risk: medium (V002)

## J002

- Status: completed
- Size: S: configuración sin lógica de la app, comprobable con una ejecución de CI.
- Objective: Cada pull request pasa en GitHub Actions por compilación, pruebas, ktlint, detekt y la comprobación de permisos.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El workflow se ejecuta en los pull requests a `main` y falla si falla la compilación, una prueba, ktlint o detekt.
- Falla también si el manifiesto combinado declara `INTERNET`, `READ_CALL_LOG` o `SYSTEM_ALERT_WINDOW`.
- Un fichero Kotlin sin la cabecera SPDX hace fallar la comprobación.
- El workflow usa permisos de solo lectura y no necesita secretos.
- El autor recibe para aprobar la propuesta de `.isswf/verification.json`, `.isswf/project-guards.json` y `.isswf/visual-surfaces.json`.

### Evidence

- V002 pass sobre aa0ee85; PR #3 integrado en `main` (c172d80) con la CI en verde sobre 89dcb9e (run 51576301378); cierre comprobado en este equipo en c172d80 ([close-verification.json](close-verification.json)).
- merge risk: medium (V002); F4 se corrige en I0002/J001.
