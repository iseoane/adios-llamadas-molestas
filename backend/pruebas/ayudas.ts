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

export function pedir(ruta: string, opciones: { secreto?: string; cuerpo?: unknown; metodo?: string } = {}): Promise<Response> {
  const { cuerpo, metodo = "POST" } = opciones;
  const headers = new Headers();
  if (opciones.secreto !== undefined) headers.set("Authorization", `Bearer ${opciones.secreto}`);
  const body = cuerpo === undefined ? null : typeof cuerpo === "string" ? cuerpo : JSON.stringify(cuerpo);
  return exports.default.fetch(new Request(`https://servidor.invalid${ruta}`, { method: metodo, headers, body }));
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
