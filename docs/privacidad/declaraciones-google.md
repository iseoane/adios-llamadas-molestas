# Declaraciones para Google Play

**Borradores para el autor.** Nada está enviado. Las páginas oficiales se leyeron en inglés el 2 de enero de 2027; antes de enviar, se vuelven a mirar. Qué se manda y cuánto se guarda está en la [política de privacidad](politica-de-privacidad.md).

## 1. Seguridad de los datos

- Página: <https://support.google.com/googleplay/android-developer/answer/10787469> (consultada el 2/01/2027).
- La ficha es una sola para todas las versiones publicadas, y también hay que rellenarla en las pruebas cerradas y abiertas. «Recoger» es sacar datos del móvil, también con un identificador en vez del nombre. Pasarlos a un proveedor que los trata por encargo no cuenta como «compartir».

| Pregunta | Respuesta propuesta |
| --- | --- |
| ¿Recoge o comparte datos? | Sí, los recoge |
| ¿Cifrados al viajar? | Sí: la versión publicable solo usa HTTPS |
| ¿Se puede pedir que se borren? | Sí, con «Borrar lo que compartí»; además las llamadas caducan a los 90 días |
| ¿Los comparte? | No: Cloudflare es proveedor |
| ¿Tratamiento efímero? | No, se guardan |
| ¿Obligatorio u opcional? | Opcional: solo si la persona acepta compartir, y la app funciona sin ello |

Tipos de datos propuestos:

| Categoría y tipo de Google | Qué es aquí | Finalidad |
| --- | --- | --- |
| Contactos → Contactos | Historial de llamadas: Google incluye ahí «call history», con frecuencia y duración. **La agenda no sale** | Funcionamiento de la app; prevención del fraude y seguridad |
| Actividad en la app → Otras acciones | La respuesta (publicidad o estafa) y qué se hizo con la llamada | Funcionamiento; prevención del fraude |
| Actividad en la app → Otras acciones | Puntuación y señales, para medir cuáles aciertan | Estadísticas (Analytics) |
| Identificadores del dispositivo u otros | La clave al azar de la app | Funcionamiento; prevención del fraude (límites) |

No se declaran: ubicación (la IP no se usa para situar a nadie), número de teléfono de la persona, nombre, registros de fallos ni diagnósticos.

Dudas que decide el autor, mirando el formulario:

- El número de quien llama no es un dato de quien usa la app y ninguna categoría le va bien. Declararlo en «Contactos» es lo prudente, aunque la ficha puede hacer pensar que sale la agenda: conviene explicarlo en la descripción.
- El código de invitación se manda una vez y el servidor no lo une a la clave: no se declara aparte.
- La lista de números marcados llega a otros usuarios. Son recuentos sin autor, y quien comparte lo acepta en la app; por eso se responde que no se «comparte».

## 2. Permiso de contactos

- Páginas (consultadas el 2/01/2027): <https://support.google.com/googleplay/android-developer/answer/16909972> y <https://support.google.com/googleplay/android-developer/answer/16935362>.
- Las apps para Android 17 (API 37) o posterior que pidan `READ_CONTACTS` tienen que declarar por qué el selector de contactos no les basta. Esta lo es. Cumplimiento obligatorio desde el **27/01/2027**, con 30 días de prórroga automática que se piden en la consola.

**Pregunta 1, qué funciones lo necesitan:** *Call Screening* (identificar, bloquear o filtrar llamadas entrantes). Google pone de ejemplo el bloqueo de spam que necesita conocer todos los contactos guardados.

**Pregunta 2, por qué no basta el selector:**

> La app es un filtro de llamadas. Con cada llamada entrante comprueba si el número está en la agenda, sin que la persona haga nada y antes de que deje de sonar. El selector de contactos solo da los que la persona elige a mano en ese momento: no puede responder sobre un número que acaba de llamar ni sobre los contactos añadidos después. La app solo pregunta si un número está; no lee nombres, no copia la agenda y no envía ningún contacto. Si la persona comparte llamadas, la app vuelve a mirar la agenda antes de cada envío para no mandar nunca la de un contacto.

Además, la función principal tiene que figurar en la descripción de la tienda.

## 3. Borrado de datos

- Páginas (consultadas el 2/01/2027): <https://support.google.com/googleplay/android-developer/answer/13327111> y <https://support.google.com/googleplay/android-developer/answer/9888076> (redirige a la 10144311).
- **¿Exige Google una vía web si la app no crea cuentas? No.** La vía web y la vía dentro de la app se exigen «si la app permite crear cuentas». Las preguntas sobre borrado de la ficha las contestan todos.
- Google llama cuenta a una identidad de usuario, que la app ofrece como función, con la que identificarse. Aquí no hay nombre, correo, contraseña ni inicio de sesión: la clave al azar y el código de invitación no son eso. Que no cuenten como cuenta es **conclusión nuestra**, no algo que la página diga de este caso.

Respuestas propuestas:

- ¿La app permite crear una cuenta? No.
- ¿Se puede pedir el borrado de datos? Sí: Ajustes, «Compartir con otros usuarios», «Borrar lo que compartí». Además, las llamadas se borran solas a los 90 días.
- Texto exacto de las preguntas de borrado tal como salen hoy en Play Console: [POR COMPROBAR] en <https://support.google.com/googleplay/android-developer/answer/13327111> y en la consola, en «Contenido de la aplicación» → «Seguridad de los datos».

Después de desinstalar no hay forma de pedir el borrado de lo propio, ni por correo: nadie sabe cuáles son sus llamadas. Caducan a los 90 días.

## Lo que la política tiene que cumplir para Google

De la página de datos de usuario: en una dirección pública, sin restringir por país, que no sea un PDF ni editable; titulada como política de privacidad; nombrando a la app o a quien figura en la tienda; con un contacto, los datos, con quién se comparten, cómo se protegen y cuánto se guardan. Enlazada en Play Console **y dentro de la app** (pendiente, I0018/J003).

La misma página pide explicar en la app, antes de recoger datos, qué se recoge y para qué, y un sí expreso. La pantalla «¿Compartes con otros usuarios?» lo hace, pero «Qué se comparte» no menciona la clave al azar ni si se contestó o se colgó: conviene revisarlo.
