# Normas de las tiendas

Qué piden Google Play y las demás tiendas que afecte a la app, y cómo va. Se revisa al cerrar los hitos 4, 5 y 7 de la fase 3 y antes de publicar (fase 5).

Herramienta: plugin `app-store-compliance` 2.6.2. Solo mira código y ficheros: no demuestra que la ficha de seguridad de los datos coincida con lo que hace la app, y sus fechas son una copia que hay que confirmar en la página oficial.

## Revisión del 29/12/2026 (fase 2)

3 avisos críticos, 6 altos y 1 medio.

| Aviso | Veredicto | Qué se hace |
| --- | --- | --- |
| Falta explicar el uso de datos sensibles | Hoy no aplica: la app no envía nada y la bienvenida explica cada permiso. **Aplica desde la fase 3** | Paso «¿Quieres ayudar a otras personas?», hito 5 |
| Falta la política de privacidad | Real | Hito 7 |
| Sin optimizar con R8 | Real: hay unos 27 MB de código y Google lo pide a partir de 10 MB desde el 15/02/2027 | Hito 8, junto con la firma |
| Prueba cerrada de 12 personas durante 14 días | Real, si la cuenta es personal y nueva | Fase 5 |
| Permiso del registro de llamadas | Falso: el escáner lee la lista de permisos **prohibidos** de `androidApp/build.gradle.kts` | Nada |
| Permiso para dibujar sobre otras apps | Falso, por lo mismo | Nada |
| Servicio de accesibilidad | Falso: es una sonda de pruebas guardada como evidencia, no va en la app | Nada |
| Texto de relleno | Falso: está en una herramienta de desarrollo, no en la app | Nada |
| Credenciales sin cifrar | Falso: la app no tiene credenciales. Se vuelve a mirar cuando guarde el secreto del servidor | Hito 4 |
| Permisos sin comprobar | Falso: la app los comprueba y funciona si se rechazan | Nada |

## Fechas que nos afectan

| Desde | Qué | Fuente |
| --- | --- | --- |
| Enero de 2027, gradual | Las apps tienen que ser de un desarrollador verificado, también fuera de Google Play. Lo instalado por cable queda fuera | [Google](https://developer.android.com/blog/posts/android-developer-verification-2027) |
| 27/01/2027 | Declarar por qué se usa el permiso de contactos en apps para Android 17, como esta | [Google](https://support.google.com/googleplay/android-developer/answer/16909972) |
| 15/02/2027 | Código optimizado con R8 | [Google](https://support.google.com/googleplay/android-developer/answer/18852573) |
