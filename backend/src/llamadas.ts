// SPDX-License-Identifier: GPL-3.0-or-later
import { type Llamada, leerLote, type MotivoRechazo } from "./contrato";
import { autenticar, type Dispositivo } from "./dispositivos";
import { leerJson, Rechazo } from "./peticion";
import { dia, segundosHastaManana } from "./tiempo";

export const LLAMADAS_POR_DIA = 200;
export const RESPUESTAS_POR_DIA = 20;

interface Rechazada {
  posicion: number;
  motivo: MotivoRechazo | "ID" | "RETIRADO";
}

interface Guardada {
  id: string;
  dispositivo_id: number;
  numero: string;
  hora: string;
  orden: number;
  resultado: string;
  conversacion: string;
  timbre_s: number | null;
  respuesta: string | null;
  puntuacion: number | null;
  senales: string;
}

/** Guarda las llamadas nuevas, las correcciones y las bajas de un lote: o todo, o nada. */
export async function recibirLlamadas(peticion: Request, base: D1Database, ahoraMs: number): Promise<Response> {
  const dispositivo = await autenticar(peticion, base);
  const lote = leerLote(await leerJson(peticion), ahoraMs);
  if (lote === null) throw new Rechazo(400);

  const guardadas = await buscarGuardadas(
    base,
    lote.llamadas.map(({ llamada }) => llamada.id),
  );
  const rechazadas: Rechazada[] = [...lote.rechazadas];
  const nuevas: Llamada[] = [];
  const corregidas: Llamada[] = [];
  for (const { posicion, llamada } of lote.llamadas) {
    const guardada = guardadas.get(llamada.id);
    if (guardada === undefined) {
      if (dispositivo.retirado) rechazadas.push({ posicion, motivo: "RETIRADO" });
      else nuevas.push(llamada);
    } else if (!esLaMisma(guardada, llamada, dispositivo)) {
      rechazadas.push({ posicion, motivo: "ID" });
    } else if (guardada.respuesta !== (llamada.respuesta ?? null)) {
      corregidas.push(llamada);
    }
  }
  await guardar(base, dispositivo, { nuevas, corregidas, bajas: lote.bajas }, ahoraMs);
  return Response.json({ rechazadas: rechazadas.sort((una, otra) => una.posicion - otra.posicion) });
}

async function buscarGuardadas(base: D1Database, ids: string[]): Promise<Map<string, Guardada>> {
  if (ids.length === 0) return new Map();
  const { results } = await base
    .prepare("SELECT * FROM llamada WHERE id IN (SELECT value FROM json_each(?))")
    .bind(JSON.stringify(ids))
    .all<Guardada>();
  return new Map(results.map((guardada) => [guardada.id, guardada]));
}

// Una corrección solo puede cambiar la respuesta.
function esLaMisma(guardada: Guardada, llamada: Llamada, dispositivo: Dispositivo): boolean {
  return (
    guardada.dispositivo_id === dispositivo.id &&
    guardada.numero === llamada.numero &&
    guardada.hora === llamada.hora &&
    guardada.orden === llamada.orden &&
    guardada.resultado === llamada.resultado &&
    guardada.conversacion === llamada.conversacion &&
    guardada.timbre_s === (llamada.timbre_s ?? null) &&
    guardada.puntuacion === (llamada.puntuacion ?? null) &&
    guardada.senales === JSON.stringify(llamada.senales)
  );
}

interface Cambios {
  nuevas: Llamada[];
  corregidas: Llamada[];
  bajas: string[];
}

// Cada orden trata todas las filas de una vez: el plan gratuito limita las consultas por petición.
async function guardar(base: D1Database, dispositivo: Dispositivo, cambios: Cambios, ahoraMs: number): Promise<void> {
  const { nuevas, corregidas, bajas } = cambios;
  const respuestas = nuevas.filter((llamada) => llamada.respuesta !== undefined).length + corregidas.length;
  const ordenes: D1PreparedStatement[] = [];
  if (nuevas.length > 0 || corregidas.length > 0) ordenes.push(contar(base, dispositivo, nuevas.length, respuestas, ahoraMs));
  if (nuevas.length > 0) {
    ordenes.push(
      base
        .prepare(
          `INSERT INTO llamada
             (id, dispositivo_id, numero, hora, orden, resultado, conversacion, timbre_s, respuesta, puntuacion, senales)
           SELECT value ->> 'id', ?1, value ->> 'numero', value ->> 'hora', value ->> 'orden', value ->> 'resultado',
             value ->> 'conversacion', value ->> 'timbre_s', value ->> 'respuesta', value ->> 'puntuacion', value -> 'senales'
           FROM json_each(?2)
           WHERE true
           ON CONFLICT DO NOTHING`,
        )
        .bind(dispositivo.id, JSON.stringify(nuevas)),
    );
  }
  if (corregidas.length > 0) {
    ordenes.push(
      base
        .prepare(
          `UPDATE llamada SET respuesta = corregida.value ->> 'respuesta'
           FROM json_each(?2) AS corregida
           WHERE llamada.id = corregida.value ->> 'id' AND llamada.dispositivo_id = ?1`,
        )
        .bind(dispositivo.id, JSON.stringify(corregidas)),
    );
  }
  const tocadas = [...[...nuevas, ...corregidas].map((llamada) => llamada.id), ...bajas];
  if (tocadas.length === 0) return;
  // Antes de las bajas, que se llevan el número.
  ordenes.push(
    base
      .prepare(
        `INSERT INTO reputacion_numero (numero)
         SELECT DISTINCT numero FROM llamada
         WHERE id IN (SELECT value FROM json_each(?2)) AND dispositivo_id = ?1 AND numero NOT LIKE '400%'
         ON CONFLICT DO UPDATE SET pendiente = 1 WHERE pendiente = 0`,
      )
      .bind(dispositivo.id, JSON.stringify(tocadas)),
  );
  if (bajas.length > 0) {
    ordenes.push(
      base
        .prepare("DELETE FROM llamada WHERE id IN (SELECT value FROM json_each(?2)) AND dispositivo_id = ?1")
        .bind(dispositivo.id, JSON.stringify(bajas)),
    );
  }
  try {
    await base.batch(ordenes);
  } catch (error) {
    if (esLimite(error)) throw new Rechazo(429, segundosHastaManana(ahoraMs));
    throw error;
  }
}

// Al pasarse del límite, el contador queda nulo, la columna no lo admite y la base deshace el lote entero. Así
// no hay un hueco entre mirar el contador y escribir por el que se cuelen dos lotes a la vez.
function contar(base: D1Database, dispositivo: Dispositivo, llamadas: number, respuestas: number, ahoraMs: number) {
  const suma = (contador: string, cuantas: string, maximo: string) => {
    const total = `(iif(dia_contadores = ?2, ${contador}, 0) + ${cuantas})`;
    return `${contador} = iif(${total} <= ${maximo}, ${total}, NULL)`;
  };
  return base
    .prepare(
      `UPDATE dispositivo
       SET ${suma("llamadas_del_dia", "?3", "?4")}, ${suma("respuestas_del_dia", "?5", "?6")}, dia_contadores = ?2
       WHERE id = ?1`,
    )
    .bind(dispositivo.id, dia(ahoraMs), llamadas, LLAMADAS_POR_DIA, respuestas, RESPUESTAS_POR_DIA);
}

function esLimite(error: unknown): boolean {
  return error instanceof Error && /NOT NULL constraint failed: dispositivo\.(llamadas|respuestas)_del_dia/.test(error.message);
}
