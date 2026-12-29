// SPDX-License-Identifier: GPL-3.0-or-later
import { borrar, darDeAlta, renovar } from "./dispositivos";
import { darLista } from "./lista";
import { recibirLlamadas } from "./llamadas";
import { Rechazo } from "./peticion";
import { actualizarLista } from "./reputacion";

type Tratar = (peticion: Request, base: D1Database, ahoraMs: number) => Promise<Response>;

const PETICIONES = new Map<string, Tratar>([
  ["POST /v1/alta", darDeAlta],
  ["POST /v1/renovar", renovar],
  ["POST /v1/llamadas", recibirLlamadas],
  ["POST /v1/borrar", borrar],
  ["GET /v1/lista", darLista],
]);

const REINTENTAR_TRAS_UN_FALLO_S = 3600;

/** Lo que no está en el contrato responde 404. Ningún error dice qué ha fallado. */
export default {
  async fetch(peticion, entorno): Promise<Response> {
    const tratar = PETICIONES.get(`${peticion.method} ${new URL(peticion.url).pathname}`);
    if (tratar === undefined) return new Response(null, { status: 404 });
    try {
      return await tratar(peticion, entorno.BASE, Date.now());
    } catch (error) {
      if (error instanceof Rechazo) return rechazar(error.estado, error.reintentarEnSegundos);
      // Lo normal es que se haya agotado el límite diario de la base. No se registra: podría llevar datos.
      return rechazar(503, REINTENTAR_TRAS_UN_FALLO_S);
    }
  },

  async scheduled(_, entorno): Promise<void> {
    await actualizarLista(entorno.BASE, Date.now());
  },
} satisfies ExportedHandler<Env>;

function rechazar(estado: number, reintentarEnSegundos?: number): Response {
  const cabeceras = new Headers();
  if (reintentarEnSegundos !== undefined) cabeceras.set("Retry-After", String(reintentarEnSegundos));
  return new Response(null, { status: estado, headers: cabeceras });
}
