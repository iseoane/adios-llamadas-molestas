// SPDX-License-Identifier: GPL-3.0-or-later
import { applyD1Migrations, type D1Migration } from "cloudflare:test";
import { env } from "cloudflare:workers";

declare global {
  namespace Cloudflare {
    interface Env {
      /** Solo en las pruebas: las migraciones, leídas por vitest.config.ts. */
      MIGRACIONES: D1Migration[];
    }
  }
}

await applyD1Migrations(env.BASE, env.MIGRACIONES);
