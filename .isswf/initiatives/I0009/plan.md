# I0009: Fase 2: exportar, tema oscuro, ayuda según la marca y comprobación final

Type: enhancement

Integration: initiative-branch

Especificación: [fase 2](../../../docs/04-fase2-especificacion.md) y [lienzo](../../../docs/lienzo/README.md). La app sigue sin el permiso `INTERNET`.

Planificación provisional: se revisa con el código y las notas de la fase 1 antes de preparar los briefs.

Resultado: la fase 2 completa y comprobada.

Empieza cuando [I0008](../I0008/plan.md) esté cerrada.

## Decisions

- 2026-12-24: División. El autor escribió: "las iniciativas me parecen demasiado grandes, ¿podemos dividirlas?". La fase 2 pasa a cinco iniciativas, cada una con un resultado que se puede probar e integrar por separado. Cada iniciativa necesita su propio inicio.
- 2026-12-25: Ayuda según la marca. El autor escribió: "Añade a la fase 2 una ayuda opcional, al terminar la bienvenida y accesible desde Ajustes, que explique según la marca del móvil cómo permitir el inicio automático y el consumo en segundo plano, con un botón que abra los ajustes de la app." Es el J004, que va antes de la comprobación final (J003).

Duda para antes del brief de J004:

- Qué marcas llevan pasos propios. Recomendación: las más usadas en España, y pasos generales para el resto. El emulador no reproduce los ajustes de cada marca: los pasos salen de la ayuda oficial de cada fabricante, y el autor comprueba los de su móvil.

## J001

- Status: blocked
- Size: M: dos formatos de fichero con datos personales que se comparten fuera de la app.
- Objective: El usuario exporta sus llamadas para denunciarlas.
- Depends on: None
- Brief: [brief-r1.md](jobs/J001/brief-r1.md) (pending until prepared)
- Blocker: Falta cerrar I0008.
- Next step: Cuando I0008 esté cerrada y el autor inicie esta iniciativa, preparar el brief.

### Acceptance

- El usuario elige periodo y formato, y comparte un CSV o un PDF con el selector del sistema.
- El CSV se abre bien en una hoja de cálculo en español y neutraliza el contenido que parezca una fórmula.
- El contenido coincide con la especificación y no incluye contactos.
- La app no deja copias accesibles a otras apps más allá del permiso concedido al compartir.

### Evidence

- None.

## J002

- Status: pending
- Size: S: añade una columna de colores a los tokens existentes.
- Objective: La app sigue el tema claro u oscuro del sistema.
- Depends on: J001
- Brief: [brief-r1.md](jobs/J002/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Las pantallas usan la paleta oscura sin colores literales ni color dinámico.
- Los textos y los bordes cumplen el contraste indicado en la paleta.

### Evidence

- None.

## J003

- Status: pending
- Size: M: recorre todos los criterios de la fase.
- Objective: Demostrar que la fase 2 cumple su especificación.
- Depends on: J002, J004
- Brief: [brief-r1.md](jobs/J003/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- Todos los criterios de aceptación de la fase 2 se comprueban y se anota su resultado.
- `docs/pruebas-manuales.md` incluye las pruebas de la fase 2.
- Las pantallas se comprueban con TalkBack, letra al 200 % y tema oscuro.
- El manifiesto sigue sin `INTERNET`.

### Evidence

- None.

## J004

- Status: pending
- Size: M: una pantalla nueva en dos recorridos, con pasos distintos por marca que hay que documentar.
- Objective: El usuario sabe cómo evitar que su móvil pare la app, con los pasos de su marca.
- Depends on: J002
- Brief: [brief-r1.md](jobs/J004/brief-r1.md) (pending until prepared)
- Blocker: None.
- Next step: Preparar el brief cuando terminen sus dependencias.

### Acceptance

- La ayuda sale una sola vez al terminar la bienvenida, se puede saltar y se abre siempre desde Ajustes.
- Explica el inicio automático y el consumo en segundo plano con los pasos de la marca del móvil; si no se reconoce, con pasos generales.
- Su botón abre los ajustes de la app en el sistema.
- `docs/notas-marcas.md` recoge la fuente de los pasos de cada marca y dice cuáles se han probado en un móvil real.
- No pide permisos nuevos ni dice «Hecho» de algo que Android no permite comprobar.
- Se lee bien con TalkBack, letra al 200 % y tema oscuro.

### Evidence

- None.
