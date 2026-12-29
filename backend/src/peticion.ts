// SPDX-License-Identifier: GPL-3.0-or-later

const TAMANO_MAXIMO = 64 * 1024;

/** Corta la petición con un código de estado, sin explicar por qué. */
export class Rechazo extends Error {
  constructor(
    readonly estado: 400 | 401 | 413 | 429,
    readonly reintentarEnSegundos?: number,
  ) {
    super();
  }
}

/** El JSON del cuerpo. Deja de leer en cuanto se pasa del tamaño máximo. */
export async function leerJson(peticion: Request): Promise<unknown> {
  const texto = new TextDecoder("utf-8", { fatal: true, ignoreBOM: true });
  let recibido = 0;
  let cuerpo = "";
  try {
    for await (const trozo of peticion.body ?? []) {
      recibido += trozo.byteLength;
      if (recibido > TAMANO_MAXIMO) throw new Rechazo(413);
      cuerpo += texto.decode(trozo, { stream: true });
    }
    return JSON.parse(cuerpo + texto.decode());
  } catch (error) {
    throw error instanceof Rechazo ? error : new Rechazo(400);
  }
}

/** El resumen del secreto de la cabecera. Uno mal escrito se rechaza sin preguntar a la base. */
export async function resumenDelSecreto(peticion: Request): Promise<string> {
  const secreto = /^Bearer ([0-9a-f]{64})$/.exec(peticion.headers.get("authorization") ?? "")?.[1];
  if (secreto === undefined) throw new Rechazo(401);
  return resumir(secreto);
}

/** SHA-256 en hexadecimal. */
export async function resumir(texto: string): Promise<string> {
  const resumen = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(texto));
  return Array.from(new Uint8Array(resumen), (octeto) => octeto.toString(16).padStart(2, "0")).join("");
}
