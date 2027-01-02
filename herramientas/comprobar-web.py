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
CAMPOS = {"form", "input", "textarea", "select", "button"}
ATRIBUTOS_CON_DIRECCION = {"href", "src", "srcset", "data", "poster", "action", "formaction", "background"}
# Separan palabras aunque no haya un espacio escrito entre ellas.
BLOQUES = {"h1", "h2", "h3", "p", "ul", "ol", "li", "table", "thead", "tbody", "tr", "th", "td", "div", "section", "br"}
PROHIBIDO = ("anonim", "avisar a otros")
HUECOS = ("[responsable]", "[contacto]", "borrador")


class Pagina(HTMLParser):
    def __init__(self):
        super().__init__()
        self.elementos = []
        self.texto = []
        self.principal = []
        self.titulo = ""
        self._dentro = set()

    def handle_starttag(self, etiqueta, atributos):
        self.elementos.append((etiqueta, {nombre: valor or "" for nombre, valor in atributos}))
        self._dentro.add(etiqueta)
        self._separar(etiqueta)

    def handle_endtag(self, etiqueta):
        self._dentro.discard(etiqueta)
        self._separar(etiqueta)

    def handle_data(self, datos):
        self.texto.append(datos)
        if "main" in self._dentro:
            self.principal.append(datos)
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

    leido = ["".join(pagina.texto)] + [valor for _, a in pagina.elementos for valor in a.values()]
    for prohibido in PROHIBIDO:
        if any(prohibido in sin_tildes(trozo) for trozo in leido):
            fallos.append(f"dice «{prohibido}»")
    return [f"{nombre}: {fallo}" for fallo in fallos]


def comparar_politica(pagina):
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
    for fichero in sorted(WEB.rglob("*")):
        if not fichero.is_file() or fichero.suffix not in (".html", ".css"):
            continue
        nombre = fichero.relative_to(WEB).as_posix()
        contenido = fichero.read_text(encoding="utf-8")
        if fichero.suffix == ".html":
            pagina = Pagina()
            pagina.feed(contenido)
            pagina.close()
            fallos += revisar_pagina(nombre, pagina)
            if nombre == "privacidad.html":
                fallos += comparar_politica(pagina)
            if publicar:
                fallos += [f"{nombre}: queda «{hueco}»" for hueco in HUECOS if hueco in contenido.lower()]
        else:
            # Una hoja de estilos puede cargar de fuera con url() o con @import.
            if re.search(r"""(url\(|@import)\s*['"]?\s*([a-z][a-z0-9+.-]*:|//)""", contenido, re.IGNORECASE):
                fallos.append(f"{nombre}: carga de otro dominio")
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
