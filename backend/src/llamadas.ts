// SPDX-License-Identifier: GPL-3.0-or-later
import { type Llamada, leerLote, type MotivoRechazo } from "./contrato";
import { autenticar } from "./dispositivos";
import { leerJson, Rechazo } from "./peticion";
import { dia, segundosHastaManana } from "./tiempo";

export const LLAMADAS_POR_DIA = 200;
export const RESPUESTAS_POR_DIA = 20;

interface Rechazada {
  posicion: number;
  motivo: MotivoRechazo | "ID" | "RETIRADO";
}

// Trozos de SQL que comparten las órdenes de `guardar`: ?1 es el dispositivo y ?2, las llamadas del lote.
const DEL_LOTE = "json_each(?2) AS lote LEFT JOIN llamada ON llamada.id = lote.value ->> 'id'";
// Una corrección solo puede cambiar la respuesta.
// El + impide buscar por el índice del dispositivo: el \`UPDATE\` recorrería todas sus llamadas por cada una del lote.
const LA_MISMA = `(+llamada.dispositivo_id = ?1
  AND llamada.numero = lote.value ->> 'numero'
  AND llamada.hora = lote.value ->> 'hora'
  AND llamada.orden = lote.value ->> 'orden'
  AND llamada.resultado = lote.value ->> 'resultado'
  AND llamada.conversacion = lote.value ->> 'conversacion'
  AND llamada.timbre_s IS lote.value ->> 'timbre_s'
  AND llamada.puntuacion IS lote.value ->> 'puntuacion'
  AND llamada.senales = lote.value -> 'senales')`;
const CORREGIDA = `(llamada.respuesta IS NOT lote.value ->> 'respuesta' AND ${LA_MISMA})`;
// Se mira dentro de la transacción: el secreto puede retirarse mientras llega el lote.
const ADMITE_NUEVAS = "NOT EXISTS (SELECT 1 FROM dispositivo WHERE id = ?1 AND dia_retirada IS NOT NULL)";
const NUEVA = `(llamada.id IS NULL AND ${ADMITE_NUEVAS})`;

/** Guarda las llamadas nuevas, las correcciones y las bajas de un lote: o todo, o nada. */
export async function recibirLlamadas(peticion: Request, base: D1Database, ahoraMs: number): Promise<Response> {
  const dispositivo = await autenticar(peticion, base);
  const lote = leerLote(await leerJson(peticion), ahoraMs);
  if (lote === null) throw new Rechazo(400);

  const llamadas = lote.llamadas.map(({ llamada }) => llamada);
  const noGuardadas = await guardar(base, dispositivo, llamadas, lote.bajas, ahoraMs);
  const rechazadas: Rechazada[] = [...lote.rechazadas];
  lote.llamadas.forEach(({ posicion }, puesto) => {
    const motivo = noGuardadas.get(puesto);
    if (motivo !== undefined) rechazadas.push({ posicion, motivo });
  });
  return Response.json({ rechazadas: rechazadas.sort((una, otra) => una.posicion - otra.posicion) });
}

/**
 * Devuelve las llamadas que no quedan guardadas, por su puesto en [llamadas].
 *
 * Qué es nuevo o corregido se decide en la misma transacción que escribe, para que dos envíos a la vez hagan lo
 * mismo que uno detrás de otro. Cada orden trata todas las filas de una vez: el plan gratuito limita las
 * consultas por petición.
 */
async function guardar(
  base: D1Database,
  dispositivo: number,
  llamadas: Llamada[],
  bajas: string[],
  ahoraMs: number,
): Promise<Map<number, "ID" | "RETIRADO">> {
  if (llamadas.length === 0 && bajas.length === 0) return new Map();
  const delLote = JSON.stringify(llamadas);
  const deBaja = JSON.stringify(bajas);
  const conLote = (consulta: string) => base.prepare(consulta).bind(dispositivo, delLote);
  const ordenes = [
    contar(base, dispositivo, delLote, ahoraMs),
    // Antes de escribir, para saber qué cambia, y antes de las bajas, que se llevan el número.
    base
      .prepare(
        `INSERT INTO reputacion_numero (numero)
         SELECT numero FROM (
           SELECT lote.value ->> 'numero' AS numero FROM ${DEL_LOTE} WHERE ${NUEVA} OR ${CORREGIDA}
           UNION
           SELECT numero FROM llamada WHERE id IN (SELECT value FROM json_each(?3)) AND dispositivo_id = ?1
         )
         WHERE numero NOT LIKE '400%'
         ON CONFLICT DO UPDATE SET pendiente = 1 WHERE pendiente = 0`,
      )
      .bind(dispositivo, delLote, deBaja),
    conLote(
      `INSERT INTO llamada
         (id, dispositivo_id, numero, hora, orden, resultado, conversacion, timbre_s, respuesta, puntuacion, senales)
       SELECT value ->> 'id', ?1, value ->> 'numero', value ->> 'hora', value ->> 'orden', value ->> 'resultado',
         value ->> 'conversacion', value ->> 'timbre_s', value ->> 'respuesta', value ->> 'puntuacion', value -> 'senales'
       FROM json_each(?2)
       WHERE ${ADMITE_NUEVAS}
       ON CONFLICT DO NOTHING`,
    ),
    conLote(
      `UPDATE llamada SET respuesta = lote.value ->> 'respuesta'
       FROM json_each(?2) AS lote
       WHERE llamada.id = lote.value ->> 'id' AND ${CORREGIDA}`,
    ),
    base
      .prepare("DELETE FROM llamada WHERE id IN (SELECT value FROM json_each(?2)) AND dispositivo_id = ?1")
      .bind(dispositivo, deBaja),
    // Ya escrito todo: lo que no está, o está con otros datos, no se ha guardado.
    conLote(
      `SELECT lote.key AS puesto, iif(llamada.id IS NULL, 'RETIRADO', 'ID') AS motivo
       FROM ${DEL_LOTE}
       WHERE llamada.id IS NULL OR NOT ${LA_MISMA}`,
    ),
  ];
  try {
    const hechas = await base.batch<{ puesto: number; motivo: "ID" | "RETIRADO" }>(ordenes);
    return new Map(hechas.at(-1)?.results.map(({ puesto, motivo }) => [puesto, motivo]));
  } catch (error) {
    if (esLimite(error)) throw new Rechazo(429, segundosHastaManana(ahoraMs));
    throw error;
  }
}

// Al pasarse del límite, el contador queda nulo, la columna no lo admite y la base deshace el lote entero. Así
// no hay un hueco entre mirar el contador y escribir por el que se cuelen dos lotes a la vez.
function contar(base: D1Database, dispositivo: number, delLote: string, ahoraMs: number) {
  const suma = (contador: string, cuantas: string, maximo: string) => {
    const total = `(iif(dia_contadores = ?3, ${contador}, 0) + ${cuantas})`;
    return `${contador} = iif(${total} <= ${maximo}, ${total}, NULL)`;
  };
  // Quitar una respuesta no cuenta. Si no hay nada que sumar, no se escribe nada.
  return base
    .prepare(
      `UPDATE dispositivo
       SET ${suma("llamadas_del_dia", "suman.llamadas", "?4")}, ${suma("respuestas_del_dia", "suman.respuestas", "?5")},
         dia_contadores = ?3
       FROM (
         SELECT count(*) FILTER (WHERE ${NUEVA}) AS llamadas,
           count(*) FILTER (WHERE lote.value ->> 'respuesta' IS NOT NULL AND (${NUEVA} OR ${CORREGIDA})) AS respuestas
         FROM ${DEL_LOTE}
       ) AS suman
       WHERE dispositivo.id = ?1 AND suman.llamadas + suman.respuestas > 0`,
    )
    .bind(dispositivo, delLote, dia(ahoraMs), LLAMADAS_POR_DIA, RESPUESTAS_POR_DIA);
}

function esLimite(error: unknown): boolean {
  return error instanceof Error && /NOT NULL constraint failed: dispositivo\.(llamadas|respuestas)_del_dia/.test(error.message);
}
