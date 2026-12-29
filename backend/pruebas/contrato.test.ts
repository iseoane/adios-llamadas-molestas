// SPDX-License-Identifier: GPL-3.0-or-later
import { describe, expect, it } from "vitest";
import casosLlamadas from "../../contrato/casos/llamadas.json";
import casosNumeros from "../../contrato/casos/numeros.json";
import valores from "../../contrato/casos/valores.json";
import { CONVERSACIONES, leerLlamada, leerLote, RESPUESTAS, RESULTADOS, SENALES } from "../src/contrato";
import { tipoDeNumero } from "../src/numeros";

const AHORA = Date.parse(casosLlamadas.ahora);
const MINUTO = 60_000;

const id = (numero: number) => numero.toString(16).padStart(32, "0");
const llamada = (numero: number, campos: object = {}) => ({
  id: id(numero),
  numero: "612345678",
  hora: "2026-12-20T10",
  orden: 1,
  resultado: "PERDIDA",
  conversacion: "NINGUNA",
  senales: [],
  ...campos,
});
const llamadas = (cuantas: number, campos: object = {}) => Array.from({ length: cuantas }, (_, i) => llamada(i, campos));
const marcada = { resultado: "CONTESTADA", conversacion: "CORTA", respuesta: "PUBLICIDAD" };

describe("los casos comunes con la app", () => {
  it("conoce los mismos valores", () => {
    expect(valores).toEqual({ resultado: RESULTADOS, conversacion: CONVERSACIONES, respuesta: RESPUESTAS, senales: SENALES });
  });

  it.each(casosNumeros)("clasifica $numero como $tipo", ({ numero, tipo }) => {
    expect(tipoDeNumero(numero)).toBe(tipo);
  });

  it.each(casosLlamadas.validas)("admite $caso", ({ llamada }) => {
    expect(leerLlamada(llamada, AHORA)).toEqual(llamada);
  });

  it.each(casosLlamadas.invalidas)("rechaza $caso", ({ llamada, motivo }) => {
    expect(leerLlamada(llamada, AHORA)).toBe(motivo);
  });
});

describe("la hora", () => {
  it("admite la siguiente solo si faltan 5 minutos o menos", () => {
    const siguiente = llamada(1, { hora: "2026-12-20T13" });
    expect(leerLlamada(siguiente, AHORA + 55 * MINUTO)).toEqual(siguiente);
    expect(leerLlamada(siguiente, AHORA + 55 * MINUTO - 1)).toBe("HORA");
  });
});

describe("el lote", () => {
  it("separa las que valen de las que no, con su puesto", () => {
    const lote = leerLote({ llamadas: [llamada(1), llamada(2, { numero: "900123456" }), llamada(3)], bajas: [id(4)] }, AHORA);
    expect(lote).toEqual({
      llamadas: [
        { posicion: 0, llamada: llamada(1) },
        { posicion: 2, llamada: llamada(3) },
      ],
      rechazadas: [{ posicion: 1, motivo: "NUMERO" }],
      bajas: [id(4)],
    });
  });

  it("rechaza sin romperse una llamada que no es un objeto", () => {
    expect(leerLote({ llamadas: [null, 1, "x", []], bajas: [] }, AHORA)?.rechazadas.map(({ motivo }) => motivo)).toEqual([
      "FORMA",
      "FORMA",
      "FORMA",
      "FORMA",
    ]);
  });

  it("admite hasta 100 elementos entre llamadas y bajas", () => {
    expect(leerLote({ llamadas: llamadas(99), bajas: [id(200)] }, AHORA)?.llamadas).toHaveLength(99);
    expect(leerLote({ llamadas: llamadas(100), bajas: [id(200)] }, AHORA)).toBeNull();
  });

  it("admite hasta 20 respuestas", () => {
    expect(leerLote({ llamadas: llamadas(20, marcada), bajas: [] }, AHORA)?.llamadas).toHaveLength(20);
    expect(leerLote({ llamadas: llamadas(21, marcada), bajas: [] }, AHORA)).toBeNull();
  });

  it.each([
    ["nada", undefined],
    ["null", null],
    ["una lista", []],
    ["un lote vacío", { llamadas: [], bajas: [] }],
    ["un lote sin bajas", { llamadas: [llamada(1)] }],
    ["un campo de más", { llamadas: [llamada(1)], bajas: [], modelo: "x" }],
    ["llamadas que no son una lista", { llamadas: {}, bajas: [] }],
    ["una baja mal escrita", { llamadas: [], bajas: ["1"] }],
    ["una llamada repetida", { llamadas: [llamada(1), llamada(1)], bajas: [] }],
    ["una baja repetida", { llamadas: [], bajas: [id(1), id(1)] }],
    ["la misma en llamadas y en bajas", { llamadas: [llamada(1)], bajas: [id(1)] }],
  ])("rechaza entero %s", (_, cuerpo) => {
    expect(leerLote(cuerpo, AHORA)).toBeNull();
  });
});
