// SPDX-License-Identifier: GPL-3.0-or-later
import { esObjeto, soloTiene } from "./contrato";
import { leerJson, Rechazo, resumenDelSecreto, resumir } from "./peticion";
import { DIA_MS, dia } from "./tiempo";

/**
 * Un secreto tiene que durar esto antes de renovarse. Sin este mínimo, un solo móvil podría renovarlo varias
 * veces seguidas y contar como varias personas. La app lo renueva a los 90 días.
 */
const DIAS_MINIMOS_PARA_RENOVAR = 85;

const INSERTAR = `
  INSERT INTO dispositivo (id, resumen_secreto, dia_alta, dia_contadores)
  SELECT ?1, ?2, ?3, ?3`;

/** El dispositivo de ese secreto, también si está retirado. */
export async function autenticar(peticion: Request, base: D1Database): Promise<number> {
  const fila = await buscar(base, await resumenDelSecreto(peticion));
  if (fila === null) throw new Rechazo(401);
  return fila.id;
}

export async function darDeAlta(peticion: Request, base: D1Database, ahoraMs: number): Promise<Response> {
  const resumen = await resumenDelSecreto(peticion);
  const cuerpo = await leerJson(peticion);
  if (!esObjeto(cuerpo) || !soloTiene(cuerpo, ["codigo"])) throw new Rechazo(400);
  const { codigo } = cuerpo;
  if (typeof codigo !== "string" || !/^[0-9A-Z]{8}$/.test(codigo)) throw new Rechazo(400);

  // Un alta repetida porque se perdió la respuesta.
  const existente = await buscar(base, resumen);
  if (existente !== null) {
    if (existente.dia_retirada !== null) throw new Rechazo(401);
    return hecho();
  }
  const resumenCodigo = await resumir(codigo);
  // Las dos órdenes van en una transacción: con el mismo código a la vez, solo entra uno.
  const [alta] = await base.batch([
    base
      .prepare(`${INSERTAR} WHERE EXISTS (SELECT 1 FROM invitacion WHERE resumen_codigo = ?4 AND usada = 0) RETURNING id`)
      .bind(idAleatorio(), resumen, dia(ahoraMs), resumenCodigo),
    base.prepare("UPDATE invitacion SET usada = 1 WHERE resumen_codigo = ? AND usada = 0").bind(resumenCodigo),
  ]);
  if (alta?.results.length === 1) return hecho();
  // La misma alta, en curso a la vez, ha gastado el código.
  const otra = await buscar(base, resumen);
  if (otra === null || otra.dia_retirada !== null) throw new Rechazo(401);
  return hecho();
}

export async function renovar(peticion: Request, base: D1Database, ahoraMs: number): Promise<Response> {
  const resumen = await resumenDelSecreto(peticion);
  const cuerpo = await leerJson(peticion);
  if (!esObjeto(cuerpo) || !soloTiene(cuerpo, ["nuevo"])) throw new Rechazo(400);
  const { nuevo } = cuerpo;
  if (typeof nuevo !== "string" || !/^[0-9a-f]{64}$/.test(nuevo)) throw new Rechazo(400);
  const resumenNuevo = await resumir(nuevo);

  const actual = await buscar(base, resumen);
  if (actual === null) throw new Rechazo(401);
  if (actual.dia_retirada !== null) return repetida(base, resumenNuevo);
  if (actual.dia_alta > dia(ahoraMs - DIAS_MINIMOS_PARA_RENOVAR * DIA_MS)) throw new Rechazo(400);

  const id = idAleatorio();
  const [alta] = await base.batch([
    base
      .prepare(
        `${INSERTAR} WHERE EXISTS (SELECT 1 FROM dispositivo WHERE id = ?4 AND dia_retirada IS NULL)
         ON CONFLICT DO NOTHING RETURNING id`,
      )
      .bind(id, resumenNuevo, dia(ahoraMs), actual.id),
    // Solo si el nuevo ha entrado: si no, el móvil se quedaría sin ninguno que valga.
    base
      .prepare("UPDATE dispositivo SET dia_retirada = ?1 WHERE id = ?2 AND EXISTS (SELECT 1 FROM dispositivo WHERE id = ?3)")
      .bind(dia(ahoraMs), actual.id, id),
  ]);
  if (alta?.results.length === 1) return hecho();
  // No ha entrado: o la ha hecho otra petición a la vez, o ese secreto no se puede usar.
  if ((await buscar(base, resumen))?.dia_retirada == null) throw new Rechazo(400);
  return repetida(base, resumenNuevo);
}

// Una renovación sobre un secreto ya retirado solo vale si el nuevo está dado de alta.
async function repetida(base: D1Database, resumenNuevo: string): Promise<Response> {
  if ((await buscar(base, resumenNuevo)) === null) throw new Rechazo(401);
  return hecho();
}

/** Borra el dispositivo y todo lo que envió. Repetirlo, o hacerlo con un secreto que no existe, no falla. */
export async function borrar(peticion: Request, base: D1Database): Promise<Response> {
  const fila = await buscar(base, await resumenDelSecreto(peticion));
  if (fila !== null) {
    await base.batch([
      base
        .prepare(
          `INSERT INTO reputacion_numero (numero)
           SELECT DISTINCT numero FROM llamada WHERE dispositivo_id = ? AND numero NOT LIKE '400%'
           ON CONFLICT DO UPDATE SET pendiente = 1 WHERE pendiente = 0`,
        )
        .bind(fila.id),
      base.prepare("DELETE FROM llamada WHERE dispositivo_id = ?").bind(fila.id),
      base.prepare("DELETE FROM dispositivo WHERE id = ?").bind(fila.id),
    ]);
  }
  return hecho();
}

interface Fila {
  id: number;
  dia_alta: string;
  dia_retirada: string | null;
}

function buscar(base: D1Database, resumen: string): Promise<Fila | null> {
  return base.prepare("SELECT id, dia_alta, dia_retirada FROM dispositivo WHERE resumen_secreto = ?").bind(resumen).first<Fila>();
}

/** 48 bits al azar: caben exactos en un número de JavaScript. */
function idAleatorio(): number {
  return crypto.getRandomValues(new Uint8Array(6)).reduce((total, octeto) => total * 256 + octeto, 0);
}

function hecho(): Response {
  return new Response(null, { status: 204 });
}
