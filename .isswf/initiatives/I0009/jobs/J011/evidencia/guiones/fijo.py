# SPDX-License-Identifier: GPL-3.0-or-later
# Un fijo contestado y marcado como publicidad: qué dice el detalle.
import sys; sys.argv = ['recorrido.py', 'fijo', sys.argv[1]]
from recorrido import *
pantalla(); aspecto('no', '1.0')
llama('912345678', contesta=8)
ficha(ident("numero_nacional='912345678' and resultado='CONTESTADA'", 'desc'))
recorre('detalle-fijo-' + 'claro', 3, True); pulsar('Publicidad', 8); time.sleep(1)
v = recorre('detalle-fijo-publicidad-claro', 3, True); print('--- texto completo'); print('\n'.join(v))
print('guardado', sql("select respuesta from etiqueta_usuario where numero_nacional='912345678'"))
