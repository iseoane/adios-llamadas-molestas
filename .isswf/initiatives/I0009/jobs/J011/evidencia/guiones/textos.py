# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: textos.py, desde la raíz: textos de strings.xml que no nombra ni el código ni los recursos.
import re, pathlib
b = pathlib.Path('androidApp/src/main'); x = b/'res/values/strings.xml'
n = re.findall(r'<(?:string|plurals|string-array) name="([^"]+)"', x.read_text())
t = '\n'.join(f.read_text() for f in b.rglob('*') if f.suffix in ('.kt', '.xml'))
print('textos', len(n), 'sin usar', [k for k in n if not re.search(r'(R\.(string|plurals|array)\.|@string/|@plurals/)%s\b' % re.escape(k), t)])
