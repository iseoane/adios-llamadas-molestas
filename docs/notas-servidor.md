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

Cada lote que suma al límite escribe además 1 fila, la del contador. En un lote de 100 llamadas se leen unas 9 filas por llamada. Se busca por `id`: por el índice del dispositivo, las lecturas crecerían con sus llamadas guardadas.

Con las que añade el recuento del hito 3 se queda cerca de las 8 por llamada que calculó el diseño general: unas 12.000 llamadas al día en el plan gratuito.

**Pendiente para el hito 8:** el servidor no limita cuántas peticiones hace un mismo origen. Con 100.000 al día, cualquiera podría gastar las del plan gratuito y dejar el servicio parado hasta la medianoche UTC. Las apps seguirían funcionando y reintentarían después. Al publicar hay que poner un límite por origen en Cloudflare.

## La lista (hito 3, 29/12/2026)

Medido en el ordenador, con la base local:

| Qué | Tiempo | Filas leídas | Filas escritas |
| --- | --- | --- | --- |
| Una pasada: 1.000 números con 50 llamadas cada uno | 81 ms | 117.000 | 3.000 |
| Una pasada sin nada nuevo | 5 ms | 1.000 | 1 |
| Preparar la lista completa con 50.000 números | 46 ms | 100.000 | 2 |
| Bajarla: 600 KB sin comprimir | 11 ms | 1 | 0 |

- **Una pasada cada media hora, con 1.000 números como mucho.** Da para 48.000 números al día.
- **La completa se rehace una vez al día.** Cada media hora gastaría casi todas las lecturas gratuitas. Quien la baja pide después los cambios que falten.
- **Tope:** D1 no admite textos de más de 2 MB, unos 160.000 números. Si se alcanza, la completa deja de actualizarse y, como se escribe en la misma transacción, tampoco se borran las versiones viejas. Los cambios siguen llegando; pero, pasadas 200 versiones, quien baje la completa volverá a recibirla entera cada vez.

Se hace a mano en la base, con `wrangler d1 execute`; los números afectados se recuentan solos en la siguiente pasada:

```sql
-- Retirar un número tras una reclamación, y devolverlo.
INSERT INTO numero_excluido (numero, dia) VALUES ('612345678', '2026-12-29');
DELETE FROM numero_excluido WHERE numero = '612345678';

-- Umbrales del entorno de prueba.
UPDATE ajuste_servidor SET valor = 2 WHERE clave = 'personas_para_marcar';
UPDATE ajuste_servidor SET valor = 3 WHERE clave = 'personas_para_silenciar';
```

En el ordenador, la tarea programada no se lanza sola: se pide en `http://localhost:8787/__scheduled` con el servidor arrancado por `npm run local`.
