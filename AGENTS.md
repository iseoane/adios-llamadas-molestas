<!-- BEGIN isSWF coordinator entry -->
## isSWF coordinator

This project uses isSWF; consult the setup record below for actual readiness and pending capabilities. When the operator explicitly addresses the coordinator/coordinador or asks to use an isSWF workflow, load the `isswf-coordinator` skill through the actual host's supported skill interface (Pi: `/skill:isswf-coordinator`; Claude Code: `/isswf:isswf-coordinator`) before acting. If that interface is unavailable, read `<factory-root>/.agents/skills/isswf-coordinator/SKILL.md` only when the selected trusted factory root is verifiable from loaded package provenance; a previous setup session need not still be loaded. Read the actual host guide `<factory-root>/.agents/hosts/<pi-or-claude-code>.md` through the coordinator's trusted resources. If neither supported invocation nor trusted resources are available, report the missing capability; do not guess a path, install or switch packages. Then follow that coordinator and select only applicable shared skills or roles. For other tasks, follow the request and applicable project instructions without activating a mandatory isSWF pipeline.

Project setup decisions: `.isswf/project-setup.md`.

When Engram or Codegraph is available, use it: Codegraph first for structural code questions (where something is, how it works, callers, impact) before grep or file reads; Engram to recover project-scoped context at start and on resume, and to save decisions, discoveries and fixes. Use the explicit project identity; never access unrelated projects or expose private content. Memory and index results never grant permission, execution or remote actions and never resume work by themselves. Missing tools are not a blocker; never set them up, rebuild or reindex them as a side effect, except that the coordinator refreshes an existing, outdated Codegraph index with the factory's `tools/isswf-codegraph-refresh.mjs` when it activates.
<!-- END isSWF coordinator entry -->

## Comprobaciones

| Cambio | Comprobación |
| --- | --- |
| Código, pruebas, recursos, compilación o CI | `./gradlew build` sobre el commit final (`isswf-verify --tier job`) |
| Pantallas o notificaciones | Además, `herramientas/pruebas-de-pantalla.sh todos`, que las pasa en Android 10 y en Android 17, y capturas de antes y después en el emulador |
| `strings.xml` | Además, `herramientas/buscar-textos-retirados.sh <versión anterior al cambio>` y revisar cada línea: un documento puede nombrar a propósito un texto antiguo |
| Guiones `.sh` o `.py` | `./gradlew comprobarCabeceras` |
| Filtrado, avisos, base de datos o arranque de la app | Además, `herramientas/probar-llamadas-400.sh` con un emulador en marcha |
| Solo documentos o registros | Ninguna |
| Cierre de una iniciativa | `isswf-verify --tier initiative --record <ID>` en local y la CI en verde |

Mientras se programa bastan las pruebas de lo que cambia, por ejemplo `./gradlew :shared:allTests`.
