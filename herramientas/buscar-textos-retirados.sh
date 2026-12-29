#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Busca en docs/ (menos docs/lienzo/) y en README.md los textos que strings.xml tenía en otra
# versión de Git y ya no tiene ninguna cadena.
# Uso: herramientas/buscar-textos-retirados.sh <versión>
#
# Escribe «fichero:línea: texto retirado» y sale con:
#   0  no queda ninguno
#   1  queda alguno
#   2  no se ha podido comprobar
#
# La salida es una lista que se revisa: un documento puede nombrar a propósito un texto antiguo.
set -uo pipefail

readonly TEXTOS=androidApp/src/main/res/values/strings.xml

no_se_puede() {
  echo "No se puede comprobar: $1" >&2
  exit 2
}

(($# == 1)) || no_se_puede "uso: $0 <versión de Git>"
readonly version=$1

command -v python3 >/dev/null || no_se_puede "falta python3"
raiz=$(git rev-parse --show-toplevel) || no_se_puede "no estás dentro del repositorio"
cd "$raiz" || no_se_puede "no se puede entrar en $raiz"
commit=$(git rev-parse --verify --quiet --end-of-options "$version^{commit}") ||
  no_se_puede "la versión «$version» no existe"
antes=$(git show "$commit:$TEXTOS" 2>/dev/null) || no_se_puede "la versión «$version» no tiene $TEXTOS"

# El 10 distingue «hay textos» de un fallo de Python, que sale con 1.
ANTES=$antes python3 -I - "$TEXTOS" <<'PYTHON'
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ET

ABRE, CIERRA = '«“"', '»”"'
HUECO = re.compile(r"%(?:\d+\$)?([sd])")


def limpiar(texto):
    texto = re.sub(r"</?(?:b|i|u)>|\*\*", "", texto)
    return " ".join(texto.split())


def valores(xml):
    """Los textos como se leen en pantalla, de string, plurals y string-array."""
    for elemento in ET.fromstring(xml).iter():
        if elemento.tag in ("string", "item"):
            texto = "".join(elemento.itertext()).strip()
            if len(texto) > 1 and texto[0] == texto[-1] == '"':
                texto = texto[1:-1]
            texto = re.sub(r"\\(.)", lambda m: " " if m[1] in "nt" else m[1], texto)
            if texto:
                yield limpiar(texto)


def patron(texto, siempre_entre_comillas=False):
    """La expresión que encuentra el texto, o None si solo tiene huecos y signos."""
    nucleo = texto.rstrip(".:")
    # Al partir por los huecos, las posiciones impares son su tipo: «s» o «d».
    partes = HUECO.split(nucleo)
    literales = [parte.replace("%%", "%") for parte in partes[::2]]
    palabras = re.findall(r"\w+", " ".join(literales))
    if not palabras:
        return None
    huecos = {"s": f"[^{ABRE}{CIERRA}]+?", "d": r"(?:\d+|N|…)"}
    # Cada parte fija es un grupo, detrás del grupo «texto».
    cuerpo = f"({re.escape(literales[0])})"
    for tipo, literal in zip(partes[1::2], literales[1:]):
        cuerpo += huecos[tipo] + f"({re.escape(literal)})"
    # Una o dos palabras salen en cualquier frase: solo cuentan entre comillas. Una cifra vale como palabra.
    if siempre_entre_comillas or len(palabras) + partes[1::2].count("d") <= 2:
        return re.compile(f"[{ABRE}](?P<texto>{cuerpo})[.:…]?[{CIERRA}]")
    inicio = r"(?<!\w)" if re.match(r"\w", nucleo) else ""
    fin = r"(?!\w)" if re.search(r"\w$", nucleo) else ""
    return re.compile(f"(?P<texto>{inicio}{cuerpo}{fin})")


def tramos(texto, linea):
    inicio = linea.find(texto)
    while inicio >= 0:
        yield inicio, inicio + len(texto)
        inicio = linea.find(texto, inicio + 1)


def buscar(ruta_textos):
    with open(ruta_textos, encoding="utf-8") as fichero:
        ahora = set(valores(fichero.read()))
    retirados = sorted(set(valores(os.environ["ANTES"])) - ahora)
    patrones = [(texto, expresion) for texto in retirados if (expresion := patron(texto))]
    vigentes = [texto for texto in ahora if not HUECO.search(texto)]
    vigentes_con_hueco = [
        expresion for texto in ahora if HUECO.search(texto) and (expresion := patron(texto, True))
    ]

    listado = subprocess.run(
        ["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard", "--", "docs", "README.md"],
        check=True, capture_output=True, text=True,
    ).stdout
    documentos = [
        ruta for ruta in listado.split("\0")
        if ruta.endswith(".md") and not ruta.startswith("docs/lienzo/") and os.path.isfile(ruta)
    ]
    if not documentos:
        raise RuntimeError("no hay documentos en docs/ ni README.md")

    encontrados = 0
    for ruta in sorted(documentos):
        with open(ruta, encoding="utf-8") as fichero:
            for numero, linea in enumerate(fichero, 1):
                linea = limpiar(linea)
                # Lo que forma parte de un texto vigente no es un texto retirado.
                cubiertos = [tramo for texto in vigentes if texto in linea for tramo in tramos(texto, linea)]
                # De uno con huecos cuentan sus partes fijas: en un hueco sí puede haber un texto retirado.
                for expresion in vigentes_con_hueco:
                    for hallazgo in expresion.finditer(linea):
                        cubiertos += [hallazgo.span(grupo) for grupo in range(2, expresion.groups + 1)]
                for texto, expresion in patrones:
                    for hallazgo in expresion.finditer(linea):
                        desde, hasta = hallazgo.span("texto")
                        if not any(a <= desde and hasta <= b for a, b in cubiertos):
                            print(f"{ruta}:{numero}: {texto}")
                            encontrados += 1
                            break
    print(f"{len(retirados)} textos retirados; {encontrados} apariciones en los documentos.", file=sys.stderr)
    return 10 if encontrados else 0


try:
    sys.exit(buscar(sys.argv[1]))
except Exception as fallo:
    print(f"No se puede comprobar: {fallo}", file=sys.stderr)
    sys.exit(2)
PYTHON
estado=$?

case $estado in
  0) exit 0 ;;
  10) exit 1 ;;
  *) exit 2 ;;
esac
