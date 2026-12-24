# Configuración del proyecto

Estado: **parcial** (2026-12-24). Las decisiones de configuración están tomadas. Faltan la CI y las comprobaciones, que llegan con I0001.

## Seguimiento y entrega

- Seguimiento: `github`, repositorio `iseoane/adios-llamadas-molestas` (público), remoto `origin`.
- Rama de integración: `main`. El trabajo se hace en ramas o en `initiative/<id>` y llega a `main` por pull request.
- Directorio de estado: `.isswf/`. Está en Git y es público: aquí no se anotan credenciales, datos personales ni rutas privadas.

Acciones remotas concedidas por el autor el 2026-12-24, para el trabajo que él inicie:

- Subir ramas de trabajo y crear o actualizar pull requests: concedido.
- Integrar en `main` una iniciativa iniciada por el autor, solo con la CI en verde: concedido.
- Leer, crear y editar incidencias y etiquetas: concedido.
- Records-only direct push: granted

Lo demás está denegado: publicar versiones, desplegar, auto-merge y cualquier otro push directo a `main`. Este registro no inicia ningún trabajo.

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
- Vinculación: `isswf dispatch` pasa a acpx el checkout asignado como `--cwd` y como directorio del proceso (leído en el código de isSWF 1.14.0). Falta observarlo en este proyecto, en el primer despacho.

## Delegación

- isSWF 1.14.0, código en `c521e76bdf36ee506a627c0b3756e218607d6b3d`.
- acpx 0.27.4 y claude-agent-acp 0.119.2 instalados, con los ficheros de versiones iguales a los de la release.
- No se ha llamado a ningún modelo durante la configuración: disponibilidad y cuota están sin comprobar.

## Memoria e índice

- Engram: en uso. Identidad `adios-llamadas-molestas`, de `.engram/config.json`, aprobada por el autor el 2026-12-24.
- Codegraph: conectado e inicializado con permiso del autor el 2026-12-24. El índice es local y todavía no contiene código.

## Entorno de Android

Instalado el 2026-12-24 con permiso del autor, sin `sudo`: Java 21 (Temurin, con `mise`), Android SDK 37.2 con build-tools 37.0.0, `adb` y los emuladores `alm_api29` (Android 10) y `alm_api37` (Android 17). `ANDROID_HOME` está en la configuración global de `mise`.

## Pendiente

- CI en los pull requests: I0001, J002. Sin ella no se puede integrar ni cerrar una iniciativa.
- `.isswf/verification.json` con su huella aprobada, y la regla de comprobaciones de `AGENTS.md`: se proponen en J002.
- `.isswf/visual-surfaces.json` y `.isswf/project-guards.json`: se proponen en J002.
- Dónde se ejecuta la suite de cierre, en local o en CI: se pregunta en J002.
