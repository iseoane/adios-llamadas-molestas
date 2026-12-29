// SPDX-License-Identifier: GPL-3.0-or-later
// Comprueba lo que manda la app. La forma exacta está en `contrato/README.md`.
import { tipoDeNumero } from "./numeros";

export const MAXIMO_POR_LOTE = 100;
export const MAXIMO_RESPUESTAS_POR_LOTE = 20;

export const RESULTADOS = ["CONTESTADA", "PERDIDA", "SILENCIADA", "RECHAZADA", "DESCONOCIDO"] as const;
export const CONVERSACIONES = ["NINGUNA", "CORTA", "LARGA"] as const;
export const RESPUESTAS = ["PUBLICIDAD", "ESTAFA"] as const;
export const SENALES = [
  "CERCANIA_400",
  "MISMA_FRANJA",
  "HORARIO_LABORAL",
  "MISMO_TIMBRE",
  "EL_400_PARA",
  "VARIOS_NUMEROS",
  "INTERVALOS_REGULARES",
  "NOCHE_O_FIN_DE_SEMANA",
] as const;

export interface Llamada {
  id: string;
  numero: string;
  hora: string;
  orden: number;
  resultado: (typeof RESULTADOS)[number];
  conversacion: (typeof CONVERSACIONES)[number];
  timbre_s?: number;
  respuesta?: (typeof RESPUESTAS)[number];
  puntuacion?: number;
  senales: (typeof SENALES)[number][];
}

/** Por qué no vale una llamada, mirando solo la llamada. */
export type MotivoRechazo = "FORMA" | "NUMERO" | "HORA" | "VALOR" | "RESPUESTA";

export interface LlamadaRechazada {
  posicion: number;
  motivo: MotivoRechazo;
}

export interface Lote {
  /** Las que valen, con el puesto que ocupaban en el lote. */
  llamadas: { posicion: number; llamada: Llamada }[];
  rechazadas: LlamadaRechazada[];
  bajas: string[];
}

type Campos = Record<string, unknown>;

const OBLIGATORIOS: Record<string, (valor: unknown) => boolean> = {
  id: esId,
  numero: esTexto,
  hora: esTexto,
  orden: esNumero,
  resultado: esTexto,
  conversacion: esTexto,
  senales: (valor) => Array.isArray(valor) && valor.every(esTexto),
};
const OPCIONALES: Record<string, (valor: unknown) => boolean> = {
  timbre_s: esNumero,
  respuesta: esTexto,
  puntuacion: esNumero,
};

const ORDEN_MAXIMO = 999;
const TIMBRE_MAXIMO_S = 300;
const PUNTUACION_MAXIMA = 100;

const HORA_MS = 3_600_000;
const ANTIGUEDAD_MAXIMA_MS = 9 * 24 * HORA_MS;
/** Por si el reloj del móvil adelanta. */
const MARGEN_RELOJ_MS = 5 * 60_000;

/** Lee el cuerpo de un lote. Nulo si está mal formado y hay que rechazarlo entero. */
export function leerLote(cuerpo: unknown, ahoraMs: number): Lote | null {
  if (!esObjeto(cuerpo) || !soloTiene(cuerpo, ["llamadas", "bajas"])) return null;
  const { llamadas, bajas } = cuerpo;
  if (!Array.isArray(llamadas) || !Array.isArray(bajas) || !bajas.every(esId)) return null;
  const cuantas = llamadas.length + bajas.length;
  if (cuantas === 0 || cuantas > MAXIMO_POR_LOTE) return null;
  if (llamadas.filter((llamada) => esObjeto(llamada) && Object.hasOwn(llamada, "respuesta")).length > MAXIMO_RESPUESTAS_POR_LOTE) {
    return null;
  }
  const ids = [...llamadas.map((llamada) => (esObjeto(llamada) ? llamada["id"] : undefined)).filter(esId), ...bajas];
  if (new Set(ids).size !== ids.length) return null;

  const lote: Lote = { llamadas: [], rechazadas: [], bajas };
  llamadas.forEach((valor: unknown, posicion) => {
    const leida = leerLlamada(valor, ahoraMs);
    if (typeof leida === "string") lote.rechazadas.push({ posicion, motivo: leida });
    else lote.llamadas.push({ posicion, llamada: leida });
  });
  return lote;
}

/** La llamada, o por qué no vale. */
export function leerLlamada(valor: unknown, ahoraMs: number): Llamada | MotivoRechazo {
  if (!tieneLaForma(valor)) return "FORMA";
  const tipo = tipoDeNumero(valor.numero);
  if (tipo === null) return "NUMERO";
  if (!esHoraAdmitida(valor.hora, ahoraMs)) return "HORA";
  if (!valoresConocidos(valor)) return "VALOR";
  if (valor.respuesta !== undefined && (valor.conversacion === "NINGUNA" || tipo === "COMERCIAL_400")) return "RESPUESTA";
  return valor;
}

// Dice que los campos son los del contrato y de su tipo de JSON; los valores se miran después.
function tieneLaForma(valor: unknown): valor is Llamada {
  if (!esObjeto(valor)) return false;
  return (
    soloTiene(valor, [...Object.keys(OBLIGATORIOS), ...Object.keys(OPCIONALES)]) &&
    Object.entries(OBLIGATORIOS).every(([campo, vale]) => Object.hasOwn(valor, campo) && vale(valor[campo])) &&
    Object.entries(OPCIONALES).every(([campo, vale]) => !Object.hasOwn(valor, campo) || vale(valor[campo]))
  );
}

function valoresConocidos(llamada: Llamada): boolean {
  return (
    esEnteroEntre(llamada.orden, 1, ORDEN_MAXIMO) &&
    esUnoDe(RESULTADOS, llamada.resultado) &&
    esUnoDe(CONVERSACIONES, llamada.conversacion) &&
    (llamada.timbre_s === undefined || esEnteroEntre(llamada.timbre_s, 0, TIMBRE_MAXIMO_S)) &&
    (llamada.respuesta === undefined || esUnoDe(RESPUESTAS, llamada.respuesta)) &&
    (llamada.puntuacion === undefined || esEnteroEntre(llamada.puntuacion, 0, PUNTUACION_MAXIMA)) &&
    llamada.senales.every((senal) => esUnoDe(SENALES, senal)) &&
    new Set(llamada.senales).size === llamada.senales.length
  );
}

function esHoraAdmitida(hora: string, ahoraMs: number): boolean {
  if (!/^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}$/.test(hora)) return false;
  const inicio = new Date(`${hora}:00:00Z`);
  // `Date` convierte un 31 de noviembre en 1 de diciembre: al volver a escribirlo se nota.
  if (Number.isNaN(inicio.getTime()) || !inicio.toISOString().startsWith(hora)) return false;
  const inicioMs = inicio.getTime();
  return inicioMs >= ahoraMs - ANTIGUEDAD_MAXIMA_MS && inicioMs <= ahoraMs + MARGEN_RELOJ_MS;
}

export function esObjeto(valor: unknown): valor is Campos {
  return typeof valor === "object" && valor !== null && !Array.isArray(valor);
}

export function soloTiene(objeto: Campos, campos: readonly string[]): boolean {
  return Object.keys(objeto).every((campo) => campos.includes(campo));
}

function esId(valor: unknown): valor is string {
  return typeof valor === "string" && /^[0-9a-f]{32}$/.test(valor);
}

function esTexto(valor: unknown): valor is string {
  return typeof valor === "string";
}

function esNumero(valor: unknown): valor is number {
  return typeof valor === "number";
}

function esEnteroEntre(valor: number, minimo: number, maximo: number): boolean {
  return Number.isInteger(valor) && valor >= minimo && valor <= maximo;
}

function esUnoDe(valores: readonly string[], valor: string): boolean {
  return valores.includes(valor);
}
