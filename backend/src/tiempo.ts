// SPDX-License-Identifier: GPL-3.0-or-later

export const DIA_MS = 24 * 60 * 60_000;

/** El día en UTC, `2026-12-20`. */
export function dia(instanteMs: number): string {
  return new Date(instanteMs).toISOString().slice(0, "AAAA-MM-DD".length);
}

/** La hora en UTC, `2026-12-20T10`, como la escribe el contrato. Se comparan como textos. */
export function hora(instanteMs: number): string {
  return new Date(instanteMs).toISOString().slice(0, "AAAA-MM-DDTHH".length);
}

/** Lo que falta para que empiece otro día en UTC, en segundos. */
export function segundosHastaManana(ahoraMs: number): number {
  return Math.ceil((DIA_MS - (ahoraMs % DIA_MS)) / 1000);
}
