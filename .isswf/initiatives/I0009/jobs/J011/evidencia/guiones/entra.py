# SPDX-License-Identifier: GPL-3.0-or-later
# Pasa la bienvenida y la ayuda hasta ver «Mis llamadas».
import sys; sys.argv = ['recorrido.py', 'entra', sys.argv[1]]
from recorrido import *
pantalla(); rol(); permisos(); inicio()
for _ in range(20):
    v = textos()
    if 'Mis llamadas' in v and 'Ajustes' in v: print('en la portada'); break
    if 'Empezar' in v: pulsar('Empezar', 8)
    elif 'Evitar que el móvil pare la app' in v: pulsar('Ahora no', 10)
    time.sleep(1.5)
else: print('NO HA ENTRADO', v[:4]); sys.exit(1)
