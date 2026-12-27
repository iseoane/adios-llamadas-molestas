# SPDX-License-Identifier: GPL-3.0-or-later
# Del volcado: cada nodo pulsable, con lo que se lee de él y su tamaño en dp (densidad 320: 2 px).
import sys, re, xml.etree.ElementTree as E
raiz = E.parse(sys.argv[1]).getroot()
def caja(n): return list(map(int, re.findall(r'\d+', n.get('bounds'))))
lista = next((n for n in raiz.iter('node') if n.get('scrollable') == 'true'), None)
for n in raiz.iter('node'):
    if n.get('package') != 'io.github.iseoane.adiosllamadas' or n.get('clickable') != 'true': continue
    x1, y1, x2, y2 = caja(n)
    leido = ' '.join((m.get('content-desc') or m.get('text') or '') for m in n.iter('node')).strip()
    leido = ' '.join(leido.split())
    borde = ''
    if lista is not None:
        _, a, _, b = caja(lista)
        if y1 <= a or y2 >= b: borde = 'cortado-por-el-desplazamiento'
    print(f'{(x2-x1)//2}x{(y2-y1)//2}\t{borde}\t{leido or "SIN-NOMBRE"}')
