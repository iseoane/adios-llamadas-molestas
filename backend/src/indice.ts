// SPDX-License-Identifier: GPL-3.0-or-later

/** Las peticiones de la especificación se añaden en los hitos 2 y 3. Lo que no exista responde 404. */
export default {
  fetch(): Response {
    return new Response(null, { status: 404 });
  },
} satisfies ExportedHandler<Env>;
