# Contrato entre la app y el servidor

Qué se dicen la app y el servidor de la fase 3. Por qué se comparte cada cosa está en `docs/05-fase3-especificacion.md`; aquí está la forma exacta.

`casos/` lleva los ejemplos que comprueban los dos lados: Kotlin en `CasosContratoTest` y TypeScript en `backend/pruebas/contrato.test.ts`. Un cambio aquí que solo se haga en un lado rompe las pruebas del otro.

## Reglas comunes

- Todo va bajo `/v1`, por HTTPS, en JSON y en UTF-8. Un cambio que rompa lo escrito aquí va en `/v2`.
- **Lo que falta se omite.** Nunca se manda `null`, ni un campo que no esté en este documento.
- El secreto va en `Authorization: Bearer <secreto>`. Son 32 bytes aleatorios, en 64 cifras hexadecimales en minúscula.
- **El secreto lo genera el móvil** y el servidor solo guarda su SHA-256. Así, si se pierde la respuesta a un alta o a una renovación, repetir la misma petición da el mismo resultado.
- Un cuerpo de más de 64 KiB se rechaza sin leerlo entero.
- Los errores llevan solo el código de estado, sin explicación.

| Código | Qué significa | Qué hace la app |
| --- | --- | --- |
| `400` | La petición está mal formada | La descarta |
| `401` | El secreto o el código de invitación no valen | Deja de enviar y lo dice en Ajustes |
| `404` | Esa petición no existe | La descarta |
| `413` | El cuerpo es demasiado grande | La descarta |
| `429` y `503` | Límite del día, o servidor ocupado. No se ha guardado nada | Repite cuando diga `Retry-After` |

Cualquier código que no esté en la tabla cuenta como falta de respuesta: se repite más tarde y no se descarta nada. Con los demás `5xx` la app, además, espera como con `503`.

## `POST /v1/alta`

El secreto nuevo va en `Authorization`.

```json
{ "codigo": "K7QM2XPA" }
```

El código son 8 letras mayúsculas o cifras. Responde `204`. Repetirla con el mismo código y el mismo secreto también; con otro secreto, `401`: el código ya se usó.

## `POST /v1/renovar`

El secreto en vigor va en `Authorization` y el que lo sustituye, en el cuerpo.

```json
{ "nuevo": "<64 cifras hexadecimales>" }
```

Responde `204` y retira el anterior. Repetirla también responde `204`. **Antes de 85 días da `400`:** si no, un solo móvil podría renovarlo seguido y contar como varias personas. La app lo renueva a los 90.

El servidor no guarda qué secreto sustituye a cuál, y de cada uno anota solo el día. Mientras comparta poca gente, dos fechas iguales aún podrían delatarlo.

Un secreto retirado sirve para corregir, dar de baja y borrar lo que se envió con él, no para llamadas nuevas.

## `POST /v1/llamadas`

```json
{
  "llamadas": [
    {
      "id": "0f8fad5bd9cb469fa165408677289501",
      "numero": "612345678",
      "hora": "2026-12-20T10",
      "orden": 2,
      "resultado": "CONTESTADA",
      "conversacion": "CORTA",
      "timbre_s": 12,
      "respuesta": "PUBLICIDAD",
      "puntuacion": 45,
      "senales": ["CERCANIA_400", "MISMA_FRANJA"]
    }
  ],
  "bajas": ["7c9e6679742540de944be07fc1f90ae7"]
}
```

| Campo | Valores | ¿Puede faltar? |
| --- | --- | --- |
| `id` | 32 cifras hexadecimales en minúscula, aleatorias | No |
| `numero` | 9 cifras, de un 400, un móvil o un fijo | No |
| `hora` | `AAAA-MM-DDTHH`, en UTC. De los últimos 9 días y no futura, con 5 minutos de margen por si el reloj del móvil adelanta | No |
| `orden` | De 1 a 999: el puesto de la llamada entre las que el móvil registró en esa hora | No |
| `resultado` | `CONTESTADA`, `PERDIDA`, `SILENCIADA`, `RECHAZADA`, `DESCONOCIDO` | No |
| `conversacion` | `NINGUNA` (menos de 5 s o sin medir), `CORTA` (hasta 60 s), `LARGA` | No |
| `timbre_s` | De 0 a 300, redondeado | Sí, si no se midió |
| `respuesta` | `PUBLICIDAD`, `ESTAFA`. Solo con `CORTA` o `LARGA`, y nunca en un 400 | Sí, si no hay |
| `puntuacion` | De 0 a 100 | Sí, ver abajo |
| `senales` | Las de `casos/valores.json`, sin repetir | No; puede ir vacía |

**`puntuacion` se omite cuando contaría algo que no se comparte:** si suma por haber devuelto la llamada, si resta por una conversación anterior o si es 100 porque la persona ya había marcado el número. También si el aviso viene de la lista: al servidor no vuelve lo que vino de él. Las señales `DEVOLUCION_SIN_EXITO` y `CONVERSACION_REAL` tampoco se envían.

El lote:

- Entre 1 y 100 elementos, sumando `llamadas` y `bajas`. Las dos listas van siempre, aunque una esté vacía.
- Hasta 20 llamadas con `respuesta`, que es el límite de un día: con más no podría aceptarse nunca.
- Ningún `id` se repite, tampoco entre las dos listas.
- Si algo de esto falla, o un `id` de `bajas` está mal escrito, el lote entero da `400`.

Una **corrección** es la misma llamada completa, con el mismo `id`. Solo puede cambiar `respuesta`. Una **baja** borra la llamada; si no existe, o es de otro dispositivo, no pasa nada y no se dice.

Responde `200` con las llamadas que rechaza para siempre. Las demás están guardadas:

```json
{ "rechazadas": [{ "posicion": 0, "motivo": "NUMERO" }] }
```

| Motivo | Cuándo |
| --- | --- |
| `FORMA` | Falta un campo, sobra uno, o no es del tipo que toca |
| `NUMERO` | No es un número español de los que se comparten |
| `HORA` | Mal escrita, futura o demasiado antigua |
| `VALOR` | Otro campo tiene un valor que no está en la tabla |
| `RESPUESTA` | Lleva respuesta sin conversación, o sobre un 400 |
| `ID` | El `id` ya existe con otros datos o es de otro dispositivo |
| `RETIRADO` | Es una llamada nueva con un secreto retirado |

Límites por secreto y día, en UTC: 200 llamadas nuevas y 20 respuestas nuevas o cambiadas por otra. Un lote que se pase da `429` entero. Repetir lo ya guardado, quitar una respuesta y dar de baja no cuentan.

## `POST /v1/borrar`

Sin cuerpo. Borra las llamadas del secreto y el propio secreto. Responde `204`, también si ya no quedaba nada. Para volver a compartir hace falta otro código de invitación.

## `GET /v1/lista?desde=<versión>`

Sin secreto. Sin `desde`, la lista llega completa. También si esa versión ya no se conserva, no existe o queda a más de 200 de la actual.

```json
{
  "version": 12,
  "completa": false,
  "avisar": ["912345678"],
  "silenciar": ["612345678"],
  "quitar": ["600000001"]
}
```

- `avisar`: números de los que se avisa. `silenciar`: móviles de los que se avisa y que, además, se silencian si la persona lo activó. Un número está solo en una de las tres listas.
- Con `completa`, la lista sustituye a la que hubiera y `quitar` va vacía. Sin ella, son los cambios desde `desde`.
- La completa se rehace una vez al día y puede ir por detrás: después de recibirla, la app pide los cambios desde su `version`.
- Solo hay móviles y fijos.
