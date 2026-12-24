#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright (C) 2026 Iseoane
"""Genera el icono de Adiós Llamadas Molestas a partir de los emojis de fuente/.

Uso:  python3 generar_icono.py        (necesita Pillow y NumPy)

Composición «B»: auricular azul abajo a la izquierda y mano que saluda arriba
a la derecha, sobre fondo claro. Las posiciones están en unidades de 0 a 100.

Salida:
  android/res/...            icono adaptativo, capa de un solo color e icono de notificación
  play-store-512.png         icono para Google Play (cuadrado, sin redondear)
  icono-redondeado-512.png   para el README y la web
  vista-previa-mascaras.png  cómo queda con máscara redonda, squircle y cuadrada
"""
import re
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

AQUI = Path(__file__).resolve().parent
FUENTE = AQUI / "fuente"
RES = AQUI / "android" / "res"

# Composición (x, y, tamaño) en unidades 0-100
AURICULAR = (3, 27, 72)
MANO = (39, 1, 60)

# Fondo: degradado de arriba a la izquierda (blanco) a abajo a la derecha (azul muy claro)
FONDO_INICIO = (0xFF, 0xFF, 0xFF)
FONDO_FIN = (0xEA, 0xF2, 0xFF)

# Azul de la app para el auricular (tono en grados)
TONO_AZUL = 214

# Icono adaptativo: lienzo de 108 dp; todo el dibujo dentro de un círculo de este radio
RADIO_CONTENIDO_DP = 33  # zona segura de Android: círculo de 66 dp
DENSIDADES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}


def recolorear(img, tono, dispersion=0.25, saturacion=0.92, brillo=0.92):
    """Lleva el auricular rojo y rosa del emoji al azul de la app, conservando luces y sombras."""
    a = np.array(img.convert("RGBA"))
    hsv = np.array(Image.fromarray(a[..., :3]).convert("HSV")).astype(np.float64)
    grados = hsv[..., 0] * 360 / 255
    color = (a[..., 3] > 128) & (hsv[..., 1] > 60)
    media = np.median(grados[color])
    diferencia = ((grados - media + 180) % 360) - 180
    hsv[..., 0] = ((tono + diferencia * dispersion) % 360) * 255 / 360
    hsv[..., 1] = np.clip(hsv[..., 1] * saturacion, 0, 255)
    hsv[..., 2] = np.clip(hsv[..., 2] * brillo, 0, 255)
    rgb = Image.fromarray(hsv.astype(np.uint8), "HSV").convert("RGB")
    return Image.fromarray(np.dstack([np.array(rgb), a[..., 3]]), "RGBA")


def fondo(tamano):
    """Degradado lineal en diagonal."""
    t = np.add.outer(np.arange(tamano), np.arange(tamano)) / (2 * (tamano - 1))
    ini, fin = np.array(FONDO_INICIO), np.array(FONDO_FIN)
    rgb = (ini + (fin - ini) * t[..., None]).astype(np.uint8)
    return Image.fromarray(np.dstack([rgb, np.full((tamano, tamano), 255, np.uint8)]), "RGBA")


def componer(lienzo_px, escala_px, origen_px, auricular, mano):
    """Dibuja la composición (100 unidades = escala_px) en un lienzo transparente."""
    lienzo = Image.new("RGBA", (lienzo_px, lienzo_px), (0, 0, 0, 0))
    for img, (x, y, s) in ((auricular, AURICULAR), (mano, MANO)):
        lado = max(1, round(s * escala_px / 100))
        pieza = img.resize((lado, lado), Image.LANCZOS)
        lienzo.alpha_composite(pieza, (round(origen_px[0] + x * escala_px / 100),
                                       round(origen_px[1] + y * escala_px / 100)))
    return lienzo


def ajuste_circular(auricular, mano):
    """Centro y radio (en unidades 0-100) del dibujo, para encajarlo en la zona segura."""
    prueba = componer(1000, 1000, (0, 0), auricular, mano)
    alfa = np.array(prueba)[..., 3] > 16
    ys, xs = np.nonzero(alfa)
    cx, cy = (xs.min() + xs.max()) / 2, (ys.min() + ys.max()) / 2
    radio = np.sqrt((xs - cx) ** 2 + (ys - cy) ** 2).max()
    return cx / 10, cy / 10, radio / 10


def colocar(lado, radio_destino, centro, ajuste):
    """Escala y origen para que el dibujo quede centrado con el radio pedido."""
    cx, cy, r = ajuste
    escala = radio_destino * 100 / r
    return escala, (centro - cx * escala / 100, centro - cy * escala / 100)


def rutas_svg(fichero):
    texto = fichero.read_text(encoding="utf-8")
    return [d for d in re.findall(r'<path[^>]*\sd="([^"]+)"', texto)]


def puntos_svg(fichero, caja):
    """Puntos de los trazados (extremos y puntos de control) en unidades 0-100 de la composición.
    Solo admite comandos absolutos (M, L, H, V, C, Z), que son los que usan estos SVG."""
    x0, y0, s = caja
    pts, x, y = [], 0.0, 0.0
    for d in rutas_svg(fichero):
        for cmd, args in re.findall(r"([MLHVCZmlhvcz])([^MLHVCZmlhvcz]*)", d):
            if cmd.islower() and cmd != "z":
                raise ValueError(f"{fichero.name}: comando relativo «{cmd}» no admitido")
            nums = [float(n) for n in re.findall(r"-?\d*\.?\d+(?:e-?\d+)?", args)]
            if cmd == "H":
                for n in nums:
                    x = n; pts.append((x, y))
            elif cmd == "V":
                for n in nums:
                    y = n; pts.append((x, y))
            else:
                for i in range(0, len(nums) - 1, 2):
                    x, y = nums[i], nums[i + 1]; pts.append((x, y))
    return [(x0 + px * s / 32, y0 + py * s / 32) for px, py in pts]


def ajuste_vectorial(piezas, circular=True):
    """Como ajuste_circular, pero midiendo los trazados SVG. Con circular=False devuelve
    el centro y la mitad del lado mayor de la caja que los contiene."""
    pts = np.array([p for fichero, caja in piezas for p in puntos_svg(fichero, caja)])
    (xmin, ymin), (xmax, ymax) = pts.min(axis=0), pts.max(axis=0)
    cx, cy = (xmin + xmax) / 2, (ymin + ymax) / 2
    if circular:
        return cx, cy, np.sqrt(((pts - (cx, cy)) ** 2).sum(axis=1)).max()
    return cx, cy, max(xmax - xmin, ymax - ymin) / 2


def grupo_vector(fichero, caja, escala, origen, relleno):
    """Un <group> de VectorDrawable que coloca un SVG de 32 × 32 en su caja."""
    x, y, s = caja
    factor = s * escala / 100 / 32
    tx, ty = origen[0] + x * escala / 100, origen[1] + y * escala / 100
    rutas = "\n".join(
        f'        <path android:fillColor="{relleno}" android:pathData="{d}" />'
        for d in rutas_svg(fichero))
    return (f'    <group android:translateX="{tx:.3f}" android:translateY="{ty:.3f}" '
            f'android:scaleX="{factor:.4f}" android:scaleY="{factor:.4f}">\n{rutas}\n    </group>')


def vector(ancho_dp, lado_vista, grupos, tinte=None):
    t = f'\n    android:tint="{tinte}"' if tinte else ""
    return (f'<?xml version="1.0" encoding="utf-8"?>\n'
            f'<!-- Generado por recursos/icono/generar_icono.py. Basado en Fluent Emoji (Microsoft, MIT). -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="{ancho_dp}dp"\n    android:height="{ancho_dp}dp"\n'
            f'    android:viewportWidth="{lado_vista}"\n    android:viewportHeight="{lado_vista}"{t}>\n'
            + "\n".join(grupos) + "\n</vector>\n")


def escribir(ruta, texto):
    ruta.parent.mkdir(parents=True, exist_ok=True)
    ruta.write_text(texto, encoding="utf-8")


def mascara(tamano, forma):
    m = Image.new("L", (tamano, tamano), 0)
    d = ImageDraw.Draw(m)
    if forma == "circulo":
        d.ellipse((0, 0, tamano - 1, tamano - 1), fill=255)
    elif forma == "squircle":
        n, r = 4.0, tamano / 2
        yy, xx = np.mgrid[0:tamano, 0:tamano]
        dentro = (np.abs((xx - r + .5) / r) ** n + np.abs((yy - r + .5) / r) ** n) <= 1
        return Image.fromarray((dentro * 255).astype(np.uint8), "L")
    else:
        d.rounded_rectangle((0, 0, tamano - 1, tamano - 1), radius=round(tamano * 0.18), fill=255)
    return m


def main():
    auricular = recolorear(Image.open(FUENTE / "auricular_3d.png"), TONO_AZUL)
    mano = Image.open(FUENTE / "mano_3d.png").convert("RGBA")
    auricular.save(FUENTE / "auricular_3d_azul.png")
    ajuste = ajuste_circular(auricular, mano)

    # 1. Capa delantera del icono adaptativo (108 dp) en cada densidad
    for nombre, f in DENSIDADES.items():
        lado = round(108 * f)
        escala, origen = colocar(lado, RADIO_CONTENIDO_DP * f, lado / 2, ajuste)
        img = componer(lado, escala, origen, auricular, mano)
        ruta = RES / f"mipmap-{nombre}" / "ic_launcher_foreground.png"
        ruta.parent.mkdir(parents=True, exist_ok=True)
        img.save(ruta, optimize=True)

    # 2. Capa de fondo (degradado vectorial)
    escribir(RES / "drawable" / "ic_launcher_background.xml", f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generado por recursos/icono/generar_icono.py -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0" android:startY="0"
                android:endX="108" android:endY="108"
                android:startColor="#FF{"%02X%02X%02X" % FONDO_INICIO}"
                android:endColor="#FF{"%02X%02X%02X" % FONDO_FIN}" />
        </aapt:attr>
    </path>
</vector>
''')

    # 3. Capa de un solo color (iconos temáticos, Android 13+): auricular macizo y mano de línea
    linea = [(FUENTE / "auricular_linea.svg", AURICULAR), (FUENTE / "mano_linea.svg", MANO)]
    escala, origen = colocar(108, RADIO_CONTENIDO_DP, 54, ajuste_vectorial(linea))
    escribir(RES / "drawable" / "ic_launcher_monochrome.xml", vector(108, 108, [
        grupo_vector(FUENTE / "auricular_linea.svg", AURICULAR, escala, origen, "#FF000000"),
        grupo_vector(FUENTE / "mano_linea.svg", MANO, escala, origen, "#FF000000"),
    ]))

    # 4. Icono adaptativo (también para el icono redondo)
    adaptativo = '''<?xml version="1.0" encoding="utf-8"?>
<!-- Generado por recursos/icono/generar_icono.py -->
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
'''
    escribir(RES / "mipmap-anydpi-v26" / "ic_launcher.xml", adaptativo)
    escribir(RES / "mipmap-anydpi-v26" / "ic_launcher_round.xml", adaptativo)

    # 5. Icono de notificación (24 dp, blanco; Android lo tiñe): siluetas macizas para que se lean pequeñas
    maciza = [(FUENTE / "auricular_linea.svg", AURICULAR), (FUENTE / "mano_plana.svg", MANO)]
    escala_n, origen_n = colocar(24, 11, 12, ajuste_vectorial(maciza, circular=False))
    escribir(RES / "drawable" / "ic_notificacion.xml", vector(24, 24, [
        grupo_vector(FUENTE / "auricular_linea.svg", AURICULAR, escala_n, origen_n, "#FFFFFFFF"),
        grupo_vector(FUENTE / "mano_plana.svg", MANO, escala_n, origen_n, "#FFFFFFFF"),
    ]))

    # 6. Google Play (512 × 512, cuadrado: la tienda redondea las esquinas) y versión redondeada
    escala, origen = colocar(512, RADIO_CONTENIDO_DP / 72 * 512, 256, ajuste)
    tienda = fondo(512)
    tienda.alpha_composite(componer(512, escala, origen, auricular, mano))
    tienda.convert("RGB").save(AQUI / "play-store-512.png", optimize=True)
    redondeado = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    redondeado.paste(tienda, (0, 0), mascara(512, "cuadrado"))
    redondeado.save(AQUI / "icono-redondeado-512.png", optimize=True)

    # 7. Vista previa con las máscaras de los distintos fabricantes (zona visible: 72 de 108 dp)
    lado, visible = 432, 288
    completo = fondo(lado)
    escala, origen = colocar(lado, RADIO_CONTENIDO_DP * 4, lado / 2, ajuste)
    completo.alpha_composite(componer(lado, escala, origen, auricular, mano))
    recorte = completo.crop(((lado - visible) // 2,) * 2 + ((lado + visible) // 2,) * 2)
    hoja = Image.new("RGBA", (3 * visible + 4 * 40, visible + 80), (0xE6, 0xE9, 0xEE, 255))
    for i, forma in enumerate(("circulo", "squircle", "cuadrado")):
        hoja.paste(recorte, (40 + i * (visible + 40), 40), mascara(visible, forma))
    hoja.save(AQUI / "vista-previa-mascaras.png", optimize=True)

    print("Icono generado en", AQUI)


if __name__ == "__main__":
    main()
