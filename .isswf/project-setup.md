# Configuración del proyecto

Estado: **completa** (2026-12-24). Las decisiones de configuración están tomadas, la CI está observada en el PR #3 (run 51576301378) y la vinculación de los worktrees, en los despachos de I0001.

## Seguimiento y entrega

- Seguimiento: `github`, repositorio `iseoane/adios-llamadas-molestas` (público), remoto `origin`.
- Rama de integración de la fase 2: `fase-2`, desde el 2026-12-25 (clave local de Git `isswf.baseBranch`, que hay que poner en cada clon). El trabajo se hace en ramas o en `initiative/<id>` y llega a `fase-2` por pull request. Al crear uno se indica siempre `--base fase-2`: GitHub propone `main`.
- Rama de integración de la fase 3: `fase-3`, desde el 2026-12-29, con las mismas reglas que tuvo `fase-2`. No pasa a `main` sin otra autorización del autor.
- `main` lleva la fase 2 desde el 2026-12-29: el autor autorizó el paso sin completar las dos semanas de uso de la fase 1 (I0013).
- Directorio de estado: `.isswf/`. Está en Git y es público: aquí no se anotan credenciales, datos personales ni rutas privadas.

Acciones remotas concedidas por el autor el 2026-12-24, para el trabajo que él inicie:

- Subir ramas de trabajo y crear o actualizar pull requests: concedido.
- Integrar en `main` una iniciativa iniciada por el autor, solo con la CI en verde: concedido para la fase 1. Para la fase 2 el autor lo cambió el 2026-12-25: se integra en `fase-2` con la CI en verde, «nunca en main». El 2026-12-29 autorizó pasar la fase 2 a `main`, una sola vez (I0013).
- Leer, crear y editar incidencias y etiquetas: concedido.
- Records-only direct push: granted

Lo demás está denegado: publicar versiones, desplegar, auto-merge, integrar en `main` otra fase sin autorización del autor y cualquier otro push directo a `main` o a `fase-2`. Este registro no inicia ningún trabajo.

## Host, modelos y límites

- Host: Claude Code (2.1.354 observada). Pi no está configurado en este proyecto.
- El autor aceptó los valores por defecto el 2026-12-24. Los de cada rol se aplican en `.isswf/dispatch-selection.json`, que es su única fuente editable.
- Coordinador: `opus` / `low` es una preferencia aprobada, no aplicada. El autor la elige en la sesión con `/model` y `/effort`.
- Revisión por unidad funcional: como máximo tres rondas y dos ciclos de corrección.
- Cada encargo fija su límite de agentes, tiempo y coste antes de despacharse. Esta configuración no autoriza gasto de pago.
- Los roles son condicionales; no hay una secuencia obligatoria.

## Espacio de trabajo

- Política: un worktree separado por cada encargo de escritura. Los roles de solo lectura no lo necesitan.
- Ubicación: clave local de Git `isswf.worktreeRoot`, en cada clon.
- Vinculación: `isswf dispatch` pasa a acpx el checkout asignado como `--cwd` y como directorio del proceso (leído en el código de isSWF 1.14.0). Observado en este proyecto en los despachos de I0001.

## Delegación

- isSWF 1.14.0, código en `c521e76bdf36ee506a627c0b3756e218607d6b3d`.
- acpx 0.27.4 y claude-agent-acp 0.119.2 instalados, con los ficheros de versiones iguales a los de la release.
- No se ha llamado a ningún modelo durante la configuración: disponibilidad y cuota están sin comprobar.

## Memoria e índice

- Engram: en uso. Identidad `adios-llamadas-molestas`, de `.engram/config.json`, aprobada por el autor el 2026-12-24.
- Codegraph: conectado e inicializado con permiso del autor el 2026-12-24. El índice es local y todavía no contiene código.

## Entorno de Android

Instalado el 2026-12-24 con permiso del autor, sin `sudo`: Java 21 (Temurin, con `mise`), Android SDK 37.2 con build-tools 37.0.0, `adb` y los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17). `ANDROID_HOME` está en la configuración global de `mise`.

## Comprobaciones

Aprobadas por el autor el 2026-12-24.

- `.isswf/verification.json`: `./gradlew build` antes de integrar cada trabajo. SHA-256 aprobado: `a11e918e0902c6cdde4b501766d2d343a25cad669e76118ae32d55fce7ef53da`. La aprobación cubre las huellas que añada I0001/J002 al crear la CI. SHA-256 actual, con la huella de `.github/workflows/ci.yml` desde que la CI también cubre `fase-3` y el servidor: `219379f9b17047de9ce2b348d52518d5ac589c0db720054305ce673e71d9d6e4`.
- `.isswf/visual-surfaces.json`: los cambios de pantalla llevan capturas de antes y después, hechas en el emulador.
- `.isswf/project-guards.json`: los cambios en la configuración de ktlint y detekt, y en los `build.gradle.kts`, se señalan en la revisión.
- La comprobación de cierre de cada iniciativa se ejecuta en este equipo, además de la CI del pull request.

## Acuerdos para los próximos trabajos

Aprobados por el autor el 2026-12-27, a partir de la [retrospectiva de la fase 2](retrospectives/fase-2.md). El coordinador los copia en el encargo que corresponda.

- **Primer trabajo de pantallas de cada fase.** Entre sus criterios de aceptación está enseñar al autor sus capturas en una sola página al cerrarlo, sin frenar lo demás. `## Decisions` anota qué vio y qué dijo antes de empezar el segundo trabajo de pantallas.
- **Comprobación final de una fase.** Cada fila de su tabla de criterios cita el fichero de salida guardado; sin él, la fila dice «No probado». Se entrega con un commit por versión de Android.

Aprobados por el autor el 2026-12-30, a partir de la [retrospectiva de I0015](retrospectives/fase-3-i0015.md).

- **Gasto previsto.** Al preguntar por el gasto se cuentan 4 ejecuciones de agentes por cada trabajo S o M: intento, revisión, corrección y segunda revisión.
- **Memoria del equipo.** Los agentes van de uno en uno. Antes de un trabajo que compile se mira si hay otra sesión trabajando y, si la hay, se pregunta al autor.
- **Peticiones que se cruzan.** Si la persona puede pedir algo mientras corre una tarea, el encargo exige probar cada petición con la tarea en marcha, con la tarea esperando un reintento y sin tarea. Desde el 2026-12-30, por la [retrospectiva de I0016](retrospectives/fase-3-i0016.md), también desde una pantalla abierta de nuevo: tras salir de ella y tras cerrar Android la app.
