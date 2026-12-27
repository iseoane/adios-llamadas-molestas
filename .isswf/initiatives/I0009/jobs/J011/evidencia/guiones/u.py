# SPDX-License-Identifier: GPL-3.0-or-later
import os, re, subprocess, sys, time
import xml.etree.ElementTree as E

ADB = os.path.expanduser('~/Android/Sdk/platform-tools/adb')
P = 'io.github.iseoane.adiosllamadas'

def sh(*a, t=30):
    return subprocess.run([ADB, 'shell', *a], capture_output=True, text=True, timeout=t).stdout.strip()

def nodos():
    for _ in range(6):
        sh('rm', '-f', '/sdcard/u.xml')
        sh('uiautomator', 'dump', '/sdcard/u.xml', t=60)
        x = subprocess.run([ADB, 'exec-out', 'cat', '/sdcard/u.xml'], capture_output=True, timeout=30).stdout
        if b'</hierarchy>' in x:
            return list(E.fromstring(x).iter('node'))
        time.sleep(1)
    raise SystemExit('FALLO-DUMP')

def textos():
    return [(n.get('text') or n.get('content-desc')).replace('\xa0', ' ') for n in nodos() if n.get('text') or n.get('content-desc')]

def pulsar(patron, vueltas=5):
    for i in range(vueltas):
        for n in nodos():
            v = (n.get('text') or n.get('content-desc') or '').replace('\xa0', ' ')
            if re.fullmatch(patron, v, re.I):
                a, b, c, d = map(int, re.findall(r'\d+', n.get('bounds')))
                if d > b + 20:
                    sh('input', 'tap', str((a + c) // 2), str((b + d) // 2))
                    time.sleep(1)
                    return v
        sh('input', 'swipe', '540', '1400', '540', '700', '500')
        time.sleep(1)
    raise SystemExit('NO ENCONTRADO %s en %s' % (patron, textos()))

def foto(ruta):
    png = subprocess.run([ADB, 'exec-out', 'screencap', '-p'], capture_output=True, timeout=30).stdout
    subprocess.run(['magick', 'png:-', '-resize', '360x', ruta], input=png, check=True, timeout=60)

def abrir():
    sh('am', 'start', '-W', '-n', P + '/.ActividadPrincipal', t=60)
    time.sleep(3)

if __name__ == '__main__':
    if sys.argv[1] == 'textos':
        print(textos())
    elif sys.argv[1] == 'pulsar':
        print(pulsar(sys.argv[2]))
