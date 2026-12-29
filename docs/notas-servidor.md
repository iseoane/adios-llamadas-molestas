# Notas del servidor

Lo medido y decidido sobre `backend/`. Lo que hay que construir está en `docs/05-fase3-especificacion.md`.

## Prueba corta (hito 0, 29/12/2026)

### ¿Funciona en el ordenador sin cuenta de Cloudflare?

**Sí.** Con wrangler 4.177.0 y Node 26, en un equipo sin sesión de Cloudflare y con la red cortada:

| Qué | Resultado |
| --- | --- |
| Crear la base D1 local y aplicar la migración | Bien, 5 umbrales guardados |
| Arrancar el servidor y pedirle una dirección | Responde `404`, como debe |
| Pruebas dentro de `workerd`, el motor de Cloudflare | 7 de 7, en 1 segundo |
| Preparar la publicación sin publicar (`--dry-run`) | Bien |

La red solo hizo falta para instalar las herramientas. Sin comprobar hasta tener cuenta: los 10 ms de procesador por petición, los límites diarios y que la base quede en la UE. En local no se aplican.

### ¿Compensa compilar `shared` a JavaScript?

**No.** El servidor recibe números ya normalizados: de `shared` solo necesitaría clasificar un número de 9 cifras y unos pocos plazos, unas 20 líneas. Compilarlo obligaría a separar la base de datos del móvil, a añadir otra compilación y a cargar el motor de Kotlin en cada arranque, con 10 ms de procesador por petición. Es una valoración del código, no una medida: no se ha compilado.

Se escribe en TypeScript, y las dos versiones pasan los mismos casos de prueba en JSON (hito 1).

## Decisiones

- **Tipos separados.** El servidor se comprueba solo con los tipos de Cloudflare: así no puede usar algo que solo existe en Node. Las pruebas tienen su propia configuración, porque Vitest trae los de Node.
- **Sin guiones de instalación.** `npm ci --ignore-scripts` basta: nada de lo que se usa los necesita.
- **Licencias de las herramientas.** MIT, Apache 2.0, BSD, ISC, MPL 2.0, LGPL y CC0. Son de desarrollo: no van en el servidor ni en la app.
- **`cf`, la herramienta que sustituirá a wrangler.** Wrangler ya la anuncia. No se cambia mientras wrangler tenga mantenimiento.

## Recibir llamadas (hito 2, 29/12/2026)

Medido en el ordenador, con la base local:

| Qué | Filas escritas |
| --- | --- |
| Guardar una llamada | 6 |
| Repetir un lote ya guardado | 0 |
| Borrar una llamada | 1 |

Con las que añade el recuento del hito 3 se queda cerca de las 8 por llamada que calculó el diseño general: unas 12.000 llamadas al día en el plan gratuito.

**Pendiente para el hito 8:** el servidor no limita cuántas peticiones hace un mismo origen. Con 100.000 al día, cualquiera podría gastar las del plan gratuito y dejar el servicio parado hasta la medianoche UTC. Las apps seguirían funcionando y reintentarían después. Al publicar hay que poner un límite por origen en Cloudflare.
