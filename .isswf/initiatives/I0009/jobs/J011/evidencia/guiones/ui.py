# SPDX-License-Identifier: GPL-3.0-or-later
import sys, re, xml.etree.ElementTree as E
modo, ruta = sys.argv[1], sys.argv[2]
raiz = E.parse(ruta).getroot()
def etiqueta(n): return (n.get('text') or n.get('content-desc') or '').replace('\u00a0', ' ')
if modo == 'textos':
    for n in raiz.iter('node'):
        t = etiqueta(n)
        if t:
            extra = ''
            if n.get('content-desc') and n.get('text'): extra = f" [desc: {n.get('content-desc')}]"
            print(t + extra + ('' if n.get('enabled') == 'true' else ' (desactivado)'))
else:
    buscado = sys.argv[3]
    for exacto in (True, False):
        for n in raiz.iter('node'):
            t = etiqueta(n)
            if (t == buscado) if exacto else (buscado in t):
                x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
                if y2 - y1 > 4:
                    print((x1 + x2) // 2, (y1 + y2) // 2); sys.exit(0)
    sys.exit(1)
