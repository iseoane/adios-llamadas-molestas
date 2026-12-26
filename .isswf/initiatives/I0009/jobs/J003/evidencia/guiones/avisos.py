# SPDX-License-Identifier: GPL-3.0-or-later
import sys, re
bloques = re.split(r'\n(?=\s*NotificationRecord\()', sys.stdin.read())
vistos = 0
for b in bloques:
    if 'pkg=io.github.iseoane.adiosllamadas' not in b.split('\n')[0]: continue
    titulo = re.search(r'android\.title=\w+ \((.*)\)', b)
    texto = re.search(r'android\.text=\w+ \((.*)\)', b)
    plazo = re.search(r'timeout=(\S+)', b)
    canal = re.search(r'channel=(\S+)', b)
    vistos += 1
    print(' *', titulo and titulo[1], '|', texto and texto[1].replace('\u00a0', ' '), '|', plazo and plazo[1], canal and canal[1])
if not vistos: print(' (ninguno)')
