// SPDX-License-Identifier: GPL-3.0-or-later
import { env, exports } from "cloudflare:workers";
import { resumir } from "../src/peticion";

export const secreto = (numero: number) => numero.toString(16).padStart(64, "0");
export const id = (numero: number) => numero.toString(16).padStart(32, "0");

/** La hora en curso, como la manda la app. */
export const horaDe = (instanteMs: number) => new Date(instanteMs).toISOString().slice(0, 13);

export const llamada = (numero: number, campos: object = {}) => ({
  id: id(numero),
  numero: "612345678",
  hora: horaDe(Date.now()),
  orden: 1,
  resultado: "PERDIDA",
  conversacion: "NINGUNA",
  senales: [],
  ...campos,
});

export const marcada = { resultado: "CONTESTADA", conversacion: "CORTA", respuesta: "PUBLICIDAD" };

interface Opciones {
  secreto?: string;
  cuerpo?: unknown;
  metodo?: string;
}

export function peticion(ruta: string, opciones: Opciones = {}): Request {
  const { cuerpo, metodo = "POST" } = opciones;
  const headers = new Headers();
  if (opciones.secreto !== undefined) headers.set("Authorization", `Bearer ${opciones.secreto}`);
  const body = cuerpo === undefined ? null : typeof cuerpo === "string" ? cuerpo : JSON.stringify(cuerpo);
  return new Request(`https://servidor.invalid${ruta}`, { method: metodo, headers, body });
}

export const pedir = (ruta: string, opciones: Opciones = {}): Promise<Response> => exports.default.fetch(peticion(ruta, opciones));

/** La base, pero justo antes de su primera transacción pasa [otra]: una petición que se cuela entre medias. */
export function conOtraEnMedio(otra: () => Promise<unknown>): D1Database {
  let pasada = false;
  return {
    prepare: (consulta: string) => env.BASE.prepare(consulta),
    async batch<T>(ordenes: D1PreparedStatement[]) {
      if (!pasada) {
        pasada = true;
        await otra();
      }
      return env.BASE.batch<T>(ordenes);
    },
  } as D1Database;
}

/** La base, pero en cuanto responde a la primera consulta, o transacción, pasa [despues]. */
export function conCambioTrasLeer(despues: () => Promise<unknown>): D1Database {
  let pasado = false;
  const trasLeer = async <T>(lectura: Promise<T>): Promise<T> => {
    const leido = await lectura;
    if (!pasado) {
      pasado = true;
      await despues();
    }
    return leido;
  };
  const espiar = (orden: D1PreparedStatement): D1PreparedStatement => {
    const { bind, first, all } = orden;
    return Object.assign(orden, {
      bind: (...valores: unknown[]) => espiar(bind.apply(orden, valores)),
      first: () => trasLeer(first.call(orden)),
      all: () => trasLeer(all.call(orden)),
    });
  };
  return {
    prepare: (consulta: string) => espiar(env.BASE.prepare(consulta)),
    batch: (ordenes: D1PreparedStatement[]) => trasLeer(env.BASE.batch(ordenes)),
  } as D1Database;
}

/** Deja la base como recién creada, sin tocar los umbrales. */
export async function vaciar(): Promise<void> {
  const tablas = ["llamada", "dispositivo", "invitacion", "numero_excluido", "reputacion_numero", "version_lista"];
  await env.BASE.batch([
    ...tablas.map((tabla) => env.BASE.prepare(`DELETE FROM ${tabla}`)),
    env.BASE.prepare(
      `UPDATE lista SET version = 0, borrada_hasta = 0, version_completa = 0, dia_completa = '', completa = '{"avisar":[],"silenciar":[]}'`,
    ),
  ]);
}

export async function crearInvitacion(codigo: string): Promise<void> {
  await env.BASE.prepare("INSERT INTO invitacion (resumen_codigo) VALUES (?)").bind(await resumir(codigo)).run();
}

/** Da de alta el dispositivo [numero] y devuelve su secreto. */
export async function alta(numero: number): Promise<string> {
  const codigo = `PRUEBA${String(numero).padStart(2, "0")}`;
  await crearInvitacion(codigo);
  const respuesta = await pedir("/v1/alta", { secreto: secreto(numero), cuerpo: { codigo } });
  if (respuesta.status !== 204) throw new Error(`El alta ha dado ${respuesta.status}.`);
  return secreto(numero);
}

export const enviar = (deQuien: string, llamadas: object[], bajas: string[] = []) =>
  pedir("/v1/llamadas", { secreto: deQuien, cuerpo: { llamadas, bajas } });

export async function filas<T = Record<string, unknown>>(consulta: string): Promise<T[]> {
  return (await env.BASE.prepare(consulta).all<T>()).results;
}

export const pendientes = async () =>
  (await filas<{ numero: string }>("SELECT numero FROM reputacion_numero WHERE pendiente = 1 ORDER BY numero")).map(({ numero }) => numero);
