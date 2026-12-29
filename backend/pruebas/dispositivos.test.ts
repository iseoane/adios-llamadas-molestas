// SPDX-License-Identifier: GPL-3.0-or-later
import { env } from "cloudflare:workers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { darDeAlta, renovar } from "../src/dispositivos";
import { alta, conOtraEnMedio, crearInvitacion, enviar, filas, id, llamada, pedir, pendientes, peticion, secreto, vaciar } from "./ayudas";

const DIA = 24 * 60 * 60_000;
const AHORA = Date.parse("2026-12-20T10:20:00Z");

beforeEach(async () => {
  vi.useFakeTimers({ toFake: ["Date"], now: AHORA });
  await vaciar();
});
afterEach(() => vi.useRealTimers());

const estado = async (respuesta: Promise<Response>) => (await respuesta).status;

describe("el alta", () => {
  const pedirAlta = (numero: number, codigo: unknown) => estado(pedir("/v1/alta", { secreto: secreto(numero), cuerpo: { codigo } }));

  it("gasta el código, y repetirla con el mismo secreto no falla", async () => {
    await crearInvitacion("ABCD1234");
    expect(await pedirAlta(1, "ABCD1234")).toBe(204);
    expect(await pedirAlta(1, "ABCD1234")).toBe(204);
    expect(await pedirAlta(2, "ABCD1234")).toBe(401);
    expect(await filas("SELECT * FROM dispositivo")).toHaveLength(1);
  });

  it("con el mismo código a la vez, solo deja entrar a uno", async () => {
    await crearInvitacion("ABCD1234");
    const estados = await Promise.all([1, 2, 3, 4].map((numero) => pedirAlta(numero, "ABCD1234")));
    expect(estados.sort()).toEqual([204, 401, 401, 401]);
  });

  it("repetida mientras la primera sigue en curso, tampoco falla", async () => {
    await crearInvitacion("ABCD1234");
    const laMisma = () => peticion("/v1/alta", { secreto: secreto(1), cuerpo: { codigo: "ABCD1234" } });
    const base = conOtraEnMedio(() => darDeAlta(laMisma(), env.BASE, Date.now()));
    expect((await darDeAlta(laMisma(), base, Date.now())).status).toBe(204);
    expect(await filas("SELECT * FROM dispositivo")).toHaveLength(1);
  });

  it("no guarda el secreto ni el código, y del alta solo el día", async () => {
    await alta(1);
    const guardado = JSON.stringify([await filas("SELECT * FROM dispositivo"), await filas("SELECT * FROM invitacion")]);
    expect(guardado).not.toContain(secreto(1));
    expect(guardado).not.toContain("PRUEBA01");
    expect(await filas("SELECT dia_alta, dia_retirada FROM dispositivo")).toEqual([{ dia_alta: "2026-12-20", dia_retirada: null }]);
  });

  it("no admite un código que no existe", async () => {
    expect(await pedirAlta(1, "NOEXISTE")).toBe(401);
  });

  it.each(["abcd1234", "ABC", "", 12345678, null])("da 400 a un código mal escrito: %s", async (codigo) => {
    expect(await pedirAlta(1, codigo)).toBe(400);
  });
});

describe("el secreto", () => {
  const cuerpo = { llamadas: [], bajas: [id(1)] };

  it.each(["", "corto", secreto(1).toUpperCase().replace("0", "A"), `${secreto(1)}0`, secreto(9)])("no vale %s", async (malo) => {
    await alta(1);
    expect(await estado(pedir("/v1/llamadas", { secreto: malo, cuerpo }))).toBe(401);
  });

  it("hace falta", async () => {
    for (const ruta of ["/v1/alta", "/v1/renovar", "/v1/llamadas", "/v1/borrar"]) {
      expect(await estado(pedir(ruta, { cuerpo }))).toBe(401);
    }
  });
});

describe("la renovación", () => {
  const pedirRenovar = (viejo: string, nuevo: unknown) => estado(pedir("/v1/renovar", { secreto: viejo, cuerpo: { nuevo } }));

  it("cambia de secreto, y repetirla no falla", async () => {
    const viejo = await alta(1);
    vi.setSystemTime(AHORA + 90 * DIA);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(204);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(204);
    expect(await pedirRenovar(viejo, secreto(3))).toBe(401);
    expect(await filas("SELECT dia_alta, dia_retirada FROM dispositivo ORDER BY dia_alta")).toEqual([
      { dia_alta: "2026-12-20", dia_retirada: "2027-03-20" },
      { dia_alta: "2027-03-20", dia_retirada: null },
    ]);
  });

  it("repetida mientras la primera sigue en curso, tampoco falla", async () => {
    const viejo = await alta(1);
    vi.setSystemTime(AHORA + 90 * DIA);
    const laMisma = () => peticion("/v1/renovar", { secreto: viejo, cuerpo: { nuevo: secreto(2) } });
    const base = conOtraEnMedio(() => renovar(laMisma(), env.BASE, Date.now()));
    expect((await renovar(laMisma(), base, Date.now())).status).toBe(204);
    expect(await filas("SELECT * FROM dispositivo WHERE dia_retirada IS NULL")).toHaveLength(1);
  });

  it("no deja hacerse pasar por varias personas renovando seguido", async () => {
    const viejo = await alta(1);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(400);
    vi.setSystemTime(AHORA + 84 * DIA);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(400);
    vi.setSystemTime(AHORA + 85 * DIA);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(204);
    expect(await pedirRenovar(secreto(2), secreto(3))).toBe(400);
  });

  it("no admite el mismo secreto ni el de otro, y no retira el que había", async () => {
    const viejo = await alta(1);
    await alta(2);
    vi.setSystemTime(AHORA + 90 * DIA);
    expect(await pedirRenovar(viejo, viejo)).toBe(400);
    expect(await pedirRenovar(viejo, secreto(2))).toBe(400);
    expect(await filas("SELECT * FROM dispositivo WHERE dia_retirada IS NOT NULL")).toEqual([]);
  });

  it("con uno retirado se corrige, se da de baja y se borra, pero no se envían llamadas nuevas", async () => {
    const viejo = await alta(1);
    vi.setSystemTime(AHORA + 89 * DIA);
    const enviadas = [llamada(1, { resultado: "CONTESTADA", conversacion: "CORTA" }), llamada(2)];
    await enviar(viejo, enviadas);
    vi.setSystemTime(AHORA + 90 * DIA);
    await pedirRenovar(viejo, secreto(2));

    const respuesta = await enviar(viejo, [{ ...enviadas[0], respuesta: "ESTAFA" }, llamada(3)], [id(2)]);
    expect(await respuesta.json()).toEqual({ rechazadas: [{ posicion: 1, motivo: "RETIRADO" }] });
    expect(await filas("SELECT id, respuesta FROM llamada")).toEqual([{ id: id(1), respuesta: "ESTAFA" }]);
    expect(await pedirRenovar(viejo, secreto(3))).toBe(401);
    expect(await estado(pedir("/v1/borrar", { secreto: viejo }))).toBe(204);
    expect(await filas("SELECT * FROM llamada")).toEqual([]);
  });
});

describe("dos renovaciones a la vez", () => {
  it("dejan un solo secreto en vigor", async () => {
    const viejo = await alta(1);
    vi.setSystemTime(AHORA + 90 * DIA);
    const pedidas = [2, 3, 4].map((numero) => estado(pedir("/v1/renovar", { secreto: viejo, cuerpo: { nuevo: secreto(numero) } })));
    expect((await Promise.all(pedidas)).filter((codigo) => codigo === 204)).toHaveLength(1);
    expect(await filas("SELECT * FROM dispositivo WHERE dia_retirada IS NULL")).toHaveLength(1);
  });
});

describe("el borrado", () => {
  it("se lleva todo lo de ese secreto y nada de los demás, y avisa de los números que cambian", async () => {
    const [uno, otro] = [await alta(1), await alta(2)];
    await enviar(uno, [llamada(1), llamada(2, { numero: "912345678" }), llamada(3, { numero: "400123456" })]);
    await enviar(otro, [llamada(4, { numero: "600000001" })]);
    await env.BASE.prepare("UPDATE reputacion_numero SET pendiente = 0").run();

    expect(await estado(pedir("/v1/borrar", { secreto: uno }))).toBe(204);
    expect(await filas("SELECT id FROM llamada")).toEqual([{ id: id(4) }]);
    expect(await filas("SELECT * FROM dispositivo")).toHaveLength(1);
    expect(await pendientes()).toEqual(["612345678", "912345678"]);
    // Se perdió la respuesta y la app lo repite.
    expect(await estado(pedir("/v1/borrar", { secreto: uno }))).toBe(204);
    expect(await estado(enviar(uno, [llamada(5)]))).toBe(401);
  });
});
