// SPDX-License-Identifier: GPL-3.0-or-later

export type TipoNumero = "COMERCIAL_400" | "MOVIL" | "GEOGRAFICO";

/**
 * El tipo de un número de los que se comparten, o nulo si no es uno de ellos. A diferencia de
 * `NormalizadorTelefono`, de la app, solo admite las 9 cifras ya limpias.
 */
export function tipoDeNumero(numero: string): TipoNumero | null {
  if (!/^[0-9]{9}$/.test(numero)) return null;
  if (numero.startsWith("400")) return "COMERCIAL_400";
  if (/^(6|7[1-4])/.test(numero)) return "MOVIL";
  // Los 80x y 90x son gratuitos o de tarificación especial.
  if (/^[89][1-9]/.test(numero)) return "GEOGRAFICO";
  return null;
}
