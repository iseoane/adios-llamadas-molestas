# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: recorrido.py <fase> <api>. Recorre la app a 360 x 640 dp, saca las capturas y anota lo que ve.
# Fases: bienvenida, datos, pantallas, difíciles, aviso, espera.
import os, re, subprocess, sys, time, glob
from u import *

FASE, API = sys.argv[1], sys.argv[2]
C = os.path.expanduser('~/.cache/i0009-j011')
D = '%s/capturas/a%s' % (C, API); os.makedirs(D, exist_ok=True)
DB = '/data/data/%s/databases/adios-llamadas.db' % P
ASPECTOS = (('claro', 'no', '1.0'), ('oscuro', 'yes', '1.0'), ('claro-200', 'no', '2.0'), ('oscuro-200', 'yes', '2.0'))
SOLO = os.environ.get('SOLO', 'claro oscuro claro-200 oscuro-200').split()

def adb(*a, t=60):
    return subprocess.run([ADB, *a], capture_output=True, text=True, timeout=t).stdout.strip()

def sql(q):
    r = subprocess.run([ADB, 'shell', 'sqlite3 %s "%s"' % (DB, q)], capture_output=True, text=True, timeout=60)
    if r.stderr: print('SQL', r.stderr.strip())
    return r.stdout.strip()

def permisos(x=('READ_CONTACTS', 'READ_PHONE_STATE', 'POST_NOTIFICATIONS')):
    for p in x: sh('pm', 'grant', P, 'android.permission.' + p)

def rol(): sh('cmd', 'role', 'add-role-holder', 'android.app.role.CALL_SCREENING', P)
def sin_rol(): sh('cmd', 'role', 'remove-role-holder', 'android.app.role.CALL_SCREENING', P)

def pantalla():
    sh('wm', 'size', '1080x1920'); sh('wm', 'density', '480'); time.sleep(2)

def aspecto(noche, letra):
    sh('cmd', 'uimode', 'night', noche); sh('settings', 'put', 'system', 'font_scale', letra); time.sleep(2)

def inicio(extra=()):
    sh('am', 'start', '-W', '-f', '0x10008000', '-n', P + '/.ActividadPrincipal', *extra); time.sleep(0.8)

def ficha(i):
    inicio(('-d', 'adiosllamadas://llamada/%s' % i, '--el', 'id_llamada', str(i)))

pequenos, sin_nombre, vistos = [], [], [0]

def revisa(ns, donde):
    """Lo pulsable que se ve entero tiene nombre y mide 56 dp o más (168 px a 480 ppp)."""
    for n in ns:
        if n.get('clickable') != 'true' or n.get('package') != P: continue
        a, b, c, d = map(int, re.findall(r'\d+', n.get('bounds')))
        if b <= 130 or d >= 1770: continue
        vistos[0] += 1
        nombre = ' '.join((m.get('text') or m.get('content-desc') or '') for m in n.iter('node')).strip()
        if not nombre: sin_nombre.append((donde, n.get('bounds')))
        if (d - b) < 167 or (c - a) < 167: pequenos.append((donde, nombre, c - a, d - b))

def lee(ns):
    return [(n.get('text') or n.get('content-desc')).replace('\xa0', ' ') for n in ns if n.get('text') or n.get('content-desc')]

def recorre(nombre, paginas=8, di=False):
    """Una foto por pantalla, hasta el final; guarda lo leído."""
    antes, todo = None, []
    for i in range(paginas):
        ns = nodos(); v = lee(ns)
        if v == antes: break
        antes = v; revisa(ns, nombre)
        todo += [t for t in v if t not in todo]
        foto('%s/%s%s.png' % (D, nombre, '-%d' % (i + 1) if i else ''))
        if i + 1 < paginas:
            sh("input", "swipe", "540", "1500", "540", "600", "900"); time.sleep(0.8)
    with open('%s/%s.txt' % (D, nombre), 'w') as f: f.write('\n'.join(todo))
    print(nombre, len(glob.glob('%s/%s.png' % (D, nombre)) + glob.glob('%s/%s-[0-9].png' % (D, nombre))), '|', ' / '.join(todo)[:600 if di else 140], flush=True)
    return todo

def llama(n, contesta=0, espera=3):
    adb('emu', 'gsm', 'call', n); time.sleep(espera)
    if contesta:
        adb('emu', 'gsm', 'accept', n); time.sleep(contesta)
    adb('emu', 'gsm', 'cancel', n); time.sleep(2)

def ident(numero, orden=''):
    return sql("select id from evento_llamada where %s order by id %s limit 1" % (numero, orden))

def nac(n): return ident("numero_nacional='%s'" % n)

def bienvenida():
    for modo, noche, letra in ASPECTOS:
        if modo not in SOLO: continue
        aspecto(noche, letra)
        sh('pm', 'clear', P); sin_rol(); time.sleep(2); abrir(); recorre('bienvenida1-' + modo, 3)
        rol(); sh('pm', 'revoke', P, 'android.permission.POST_NOTIFICATIONS'); sh('am', 'force-stop', P); abrir()
        for paso in range(2, 6):
            v = textos()
            if 'Paso %d de 5' % paso not in v:
                continue
            recorre('bienvenida%d-%s' % (paso, modo), 3)
            inicio_ = 'Ahora no' if paso < 5 else 'Empezar'
            pulsar(inicio_, 8); time.sleep(1)
        recorre('ayuda-bienvenida-' + modo)
        pulsar('Ahora no', 10); time.sleep(1)
        recorre('portada-vacia-' + modo, 3)
    aspecto('no', '1.0')

def datos():
    """Datos difíciles: historial largo, internacional, oculto, repetidas y muchos silenciados."""
    sh('pm', 'clear', P); rol(); permisos()
    sh('settings', 'put', 'global', 'auto_time', '0'); sh('date', '122810002026.00')
    llama('400999999')  # calentamiento
    sh('pm', 'clear', P); rol(); permisos()
    for n in ('400123456', '400000000', '687654321', '612345678'): llama(n)
    llama('600000000', contesta=8)
    llama('+33123456789', contesta=8)
    for _ in range(3): llama('600000001')
    llama('912345678')
    abrir(); v = textos()
    if 'Empezar' in v: pulsar('Empezar', 8)
    if 'Evitar que el móvil pare la app' in textos(): pulsar('Ahora no', 10)
    sh('input', 'keyevent', 'HOME'); sh('am', 'kill', P)
    ahora = int(sh('date', '+%s')) * 1000
    sql("insert into evento_llamada(numero_original,numero_nacional,tipo_numero,direccion,instante_ms,resultado,modo_aplicado,puntuacion,categoria,motivos) values(null,null,'OCULTO','ENTRANTE',%d,'PERDIDA','NINGUNO',0,'NINGUNA','[]')" % (ahora - 1000))
    sql("with recursive n(i) as (select 1 union all select i+1 from n where i<600) insert into evento_llamada(numero_original,numero_nacional,tipo_numero,direccion,instante_ms,resultado,modo_aplicado,puntuacion,categoria,motivos) select ''||(610000000+i), ''||(610000000+i), 'MOVIL', 'ENTRANTE', %d-86400000-i*3600000, 'PERDIDA', 'NINGUNO', 0, 'NINGUNA', '[]' from n" % ahora)
    for i in range(1, 15):
        sql("insert or replace into numero_silenciado values('%d','MANUAL',null,%d,1)" % (620000000 + i, ahora - i * 1000))
    sql("insert or replace into numero_silenciado values('600000001','MANUAL',null,%d,1)" % ahora)
    sh('rm', '-f', '/data/data/%s/files/numeros_silenciados' % P)
    print('filas', sql('select count(*) from evento_llamada'), 'silenciados', sql('select count(*) from numero_silenciado where activo=1'))
    print(sql("select id,numero_original,tipo_numero,resultado,nivel_aviso,puntuacion,duracion_ms from evento_llamada order by id limit 12"))

def reinicia_respuestas():
    sh('input', 'keyevent', 'HOME')
    sql("delete from numero_silenciado where numero_nacional in ('600000000','687654321'); delete from etiqueta_usuario; update evento_llamada set resultado_saliente=null")
    sql("delete from ajustes where clave='modo_400'")
    sh('rm', '-f', '/data/data/%s/files/numeros_silenciados' % P, '/data/data/%s/files/modo_400' % P)
    sh('am', 'kill', P)

def abre_apartado(nombre):
    inicio(); pulsar('Ajustes', 8); pulsar(nombre, 12); time.sleep(1)

def pantallas():
    sql("update evento_llamada set resultado='CONTESTADA', duracion_ms=9000 where numero_nacional='687654321'")
    for modo, noche, letra in ASPECTOS:
        if modo not in SOLO: continue
        aspecto(noche, letra); reinicia_respuestas()
        inicio(); recorre('portada-' + modo, 3)
        ficha(nac('600000000')); recorre('detalle-quien-era-' + modo, 3, True)
        pulsar('Publicidad', 8); time.sleep(1); recorre('detalle-publicidad-' + modo, 3, True)
        ficha(nac('687654321')); pulsar('Estafa', 8); time.sleep(1); recorre('detalle-estafa-' + modo, 3, True)
        ficha(nac('400123456')); recorre('detalle-400-' + modo, 3, True)
        pulsar('Por qué es publicidad', 8); pulsar('Más opciones', 8); recorre('detalle-400-abierto-' + modo, 4)
        ficha(nac('612345678')); pulsar('Por qué es muy sospechosa', 8); pulsar('Más opciones', 8); recorre('detalle-sospechosa-' + modo, 5, True)
        ficha(nac('612345678')); pulsar('Más opciones', 8); pulsar('Le devolví la llamada', 8); recorre('devolucion-' + modo, 4)
        pulsar('No dio tono o se cortó', 8); time.sleep(1); recorre('devolucion-dicha-' + modo, 3, True)
        ficha(nac('600000001')); pulsar('Más opciones', 8); recorre('detalle-repetido-silenciado-' + modo, 4, True)
        ficha(ident("tipo_numero='INTERNACIONAL'")); recorre('detalle-internacional-' + modo, 3, True)
        ficha(ident("tipo_numero='OCULTO'")); recorre('detalle-oculto-' + modo, 3, True)
        inicio(); pulsar('Ajustes', 8); recorre('ajustes-' + modo, 4, True)
        for titulo, nombre in (('Publicidad', 'publicidad'), ('Desconocidos', 'desconocidos'), ('Silenciados', 'silenciados'), (r'¿No te avisa\?', 'no-te-avisa'), ('Más', 'mas')):
            abre_apartado(titulo); recorre('%s-%s' % (nombre, modo), 8)
        abre_apartado(r'¿No te avisa\?'); pulsar('Evitar que el móvil pare la app', 10); recorre('ayuda-ajustes-' + modo, 6)
        abre_apartado('Más'); pulsar('Guardar o compartir mis llamadas', 10); recorre('exportar-' + modo, 5)
        abre_apartado('Más'); pulsar('Acerca de la app', 10); recorre('acerca-' + modo, 2)
    aspecto('no', '1.0')

def dificiles():
    """Sin permisos, y fallos al guardar."""
    for modo, noche, letra in ASPECTOS:
        if modo not in SOLO: continue
        aspecto(noche, letra); reinicia_respuestas()
        for p in ('READ_CONTACTS', 'READ_PHONE_STATE'): sh('pm', 'revoke', P, 'android.permission.' + p)
        inicio(); recorre('sin-permisos-portada-' + modo, 1, True)
        pulsar('Toca para revisarlo', 8); recorre('sin-permisos-ajustes-' + modo, 4, True)
        permisos(('READ_CONTACTS', 'READ_PHONE_STATE'))
        sql("create trigger prueba before insert on ajustes begin select raise(abort,'x'); end")
        abre_apartado('Publicidad'); pulsar('Colgarlas', 8); time.sleep(1); recorre('fallo-publicidad-' + modo, 3, True)
        sql('drop trigger prueba')
        sh('input', 'keyevent', 'HOME'); sh('am', 'kill', P)
        sh('rm -f /data/data/%s/files/numeros_silenciados; mkdir /data/data/%s/files/numeros_silenciados; touch /data/data/%s/files/numeros_silenciados/x' % (P, P, P))
        abre_apartado('Silenciados'); pulsar('Dejar de silenciar el 600 000 001', 8); time.sleep(1); recorre('fallo-silenciados-' + modo, 1, True)
        sh('rm -rf /data/data/%s/files/numeros_silenciados' % P)
        abre_apartado('Silenciados'); pulsar('Dejar de silenciar el 600 000 001', 8); time.sleep(1); recorre('dejado-silenciados-' + modo, 1, True)
        sql("update numero_silenciado set activo=1 where numero_nacional='600000001'")
    aspecto('no', '1.0')

def avisos():
    r = sh('dumpsys', 'notification', '--noredact')
    return subprocess.run(['python3', '-I', C + '/guiones/avisos.py'], input=r, capture_output=True, text=True, timeout=30).stdout

def caidas():
    return [l for l in adb('logcat', '-d', '-s', 'AndroidRuntime:E').splitlines() if 'FATAL' in l or P in l]

def aviso():
    """Con cada apartado abierto: tocar un aviso de llamada y quitar el rol."""
    adb('logcat', '-c')
    for i, (titulo, propio) in enumerate((('Publicidad', '¿Qué hago con la publicidad?'), ('Desconocidos', 'Avisarme si llaman'), ('Silenciados', 'Silenciados'))):
        numero = '40000010%d' % i
        abre_apartado(titulo); assert propio in textos(), textos()
        llama(numero)
        sh('cmd', 'statusbar', 'expand-notifications'); time.sleep(2)
        con_espacios = '%s %s %s' % (numero[:3], numero[3:6], numero[6:])
        esta = lambda: [n for n in nodos() if con_espacios in (n.get('text') or '').replace('\xa0', ' ')]
        if not esta():
            for n in nodos():
                if n.get('content-desc') == 'Expand':
                    a, b, c, d = map(int, re.findall(r'\d+', n.get('bounds'))); sh('input', 'tap', str((a + c) // 2), str((b + d) // 2)); time.sleep(2); break
        ns = esta(); print('aviso en la sombra:', len(ns))
        a, b, c, d = map(int, re.findall(r'\d+', ns[0].get('bounds')))
        sh('input', 'tap', str((a + c) // 2), str((b + d) // 2)); time.sleep(4)
        v = textos()
        print(titulo, '-> tocar aviso:', 'BIEN' if con_espacios in v and 'Volver' in v else 'MAL', v[:4])
        sh('input', 'keyevent', '4'); time.sleep(2); v = textos()
        print(titulo, '-> «Atrás» tras el aviso:', 'BIEN' if 'Mis llamadas' in v else 'MAL', v[:2])
        abre_apartado(titulo); sin_rol(); time.sleep(4)
        v = textos(); print(titulo, '-> sin rol, sin tocar nada:', v[:3])
        inicio_ = sh('am', 'start', '-n', P + '/.ActividadPrincipal'); time.sleep(2)
        v = textos(); print(titulo, '-> sin rol, al volver:', 'BIEN' if 'Activar' in v else 'MAL', v[:3])
        rol(); time.sleep(3); v = textos(); print(titulo, '-> con el rol otra vez:', v[:3])
        abre_apartado(titulo); sh('input', 'keyevent', 'HOME'); time.sleep(1); sin_rol(); time.sleep(2)
        sh('am', 'start', '-n', P + '/.ActividadPrincipal'); time.sleep(4)
        v = textos(); print(titulo, '-> rol quitado en segundo plano y volver:', 'BIEN' if 'Activar' in v else 'MAL', v[:3])
        rol(); time.sleep(2)
    print('caídas:', caidas() or 'ninguna')

if __name__ == '__main__':
    pantalla()
    {'bienvenida': bienvenida, 'datos': datos, 'pantallas': pantallas, 'dificiles': dificiles, 'aviso': aviso}[FASE]()
    print('pulsables vistos', vistos[0], 'sin nombre', sin_nombre, 'menores de 56 dp', sorted(set(pequenos)))
