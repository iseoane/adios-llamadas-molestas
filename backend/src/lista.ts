// SPDX-License-Identifier: GPL-3.0-or-later
import { Rechazo } from "./peticion";

/** Con más versiones de retraso sale más barato mandar la lista completa. */
const VERSIONES_MAXIMAS = 200;

interface Cambios {
  avisar: string[];
  silenciar: string[];
  quitar: string[];
}

/** Los cambios desde la versión que tiene el móvil, o la lista completa si no se le pueden dar. */
export async function darLista(peticion: Request, base: D1Database): Promise<Response> {
  const desde = leerDesde(new URL(peticion.url).searchParams);
  if (desde !== null) {
    const cambios = await buscarCambios(base, desde);
    if (cambios !== null) return Response.json(cambios);
  }
  const fila = await base.prepare("SELECT version_completa AS version, completa FROM lista").first<{ version: number; completa: string }>();
  if (fila === null) throw new Error("Falta la lista.");
  // Ya está escrita en JSON: volver a leerla y escribirla gastaría procesador para nada.
  const cuerpo = `{"version":${fila.version},"completa":true,"quitar":[],${fila.completa.slice(1)}`;
  return new Response(cuerpo, { headers: { "Content-Type": "application/json" } });
}

function leerDesde(parametros: URLSearchParams): number | null {
  const desde = parametros.get("desde");
  if (desde === null) return null;
  if (!/^[0-9]{1,15}$/.test(desde)) throw new Rechazo(400);
  return Number(desde);
}

async function buscarCambios(base: D1Database, desde: number) {
  // En una transacción: si no, la tarea programada puede borrar versiones entre una lectura y la otra.
  const [lista, versiones] = await base.batch<{ version: number; borrada_hasta: number; cambios: string }>([
    base.prepare("SELECT version, borrada_hasta FROM lista"),
    base
      .prepare("SELECT cambios FROM version_lista WHERE version > ?1 AND version <= ?1 + ?2 ORDER BY version")
      .bind(desde, VERSIONES_MAXIMAS),
  ]);
  const fila = lista?.results[0];
  if (fila === undefined || versiones === undefined) throw new Error("Falta la lista.");
  const { version, borrada_hasta } = fila;
  if (desde > version || desde < borrada_hasta || version - desde > VERSIONES_MAXIMAS) return null;
  const { results } = versiones;

  // De un número que cambió varias veces vale lo último.
  const ultimo = new Map<string, keyof Cambios>();
  for (const { cambios } of results) {
    const { avisar, silenciar, quitar } = JSON.parse(cambios) as Cambios;
    for (const numero of avisar) ultimo.set(numero, "avisar");
    for (const numero of silenciar) ultimo.set(numero, "silenciar");
    for (const numero of quitar) ultimo.set(numero, "quitar");
  }
  const juntos: Cambios = { avisar: [], silenciar: [], quitar: [] };
  for (const [numero, que] of ultimo) juntos[que].push(numero);
  return { version, completa: false, ...juntos };
}
