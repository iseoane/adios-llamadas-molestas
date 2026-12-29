// SPDX-License-Identifier: GPL-3.0-or-later
import { DIA_MS, dia, hora } from "./tiempo";

/** Lo que trata cada pasada de la tarea programada. El resto espera a la siguiente. */
const NUMEROS_POR_PASADA = 1000;
const LLAMADAS_CADUCADAS_POR_PASADA = 1000;

const DIAS_DE_LLAMADA = 90;
const DIAS_DE_DISPOSITIVO_RETIRADO = 90;
const DIAS_DE_VERSION = 30;
const DIAS_DE_EXCLUSION = 730;

interface Umbrales {
  personas_para_marcar: number;
  porcentaje_de_quienes_contestaron: number;
  personas_para_silenciar: number;
  dias_en_la_lista: number;
  dias_para_silenciar: number;
}

/** Borra lo caducado, recuenta los números que han cambiado y publica la versión nueva de la lista. */
export async function actualizarLista(base: D1Database, ahoraMs: number): Promise<void> {
  const umbrales = await leerUmbrales(base);
  await caducar(base, umbrales, ahoraMs);
  await recontar(base, umbrales, ahoraMs);
  await rehacerCompleta(base, ahoraMs);
}

async function leerUmbrales(base: D1Database): Promise<Umbrales> {
  const { results } = await base.prepare("SELECT clave, valor FROM ajuste_servidor").all<{ clave: string; valor: number }>();
  const valores = new Map(results.map(({ clave, valor }) => [clave, valor]));
  const leer = (clave: keyof Umbrales) => {
    const valor = valores.get(clave);
    // Sin un umbral no se puede decidir: más vale no tocar la lista.
    if (valor === undefined) throw new Error("Falta un umbral.");
    return valor;
  };
  return {
    personas_para_marcar: leer("personas_para_marcar"),
    porcentaje_de_quienes_contestaron: leer("porcentaje_de_quienes_contestaron"),
    personas_para_silenciar: leer("personas_para_silenciar"),
    dias_en_la_lista: leer("dias_en_la_lista"),
    dias_para_silenciar: leer("dias_para_silenciar"),
  };
}

async function caducar(base: D1Database, umbrales: Umbrales, ahoraMs: number): Promise<void> {
  const haceDias = (dias: number) => ahoraMs - dias * DIA_MS;
  const caducadas = "SELECT id FROM llamada WHERE hora < ?1 ORDER BY hora, id LIMIT ?2";
  const limite = hora(haceDias(DIAS_DE_LLAMADA));
  await base.batch([
    base
      .prepare(
        `INSERT INTO reputacion_numero (numero)
         SELECT DISTINCT numero FROM llamada WHERE id IN (${caducadas}) AND numero NOT LIKE '400%'
         ON CONFLICT DO UPDATE SET pendiente = 1 WHERE pendiente = 0`,
      )
      .bind(limite, LLAMADAS_CADUCADAS_POR_PASADA),
    base.prepare(`DELETE FROM llamada WHERE id IN (${caducadas})`).bind(limite, LLAMADAS_CADUCADAS_POR_PASADA),
    // Dejar de silenciar, o salir de la lista, también pasa sin que llegue nada nuevo.
    base
      .prepare(
        `UPDATE reputacion_numero SET pendiente = 1
         WHERE publicado <> 'NINGUNO' AND pendiente = 0
           AND (ultima_marca < ?1 OR (publicado = 'SILENCIAR' AND ultima_marca < ?2))`,
      )
      .bind(hora(haceDias(umbrales.dias_en_la_lista)), hora(haceDias(umbrales.dias_para_silenciar))),
    base
      .prepare(
        `DELETE FROM dispositivo
         WHERE dia_retirada < ? AND NOT EXISTS (SELECT 1 FROM llamada WHERE dispositivo_id = dispositivo.id)`,
      )
      .bind(dia(haceDias(DIAS_DE_DISPOSITIVO_RETIRADO))),
    base.prepare("DELETE FROM numero_excluido WHERE dia < ?").bind(dia(haceDias(DIAS_DE_EXCLUSION))),
  ]);
}

async function recontar(base: D1Database, umbrales: Umbrales, ahoraMs: number): Promise<void> {
  const { results } = await base
    .prepare("SELECT numero FROM reputacion_numero WHERE pendiente = 1 LIMIT ?")
    .bind(NUMEROS_POR_PASADA)
    .all<{ numero: string }>();
  if (results.length === 0) return;
  const numeros = JSON.stringify(results.map(({ numero }) => numero));
  const cambian = "numero IN (SELECT value FROM json_each(?1)) AND estado <> publicado";

  // En una transacción: lo que llegue mientras tanto entra en este recuento o deja el número pendiente.
  await base.batch([
    base
      .prepare(
        `UPDATE reputacion_numero
         SET pendiente = 0, recibieron = cuenta.recibieron, contestaron = cuenta.contestaron, marcaron = cuenta.marcaron,
           ultima_marca = cuenta.ultima_marca,
           estado = CASE
             WHEN reputacion_numero.numero IN (SELECT numero FROM numero_excluido) THEN 'NINGUNO'
             WHEN cuenta.marcaron < ?3 OR cuenta.marcaron * 100 < ?4 * cuenta.contestaron OR cuenta.ultima_marca < ?5 THEN 'NINGUNO'
             WHEN cuenta.marcaron >= ?6 AND cuenta.ultima_marca >= ?7 AND substr(reputacion_numero.numero, 1, 1) IN ('6', '7')
               THEN 'SILENCIAR'
             ELSE 'AVISAR'
           END
         FROM (
           SELECT pedido.value AS numero,
             count(DISTINCT dispositivo_id) AS recibieron,
             count(DISTINCT CASE WHEN conversacion <> 'NINGUNA' THEN dispositivo_id END) AS contestaron,
             count(DISTINCT CASE WHEN respuesta IS NOT NULL THEN dispositivo_id END) AS marcaron,
             max(CASE WHEN respuesta IS NOT NULL THEN hora END) AS ultima_marca
           FROM json_each(?1) AS pedido
           LEFT JOIN llamada ON llamada.numero = pedido.value AND llamada.hora >= ?2
           GROUP BY pedido.value
         ) AS cuenta
         WHERE reputacion_numero.numero = cuenta.numero`,
      )
      .bind(
        numeros,
        hora(ahoraMs - DIAS_DE_LLAMADA * DIA_MS),
        umbrales.personas_para_marcar,
        umbrales.porcentaje_de_quienes_contestaron,
        hora(ahoraMs - umbrales.dias_en_la_lista * DIA_MS),
        umbrales.personas_para_silenciar,
        hora(ahoraMs - umbrales.dias_para_silenciar * DIA_MS),
      ),
    base.prepare(`UPDATE lista SET version = version + 1 WHERE EXISTS (SELECT 1 FROM reputacion_numero WHERE ${cambian})`).bind(numeros),
    base
      .prepare(
        `INSERT INTO version_lista (version, dia, cambios)
         SELECT (SELECT version FROM lista), ?2, json_object(
           'avisar', json_group_array(numero) FILTER (WHERE estado = 'AVISAR'),
           'silenciar', json_group_array(numero) FILTER (WHERE estado = 'SILENCIAR'),
           'quitar', json_group_array(numero) FILTER (WHERE estado = 'NINGUNO'))
         FROM reputacion_numero WHERE ${cambian} HAVING count(*) > 0`,
      )
      .bind(numeros, dia(ahoraMs)),
    base.prepare(`UPDATE reputacion_numero SET publicado = estado WHERE ${cambian}`).bind(numeros),
    // Sin llamadas no queda nada que contar: guardar el número solo diría que alguien lo compartió.
    base.prepare("DELETE FROM reputacion_numero WHERE numero IN (SELECT value FROM json_each(?1)) AND recibieron = 0").bind(numeros),
  ]);
}

// Recorre todos los números de la lista, y las lecturas del día tienen límite: una vez al día basta, porque
// quien la baja pide después los cambios que falten.
async function rehacerCompleta(base: D1Database, ahoraMs: number): Promise<void> {
  const viejas = "dia < ? AND version <= (SELECT version_completa FROM lista)";
  const limite = dia(ahoraMs - DIAS_DE_VERSION * DIA_MS);
  await base.batch([
    base
      .prepare(
        `UPDATE lista SET version_completa = version, dia_completa = ?1, completa = (
           SELECT json_object(
             'avisar', json_group_array(numero) FILTER (WHERE publicado = 'AVISAR'),
             'silenciar', json_group_array(numero) FILTER (WHERE publicado = 'SILENCIAR'))
           FROM reputacion_numero WHERE publicado <> 'NINGUNO')
         WHERE version_completa < version AND dia_completa <> ?1`,
      )
      .bind(dia(ahoraMs)),
    base
      .prepare(`UPDATE lista SET borrada_hasta = coalesce((SELECT max(version) FROM version_lista WHERE ${viejas}), borrada_hasta)`)
      .bind(limite),
    base.prepare(`DELETE FROM version_lista WHERE ${viejas}`).bind(limite),
  ]);
}
