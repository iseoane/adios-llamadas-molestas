# Fase 1 — Pantallas

Cuatro pantallas con Jetpack Compose y Material 3, más la notificación. Diseño sobrio. Desde la fase 2 siguen el tema claro u oscuro del sistema. Todos los textos van en español, en `strings.xml`.

## Principios: pensada para personas mayores

La app es para cualquier persona, y sobre todo para personas mayores. Estas reglas mandan sobre cualquier otra decisión visual:

- Texto: mínimo 17 sp en el cuerpo, 20 sp en títulos de fila y 28–30 sp en el título de pantalla. Respetar siempre el tamaño de letra del sistema (unidades `sp`, sin alturas fijas en lo que contiene texto).
- Contraste: texto principal casi negro (#15181D) y secundario oscuro (#3B414B) sobre fondo claro; nunca gris claro. En el tema oscuro, los colores de su columna en la paleta. En los dos, 6,3:1 o más.
- Zonas táctiles de al menos 56 dp, con botones que dicen lo que hacen ("Volver", "Ajustes", "Permitir"), no solo un icono.
- Lenguaje llano: "Publicidad" en vez de "llamada comercial", "No sonó" en vez de "silenciada", "Colgarlas" en vez de "rechazar".
- Nada depende solo del color: cada estado lleva también una palabra o un icono.
- Una idea por pantalla, con el texto justo y nada del funcionamiento interno; la misma acción se llama igual en todas. Pocas opciones; la recomendada, marcada.
- Probar con TalkBack y con la letra del sistema al máximo.

## Textos: qué manda

- [`strings.xml`](../androidApp/src/main/res/values/strings.xml) tiene el texto exacto de la app.
- Este documento dice qué lleva cada pantalla, en qué orden y en qué caso sale cada texto.
- Si se contradicen, es un fallo que se corrige.

El [lienzo de diseño](lienzo/README.md) es histórico y no manda.

La app no promete que nada sale del móvil, porque las llamadas se pueden compartir en un fichero: dice «La app solo comparte llamadas si tú quieres.».

## Paleta

Los componentes usan estos tokens, nunca colores literales. Desde la fase 2 la app usa la columna del tema que tenga el sistema; el PDF de llamadas sale siempre con la clara.

| Token | Uso | Claro | Oscuro |
| --- | --- | --- | --- |
| `fondo` | Fondo de pantalla | `#F4F5F7` | `#0E1B33` |
| `superficie` | Tarjetas y botones con contorno | `#FFFFFF` | `#182844` |
| `tinta` | Títulos, texto principal y botón que cierra una pantalla («Empezar») | `#15181D` | `#EEF2F8` |
| `sobreTinta` | Texto del botón con fondo `tinta` | `#FFFFFF` | `#0E1B33` |
| `texto` | Párrafos | `#2C3139` | `#D6DEEA` |
| `secundario` | Texto secundario | `#3B414B` | `#B7C3D6` |
| `borde` | Contorno de botones | `#868E9A` | `#7F90AD` |
| `separador` | Líneas entre filas | `#E1E4E9` | `#2A3C5C` |
| `neutro` | Fondo de iconos neutros | `#E6E9EE` | `#263858` |
| `publicidadFondo` / `publicidadTinta` | Icono y avisos de publicidad o estafa | `#FFE9D6` / `#8A3F00` | `#43301F` / `#FFC48A` |
| `bien` | Progreso de la bienvenida | `#155E46` | `#8FD9B6` |
| `bienFondo` / `bienTinta` | Confirmaciones y "Protección activada" | `#E3F1EA` / `#0F4A37` | `#143A38` / `#9FE2C2` |
| `control` | Interruptores y radios apagados | `#5A6270` | `#9AA8C2` |
| `acento` | Botones rellenos, interruptor encendido, el contorno de «¿Quién era?» y el color de los avisos | `#0B4F96` | `#9CC3F5` |
| `sobreAcento` | Texto y pomo sobre `acento` | `#FFFFFF` | `#0E1B33` |
| `acentoSuave` / `acentoTexto` | Botones de notificación | `#E8EEF7` / `#0B4F96` | `#213659` / `#9CC3F5` |

Contraste medido: los textos superan 6,3:1 en los dos temas y los bordes de los botones, 3:1. Cada botón relleno supera además 3:1 con el fondo en el que está. El oscuro es azul marino: ningún fondo es negro ni casi negro.

## Navegación

```
Bienvenida (solo la primera vez, o si falta el rol)
      │
      ▼
Ayuda «Evitar que el móvil pare la app» (fase 2, solo la primera vez)
      │
      ▼
Historial ──▶ Detalle de llamada
   │
   ├──▶ «¿Compartes con otros usuarios?» (fase 3, hasta que se decide)
   │
   └──▶ Ajustes ──▶ sus apartados
                      ├─ «¿No te avisa?» ──▶ la misma ayuda
                      └─ «Más» ──▶ guardar o compartir, y «Acerca de»
```

## 1. Bienvenida y permisos

Objetivo: conseguir el rol de filtrado y los permisos pidiendo una sola cosa en cada pantalla. La estructura y el orden salieron de la versión «Propuesta» de [`propuesta.html`](../.isswf/initiatives/I0009/diseno/propuesta.html).

```
┌──────────────────────────────────────┐
│  ▬▬▬ ▬▬▬ ─── ─── ───                 │
│                                      │
│                (👤)                  │
│          Que suene tu gente          │
│   La app solo mira si quien llama    │
│   está en tu agenda. Así no guarda   │
│   las llamadas de tu gente y puede   │
│   avisarte de las sospechosas.       │
│   No copia tus contactos.            │
│                                      │
│  [        Permitir contactos      ]  │
│  [             Ahora no           ]  │
└──────────────────────────────────────┘
```

| Paso | Título | Frase | Botón |
| --- | --- | --- | --- |
| 1 | Adiós a las llamadas de publicidad | La app las silencia por ti. | Activar |
| 2 | Que suene tu gente | La app solo mira si quien llama está en tu agenda. Así no guarda las llamadas de tu gente y puede avisarte de las sospechosas. No copia tus contactos. | Permitir contactos |
| 3 | Entérate de lo que frena | Te avisa sin que suene la llamada. | Permitir avisos |
| 4 | Saber si contestaste | La app nunca llama por ti. | Permitir llamadas |
| 5 | Revisa otros bloqueos | El texto de «Si otro bloquea la publicidad» | Empezar, o Seguir si detrás se pregunta |
| 6 | ¿Compartes con otros usuarios? | Ver [Compartir con otros usuarios](#compartir-con-otros-usuarios) | Sí, compartir |

- Los pasos 2 a 4 llevan además «Ahora no». El primero es obligatorio: sin el rol no se pasa de él.
- Al conceder algo se pasa solo al siguiente. Lo ya concedido se salta, también al volver a la bienvenida por haber perdido el rol. Si se niega, la persona sigue en el paso.
- «Atrás» vuelve al paso anterior sin conceder; si no hay ninguno, sale de la app. Al girar el móvil o recrear la pantalla se sigue en el mismo paso.
- Durante un segundo tras pulsar un botón o cambiar de paso no se atiende otra pulsación, para que una doble no salte dos pasos.
- Arriba va el progreso: cinco tramos (seis si se pregunta si compartir), más gruesos los alcanzados, que TalkBack lee como «Paso 2 de 5». Al cambiar de paso, el foco va al título; al girar el móvil no, para no mover lo que se está leyendo.
- Cada paso cabe en una pantalla de 360 × 640 dp con la letra normal; con la letra grande se desplaza.
- Diferencias con la propuesta: el paso 5 lleva también el progreso; los tramos pendientes son más finos, para no depender solo del color; y su texto dice «(números bloqueados y filtro de spam)», «en la app o la atención al cliente de tu operadora» y que pueden volver a sonar otras llamadas «que esta app no frena», como pide la especificación.

| Paso | Qué concede | Cuándo está concedido |
| --- | --- | --- |
| 1. Filtrar llamadas | `ROLE_CALL_SCREENING` | La app tiene el rol |
| 2. Contactos | `READ_CONTACTS` | Permiso concedido |
| 3. Avisos | `POST_NOTIFICATIONS` (Android 13+) | Los avisos de la app y sus canales «Llamadas comerciales» y «Avisos de llamadas» están activados |
| 4. Llamadas contestadas | `READ_PHONE_STATE` | Permiso concedido |

- El estado se lee del sistema al abrir la pantalla y al volver a ella.
- Cuando Android ya no deja preguntar, el paso dice «Permítelo en los ajustes del móvil.» y su botón es «Abrir ajustes». En Android 10 a 12, el paso de los avisos solo sale si están desactivados, y entonces se muestra así. En Android 17, el rol concede también los avisos y su paso se salta.
- Cerrar el diálogo de un permiso sin contestar no es un rechazo: el paso sigue igual y se puede volver a pedir. Tras dos cierres seguidos, o si la petición vuelve en menos de medio segundo, pasa a «Abrir ajustes», porque Android no dice si el permiso ya estaba bloqueado.
- En el rol, Android no dice si volverá a preguntar: la app pasa a «Abrir ajustes» tras dos rechazos, o si la petición vuelve cancelada en menos de 2 segundos.
- Si el móvil no ofrece el rol, el paso 1 dice «Tu móvil no permite filtrar llamadas.» y no tiene botón.
- «Empezar» y «Seguir» solo exigen el rol de filtrado.
- El paso 5 explica los bloqueos ajenos con el mismo texto que «¿No te avisa?», en Ajustes (ver `docs/04-fase2-especificacion.md`, «Si otro bloquea la publicidad»). No se pliega.
- La bienvenida sale la primera vez y siempre que falte el rol, también con la app ya abierta.
- TalkBack anuncia cada título como encabezado.

## Compartir con otros usuarios

Solo si la app se compiló con la dirección del servidor. Es la misma decisión desde el paso 6 de la bienvenida y desde la tarjeta de «Mis llamadas».

| Pantalla | Qué lleva, en orden |
| --- | --- |
| La pregunta | Dibujo, «¿Compartes con otros usuarios?», «Compartiremos los números desconocidos que te llamen, para avisarles. Nunca tu nombre ni tus contactos.», el enlace «Qué se comparte» y «Sí, compartir» y «Ahora no», dos botones iguales con contorno |
| Qué se comparte | «Volver». «Se comparte»: «El número, el día y la hora», «Cuánto sonó y si hablaste poco o mucho» y «Si parecía publicidad o estafa». «Nunca»: «Tu nombre ni tu número» y «Tus contactos». Cada línea, con su icono |
| El código, si hace falta | «Escribe tu código de invitación», el campo, «Seguir» y «Ahora no» |
| Las gracias | «Gracias por compartir», «Puedes dejarlo en Ajustes.» y «Empezar» desde la bienvenida o «Volver» desde la tarjeta |

- El código admite minúsculas y espacios. Si no son 8 letras o cifras, dice «No vale. Revísalo.» sin preguntar al servidor, igual que si el servidor no lo admite. Sin conexión o con el servidor ocupado, «Ahora no se puede. Inténtalo más tarde.».
- Mientras espera, el botón pulsado dice «Un momento…» y no se puede pulsar.
- «Ahora no» deja compartir apagado. También «Atrás» o salir de la pantalla mientras espera, por ejemplo al tocar un aviso.
- Se decide con un sí conseguido o con «Ahora no», y no se vuelve a preguntar. Volver atrás no es decidir.

## 2. Historial (pantalla principal)

Objetivo: ver de un vistazo si la app protege, qué llamada queda por responder y qué números llamaron. La estructura y el orden salieron de la versión «Propuesta» de [`propuesta.html`](../.isswf/initiatives/I0009/diseno/propuesta.html).

```
┌──────────────────────────────────────┐
│  Mis llamadas            [Ajustes]   │
│  (🛡) Protección activada            │
│       2 llamadas frenadas esta semana│
│  (?)  ¿Quién era?                 >  │
│       912 345 678                    │
│  Hoy                                 │
│  (📞) 912 345 678                    │
│       10:10 · Contestaste            │
│  (⚠)  600 000 001                    │
│       10:00 · Muy sospechosa         │
│  (📣) 400 123 456                    │
│       9:00 · Publicidad · No sonó    │
└──────────────────────────────────────┘
```

- La primera tarjeta dice el estado de la protección y los 400 de hoy y los seis días anteriores: «Frenadas» son las silenciadas y las colgadas. Sin ninguna, dice «Ninguna llamada de publicidad frenada esta semana». Si alguna sonó, lo dice en otra línea.
- «Protección activada» solo sale con el rol y todos los permisos, y con las llamadas leídas. Si falta algún permiso dice «Falta algún permiso»; sin el rol, «Protección desactivada». En los dos casos la tarjeta lleva a «Ajustes».
- Debajo de la primera tarjeta, a quien terminó la bienvenida sin que se le preguntara si compartir: «¿Compartes con otros usuarios?», «Ver» y «Ahora no», hasta que decide.
- «¿Quién era?» sale para la llamada contestada más reciente que admite todas las respuestas, no tiene ninguna y sigue en plazo. No sale si ya se sabe quién es ese número por otra llamada; tras un «No lo sé», solo si vuelve a llamar. Abre su detalle. Desaparece al responder o al vencer el plazo, también con la pantalla delante.
- Lista agrupada por día en la zona horaria del móvil, la más reciente arriba: «Hoy», «Ayer» y, para el resto, «Viernes, 18 de diciembre» (con el año si no es el actual). «Hoy» cambia al pasar la medianoche.
- Cada fila: el número en grande («Número oculto» si lo es) y, debajo, la hora y el nivel («Sospechosa» o «Muy sospechosa») si lo tiene, «Publicidad · No sonó» (o lo que pasara) en los 400 y el resultado en el resto. El resultado es «No sonó», «La app colgó», «Contestaste», «No contestaste» o, si no se sabe más, «Sonó». El nivel se distingue también por el icono. TalkBack la lee como una sola frase: categoría, número, resultado, hora y nivel.
- Lo que dice cada fila sale de lo que pasó con la llamada, no del ajuste actual.
- Diferencias con la propuesta, por las reglas de la especificación: el nivel amarillo lleva también su icono (la propuesta deja el teléfono), los 400 conservan el icono de publicidad y la tarjeta de estado, sin algún permiso, sigue contando las llamadas y dice «Toca para revisarlo».
- La lista se actualiza sola, carga las llamadas de 50 en 50 y conserva la posición al volver del detalle.
- Estado vacío: «Aún no hay llamadas de números desconocidos.» y «Las llamadas de tus contactos suenan y no aparecen aquí. La única excepción puede ser un número 400.».
- Con la letra del sistema al 150 % o más, el texto de cada fila y de cada tarjeta pasa debajo del icono.
- Las fechas y las horas van en castellano, aunque el móvil esté en otro idioma.
- Si la base no se puede leer, sale «No se han podido leer tus llamadas. Cierra la app y vuelve a abrirla.» en lugar de la lista, sin asegurar que la app protege; en el detalle, bajo «Volver».
- El botón «Ajustes» va a la derecha del título; si no caben juntos, debajo.

## 3. Detalle de llamada

Objetivo: decir qué número era y, desde la fase 2, dejar que el usuario diga quién era con un toque (ver `docs/04-fase2-especificacion.md`). Lo demás se abre al tocarlo.

```
┌──────────────────────────────────────┐
│  [< Volver]                          │
│  612 345 678                         │
│  Hoy a las 10:41. Hablaste 1 minuto. │
│  ¿Quién era?                         │
│  [📣 Publicidad                  >]  │
│  [⚠ Estafa                       >]  │
│  [👤 La conozco                  >]  │
│  [? No lo sé                     >]  │
│  Puedes responder hasta mañana a las │
│  10:41.                              │
│  [⚠ Por qué es sospechosa        >]  │
│  [Más opciones                   >]  │
└──────────────────────────────────────┘
```

```
┌──────────────────────────────────────┐
│  [< Volver]                          │
│  (📣 Publicidad)                     │
│  400 123 456                         │
│  Hoy a las 10:14.                    │
│  Tu móvil no sonó.                   │
│  [Por qué es publicidad          >]  │
│  [No era publicidad]                 │
│  [Más opciones                   >]  │
└──────────────────────────────────────┘
```

- Arriba van el número (o «Número oculto»), cuándo llamó y, si es una llamada sobre la que se pregunta, cuánto se habló («Hablaste …» o «No contestaste.»; si no se sabe, nada). Si la app la frenó, solo sale «Hablaste …»: una llamada silenciada también se puede coger. Si la app hizo algo más que dejarla sonar, se dice: «Tu móvil no sonó.», «La app colgó: tu móvil no sonó.», «Tu móvil sonó, como elegiste.», «La app no pudo frenarla: tu móvil sonó.», «Silenciaste este número: tu móvil no sonó.» o «Lo marcaste como publicidad» o «como posible estafa». Una llamada de publicidad o de posible estafa lleva su etiqueta sobre el número.
- «¿Quién era?» ofrece las opciones permitidas, en botones grandes con icono. Si faltan, una frase dice por qué: «Solo puedes marcar publicidad o estafa si contestaste.», «…si hablaste un poco más.» o «La app no pudo medir si hablaste: solo puedes decir si la conoces.». Debajo, «Puedes responder hasta mañana a las 10:41.». Sin respuesta y pasado el plazo, «Ya no se puede responder».
- La confirmación ocupa el sitio de los botones y, dentro del plazo, lleva debajo «Cambiar respuesta»:
    - Publicidad: «Gracias», «Ya no sonará cuando llame.» si el número quedó silenciado y, solo si llamó un móvil, que las empresas no pueden llamar con publicidad desde un móvil y que la app guarda la fecha y la hora.
    - Estafa: «Gracias», «Ya no sonará cuando llame.» si quedó silenciado y el aviso del 017.
    - La conozco: «Entendido», «No te avisaremos de este número. Puedes guardarlo en tus contactos.».
    - No lo sé: «De acuerdo», «Si vuelve a llamar, te lo volveremos a preguntar.».
- Si tras pulsar una respuesta, anotar la devolución, «No era publicidad» o «Silenciar este número» el título de la confirmación no está a la vista, la pantalla se mueve hasta él. Al abrir una llamada ya respondida o al girar el móvil no se mueve. TalkBack la lee una vez.
- Si el número está silenciado, «No lo sé» y «Ya no se puede responder» no prometen volver a preguntar: dicen que está silenciado y que el móvil no sonará cuando llame.
- Si el plazo acaba con la pantalla delante, no se guarda nada y la pantalla lo dice. Si no se puede guardar, dice «No se ha podido guardar el cambio.».
- Tras responder, cambiar la respuesta o cambiar el silencio, los botones se mueven: durante un segundo no se atiende otra pulsación, como en Ajustes.
- «Por qué es sospechosa» («muy sospechosa» en rojo), con el icono del nivel, está plegado y dentro lleva cada motivo guardado en una frase. El motivo del silencio no se repite ahí; si no hay otro, sale solo el nivel, sin plegar.
- «Por qué es publicidad» solo aparece en los 400, plegado, en una frase.
- «No era publicidad», en un 400, dice después «Gracias» y, según lo que se haga ahora con los 400, «No volveremos a silenciar este número.», «…a colgar las llamadas de este número.» o «…a avisarte de publicidad de este número.».
- «Más opciones» está plegado y lleva, en este orden: «Silenciar este número» (no en los 400, ocultos, internacionales ni sin identificar, y sin plazo), «Le devolví la llamada», «Cuánto sonó», en una llamada que la app solo dejó sonar «Este número no estaba en tus contactos. La app dejó sonar la llamada.», y las otras llamadas del número.
- Un número silenciado sale sin abrir «Más opciones», con «Silenciado» y el botón «Dejar de silenciar». Al dejar de silenciarlo, «Silenciar este número» queda en ese mismo sitio mientras no se cierre la pantalla. Vale para todas las llamadas del número; si no se puede guardar, dice «No se ha podido guardar el cambio.».
- «Le devolví la llamada» sale en una llamada que sonó y lleva aviso, salvo que el número esté marcado como publicidad, estafa o conocido. Abre «¿Qué pasó?» con cuatro respuestas de un toque y «Cerrar sin responder». Con respuesta salen «Le devolviste la llamada», lo que se dijo, si se tendrá en cuenta, «Cambiar lo que pasó» y «Quitar esta respuesta». Tras cada cambio, durante un segundo no se atiende otra pulsación.
- «Cuánto sonó» solo aparece si el móvil sonó: «Unos 27 segundos» o, si `timbre_ms` es nulo, «No disponible».
- `timbre_ms` es aproximado (en Android 17, a veces más de 2 s de más): no se presenta como exacto.
- Las otras llamadas del número dicen «Hoy», «Ayer», el día de la semana (hasta seis días atrás) o la fecha, con la hora y el resultado. Si no hay otras: «No hay más llamadas de este número en la app.».
- Lo que se abre y se cierra dice a TalkBack si está abierto o cerrado.
- Si la llamada no existe, se vuelve al historial.
- Lo que se dice se sostiene con lo guardado: la app no sabe qué llamadas hubo antes de instalarla ni si el número está ahora en la agenda.

## 4. Ajustes

Objetivo: cambiar lo que hace la app sin leer más de lo necesario, y ver sin buscarlo si falta un permiso. La estructura y el orden salieron de la versión «Propuesta» de [`propuesta.html`](../.isswf/initiatives/I0009/diseno/propuesta.html).

```
┌──────────────────────────────────────┐
│  [< Volver]                          │
│  Ajustes                             │
│  (🔇) Publicidad                  >  │
│       Silenciarla                    │
│  (⚠)  Desconocidos                >  │
│       No avisarme                    │
│  (👥) Compartir con otros         >  │
│       Sí                             │
│  (📞) Silenciados                 >  │
│       2 números                      │
│  (?)  ¿No te avisa?               >  │
│  (⚙)  Más                         >  │
└──────────────────────────────────────┘
```

- Cada apartado abre su pantalla, con «Volver». «Volver» y «Atrás» vuelven a la lista; dos pulsaciones seguidas no se saltan pantallas ni abren más de una.
- Debajo del nombre, lo que hay elegido: «Silenciarla», «Colgarla» o «Solo avisarme»; «Avisarme» o «No avisarme»; «Sí» o «No», según si ahora se comparte; y cuántos números se silencian («Ninguno», «1 número», «2 números»). Mientras no se ha leído, o si no se puede leer, no sale.
- Si falta algún permiso, encima de la lista sale «Falta algún permiso», con el efecto de cada uno y un botón «Permitir», o «Abrir ajustes» cuando Android ya no deja preguntar, igual que en la bienvenida. Sin el rol, «Protección desactivada» con el botón «Activar»; al volver a la app sin el rol sale la bienvenida, así que este estado solo se vería si el rol se perdiera con la pantalla delante. El estado se lee al abrir la pantalla y al volver a la app.
- Con todo concedido, la lista no dice nada de la protección (lo dice «Mis llamadas») y cabe en una pantalla de 360 × 640 dp con la letra normal; con «Compartir con otros», las filas van más juntas.
- Todo lo que hay en Ajustes está a dos pulsaciones como mucho.

| Apartado | Título de su pantalla | Qué lleva |
| --- | --- | --- |
| Publicidad | ¿Qué hago con la publicidad? | «Silenciarlas» (recomendado), «Colgarlas» y «Solo avisarme», cada una con su explicación |
| Desconocidos | Desconocidos | El interruptor «Avisarme si llaman» |
| Compartir con otros | Compartir con otros usuarios | El interruptor «Compartir», el enlace «Qué se comparte» y [lo de borrar](#borrar-lo-compartido). Sin la dirección del servidor, el apartado no sale |
| Silenciados | Silenciados | Los números que se silencian |
| ¿No te avisa? | ¿No te avisa? | La explicación de los bloqueos ajenos y el botón «Evitar que el móvil pare la app» |
| Más | Más | «Guardar o compartir mis llamadas», «Acerca de la app» y «La app solo comparte llamadas si tú quieres.» |

- Cada cambio se guarda al momento y vale para la siguiente llamada. La pantalla enseña lo guardado; si no se puede guardar, dice «No se ha podido guardar el cambio.».
- Si los ajustes no se pueden leer, «¿Qué hago con la publicidad?» y «Desconocidos» dicen «No se han podido leer tus ajustes. Cierra la app y vuelve a abrirla.» en lugar de sus opciones.
- «Avisarme si llaman» está apagado por defecto y toda su tarjeta es el interruptor. Si faltan los avisos o el permiso de contactos, la tarjeta dice que no avisará.
- «Compartir» enciende y apaga compartir, sin preguntar ni borrar nada. Toda su tarjeta es el interruptor, y tocarlo cuenta como decidir: la tarjeta de «Mis llamadas» no vuelve a salir.
  - Mientras espera sale encendido, con «Un momento…»; otra pulsación lo apaga, y salir del apartado no cancela lo pedido. Si no se puede, «Ahora no se puede. Inténtalo más tarde.».
  - Si hace falta código, se abre su pantalla. Con el sí vuelve al apartado, sin las gracias; «Ahora no» y «Atrás» vuelven con él apagado.
  - Si el servidor ya no admite el código, sale apagado, con «Tu código ya no vale. Enciende para poner otro.».
- «Silenciarlas» funciona igual en todas las versiones, también en Android 10.
- «Silenciados» lleva los números del más reciente al más antiguo, cada uno con su número, por qué («Silenciaste este número.», «Lo marcaste como publicidad.» o «Lo marcaste como posible estafa.») y «Dejar de silenciar», que TalkBack lee con el número. Al pulsarlo, el número sale de la lista y en su sitio, siempre a la vista, se lee «El 612 345 678 volverá a sonar cuando llame.»; durante un segundo no se atiende otra pulsación, para que una doble no alcance al número que ocupa su sitio. Sin ninguno, dice «No silencias ningún número.» y dónde se silencian. Si no se puede guardar, dice «No se ha podido guardar el cambio.» bajo ese número y, si no se puede leer la lista, «No se han podido leer los números que silencias. Cierra la app y vuelve a abrirla.». Desde aquí no se añaden números.
- La explicación de «¿No te avisa?» es la misma que la de la bienvenida, sin plegar (ver `docs/04-fase2-especificacion.md`, «Si otro bloquea la publicidad»).
- «Guardar o compartir mis llamadas» abre la pantalla de exportar (ver `docs/04-fase2-especificacion.md`, «Exportación para denunciar»). Mientras se prepara el fichero, el botón «Compartir» dice «Preparando el fichero…» y no se puede pulsar; «no hay llamadas» y los fallos salen encima de él.
- Exportar y «Acerca de la app» vuelven a «Más»; la ayuda según la marca, a «¿No te avisa?».
- Diferencias con la propuesta, por las reglas de la especificación: cada número silenciado dice por qué; el botón de exportar conserva su texto («Guardar o compartir mis llamadas») y la explicación de los bloqueos es la ya decidida para la bienvenida.

### Borrar lo compartido

- «Borrar lo que compartí», enlace subrayado al pie del apartado, sale si queda algo que borrar y no se ha pedido ya, se comparta o no.
- Abre «¿Borrar lo que compartiste?»: «Volver», «Ya no servirá para avisar a otros. Si vuelves, te pediremos otro código.», «No borrar» (relleno) y «Sí, borrar» (contorno). Solo «Sí, borrar» borra, no antes de un segundo desde que se abre, y vuelve al apartado con «Compartir» apagado, sin esperar a la red.
- Mientras quede algo por borrar, una tarjeta neutra dice «Has pedido borrar lo que compartiste. Se borrará cuando tengas internet.». Si termina sin haber dejado el apartado, dice «Borrado.» hasta que se sale.
- Si no se puede guardar la petición, «No se ha podido guardar el cambio.».

### Ayuda según la marca (fase 2)

De arriba abajo: el título «Evitar que el móvil pare la app», una frase que dice para qué sirve, los pasos numerados de la marca, cada uno en su tarjeta y leído con su número, el aviso de que los nombres cambian de un móvil a otro, el botón «Abrir esta app en los ajustes del móvil» y la salida. Al volver de los ajustes sale, encima del botón, cómo ha quedado: una tarjeta verde con «Listo: la batería ya no limita esta app» si Android lo confirma (sin «Listo» y con «Comprueba también «Inicio automático».» en las marcas que tienen ese ajuste), o una frase que dice que no se puede comprobar. Tras la bienvenida la salida es «Ahora no», al final, y desde que se vuelve de los ajustes, «Continuar», que pasa a ser el botón relleno; desde Ajustes, «Volver», arriba. «Atrás» vale en las dos. La fuente de cada paso está en `docs/notas-marcas.md`.

### Acerca de la app

Pantalla de texto fijo, sin conexión: nombre, versión, licencia GPLv3 o posterior con la dirección del repositorio y el botón «Ver el código en internet», los avisos de Fluent Emoji (icono), Feather (engranaje, teléfono, señales de las llamadas sospechosas y altavoz tachado), ThreeTen (dentro de Kotlin) y las bibliotecas con licencia Apache 2.0, y el texto completo de la GPLv3 (ver `docs/02-fase1-especificacion.md`, "Identidad de la app"). El enlace lo abre el navegador; si no hay ninguno, la pantalla lo dice.

## Notificación

```
Llamada de publicidad silenciada
400 123 456 · Tu móvil no sonó
[Ver llamada]
```

Los textos de cada caso, y cuándo sale cada uno, están en `docs/02-fase1-especificacion.md`, "Notificaciones", y los de la fase 2, en `docs/04-fase2-especificacion.md`.

El aviso no suena ni vibra. La forma de la notificación (fondo, esquinas y botones) la pone Android: la app solo da el icono, el color `acento`, los textos y las acciones. Con la letra grande, el texto ocupa las líneas que necesite al desplegarlo.

Al tocarla se abre el detalle de esa llamada, con la app cerrada, abierta o en otra pantalla, y «Volver» lleva al historial. Si el aviso no trae identificador (se tocó antes de guardar la llamada) o la llamada no existe, se abre el historial. Si falta el rol, sale la bienvenida.
