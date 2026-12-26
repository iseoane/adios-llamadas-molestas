# I0008: Fase 2: avisar de números sospechosos

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: un móvil o un fijo que llama después de un 400 suena, con un aviso que explica el motivo. El de un fijo es amarillo como máximo.

Empieza cuando [I0007](../I0007/plan.md) esté cerrada.

## Decisions

- 2026-12-25: Inicio. El autor escribió: "Coordinador, autorizo empezar ya la fase 2 en una rama fase-2 con CI; vale como inicio de I0005 a I0009. Hazlas en orden e integra en fase-2 con la CI en verde, nunca en main. Las dos semanas de uso son condición para pasar a main, no para empezar. Deja fuera la señal del buzón y prueba solo en emulador." Sustituye a la condición anterior de esperar a la fase 1. La base de esta iniciativa es `fase-2`.
- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-25: Fijos. El autor escribió: "Añade a la fase 2 que la relación con un 400 anterior incluya también los fijos españoles, con aviso como máximo amarillo. No digas en la app que un fijo incumple la norma sin confirmarlo antes." Lo recogen J001 y J002. «Fijos» son los números geográficos (coordinador): los 800, 900 y de tarifa especial quedan fuera. Sin un 400 anterior, un fijo no recibe aviso.
- 2026-12-25: Una señal más para los fijos. El director propuso al autor: "2. Sí, exige una señal más a los fijos." El autor respondió: "ok a ambas propuestas". Con los pesos iniciales, la cercanía (hasta 30) y el horario laboral (10) bastaban para dar aviso en las 9 horas siguientes a un 400, también a un médico o un colegio. Concreción (coordinador): vale una señal propia del número, la 3, la 5, la 9 o la 10.

- 2026-12-25: Llamadas devueltas. El autor escribió: "Pregúntame antes de elegir cómo detectar las llamadas devueltas y, mientras tanto, sigue con lo que no dependa de ello". Orden (coordinador): J003 se hace primero, para preguntar con mediciones; J001 y J002 siguen mientras el autor contesta.
- 2026-12-25: Buzón. El autor lo deja fuera: ni la señal 6 ni la señal en contra «Deja mensaje en el buzón».
- 2026-12-25: Para J003 (coordinador, de I0005/J003). Según la documentación de Android, con `READ_CALL_LOG` cada estado del teléfono llega dos veces: hoy eso dejaría nulas todas las duraciones, así que esa opción exige descartar la copia. Además, una llamada saliente hecha mientras se habla en una entrante alarga la duración guardada de la entrante: medirlo con las dos opciones.
- 2026-12-26: De la revisión V003 de I0007/J003 (coordinador): J002 repone la prueba de «Gracias. Lo hemos silenciado.» en la notificación (F9) y quita el parámetro `salvo` de `retirarDe` y las líneas de `respondida` que ya no hacen nada (F10), y ajusta la frase de la especificación.
- 2026-12-26: Llamadas devueltas (pregunta abierta al autor; solo frena J004). Pregunta: «¿Cómo sabe la app que devolviste una llamada: te lo pregunta en el detalle, lee el registro de llamadas o se hace app de redirección?». Datos: `docs/notas-salientes.md` de J003. Recomendación: preguntar, sin permisos nuevos.
- 2026-12-26: Señales 7 y 8 (pregunta abierta al autor, no bloquea). Pregunta: «¿Cuentan los fijos al contar cuántos números distintos llaman tras un 400?». J001 se hace con la recomendación, que no cuenten, y se cambia si el autor dice otra cosa (coordinador).
- 2026-12-26: Números con los que ya se habló (pregunta abierta al autor, no bloquea; F9 de la revisión V001 de J001). Pregunta: «Si ya hablaste más de un minuto con un número, ¿puede salir con aviso rojo?». Hoy resta 40 puntos, pero con todas las demás señales puede quedar en rojo. Recomendación: amarillo como máximo.
- 2026-12-26: De la revisión V002 de J003 (coordinador): J004, que edita `docs/notas-salientes.md`, hace que `copias.sh` fije y devuelva el modo, lo cita en «Cómo repetirlo», explica las dos filas del 112 sin avisos y añade los permisos de ejecución (F10 a F12).
- 2026-12-26: Corrección de la norma (coordinador). La duda resuelta el 2026-12-25, más abajo, daba por correcta la frase «las empresas solo pueden llamar con publicidad desde números 400». No es exacta: el apartado primero.2 de la resolución limita la obligación a las empresas del ámbito de la Ley 10/2025, y la [CNMC](https://www.cnmc.es/sectores-que-regulamos/telecomunicaciones/llamadas-comerciales) explica que son los servicios básicos y las grandes empresas; un comercio pequeño puede llamar desde un fijo. Desde un móvil no puede ninguna. Un fijo, por tanto, puede cumplir la norma.
- 2026-12-26: Texto del detalle de un 400 (pregunta abierta al autor, no bloquea). `detalle_por_que_400`, también en la fase 1, lleva esa frase. Propuesta: «Desde el 17 de octubre de 2026, las grandes empresas y las de servicios como luz, teléfono o bancos tienen que usar números 400 para llamar con publicidad».
- 2026-12-26: Revisión de J002 (pregunta abierta al autor; frena J002). V003 no encuentra defectos en el código, pero cierra en `inconclusive` porque faltaban las capturas de Ajustes, que el coordinador dio por innecesarias. Ya están en la carpeta del trabajo. Las 3 rondas del brief están gastadas. Pregunta: «¿Autorizas una cuarta revisión de J002, solo para mirar esas capturas?». Opciones: una cuarta ronda sobre el mismo código (recomendada), o integrar sin ella.
- 2026-12-26: Respuestas del autor a las preguntas abiertas de este plan, numeradas en el mensaje del coordinador. El autor escribió: "1. ok, 2 que opciones tengo? 3, ok, 4. si (si no como los tienes en cuenta para silenciarlos), 5. ok".
  - 1, revisión de J002: autoriza una cuarta ronda, solo para las capturas de Ajustes.
  - 2, llamadas devueltas: pide las opciones; elige después (ver más abajo).
  - 3, texto del detalle de un 400: aprueba la propuesta, solo en la fase 2. La hace J005.
  - 4, señales 7 y 8: los fijos sí cuentan. Sustituye a la recomendación con la que se hizo J001. Lo hace J005.
  - 5, números con los que ya se habló más de un minuto: amarillo como máximo. Lo hace J005.
- 2026-12-26: J002 one extra review round: el autor la autorizó con "1. ok"; solo para las capturas de Ajustes, sin cambios de código.
- 2026-12-26: Llamadas devueltas, decidido por el autor. A las opciones A (preguntar en el detalle), B (leer el registro), C (redirección) y D (dejarlo fuera) escribió: "A de momento...". J004 pregunta en el detalle, sin permisos nuevos. «De momento»: B queda abierta para más adelante, solo si el autor lo pide.
- 2026-12-26: Integraciones preaprobadas. El autor escribió: "la iniciativa esta aprobada y te preapruebo integraciones, etc.." y "menos el llevarlo a main obviamente.". El coordinador integra cada trabajo revisado y la iniciativa en `fase-2`, con la CI en verde, sin preguntar antes. `main` sigue reservado al autor.
- 2026-12-26: Silencio automático en la fase 3. El autor preguntó: "pero lo que se identifique por varios usuarios como 'molesta (me da igual que estafa o publi) con el tiempo si silenciara automaticamente no?". El coordinador propuso: 1, cambiar la regla del diseño y anotarlo para la fase 3, con mínimo de usuarios mayor que 5, caducidad, nunca contactos ni conocidos, siempre visible y reversible, y sin fijos al empezar; 2, un interruptor apagado al principio, que la app ofrece explicándolo, y activado por defecto cuando se vea que casi no se equivoca. El autor respondió: "1 ok, 2 ok". La fase 2 no cambia. J004 lo escribe en `docs/01-diseno-general.md`.
- 2026-12-26: Aviso del silencio automático de la fase 3. El autor añadió: "si habria que dejar claro que al activarlo corre el riesgo de perder llamadas validas, ya que nos basamos en el aviso de otros usuarios.". El aviso sale antes de activarlo y junto al interruptor, y también si algún día viene activado por defecto (coordinador).
- 2026-12-26: Trabajo nuevo J005 (coordinador), separado de J004 para que las respuestas 3, 4 y 5 no esperen a la 2.

Dudas para antes del brief de J001:

- Resuelta el 2026-12-26 por el autor: los fijos sí cuentan (ver Decisions). Las señales 7 y 8 cuentan móviles que llegan tras el 400. Recomendación inicial: que los fijos no cuenten en ellas, para que la llamada de un fijo no suba el nivel de un móvil.
- Resuelta el 2026-12-25 (coordinador): el apartado sexto de la [resolución BOE-A-2026-8409](https://www.boe.es/diario_boe/txt.php?id=BOE-A-2026-8409) dice que, vencidos los 6 meses, «las llamadas comerciales sólo podrán efectuarse a través del rango NXY = 400 no pudiendo utilizarse desde entonces ningún otro rango». Incluye los fijos, y la frase «las empresas solo pueden llamar con publicidad desde números 400» es correcta. Pero la atención al cliente sí puede llamar desde un fijo, según las [preguntas y respuestas del Ministerio](https://digital.gob.es/content/dam/portal-mtdfp/comunicacion/comunicacion_setid/2026/10/2026-10-16/PR_Rango400_maq.pdf), y la app no sabe de qué era la llamada. Mientras el autor no apruebe otra cosa, ningún texto dice que un fijo incumpla la norma.
- Coordinator 2026-12-26: retrospective skipped at close (no answer). El autor pidió una única retrospectiva al terminar I0009.

## J001

- Status: completed
- Size: M: muchas señales con pesos, pero en funciones puras.
- Objective: La app puntúa los móviles y fijos desconocidos según su relación con los 400 recientes y explica por qué.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Cada señal incluida tiene su prueba, además de la suma limitada a 100, el decaimiento y el caso sin 400 previo.
- El nivel rojo exige más de 60 puntos y al menos tres señales a favor.
- Un fijo no recibe aviso si solo suma la cercanía y el horario laboral: necesita además la señal 3, 5, 9 o 10.
- Un fijo español con un 400 anterior recibe como máximo el nivel amarillo, probado con la suma máxima. Sin un 400 anterior, ninguno. Los 800, 900 y de tarifa especial no se puntúan.
- Los motivos se leen en lenguaje llano y los pesos son constantes con nombre. Los de un fijo no dicen que sea publicidad ni que incumpla la norma.

### Evidence

- V002 pass; 218 pruebas de shared; 30/30 llamadas 400 sin sonar en Android 17, máximo 120 ms; cuatro fallos de V001 corregidos
- merge risk: low (V002)

## J002

- Status: completed
- Size: M: dos tipos de aviso con caducidad y agrupación, visibles también en el historial.
- Objective: El usuario recibe avisos de los números sospechosos y ninguna notificación queda para siempre.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Un móvil que llama tras un 400 perdido en la misma franja suena y muestra nivel y motivo.
- Un fijo en el mismo caso suena y muestra un aviso amarillo con su motivo, nunca rojo. Ni el aviso ni el detalle dicen que incumpla la norma.
- Si el cálculo no llega a tiempo, la llamada suena y el aviso sale después.
- Los avisos de llamadas silenciadas caducan a las 2 horas y se agrupan.
- El historial muestra el nivel con icono y texto, y el detalle explica los motivos en frases completas.

### Evidence

- V004 pass; 230 pruebas de shared; 82/82 de pantalla en Android 17; 30/30 llamadas 400 sin sonar, máximo 42 ms; merge risk: medium (V004)
- merge risk: medium (V004)

## J003

- Status: completed
- Size: M: el resultado es incierto y compara dos mecanismos de Android.
- Objective: Saber si la app puede reconocer que el usuario devolvió una llamada sospechosa y qué pasó.
- Depends on: None
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- `docs/notas-salientes.md` compara `CallRedirectionService` y `READ_CALL_LOG` con mediciones repetibles.
- El autor recibe una recomendación con los permisos que exige cada opción y decide.

### Evidence

- V002 pass; 60 llamadas salientes medidas en Android 10 y 17, 12 más para el retraso entre avisos; el autor decide el método
- merge risk: low (V002)

## J004

- Status: completed
- Size: M: una pregunta nueva en el detalle, su guardado y su efecto en la puntuación.
- Objective: La devolución de llamadas a números sospechosos cuenta en la puntuación.
- Depends on: J002, J003, J005
- Brief: [brief-r1.md](jobs/J004/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- El detalle de un número con aviso pregunta si se devolvió la llamada y qué pasó, sin permisos nuevos. No se registra ninguna llamada saliente por otra vía.
- El resultado de la devolución activa la señal 10 o la señal en contra que corresponda.

### Evidence

- V001 y V002 aprobadas, con F1, F2 y F4 corregidos. 242 pruebas de shared, 90/90 de pantalla en Android 17 y 30/30 llamadas 400 sin sonar, máximo 42 ms. PR #16 integrado en `fase-2` (64bbe7b02640d1dd7aca427396dd2032f1e9208f) con la CI en verde (run 51925849919)
- merge risk: low (V002)

## J005

- Status: completed
- Size: S: tres cambios acotados en reglas puras y un texto.
- Objective: La puntuación y el detalle de un 400 siguen lo que decidió el autor el 2026-12-26.
- Depends on: J001, J002
- Brief: [brief-r1.md](jobs/J005/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Los fijos desconocidos cuentan en las señales 7 y 8 igual que los móviles, y los motivos no llaman móvil a un fijo.
- Un fijo sigue en amarillo como máximo y sigue necesitando una señal propia (3, 5, 9 o 10) para dar aviso.
- Un número con el que ya se habló más de un minuto sale en amarillo como máximo, probado con la suma máxima.
- El detalle de un 400 explica quién está obligado a usarlo con el texto aprobado por el autor.

### Evidence

- V001 pass; 234 pruebas de shared; 83/83 de pantalla en Android 17; 30/30 llamadas 400 sin sonar, máximo 225 ms; merge risk: low (V001)
- merge risk: low (V001)
