# Configuración del proyecto

Estado: **parcial** (2026-12-24). Las decisiones de configuración están tomadas. La CI llega con I0001 y falta observarla en su primer pull request.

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

## Comprobaciones

Aprobadas por el autor el 2026-12-24.

- `.isswf/verification.json`: `./gradlew build` antes de integrar cada trabajo. SHA-256 aprobado: `a11e918e0902c6cdde4b501766d2d343a25cad669e76118ae32d55fce7ef53da`. La aprobación cubre las huellas que añada I0001/J002 al crear la CI. SHA-256 con la huella de `.github/workflows/ci.yml`: `2cdfbec441aa5f21694f245e0eedf88cbf6c6cd4daf8d55c1ff5e9a6f0e4b72b`.
- `.isswf/visual-surfaces.json`: los cambios de pantalla llevan capturas de antes y después, hechas en el emulador.
- `.isswf/project-guards.json`: los cambios en la configuración de ktlint y detekt se señalan en la revisión.
- La comprobación de cierre de cada iniciativa se ejecuta en este equipo, además de la CI del pull request.

## Pendiente

- CI en los pull requests: creada en I0001/J002 (`.github/workflows/ci.yml`). Falta observar su primera ejecución en GitHub.
