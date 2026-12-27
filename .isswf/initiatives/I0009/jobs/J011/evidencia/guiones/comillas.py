# SPDX-License-Identifier: GPL-3.0-or-later
# Lista lo que los documentos ponen entre comillas y no es un texto actual de la app.
import re, sys, glob
import xml.etree.ElementTree as ET
textos = []
for f in glob.glob('androidApp/src/main/res/values/strings.xml'):
    for e in ET.parse(f).getroot():
        for t in [e] if e.tag == 'string' else list(e):
            textos.append(''.join(t.itertext()).replace('\\n', ' ').replace('\\', '').strip('"').replace('\xa0', ' '))
def casa(c):
    if any(c in t for t in textos): return True
    for t in textos:
        p = re.escape(t)
        p = re.sub(r'%(\d\\\$)?[sd]', '.+?', p)
        if re.fullmatch(p, c): return True
    return False
for d in sys.argv[1:]:
    for i, linea in enumerate(open(d), 1):
        for c in re.findall(r'«([^»]+)»|"([^"]{2,60})"', linea):
            c = (c[0] or c[1]).strip()
            if '`' in linea and c.startswith('adb'): continue
            if not casa(c.rstrip('.')) and not casa(c): print('%s:%d: %s' % (d, i, c))
