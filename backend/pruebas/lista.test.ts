// SPDX-License-Identifier: GPL-3.0-or-later
import { env } from "cloudflare:workers";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { darLista } from "../src/lista";
import { actualizarLista } from "../src/reputacion";
import { alta, conCambioTrasLeer, enviar, filas, id, llamada, marcada, pedir, peticion, secreto, vaciar } from "./ayudas";

const AHORA = Date.parse("2026-12-20T10:20:00Z");
const DIA = 24 * 60 * 60_000;
const HORA = DIA / 24;
const MOVIL = "612345678";
const FIJO = "912345678";
const VACIA = { avisar: [], silenciar: [], quitar: [] };

let siguiente = 0;

beforeEach(async () => {
  vi.useFakeTimers({ toFake: ["Date"], now: AHORA });
  siguiente = 0;
  await vaciar();
});
afterEach(() => vi.useRealTimers());

const pasar = () => actualizarLista(env.BASE, Date.now());
const lista = async (desde?: number) =>
  (await pedir(`/v1/lista${desde === undefined ? "" : `?desde=${desde}`}`, { metodo: "GET" })).json<Record<string, unknown>>();
const contestada = { resultado: "CONTESTADA", conversacion: "CORTA" };

/** Personas distintas que reciben una llamada de [numero]. Devuelve sus secretos. */
async function personas(cuantas: number, campos: object = marcada, numero = MOVIL): Promise<string[]> {
  const secretos: string[] = [];
  for (let i = 0; i < cuantas; i++) {
    siguiente++;
    const quien = await alta(siguiente);
    await enviar(quien, [llamada(siguiente, { numero, ...campos })]);
    secretos.push(quien);
  }
  return secretos;
}

describe("cuándo se marca un número", () => {
  it("no con 4 personas; sí con 5", async () => {
    await personas(4);
    await pasar();
    expect(await lista(0)).toEqual({ version: 0, completa: false, ...VACIA });
    await personas(1);
    await pasar();
    expect(await lista(0)).toEqual({ version: 1, completa: false, ...VACIA, avisar: [MOVIL] });
  });

  it("suma publicidad y estafa, y cada persona cuenta una vez", async () => {
    await personas(2);
    const [otra] = await personas(2, { ...marcada, respuesta: "ESTAFA" });
    for (let i = 0; i < 5; i++) await enviar(otra ?? "", [llamada(100 + i, marcada)]);
    await pasar();
    expect(await filas("SELECT recibieron, contestaron, marcaron FROM reputacion_numero")).toEqual([
      { recibieron: 4, contestaron: 4, marcaron: 4 },
    ]);
    await personas(1, { ...marcada, respuesta: "ESTAFA" });
    await pasar();
    expect(await lista(0)).toMatchObject({ avisar: [MOVIL] });
  });

  it("solo si lo marcó el 20 % de quienes contestaron; quien no lo cogió no cuenta", async () => {
    await personas(5);
    await personas(3, { resultado: "PERDIDA" });
    await personas(20, contestada);
    await pasar();
    expect(await lista(0)).toMatchObject({ avisar: [MOVIL] });
    await personas(1, contestada);
    await pasar();
    expect(await lista(1)).toEqual({ version: 2, completa: false, ...VACIA, quitar: [MOVIL] });
  });

  it("un móvil se silencia con 20 personas; un fijo, nunca", async () => {
    await personas(19);
    await personas(21, marcada, FIJO);
    await pasar();
    expect(await lista(0)).toMatchObject({ avisar: [MOVIL, FIJO], silenciar: [] });
    await personas(1);
    await pasar();
    expect(await lista(1)).toEqual({ version: 2, completa: false, ...VACIA, silenciar: [MOVIL] });
  });

  it("un 400 no entra en la lista", async () => {
    await personas(6, { resultado: "SILENCIADA" }, "400123456");
    await pasar();
    expect(await lista(0)).toEqual({ version: 0, completa: false, ...VACIA });
    expect(await filas("SELECT * FROM reputacion_numero")).toEqual([]);
  });

  it("cambia si cambian los umbrales", async () => {
    await personas(3);
    await pasar();
    const umbral = env.BASE.prepare("UPDATE ajuste_servidor SET valor = ? WHERE clave = 'personas_para_marcar'");
    await umbral.bind(3).run();
    try {
      await pasar();
      expect(await lista(0)).toMatchObject({ avisar: [MOVIL] });
    } finally {
      await umbral.bind(5).run();
    }
  });
});

describe("lo que cambia con el tiempo", () => {
  it("se deja de silenciar 30 días después de la última marca", async () => {
    await personas(20);
    await pasar();
    vi.setSystemTime(AHORA + 30 * DIA);
    await pasar();
    expect(await lista(1)).toEqual({ version: 1, completa: false, ...VACIA });
    vi.setSystemTime(AHORA + 30 * DIA + HORA);
    await pasar();
    expect(await lista(1)).toEqual({ version: 2, completa: false, ...VACIA, avisar: [MOVIL] });
  });

  it("a los 90 días se borran las llamadas, el número sale de la lista y no queda rastro", async () => {
    await personas(5);
    await pasar();
    vi.setSystemTime(AHORA + 90 * DIA);
    await pasar();
    expect(await filas("SELECT * FROM llamada")).toHaveLength(5);
    vi.setSystemTime(AHORA + 90 * DIA + HORA);
    await pasar();
    expect(await lista(1)).toMatchObject({ quitar: [MOVIL] });
    expect(await filas("SELECT * FROM llamada")).toEqual([]);
    expect(await filas("SELECT * FROM reputacion_numero")).toEqual([]);
  });

  it("un secreto retirado se borra a los 90 días, y uno en vigor no", async () => {
    const viejo = await alta(1);
    vi.setSystemTime(AHORA + 90 * DIA);
    await pedir("/v1/renovar", { secreto: viejo, cuerpo: { nuevo: secreto(2) } });
    vi.setSystemTime(AHORA + 180 * DIA);
    await pasar();
    expect(await filas("SELECT * FROM dispositivo")).toHaveLength(2);
    vi.setSystemTime(AHORA + 181 * DIA);
    await pasar();
    expect(await filas("SELECT dia_retirada FROM dispositivo")).toEqual([{ dia_retirada: null }]);
  });
});

describe("retirar lo que alguien compartió", () => {
  it("borrar, cambiar la respuesta o dar de baja corrige la lista", async () => {
    const quitar = [
      (quien: string) => pedir("/v1/borrar", { secreto: quien }),
      (quien: string) => enviar(quien, [llamada(5, contestada)]),
      (quien: string) => enviar(quien, [], [id(5)]),
    ];
    for (const accion of quitar) {
      siguiente = 0;
      await vaciar();
      const ultimo = (await personas(5)).at(-1) ?? "";
      await pasar();
      expect(await lista(0)).toMatchObject({ avisar: [MOVIL] });
      expect((await accion(ultimo)).ok).toBe(true);
      await pasar();
      expect(await lista(1)).toEqual({ version: 2, completa: false, ...VACIA, quitar: [MOVIL] });
    }
  });

  it("si nadie más compartió ese número, no queda guardado", async () => {
    const [quien = ""] = await personas(1);
    await pasar();
    await pedir("/v1/borrar", { secreto: quien });
    await pasar();
    expect(await filas("SELECT * FROM reputacion_numero")).toEqual([]);
  });
});

describe("un número excluido tras una reclamación", () => {
  it("sale de la lista y no vuelve mientras dure", async () => {
    await personas(5);
    await pasar();
    await env.BASE.prepare("INSERT INTO numero_excluido VALUES (?, '2026-12-20')").bind(MOVIL).run();
    await pasar();
    expect(await lista(1)).toMatchObject({ version: 2, quitar: [MOVIL] });
    await personas(20);
    await pasar();
    expect(await lista(2)).toMatchObject({ version: 2, ...VACIA });
    await env.BASE.prepare("DELETE FROM numero_excluido").run();
    await pasar();
    expect(await lista(2)).toMatchObject({ version: 3, silenciar: [MOVIL] });
  });

  it("deja de estarlo a los 24 meses", async () => {
    await env.BASE.prepare("INSERT INTO numero_excluido VALUES (?, '2026-12-20')").bind(MOVIL).run();
    vi.setSystemTime(AHORA + 730 * DIA);
    await pasar();
    expect(await filas("SELECT numero FROM numero_excluido")).toHaveLength(1);
    vi.setSystemTime(AHORA + 731 * DIA);
    await pasar();
    expect(await filas("SELECT numero FROM numero_excluido")).toEqual([]);
  });
});

describe("la lista por versiones", () => {
  it("sin versión llega completa; con la última, sin cambios", async () => {
    expect(await lista()).toEqual({ version: 0, completa: true, ...VACIA });
    await personas(20);
    await personas(5, marcada, FIJO);
    await pasar();
    expect(await lista()).toEqual({ version: 1, completa: true, ...VACIA, avisar: [FIJO], silenciar: [MOVIL] });
    expect(await lista(1)).toEqual({ version: 1, completa: false, ...VACIA });
  });

  it("una pasada sin cambios no crea versión", async () => {
    await personas(5);
    await pasar();
    await personas(1);
    await pasar();
    await pasar();
    expect(await lista(0)).toMatchObject({ version: 1 });
  });

  it("junta los cambios y de cada número da lo último", async () => {
    const [, , , , ultimo = ""] = await personas(5);
    await pasar();
    await personas(5, marcada, FIJO);
    await pasar();
    await pedir("/v1/borrar", { secreto: ultimo });
    await pasar();
    expect(await lista(0)).toEqual({ version: 3, completa: false, ...VACIA, avisar: [FIJO], quitar: [MOVIL] });
  });

  it("la completa se rehace una vez al día, y los cambios desde ella dan lo mismo", async () => {
    await personas(5);
    await pasar();
    await personas(5, marcada, FIJO);
    await pasar();
    expect(await lista()).toMatchObject({ version: 1, avisar: [MOVIL] });
    expect(await lista(1)).toMatchObject({ version: 2, avisar: [FIJO] });
    vi.setSystemTime(AHORA + DIA);
    await pasar();
    expect(await lista()).toMatchObject({ version: 2, avisar: [MOVIL, FIJO] });
  });

  it("a quien viene de una versión ya borrada, o que no existe, le llega completa", async () => {
    await personas(5);
    await pasar();
    vi.setSystemTime(AHORA + 31 * DIA);
    await pasar();
    expect(await filas("SELECT version FROM version_lista")).toEqual([]);
    expect(await lista(0)).toMatchObject({ version: 1, completa: true, avisar: [MOVIL] });
    expect(await lista(1)).toEqual({ version: 1, completa: false, ...VACIA });
    expect(await lista(7)).toMatchObject({ version: 1, completa: true });
  });

  it.each(["", "-1", "1.5", "x", "1'", "9999999999999999"])("da 400 a la versión «%s»", async (desde) => {
    expect((await pedir(`/v1/lista?desde=${encodeURIComponent(desde)}`, { metodo: "GET" })).status).toBe(400);
  });
});

it("los cambios no pierden las versiones que se borran mientras se leen", async () => {
  await personas(5);
  await pasar();
  vi.setSystemTime(AHORA + 31 * DIA);
  const base = conCambioTrasLeer(pasar);
  const respuesta = await darLista(peticion("/v1/lista?desde=0", { metodo: "GET" }), base);
  expect(await respuesta.json()).toEqual({ version: 1, completa: false, ...VACIA, avisar: [MOVIL] });
  expect(await filas("SELECT version FROM version_lista")).toEqual([]);
});
