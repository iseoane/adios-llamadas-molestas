// SPDX-License-Identifier: GPL-3.0-or-later
import { cloudflareTest, readD1Migrations } from "@cloudflare/vitest-plugin";
import { defineConfig } from "vitest/config";

// Las pruebas corren en workerd, el motor de Cloudflare, con una base D1 local: no hace falta cuenta.
export default defineConfig({
  plugins: [
    cloudflareTest(async () => ({
      wrangler: { configPath: "./wrangler.jsonc" },
      remoteBindings: false,
      miniflare: { bindings: { MIGRACIONES: await readD1Migrations("./migraciones") } },
    })),
  ],
  test: { include: ["pruebas/**/*.test.ts"], setupFiles: ["./pruebas/preparar.ts"] },
});
