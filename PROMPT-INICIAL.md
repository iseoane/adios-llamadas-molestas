# Prompt inicial para Claude Code

Copia esta carpeta a tu equipo, abre Claude Code dentro de ella y empieza en modo plan (Shift+Tab hasta "plan mode"). Después pega esto:

---

Vamos a construir la fase 1 de este proyecto. Lee `CLAUDE.md` y los documentos de `docs/`, en este orden: `02-fase1-especificacion.md`, `03-pantallas-fase1.md` y `01-diseno-general.md` (este último solo como contexto). `04-fase2-especificacion.md` es la fase siguiente: no la implementes, pero tenla en cuenta para no cerrarle puertas.

Antes de escribir código:

1. Comprueba qué tengo instalado (JDK, Android SDK, Android Studio, emulador, `adb`) y dime qué falta.
2. Dime si ves algo ambiguo, contradictorio o arriesgado en la especificación.
3. Propón un plan por hitos pequeños, cada uno con cómo se comprueba. Como orientación:
   - Hito 1: esqueleto KMP (`shared` + `androidApp`) que compila, con `.gitignore`, repositorio git, el `LICENSE` y el `README.md` que ya están en la carpeta.
   - Hito 2: normalización de números y motor de reglas en `shared`, con pruebas.
   - Hito 3: base de datos SQLDelight.
   - Hito 4: `CallScreeningService` con los tres modos y notificación, probado con `adb emu gsm call`.
   - Hito 5: pantallas (bienvenida, historial, detalle, ajustes).
   - Hito 6: prueba técnica de estados de llamada y documentación de las pruebas manuales.

No empieces a programar hasta que apruebe el plan.

---

## Consejos

- Revisa cada hito antes de aprobar el siguiente; el agente lo agradece y tú controlas el rumbo.
- Para la prueba real, instala la app en tu móvil con `./gradlew :androidApp:installRelease` (con depuración USB activada) y asígnale el rol de filtrado de llamadas.
- Si el agente propone algo que contradice `CLAUDE.md`, recuérdale que lo lea; ese fichero es la fuente de reglas del proyecto.
