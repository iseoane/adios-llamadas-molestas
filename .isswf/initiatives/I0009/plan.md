# I0009: Fase 2: exportar, tema oscuro, ayuda según la marca y comprobación final

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: la fase 2 completa y comprobada.

Empieza cuando [I0008](../I0008/plan.md) esté cerrada.

## Decisions

- 2026-12-25: Inicio. El autor escribió: "Coordinador, autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009. Hazlas en orden e integra en fase-2 con la CI en verde, nunca en main. Las dos semanas de uso son condición para pasar a main, no para empezar. Deja fuera la señal del buzón y prueba solo en emulador." Sustituye a la condición anterior de esperar a la fase 1. La base de esta iniciativa es `fase-2`.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-25: Ayuda según la marca. El autor escribió: "Añade a la fase 2 una ayuda opcional, al terminar la bienvenida y accesible desde Ajustes, que explique según la marca del móvil cómo permitir el inicio automático y el consumo en segundo plano, con un botón que abra los ajustes de la app." Es el J004, que va antes de la comprobación final (J003).

- 2026-12-25: Bloqueos ajenos. El autor escribió: "Añade a la fase 2 que la app explique claramente, en la bienvenida y en Ajustes, que si el móvil, la operadora u otra app bloquean publicidad o spam, los 400 pueden no llegar a la app, no aparecer en «Mis llamadas» y no servir para avisar de las llamadas que vengan después. Que diga dónde revisarlo y que, al desactivar ese bloqueo, pueden volver a sonar otras llamadas." Es el J005, que va antes de la comprobación final (J003).

Duda para antes del brief de J004:

- Qué marcas llevan pasos propios. Recomendación: las más usadas en España, y pasos generales para el resto. El emulador no reproduce los ajustes de cada marca: los pasos salen de la ayuda oficial de cada fabricante, y el autor comprueba los de su móvil.
- 2026-12-25: J003 (coordinador). De la revisión I0006/J003/V002: comprobar con TalkBack que se lee «El … volverá a sonar cuando llame.» y el texto de fallo al guardar. Si no se leen, dejar siempre en pantalla el contenedor anunciado y cambiar solo su texto.
- 2026-12-25: Retrospectiva. El coordinador preguntó si hacía una de I0006. El autor escribió: "retrospectiva igual mejor cuando estén todas las iniciativas todas de una no??". Se hace una sola, de I0005 a I0009, al cerrar esta iniciativa. Hasta entonces no se vuelve a proponer.
- 2026-12-25: Limpieza. El autor escribió: "La limpieza si, lo que ya esté integrado se puede limpiar". Vale para las carpetas de trabajo y las ramas ya integradas en `fase-2`.
- 2026-12-25: J001 (coordinador). El Ministerio dirige las reclamaciones por llamadas comerciales desde otros números a la Oficina de Atención al Usuario de Telecomunicaciones o a la CNMC ([preguntas y respuestas](https://digital.gob.es/content/dam/portal-mtdfp/comunicacion/comunicacion_setid/2026/10/2026-10-16/PR_Rango400_maq.pdf)), y la especificación solo cita la AEPD para el PDF. Comprobarlo en las sedes oficiales antes del brief.
- 2026-12-26: J001 (coordinador). Resuelta la duda anterior con las páginas oficiales: por usar un número que no es 400, la Oficina de Atención al Usuario de Telecomunicaciones o la CNMC; por los datos personales o la falta de consentimiento, la AEPD. El PDF nombra las tres.
- 2026-12-26: Integraciones preaprobadas. El autor escribió: "la iniciativa esta aprobada y te preapruebo integraciones, etc.." y "menos el llevarlo a main obviamente.". Se integra en `fase-2` con la CI en verde sin preguntar antes; `main` sigue reservado al autor.
- 2026-12-26: J001 (coordinador). La revisión V001 vio que "por usar un número que no es 400" daba a entender que cualquier llamada de la lista incumple la norma. El PDF dice ahora que estar en la lista no significa incumplirla y limita las vías de reclamación a la publicidad y al uso de los datos. "Nada sale de tu móvil." pasa a "La app no envía nada por su cuenta.", porque el fichero se puede compartir. El autor puede cambiar las dos frases.
- 2026-12-26: Botones en oscuro. El coordinador preguntó si añadía un contorno a los botones azules del tema oscuro (I0009/J002/V001, F3). El autor escribió: "Y no sería mejor cambiarles el. Color en el modo oscuro??". Es el J006: los botones rellenos pasan en oscuro a `#9CC3F5` con texto `#111418`. El coordinador propuso dejar igual la tarjeta del resumen semanal, sin respuesta expresa del autor. Va después de J003 y repite las pruebas de pantalla y las capturas en oscuro.
- 2026-12-26: Título tapado. El coordinador contó que, con la letra al 200 %, «De acuerdo» quedaba tapado al responder. El autor escribió: "Si dejalo arreglado". Va dentro del rediseño del detalle, J008.
- 2026-12-26: Diseño más sencillo. El autor escribió: "Creo que tenemos demasiado texto y la idea es que la app fuera sencilla de entender y usar..". El coordinador enseñó una [propuesta](diseno/propuesta.html) y preguntó si le gustaba para hacerla dentro de la fase 2. El autor escribió: "El modo oscuro no uses fondo negro mejor un navy por lo demás me gusta más a falta de probarla a fondo", y al reparto en cuatro trabajos: "Ok". Son J007 a J010. J011 repite la comprobación final con las pantallas nuevas.
- Operator 2026-12-25: retrospective accepted. "retrospectiva igual mejor cuando estén todas las iniciativas todas de una no??". Registro: `.isswf/retrospectives/fase-2.md`, de I0005 a I0009.

## J001

- Status: completed
- Size: M: dos formatos de fichero con datos personales que se comparten fuera de la app.
- Objective: El usuario exporta sus llamadas para denunciarlas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El usuario elige periodo y formato, y comparte un CSV o un PDF con el selector del sistema.
- El CSV se abre bien en una hoja de cálculo en español y neutraliza el contenido que parezca una fórmula.
- El contenido coincide con la especificación y no incluye contactos.
- La app no deja copias accesibles a otras apps más allá del permiso concedido al compartir.

### Evidence

- Compilación completa en verde, 108 pruebas de pantalla en alm_api37 y revisión V002 pass
- merge risk: low (V002)

## J002

- Status: completed
- Size: S: añade una columna de colores a los tokens existentes.
- Objective: La app sigue el tema claro u oscuro del sistema.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Las pantallas usan la paleta oscura sin colores literales ni color dinámico.
- Los textos y los bordes cumplen el contraste indicado en la paleta.

### Evidence

- Compilación completa en verde, 112 pruebas de pantalla en oscuro en alm_api37 y revisión V002 pass
- merge risk: low (V002)

## J003

- Status: completed
- Size: M: recorre todos los criterios de la fase.
- Objective: Demostrar que la fase 2 cumple su especificación.
- Depends on: J002, J004, J005
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Todos los criterios de aceptación de la fase 2 se comprueban y se anota su resultado.
- `docs/pruebas-manuales.md` incluye las pruebas de la fase 2.
- Las pantallas se comprueban con TalkBack, letra al 200 % y tema oscuro.
- El manifiesto sigue sin `INTERNET`.

### Evidence

- V002 pass sobre 3ffba78; después solo cambian registros. 17 de 18 criterios de la fase 2 demostrados (falta TalkBack), 134 de 134 pruebas de pantalla y 20 de 20 mensajes anunciados en Android 10 y 17
- merge risk: low (V002)

## J004

- Status: completed
- Size: M: una pantalla nueva en dos recorridos, con pasos distintos por marca que hay que documentar.
- Objective: El usuario sabe cómo evitar que su móvil pare la app, con los pasos de su marca.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J004/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- La ayuda sale una sola vez al terminar la bienvenida, se puede saltar y se abre siempre desde Ajustes.
- Explica el inicio automático y el consumo en segundo plano con los pasos de la marca del móvil; si no se reconoce, con pasos generales.
- Su botón abre los ajustes de la app en el sistema.
- `docs/notas-marcas.md` recoge la fuente de los pasos de cada marca y dice cuáles se han probado en un móvil real.
- No pide permisos nuevos ni dice «Hecho» de algo que Android no permite comprobar.
- Se lee bien con TalkBack, letra al 200 % y tema oscuro.

### Evidence

- Compilación completa en verde, 129 pruebas de pantalla y recorrido en alm_api37, 30 llamadas 400 sin que sonara ninguna y revisión V003 pass
- merge risk: low (V003)

## J005

- Status: completed
- Size: S: textos nuevos en dos pantallas existentes, sin lógica nueva.
- Objective: El usuario sabe qué se pierde si otro bloquea la publicidad antes que la app, y dónde revisarlo.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J005/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- La bienvenida y Ajustes explican que, si el móvil, la operadora u otra app bloquean publicidad o spam, los 400 pueden no llegar a la app, no aparecer en «Mis llamadas» y no servir para avisar de las llamadas que vengan después.
- Dicen dónde revisarlo y, junto a ello, que al desactivar ese bloqueo pueden volver a sonar otras llamadas.
- Sustituye al aviso actual de la bienvenida, sin repetirlo, y no afirma que haya un bloqueo activo.
- Se lee bien con letra al 200 % y en los dos temas.

### Evidence

- Compilación completa en verde, 132 pruebas de pantalla en alm_api37 y revisión V002 pass
- merge risk: low (V002)

## J006

- Status: completed
- Size: S: cambia dos colores del tema oscuro y separa el del resumen semanal.
- Objective: En el tema oscuro, los botones rellenos se distinguen claramente del fondo.
- Depends on: J003
- Brief: [brief-r1.md](jobs/J006/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- En oscuro, cada botón relleno contrasta al menos 3:1 con el fondo en el que está, y su texto al menos 6,3:1 con el botón.
- La tarjeta del resumen semanal se ve igual que antes en los dos temas.
- El tema claro no cambia.
- Una prueba falla si esos contrastes bajan de lo indicado, y la paleta de `docs/03-pantallas-fase1.md` coincide con el código.

### Evidence

- Compilación completa en verde, 134 pruebas de pantalla en oscuro en alm_api37, contrastes comprobados por una prueba y revisión V001 pass; merge risk: low (V001)
- merge risk: low (V001)

## J007

- Status: completed
- Size: M: paleta oscura, una consulta nueva y la pantalla principal.
- Objective: El modo oscuro es azul marino y «Mis llamadas» dice de un vistazo si la app protege, qué llamada queda por responder y qué números llamaron.
- Depends on: J006
- Brief: [brief-r1.md](jobs/J007/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- En oscuro el fondo es azul marino, con los contrastes comprobados por una prueba; el tema claro conserva sus colores.
- La tarjeta de estado no dice que protege si no es cierto, y avisa si falta un permiso.
- «¿Quién era?» sale solo para una llamada contestada, sin responder y en plazo.
- Se ven al menos tres llamadas sin desplazar la pantalla a 360 × 640 dp.

### Evidence

- Compilación completa en verde, 140 pruebas de pantalla en alm_api37 antes de la corrección y 38 después, dos llamadas del mismo número probadas en el emulador y revisión V002 pass; merge risk: medium (V002)
- merge risk: medium (V002)

## J008

- Status: completed
- Size: M: reordena una pantalla con muchos estados.
- Objective: En una llamada se ve primero el número y «¿Quién era?», se responde con un toque y la confirmación queda a la vista.
- Depends on: J007
- Brief: [brief-r1.md](jobs/J008/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El número y las cuatro opciones se ven sin desplazar la pantalla a 360 × 640 dp.
- Tras responder, el título de la confirmación queda a la vista y se anuncia, también al 200 %, en Android 10 y 17.
- No se pierde ninguna función ni cambian las reglas de las respuestas.

### Evidence

- Compilación completa en verde, 151 pruebas de pantalla en alm_api37 antes de la corrección, 62 del detalle en alm_api29 después y revisión V002 pass; merge risk: medium (V002)
- merge risk: medium (V002)

## J009

- Status: completed
- Size: M: cinco pasos con permisos y giros de pantalla.
- Objective: La bienvenida pide una sola cosa en cada pantalla.
- Depends on: J008
- Brief: [brief-r1.md](jobs/J009/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Cada paso cabe en una pantalla a 360 × 640 dp con letra normal.
- Se puede terminar con solo el primer permiso, y no sin él.
- El último paso explica los bloqueos ajenos como pide la especificación.

### Evidence

- Compilación completa en verde, 162 pruebas de pantalla en alm_api37 antes de la corrección, 37 de la bienvenida y Ajustes en alm_api29 y alm_api37 después y revisión V002 pass; merge risk: medium (V002)
- merge risk: medium (V002)

## J010

- Status: completed
- Size: M: una pantalla larga pasa a varias.
- Objective: Ajustes es una lista corta de apartados, y cada uno abre su pantalla.
- Depends on: J009
- Brief: [brief-r1.md](jobs/J010/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Ajustes cabe en una pantalla a 360 × 640 dp si no falta ningún permiso.
- Un permiso que falta se ve arriba, sin entrar en ningún apartado.
- Todo lo que había se alcanza en dos toques como mucho.

### Evidence

- V002 pass, riesgo medium; ./gradlew build con sello; 45/45 pruebas de Ajustes en Android 10 y 17 tras la corrección; tanda completa 175/175 en Android 17 antes de ella; TalkBack y móvil real sin probar
- merge risk: medium (V002)

## J011

- Status: completed
- Size: S: repite comprobaciones que ya existen.
- Objective: La fase 2 queda comprobada con las pantallas nuevas.
- Depends on: J010
- Brief: [brief-r1.md](jobs/J011/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Los criterios de la fase 2 se comprueban de nuevo en Android 10 y 17, salvo TalkBack, que no está en el emulador.
- El recorrido completo funciona con letra normal y al 200 %, en claro y en oscuro, también con datos difíciles.
- La actualización desde la fase 1 conserva los datos.

### Evidence

- V002 pass; PR 18 integrado en `fase-2` con la CI en verde (run 52146231443); 180 de 180 pruebas de pantalla y 30 llamadas 400 sin sonar en Android 10 y 17; todos los criterios de la fase 2 salvo TalkBack; móvil real sin probar
- merge risk: low (V002)
