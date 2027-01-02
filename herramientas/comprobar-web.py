#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""Comprueba las páginas de web/publico. Con --publicar exige además que no quede ningún hueco."""

import re
import sys
import unicodedata
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit

RAIZ = Path(__file__).resolve().parent.parent
WEB = RAIZ / "web" / "publico"
POLITICA = RAIZ / "docs" / "privacidad" / "politica-de-privacidad.md"

PAGINAS = ("index.html", "privacidad.html", "reclamar.html")
# Un fichero va antes que el programa: uno en «v1/» taparía al servidor, y uno olvidado se publicaría.
FICHEROS = {*PAGINAS, "_headers", "estilo.css", "icono.png"}
CABECERAS = {
    "content-security-policy": {
        "default-src 'none'",
        "style-src 'self'",
        "img-src 'self'",
        "base-uri 'none'",
        "form-action 'none'",
        "frame-ancestors 'none'",
    },
    "referrer-policy": {"no-referrer"},
    "x-content-type-options": {"nosniff"},
    "x-frame-options": {"DENY"},
}
CAMPOS = {"form", "input", "textarea", "select", "button"}
ATRIBUTOS_CON_DIRECCION = {"href", "src", "srcset", "data", "poster", "action", "formaction", "background"}
# Separan palabras aunque no haya un espacio escrito entre ellas.
BLOQUES = {"h1", "h2", "h3", "p", "ul", "ol", "li", "table", "thead", "tbody", "tr", "th", "td", "div", "section", "br"}
PROHIBIDO = ("anonim", "avisar a otros")
# Además de cualquier texto en mayúsculas entre corchetes.
SIN_TERMINAR = ("borrador", "pendiente de revision", "base propuesta")


class Pagina(HTMLParser):
    def __init__(self):
        super().__init__()
        self.elementos = []
        self.texto = []
        self.principal = []
        self.resto = []
        self.correos = []
        self.columnas = []
        self.titulo = ""
        self._dentro = set()
        self._cabeceras = []
        self._celda = 0

    def handle_starttag(self, etiqueta, atributos):
        atributos = {nombre: valor or "" for nombre, valor in atributos}
        self.elementos.append((etiqueta, atributos))
        if atributos.get("href", "").strip().lower().startswith("mailto:"):
            self.correos.append([atributos["href"].strip()[len("mailto:"):], ""])
            self._dentro.add("correo")
        if etiqueta == "table":
            self._cabeceras = []
        elif etiqueta == "tr":
            self._celda = 0
        elif etiqueta in ("th", "td"):
            if "thead" in self._dentro:
                self._cabeceras.append("")
            else:
                cabecera = self._cabeceras[self._celda] if self._celda < len(self._cabeceras) else ""
                self.columnas.append((atributos.get("data-columna", ""), cabecera.strip()))
                self._celda += 1
        self._dentro.add(etiqueta)
        self._separar(etiqueta)

    def handle_endtag(self, etiqueta):
        self._dentro.discard(etiqueta)
        if etiqueta == "a":
            self._dentro.discard("correo")
        self._separar(etiqueta)

    def handle_data(self, datos):
        self.texto.append(datos)
        if "main" in self._dentro:
            self.principal.append(datos)
        elif "body" in self._dentro:
            self.resto.append(datos)
        if "correo" in self._dentro:
            self.correos[-1][1] += datos
        if "thead" in self._dentro and self._cabeceras:
            self._cabeceras[-1] += datos
        if "title" in self._dentro:
            self.titulo += datos

    def _separar(self, etiqueta):
        if etiqueta in BLOQUES:
            self.texto.append(" ")
            self.principal.append(" ")


def es_de_fuera(direccion):
    partes = urlsplit(direccion.strip())
    return bool(partes.scheme or partes.netloc)


def existe(direccion):
    ruta = urlsplit(direccion.strip()).path
    if ruta in ("", "/"):
        return True
    fichero = WEB / ruta.lstrip("/")
    # Cloudflare contesta «/privacidad» con privacidad.html.
    return fichero.is_file() or fichero.with_name(fichero.name + ".html").is_file()


def palabras_de_la_politica():
    lineas = []
    for linea in POLITICA.read_text(encoding="utf-8").splitlines():
        if re.fullmatch(r"\|[\s:|-]+\|", linea):
            continue
        linea = re.sub(r"^(#+|-) ", "", linea)
        if linea.startswith("|"):
            linea = linea.replace("|", " ")
        linea = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", linea)
        lineas.append(re.sub(r"\*+", "", linea))
    return " ".join(lineas).split()


def sin_tildes(texto):
    descompuesto = unicodedata.normalize("NFD", texto.lower())
    return " ".join("".join(c for c in descompuesto if not unicodedata.combining(c)).split())


def revisar_pagina(nombre, pagina):
    fallos = []
    etiquetas = [etiqueta for etiqueta, _ in pagina.elementos]
    for etiqueta, atributos in pagina.elementos:
        if etiqueta == "script" or any(a.startswith("on") for a in atributos):
            fallos.append(f"<{etiqueta}>: tiene un guion")
        if etiqueta == "style" or "style" in atributos:
            fallos.append(f"<{etiqueta}>: tiene estilos en línea")
        if etiqueta in CAMPOS:
            fallos.append(f"<{etiqueta}>: tiene un formulario o un campo")
        if etiqueta == "meta" and atributos.get("http-equiv", "").lower() == "refresh":
            fallos.append("<meta>: redirige sola")
        for atributo in ATRIBUTOS_CON_DIRECCION & atributos.keys():
            direccion = atributos[atributo]
            if direccion.strip().lower().startswith("javascript:"):
                fallos.append(f"<{etiqueta}>: tiene un guion")
            elif es_de_fuera(direccion):
                if etiqueta != "a":
                    fallos.append(f"<{etiqueta}>: carga de otro dominio {direccion}")
            elif not existe(direccion):
                fallos.append(f"<{etiqueta}>: enlaza a un fichero que no existe, {direccion}")

    if not any(e == "html" and a.get("lang") for e, a in pagina.elementos):
        fallos.append("no dice su idioma")
    if not pagina.titulo.strip():
        fallos.append("no tiene título")
    if etiquetas.count("h1") != 1:
        fallos.append(f"tiene {etiquetas.count('h1')} h1 y no uno")
    vistas = [a.get("content", "") for e, a in pagina.elementos if e == "meta" and a.get("name") == "viewport"]
    if not any("width=device-width" in v for v in vistas):
        fallos.append("no tiene viewport")
    if any(re.search(r"maximum-scale|user-scalable\s*=\s*(no|0)", v) for v in vistas):
        fallos.append("impide ampliar")

    for direccion, texto in pagina.correos:
        if direccion != texto.strip():
            fallos.append(f"el correo va a «{direccion}» y pone «{texto.strip()}»")
    for puesta, cabecera in pagina.columnas:
        if puesta != cabecera:
            fallos.append(f"una celda dice que su columna es «{puesta}» y es «{cabecera}»")

    leido = ["".join(pagina.texto)] + [valor for _, a in pagina.elementos for valor in a.values()]
    for prohibido in PROHIBIDO:
        if any(prohibido in sin_tildes(trozo) for trozo in leido):
            fallos.append(f"dice «{prohibido}»")
    return [f"{nombre}: {fallo}" for fallo in fallos]


def revisar_cabeceras():
    fichero = WEB / "_headers"
    if not fichero.is_file():
        return ["_headers: falta"]
    lineas = [linea for linea in fichero.read_text(encoding="utf-8").splitlines() if linea and linea[0] != "#"]
    if [linea for linea in lineas if not linea[0].isspace()] != ["/*"] or lineas[0] != "/*":
        return ["_headers: tiene que haber una sola regla, para todas las direcciones: «/*»"]
    puestas = {}
    for linea in lineas[1:]:
        nombre, _, valor = linea.strip().partition(":")
        puestas[nombre.lower()] = {trozo.strip() for trozo in valor.split(";") if trozo.strip()}
    return [f"_headers: {nombre} no es la que tiene que ser" for nombre in CABECERAS if puestas.get(nombre) != CABECERAS[nombre]]


def sin_terminar(pagina):
    leido = ["".join(pagina.texto)] + [valor for _, a in pagina.elementos for valor in a.values()]
    huecos = {hueco for trozo in leido for hueco in re.findall(r"\[[^\]a-z]+\]", trozo)}
    return sorted(huecos) + [frase for frase in SIN_TERMINAR if any(frase in sin_tildes(trozo) for trozo in leido)]


def comparar_politica(pagina):
    fuera = " ".join("".join(pagina.resto).split())
    if fuera != "Inicio":
        return [f"privacidad.html: fuera de la política solo puede poner «Inicio», y pone «{fuera}»"]
    web = "".join(pagina.principal).split()
    politica = palabras_de_la_politica()
    if web == politica:
        return []
    i = next((n for n, (a, b) in enumerate(zip(web, politica)) if a != b), min(len(web), len(politica)))
    return [
        "privacidad.html: el texto no es el de la política. Primera diferencia: "
        f"en la web «{' '.join(web[i:i + 6])}», en la política «{' '.join(politica[i:i + 6])}»"
    ]


def revisar(publicar):
    fallos = [f"{nombre}: falta la página" for nombre in PAGINAS if not (WEB / nombre).is_file()]
    fallos += revisar_cabeceras()
    correos = set()
    for fichero in sorted(WEB.rglob("*")):
        if fichero.is_dir():
            continue
        nombre = fichero.relative_to(WEB).as_posix()
        if nombre not in FICHEROS:
            fallos.append(f"{nombre}: no es de la web. Si lo es, añádelo a FICHEROS")
        if fichero.suffix not in (".html", ".css"):
            continue
        contenido = fichero.read_text(encoding="utf-8")
        if fichero.suffix == ".html":
            pagina = Pagina()
            pagina.feed(contenido)
            pagina.close()
            fallos += revisar_pagina(nombre, pagina)
            correos |= {direccion for direccion, _ in pagina.correos}
            if nombre == "privacidad.html":
                fallos += comparar_politica(pagina)
            if publicar:
                fallos += [f"{nombre}: queda «{resto}»" for resto in sin_terminar(pagina)]
        else:
            # Una hoja de estilos puede cargar de fuera con url() o con @import.
            if re.search(r"""(url\(|@import)\s*['"]?\s*([a-z][a-z0-9+.-]*:|//)""", contenido, re.IGNORECASE):
                fallos.append(f"{nombre}: carga de otro dominio")
    if len(correos) != 1:
        fallos.append(f"tiene que haber un solo correo de contacto, y hay {len(correos)}: {', '.join(sorted(correos))}")
    return fallos


def main(argumentos):
    if argumentos not in ([], ["--publicar"]):
        print("Uso: comprobar-web.py [--publicar]", file=sys.stderr)
        return 2
    fallos = revisar(publicar=bool(argumentos))
    for fallo in fallos:
        print(fallo, file=sys.stderr)
    if not fallos:
        print("La web está bien.")
    return 1 if fallos else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
