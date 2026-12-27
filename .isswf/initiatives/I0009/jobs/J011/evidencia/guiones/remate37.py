# SPDX-License-Identifier: GPL-3.0-or-later
# La franja recortada del botón «Ajustes» y lo que hace Android 17 al quitar el rol.
import sys; sys.argv = ['recorrido.py', 'remate', '37']
from recorrido import *
pantalla(); aspecto('no', '1.0'); inicio()
def boton():
    n = next(n for n in nodos() if n.get('clickable') == 'true' and 'Ajustes' in lee(n.iter('node')))
    return list(map(int, re.findall(r'\d+', n.get('bounds'))))
a = boton(); print('«Ajustes» sin desplazar', a, 'alto dp', (a[3] - a[1]) / 3)
sh('input', 'swipe', '540', '1500', '540', '600', '1200'); time.sleep(2)
b = boton(); print('«Ajustes» desplazada', b, 'alto dp', (b[3] - b[1]) / 3)
y = b[3] + (a[3] - a[1] - (b[3] - b[1])) // 2 if b[1] == a[1] else b[1] - 10
sh('input', 'tap', str((b[0] + b[2]) // 2), str(y)); time.sleep(2); print('toque en y =', y, '->', textos()[:3])
adb('logcat', '-c'); abre_apartado('Publicidad'); sin_rol(); time.sleep(4)
print('\n'.join(l[:200] for l in adb('logcat', '-d').splitlines() if P in l and re.search('permissions revoked|Killing|FATAL', l)))
print('caídas:', caidas() or 'ninguna'); rol()
