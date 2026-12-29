// SPDX-License-Identifier: GPL-3.0-or-later
import { env, exports } from "cloudflare:workers";
import { describe, expect, it } from "vitest";

describe("el servidor", () => {
  it.each(["GET", "POST", "PUT", "DELETE", "OPTIONS"])("responde 404 sin contar nada a %s en una ruta que no existe", async (method) => {
    const respuesta = await exports.default.fetch(new Request("https://servidor.invalid/no-existe", { method }));
    expect(respuesta.status).toBe(404);
    expect(await respuesta.text()).toBe("");
    expect(respuesta.headers.get("access-control-allow-origin")).toBeNull();
  });
});

describe("la base", () => {
  it("lleva los umbrales iniciales de la especificación", async () => {
    const { results } = await env.BASE.prepare("SELECT clave, valor FROM ajuste_servidor ORDER BY clave").all();
    expect(results).toEqual([
      { clave: "dias_en_la_lista", valor: 90 },
      { clave: "dias_para_silenciar", valor: 30 },
      { clave: "personas_para_marcar", valor: 5 },
      { clave: "personas_para_silenciar", valor: 20 },
      { clave: "porcentaje_de_quienes_contestaron", valor: 20 },
    ]);
  });

  it("no admite textos donde va un número", async () => {
    const cambio = env.BASE.prepare("UPDATE ajuste_servidor SET valor = ? WHERE clave = 'personas_para_marcar'").bind("cinco");
    await expect(cambio.run()).rejects.toThrow();
  });
});
