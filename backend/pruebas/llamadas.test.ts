// SPDX-License-Identifier: GPL-3.0-or-later
import { env } from "cloudflare:workers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { recibirLlamadas } from "../src/llamadas";
import { alta, conOtraEnMedio, enviar, filas, id, llamada, marcada, pedir, pendientes, peticion, secreto, vaciar } from "./ayudas";

const AHORA = Date.parse("2026-12-20T10:20:00Z");
const DIA = 24 * 60 * 60_000;

let movil: string;

beforeEach(async () => {
  vi.useFakeTimers({ toFake: ["Date"], now: AHORA });
  await vaciar();
  movil = await alta(1);
});
afterEach(() => vi.useRealTimers());

const varias = (desde: number, cuantas: number, campos: object = {}) =>
  Array.from({ length: cuantas }, (_, i) => llamada(desde + i, campos));
const guardadas = () => filas("SELECT * FROM llamada ORDER BY id");
const contadores = async () => (await filas("SELECT llamadas_del_dia AS llamadas, respuestas_del_dia AS respuestas FROM dispositivo"))[0];

describe("recibir llamadas", () => {
  it("guarda cada dato en su sitio", async () => {
    const completa = llamada(2, { ...marcada, orden: 2, timbre_s: 12, puntuacion: 45, senales: ["CERCANIA_400", "MISMA_FRANJA"] });
    const respuesta = await enviar(movil, [llamada(1), completa]);
    expect(respuesta.status).toBe(200);
    expect(await respuesta.json()).toEqual({ rechazadas: [] });

    const [{ id: dispositivo } = { id: null }] = await filas("SELECT id FROM dispositivo");
    expect(await guardadas()).toEqual([
      { ...llamada(1), dispositivo_id: dispositivo, timbre_s: null, respuesta: null, puntuacion: null, senales: "[]" },
      { ...completa, dispositivo_id: dispositivo, senales: '["CERCANIA_400","MISMA_FRANJA"]' },
    ]);
  });

  it("dice cuáles rechaza, en orden, y guarda las demás", async () => {
    await enviar(await alta(2), [llamada(50)]);
    const respuesta = await enviar(movil, [llamada(50), llamada(1), llamada(2, { numero: "900123456" })]);
    expect(await respuesta.json()).toEqual({
      rechazadas: [
        { posicion: 0, motivo: "ID" },
        { posicion: 2, motivo: "NUMERO" },
      ],
    });
    expect((await guardadas()).map((fila) => fila["id"])).toEqual([id(1), id(50)]);
  });

  it("repetir un lote no cambia nada ni gasta límite", async () => {
    const lote = [llamada(1), llamada(2, marcada)];
    await enviar(movil, lote);
    const antes = [await guardadas(), await contadores()];
    await env.BASE.prepare("UPDATE reputacion_numero SET pendiente = 0").run();

    expect(await (await enviar(movil, lote)).json()).toEqual({ rechazadas: [] });
    expect([await guardadas(), await contadores()]).toEqual(antes);
    expect(await pendientes()).toEqual([]);
  });

  it("anota los números que cambian, sin los 400", async () => {
    await enviar(movil, [llamada(1), llamada(2), llamada(3, { numero: "912345678" }), llamada(4, { numero: "400123456" })]);
    expect(await pendientes()).toEqual(["612345678", "912345678"]);
  });
});

describe("corregir y dar de baja", () => {
  it("cambia la respuesta, también para quitarla", async () => {
    await enviar(movil, [llamada(1, marcada)]);
    for (const respuesta of ["ESTAFA", undefined]) {
      await env.BASE.prepare("UPDATE reputacion_numero SET pendiente = 0").run();
      expect(await (await enviar(movil, [llamada(1, { ...marcada, respuesta })])).json()).toEqual({ rechazadas: [] });
      expect(await filas("SELECT respuesta FROM llamada")).toEqual([{ respuesta: respuesta ?? null }]);
      expect(await pendientes()).toEqual(["612345678"]);
    }
  });

  it.each([
    { numero: "600000001" },
    { orden: 2 },
    { resultado: "RECHAZADA" },
    { conversacion: "LARGA" },
    { timbre_s: 3 },
    { puntuacion: 1 },
    { senales: ["MISMA_FRANJA"] },
    { hora: "2026-12-20T09" },
  ])("no deja cambiar otra cosa: %o", async (cambio) => {
    await enviar(movil, [llamada(1, marcada)]);
    const antes = await guardadas();
    expect(await (await enviar(movil, [llamada(1, { ...marcada, ...cambio })])).json()).toEqual({ rechazadas: [{ posicion: 0, motivo: "ID" }] });
    expect(await guardadas()).toEqual(antes);
  });

  it("borra la llamada y anota su número", async () => {
    await enviar(movil, [llamada(1), llamada(2, { numero: "912345678" })]);
    await env.BASE.prepare("UPDATE reputacion_numero SET pendiente = 0").run();
    expect((await enviar(movil, [], [id(1), id(99)])).status).toBe(200);
    expect((await guardadas()).map((fila) => fila["id"])).toEqual([id(2)]);
    expect(await pendientes()).toEqual(["612345678"]);
  });

  it("no toca las de otro ni dice que existen", async () => {
    await enviar(movil, [llamada(1, marcada)]);
    await env.BASE.prepare("UPDATE reputacion_numero SET pendiente = 0").run();
    const antes = await guardadas();
    const otro = await alta(2);
    const baja = await enviar(otro, [], [id(1)]);
    const inexistente = await enviar(otro, [], [id(99)]);
    expect([baja.status, await baja.text()]).toEqual([inexistente.status, await inexistente.text()]);
    await enviar(otro, [llamada(1, { ...marcada, respuesta: "ESTAFA" })]);
    expect(await guardadas()).toEqual(antes);
    expect(await pendientes()).toEqual([]);
  });
});

describe("dos envíos de la misma llamada a la vez", () => {
  /** Envía [suya] mientras [delMedio] se cuela entre que el servidor la recibe y la guarda. */
  const cruzados = async (delMedio: object, suya: object) => {
    const base = conOtraEnMedio(() => enviar(movil, [delMedio]));
    const respuesta = await recibirLlamadas(peticion("/v1/llamadas", { secreto: movil, cuerpo: { llamadas: [suya], bajas: [] } }), base, AHORA);
    return respuesta.json();
  };

  it("la cuentan una vez", async () => {
    expect(await cruzados(llamada(1, marcada), llamada(1, marcada))).toEqual({ rechazadas: [] });
    expect(await contadores()).toEqual({ llamadas: 1, respuestas: 1 });
  });

  it("con otra respuesta, no la pierden", async () => {
    expect(await cruzados(llamada(1, marcada), llamada(1, { ...marcada, respuesta: "ESTAFA" }))).toEqual({ rechazadas: [] });
    expect(await filas("SELECT respuesta FROM llamada")).toEqual([{ respuesta: "ESTAFA" }]);
    expect(await contadores()).toEqual({ llamadas: 1, respuestas: 2 });
  });

  it("con otros datos, no dicen que está guardada", async () => {
    expect(await cruzados(llamada(1), llamada(1, { numero: "600000001" }))).toEqual({ rechazadas: [{ posicion: 0, motivo: "ID" }] });
    expect(await filas("SELECT numero FROM llamada")).toEqual([{ numero: "612345678" }]);
    expect(await pendientes()).toEqual(["612345678"]);
  });
});

describe("los límites de un día", () => {
  it("admite 200 llamadas y a la siguiente no guarda nada del lote", async () => {
    await enviar(movil, varias(1, 100));
    expect((await enviar(movil, varias(101, 99))).status).toBe(200);
    const pasado = await enviar(movil, varias(200, 2), [id(1)]);
    expect(pasado.status).toBe(429);
    expect(pasado.headers.get("Retry-After")).toBe(String(13 * 3600 + 40 * 60));
    expect(await guardadas()).toHaveLength(199);
    expect((await enviar(movil, varias(200, 1))).status).toBe(200);
    // Las bajas no cuentan.
    expect((await enviar(movil, [], [id(1)])).status).toBe(200);

    vi.setSystemTime(AHORA + DIA);
    expect((await enviar(movil, varias(300, 1))).status).toBe(200);
    expect(await contadores()).toEqual({ llamadas: 1, respuestas: 0 });
  });

  it("admite 20 respuestas, contando las que cambian", async () => {
    await enviar(movil, varias(1, 19, marcada));
    expect((await enviar(movil, [llamada(1, { ...marcada, respuesta: "ESTAFA" })])).status).toBe(200);
    expect((await enviar(movil, [llamada(2, { ...marcada, respuesta: "ESTAFA" })])).status).toBe(429);
    expect((await enviar(movil, [llamada(50, marcada)])).status).toBe(429);
    expect((await enviar(movil, [llamada(50)])).status).toBe(200);
  });

  it("quitar una respuesta no gasta", async () => {
    await enviar(movil, varias(1, 20, marcada));
    const sinRespuesta = { ...marcada, respuesta: undefined };
    expect((await enviar(movil, varias(1, 6, sinRespuesta))).status).toBe(200);
    expect(await contadores()).toEqual({ llamadas: 20, respuestas: 20 });
    expect(await filas("SELECT count(*) AS marcadas FROM llamada WHERE respuesta IS NOT NULL")).toEqual([{ marcadas: 14 }]);
    // Volver a ponerla sí es una respuesta más.
    expect((await enviar(movil, varias(1, 1, marcada))).status).toBe(429);
  });

  it("dos lotes a la vez no se cuelan", async () => {
    await enviar(movil, varias(1, 100));
    const estados = await Promise.all([varias(200, 60), varias(300, 60)].map(async (lote) => (await enviar(movil, lote)).status));
    expect(estados.sort()).toEqual([200, 429]);
    expect(await guardadas()).toHaveLength(160);
  });
});

describe("una petición mal hecha", () => {
  it.each(["", "{", "[]", '{"llamadas":[]}', '"texto"'])("da 400 a «%s»", async (cuerpo) => {
    expect((await pedir("/v1/llamadas", { secreto: movil, cuerpo })).status).toBe(400);
  });

  it("no lee más de 64 KiB", async () => {
    const relleno = (tamano: number) => `{"llamadas":[],"bajas":["${id(1)}"]}`.padEnd(tamano, " ");
    expect((await pedir("/v1/llamadas", { secreto: movil, cuerpo: relleno(64 * 1024) })).status).toBe(200);
    expect((await pedir("/v1/llamadas", { secreto: movil, cuerpo: relleno(64 * 1024 + 1) })).status).toBe(413);
  });

  it("no trata un texto como si fuera una orden de la base", async () => {
    const malo = "'); DROP TABLE llamada; --";
    const respuesta = await enviar(movil, [llamada(1, { numero: malo }), llamada(2, { hora: malo }), llamada(3, { senales: [malo] })]);
    expect(await respuesta.json()).toMatchObject({ rechazadas: [{ motivo: "NUMERO" }, { motivo: "HORA" }, { motivo: "VALOR" }] });
    expect(await guardadas()).toEqual([]);
  });

  it("solo existen las peticiones del contrato", async () => {
    for (const [metodo, ruta] of [["PUT", "/v1/llamadas"], ["POST", "/v1/llamadas/"], ["POST", "/v2/llamadas"], ["GET", "/v1/alta"]] as const) {
      expect((await pedir(ruta, { metodo, secreto: movil })).status).toBe(404);
    }
  });
});

describe("si la base falla", () => {
  it("pide repetirlo más tarde sin decir por qué", async () => {
    await env.BASE.prepare("ALTER TABLE llamada RENAME TO apartada").run();
    try {
      const respuesta = await enviar(movil, [llamada(1)]);
      expect(respuesta.status).toBe(503);
      expect(respuesta.headers.get("Retry-After")).toBe("3600");
      expect(await respuesta.text()).toBe("");
    } finally {
      await env.BASE.prepare("ALTER TABLE apartada RENAME TO llamada").run();
    }
  });
});

it("el borrado no dice si un secreto existe", async () => {
  expect((await pedir("/v1/borrar", { secreto: secreto(77) })).status).toBe(204);
});
