# Evaluación de impacto en la protección de datos (EIPD)

**Borrador del 2 de enero de 2027, sin revisar por nadie que sepa de protección de datos.** Responsable: [RESPONSABLE]. Contacto: [CONTACTO].

Es para el autor. Qué datos salen, cuánto se guardan y cómo se ejercen los derechos está en la [política de privacidad](politica-de-privacidad.md); aquí no se repite. Las reglas I… y los riesgos aceptados N… son los de [`docs/threat-model.md`](../threat-model.md).

## 1. El tratamiento

- **Finalidad:** avisar de los números que otras personas marcaron como publicidad o estafa y, si la persona lo activa, silenciarlos. Guardar además lo necesario para relacionar números en la fase 4, sin calcular nada todavía.
- **Personas afectadas:** quien comparte, que da permiso, y quien llama, que no lo ha dado. Quien llama puede ser un particular: de un móvil sin marcar no se sabe si es de una empresa.
- **Recorrido:** el móvil elige las llamadas, las manda por HTTPS a un servidor en Cloudflare Workers con base D1, el servidor recuenta cada 30 minutos y publica una lista que bajan todos los móviles. La decisión sobre cada llamada se toma en el móvil.
- **Encargado:** Cloudflare.
- **Escala:** grupo cerrado con código de invitación. Abrirlo a más gente obliga a revisar este documento.
- **Estado:** el servidor no está publicado y solo hay datos inventados.

## 2. Necesidad y proporción

| Pregunta | Respuesta |
| --- | --- |
| ¿Hace falta compartir? | Sí para este fin: un móvil solo no sabe lo que han sufrido otros. La app funciona igual sin compartir |
| ¿Hace falta cada dato? | Número, respuesta, conversación y hora bastan para la lista. `resultado`, `orden`, `timbre_s`, `puntuacion` y `senales` no cuentan para la lista: son para la fase 4 o para medir aciertos. **Es lo menos justificado** |
| ¿Hacen falta las llamadas sin marcar? | Dicen cuántos contestaron y cuántos no marcaron, que frena marcas injustas. Decisión del autor del 29/12/2026 |
| ¿Se minimiza? | Hora sin minutos, duración en tres tramos, sin agenda ni número propio, fijos sin marcar solo con aviso propio |
| ¿Plazo? | 90 días, que bastan para campañas de días |
| ¿Hay algo menos intrusivo? | Preguntar al servidor durante cada llamada se descartó: diría quién llama a cada persona. Una lista de terceros exigiría un acuerdo |

### Bases legales propuestas (pendientes de revisión)

- **Quien comparte: consentimiento** (art. 6.1.a del RGPD). Está apagado hasta que acepta, con «Sí, compartir» y «Ahora no» iguales (I37), y puede retirarlo.
- **Quien llama: interés legítimo** (art. 6.1.f). No puede consentir. El interés es proteger a personas, a menudo mayores, de publicidad no pedida y de estafas. A favor de la ponderación: solo se publica un número si lo marcan varias personas, no se publica cuántas, no hay consulta pública y cabe reclamar. En contra: los móviles de particulares sin marcar también se guardan 90 días.
- **Información a quien llama** (art. 14): no se le puede escribir uno a uno; se propone informar en la política pública y acogerse al art. 14.5.b. Por revisar.

## 3. Riesgos

Gravedad y probabilidad: baja, media o alta, estimadas por el redactor con las medidas ya puestas.

| # | Riesgo | Afecta a | Gravedad | Probabilidad | Qué lo reduce |
| --- | --- | --- | --- | --- | --- |
| R1 | Se guarda el número de un particular que no ha dado permiso (un repartidor, una consulta) | Quien llama | Media | Alta | Nunca sale lo de la agenda, lo conocido ni lo silenciado a mano (I2); una conversación de más de un minuto sin marca excluye móviles y fijos; 90 días (I22) |
| R2 | Un inocente queda marcado, por error o mala fe | Quien llama | Alta | Media; **alta en la prueba**, donde bastan 2 personas | Personas distintas y proporción mínima (I20); límites diarios (I16); código de uso único y renovación no antes de 85 días (I15); exclusión tras reclamar (I21). Quedan N4 (varios de acuerdo) y N6 (contar dos veces) |
| R3 | Sale un dato que la persona no esperaba | Quien comparte | Alta | Baja | Sin permiso no sale nada (I1); solo los campos del contrato y sin otras respuestas (I4); nada sobre devoluciones ni conversaciones anteriores (I5); espera de 24 horas (I3). Queda N5: `orden` deja ver que hubo otra llamada en esa hora, y `SILENCIADA`, que la persona ya había silenciado ese número |
| R4 | Alguien lee, cambia o borra las llamadas de otro, o sabe de quién son | Quien comparte | Alta | Baja | Secreto de 32 bytes (I32), del que solo se guarda la huella (I13); cada cual solo toca lo suyo (I14); sin explicación en los errores ni registros (I19) |
| R5 | Fuga de la base: números y horas unidos a un identificador. Con fechas de alta y pocas personas podría deducirse quién es | Ambos | Alta | Baja | Sin nombre, agenda, número propio ni dirección IP; consultas con parámetros (I18); 90 días (I22). Acceso del autor: asegurar su cuenta de Cloudflare |
| R6 | La lista revela números a quien no debe, o deja adivinar quién marcó | Ambos | Media; **alta en la prueba** | Alta | Solo números que superan el umbral, sin recuentos ni autores (I23). N1. En la prueba son pocas personas que pueden conocerse: si un número aparece, lo marcaron al menos 2 de ellas, y quien fue una sabe que hubo otra |
| R7 | Datos fuera de la UE al atender la petición | Ambos | Media | Alta | Base con jurisdicción «eu»; ver 4.3 |
| R8 | Dirección IP a la vista de Cloudflare | Quien comparte y quien solo baja la lista | Baja | Alta | El servidor no la guarda; registros y vistas previas apagados (I8, I19). N2 |
| R9 | Se pierde una llamada importante (médico, familia) por el silencio automático | Quien usa la app | Alta | Baja; **media en la prueba**, donde bastan 3 personas | Ver 4.5 |
| R10 | Lo compartido no se puede borrar: desinstalación, móvil perdido, secreto que ya no vale | Quien comparte | Media | Media | Caducidad a 90 días; aviso en la política. Los envíos se guardan antes de mandarlos (I27) |
| R11 | Una copia de seguridad devuelve datos ya borrados o exclusiones anteriores | Ambos | Media | Baja | Nada escrito todavía: ver pendientes |
| R12 | Un servidor equivocado o tomado por otro marca cualquier número | Quien usa la app y quien llama | Alta | Baja | La lista se comprueba (I28), no silencia a conocidos (I36) y caduca a los 14 días; HTTPS sin redirecciones (I29, I30) |

## 4. Los puntos que pide la especificación

### 4.1 Quien llama no ha dado permiso

Es el riesgo principal (R1 y R2). Su número no deja de ser personal por ir sin nombre, ni por guardar su huella: el espacio de números es pequeño. Puede reclamar y oponerse; mientras se revisa, el número sale de la lista. **Falta** decidir cómo se comprueba que quien reclama es el titular y cómo se atiende una petición de acceso sin revelar nada sobre quienes compartieron. Excluir saca el número de la lista, pero no borra sus llamadas ni impide que lleguen más; y caduca a los 24 meses. Si la oposición debe borrar y dejar de recibir, hay que construirlo.

«Estafa» es la opinión de quien recibió la llamada sobre un número. Conviene que la revisión diga si se trata como dato sobre una posible infracción (art. 10).

### 4.2 La lista viaja a todos los móviles y cualquiera puede bajarla

Riesgo aceptado (N1). La petición no lleva secreto porque la recibe también quien no comparte. La dirección no está en el código público, pero va dentro de la app y se puede sacar de ella; con eso se baja la lista entera de números marcados. No lleva recuentos ni autores (I23), ni hay buscador. Un número retirado puede seguir hasta el día siguiente en la lista completa (I21), unos 30 días en el registro de cambios y hasta 14 días en un móvil sin conexión (I36). **Por decidir:** si basta para abrirla fuera del grupo cerrado.

### 4.3 Cloudflare atiende la petición fuera de donde guarda los datos

La jurisdicción «eu» cubre dónde se guarda y funciona la base, no dónde se ejecuta el programa, que es en el centro más cercano a la persona, también fuera de la UE si está fuera. **Por hacer antes de publicar:** crear la base con esa jurisdicción (hoy no hay base real), aceptar el acuerdo de encargo de Cloudflare y comprobar qué garantía cubre las transferencias internacionales [POR COMPROBAR en la documentación de Cloudflare].

### 4.4 Cloudflare ve la dirección IP

Es inevitable para contestar (N2). El servidor no la guarda ni la usa, y los registros automáticos están apagados (I8). La app no manda el modelo del móvil (I30). Lo que conserve Cloudflare por su cuenta depende de su contrato [POR COMPROBAR].

### 4.5 El silencio automático

Cada persona puede activar «Silenciar lo que marcan muchas personas», apagado de entrada. **A fecha de este borrador la app no lo tiene todavía**; esto es lo que fija la especificación y hay que revisarlo cuando esté.

- Solo móviles, con 20 personas y una marca en los últimos 30 días. **En el grupo de prueba bastan 3**: tres personas que se equivocan, o que se ponen de acuerdo, dejan sin sonar un móvil a todos los que lo activen.
- Solo si la agenda se ha comprobado y el número no está; si no se pudo, suena.
- No afecta a quien la persona dijo que conoce ni a números donde pulsó «Dejar de silenciar».
- Antes de activarlo se dice que se pueden perder llamadas válidas, dónde verlas y cómo deshacerlo.
- Lista con más de 14 días, o ilegible a tiempo: la llamada suena.

Es una decisión automática sobre la llamada de un tercero, pero la activa quien la recibe, no cierra ninguna puerta (la llamada queda registrada) y se deshace. **Por revisar:** si el art. 22 del RGPD tiene aquí algo que decir.

## 5. Por decidir o por hacer

Antes de la primera persona real:

1. Responsable y contacto.
2. Revisión por alguien que sepa de protección de datos: bases legales, art. 14 y 10, si esta EIPD basta, y si R2 y R6, que en la prueba siguen altos, obligan a consultar a la AEPD o a subir el umbral de 2 personas.
3. Cómo se atiende una reclamación: comprobar al titular, plazo (un mes, art. 12), cómo se excluye el número y si se borran además sus llamadas. No hay tabla de reclamaciones; se propone guardarlas 24 meses, como dice el diseño general.
4. Las copias: el diseño general prevé una exportación cifrada fuera de Cloudflare, sin plazo ni herramienta. Fijar su plazo y añadirlo a la política, y repetir borrados y exclusiones tras restaurar.
5. Las claves que nunca se cambian ni se borran (quien deja la app) se quedan en el servidor con el día del alta. Decidir si caducan por falta de uso.
6. Los códigos de invitación se borran a mano al cerrar la prueba. Apuntar quién recibió cada uno uniría personas con claves por la fecha: mejor no apuntarlo.
7. Registro de actividades de tratamiento y contrato de encargo.
8. Auditoría de seguridad completa (hito 8).
9. Revisar `resultado`, `orden`, `timbre_s`, `puntuacion` y `senales` si la fase 4 no se hace.
10. Edad mínima para compartir.
11. Si el silencio automático se ofrece en el grupo de prueba, donde bastan 3 personas, o se espera a tener los umbrales normales.
12. Si retirar el permiso obliga a borrar lo ya enviado (arts. 7.3 y 17.1.b). Hoy, al apagar «Compartir», lo enviado sigue hasta 90 días salvo que la persona pulse «Borrar lo que compartí».

## 6. Conclusión provisional

En el grupo cerrado hay menos personas afectadas, pero sus umbrales (2 para marcar, 3 para silenciar) protegen menos que los normales: con las medidas puestas, **R2 y R6 siguen altos** y R9 sube a medio. Cerrar los puntos 1 a 4, 11 y 12 y avisar a quien entra de que bastan 2 y 3 personas no los baja; lo que los baja es un umbral mayor. Hasta que el punto 2 lo resuelva, no se dan por asumibles. Abrirlo al público pide usar los umbrales normales, revisar R2, R5 y R6 y repetir la evaluación. Si tras las medidas quedara un riesgo alto, hay que consultar a la AEPD antes de empezar (art. 36).
