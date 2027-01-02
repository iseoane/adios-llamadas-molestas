# I0018: Fase 3: web y privacidad

Type: enhancement

Integration: initiative-branch

Especificación: [fase 3](../../../docs/05-fase3-especificacion.md), hito 7, «Privacidad», «Desarrollo moderno» y «Normas de las tiendas». La base es `fase-3`, nunca `main`.

Resultado: la política de privacidad, la forma de reclamar un número y los borradores para Google y la evaluación de impacto están escritos, la web funciona en el ordenador y la app enlaza a ella.

No entra publicar la web ni nada que necesite Cloudflare (hito 8), ni poner el nombre y el contacto del responsable, que decide el autor.

## Decisions

- 2027-01-02: Origen. El autor escribió: "continua hasta que sea obligatorio cloudfare". Esta iniciativa es lo último que se puede hacer sin Cloudflare. `CLAUDE.md` pide que el autor apruebe el plan: el inicio espera su respuesta.
- 2027-01-02: Reparto (coordinador). Primero los textos, que no compilan nada y pueden ir a la vez que I0017; después la web; y al final el enlace en la app, cuando I0017 deje libres las pantallas de Ajustes.
- 2027-01-02: Inicio. El coordinador enseñó el plan y preguntó: "¿Empiezo la web y la privacidad? Son unas 12 ejecuciones de agentes, 16 como tope." El autor respondió: "ok a la web". Vale para los tres trabajos, en `fase-3` y con la CI en verde.
- 2027-01-02: Se dice «compartir» (autor). "Y dale con avisar, que quiero el término compartir!!". Ningún texto de la web ni de la política dice «avisar a otros».
- 2027-01-02: J002 parte de la rama de J001 ya aprobada, sin esperar a que se integre (coordinador). Lo que falta de J001 es solo compilar, y J001 no toca código.

## Before the start

- 2027-01-02 asked: ¿Empiezo la web y la privacidad, con unas 12 ejecuciones de agentes y 16 como tope? Answer: "ok a la web"
- 2027-01-02 asked: ¿Quién figura como responsable de los datos, y con qué correo? Puede esperar. Answer: sin respuesta todavía; queda el hueco.
- 2027-01-02 assumed: el responsable y su contacto quedan como un hueco visible, y una comprobación impide dar la web por publicable mientras siga ahí.
- 2027-01-02 assumed: los textos legales son borradores; conviene que los revise alguien que sepa de protección de datos.
- 2027-01-02 assumed: la app recibe la dirección de la web al compilar, como la del servidor. Sin ella no enseña el enlace.

## Proposals

Salieron al contrastar los textos de privacidad con la app y el servidor. Ninguna está empezada; las decide el autor.

- Caducar la clave de quien deja la app: hoy su código y lo apuntado junto a él se quedan en el servidor sin plazo.
- Al excluir un número reclamado, borrar sus llamadas y no recibir más: hoy solo sale de la lista.
- Decir en la app de prueba que bastan 2 y 3 personas, como pide la especificación, y decidir si ahí se ofrece el silencio automático.
- Añadir a «Qué se comparte» la clave al azar y si la llamada se contestó o se colgó.
- En el hito 8, con la base real: comprobar la jurisdicción de la Unión Europea y los 7 días de las copias antes de publicar la política.

## J001

- Status: completed
- Size: M: tres borradores que tienen que coincidir con lo que hacen la app y el servidor.
- Objective: Quien use la app, o a quien marquen el número, puede saber qué se guarda, para qué, cuánto tiempo y cómo reclamar.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- La política de privacidad dice lo que pide la especificación, también el identificador aleatorio, que al desinstalar ya no se puede borrar lo compartido, que la app se conecta en todos los móviles para bajar la lista y que Cloudflare ve la dirección IP. Cada dato que se envía aparece, y ninguno de más.
- La evaluación de impacto analiza los cuatro puntos de la especificación, con sus riesgos y lo que los reduce, y dice qué queda por decidir.
- Las declaraciones para Google (seguridad de los datos, permiso de contactos y borrado) están redactadas, con la fuente oficial y su fecha de consulta.
- Ningún texto dice que los datos sean anónimos.

### Evidence

- Integrado en initiative/I0018; V003 aprobada; compilación completa en verde sobre el commit
- merge risk: medium (V003)

## J002

- Status: completed
- Size: M: tres páginas accesibles y sus comprobaciones; los textos los juzga el autor.
- Objective: La política, la reclamación y la presentación de la app se leen en una web sencilla, sin seguimiento.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md)
- Blocker: None.
- Next step: None.

### Acceptance

- Hay tres páginas, inicio, privacidad y reclamar un número, hechas con HTML y CSS, sin JavaScript, cookies ni nada de terceros.
- Cumplen WCAG 2.2 AA, en claro y en oscuro, con la letra al 200 % y en un móvil de 320 px de ancho.
- Ninguna página deja consultar si un número está en la lista.
- Una comprobación falla si falta el responsable o el contacto.
- El autor ve las capturas en una sola página antes del cierre.

### Evidence

- Integrado en initiative/I0018; V002 aprobada; 166 pruebas del servidor y compilación completa en verde
- merge risk: medium (V002)

## J003

- Status: pending
- Size: S: un enlace en Ajustes y un dato más al compilar.
- Objective: La política de privacidad se abre desde la app.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J003/brief-r1.md)
- Blocker: Falta J002, y que I0017 termine con las pantallas de Ajustes.
- Next step: Preparar el encargo al cerrar J002.

### Acceptance

- El enlace está en Ajustes, «Más», y abre la página en el navegador. Sin dirección al compilar no sale.
- Se lee bien en oscuro, con la letra al 200 % y con TalkBack; las pruebas de pantalla pasan con `herramientas/pruebas-de-pantalla.sh todos`.
- Quedan corregidos F9, F10 y F11 de V002 de J002: a quién avisa la app, los huecos con minúsculas y las cabeceras de más.
- `docs/notas-tiendas.md` recoge la revisión del hito 7 y no deja sin resolver ninguna norma que dependa de esta fase.
