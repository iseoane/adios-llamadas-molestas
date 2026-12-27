# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: hoja.sh <csv>: lo abre LibreOffice sin ventana en español, separado por «;», y dice qué quedó en las celdas.
set -eu; d=$(mktemp -d); LC_ALL=es_ES.UTF-8 timeout 100 soffice -env:UserInstallation=file://$d/perfil --headless --infilter='CSV:59,34,76,1' --convert-to xlsx --outdir $d "$1" >/dev/null 2>&1
soffice --version | cut -d' ' -f1,2; f=$(ls $d/*.xlsx); python3 -I - "$f" <<'P'
import sys,zipfile,re,xml.etree.ElementTree as E
z=zipfile.ZipFile(sys.argv[1]); n={'m':'http://schemas.openxmlformats.org/spreadsheetml/2006/main'}
s=[''.join(t.text or '' for t in x.iter('{%s}t'%n['m'])) for x in E.fromstring(z.read('xl/sharedStrings.xml'))]
filas=[[(re.sub(r'\d','',c.get('r')), s[int(c.find('m:v',n).text)] if c.get('t')=='s' else c.find('m:v',n).text) for c in f if c.find('m:v',n) is not None] for f in E.fromstring(z.read('xl/worksheets/sheet1.xml')).iter('{%s}row'%n['m'])]
print('filas',len(filas),'· última columna',max(c for f in filas for c,_ in f)); print(' | '.join(v for _,v in filas[0]))
for p in ('400 ','912 ','33123','Oculto'):
    print(' | '.join('%s=%s'%c for c in next((f for f in filas if any(p in v for _,v in f)),[('','no hay '+p)])))
P
rm -rf $d
