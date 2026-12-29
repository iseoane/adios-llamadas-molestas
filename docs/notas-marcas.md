# Ayuda según la marca: de dónde sale cada paso

La pantalla «Evitar que el móvil pare la app» enseña los pasos de la marca del móvil (ver «Ayuda según la marca del móvil» en `docs/04-fase2-especificacion.md`). Aquí está la fuente de cada uno.

- **Fecha de consulta de todas las fuentes:** 26/12/2026.
- **Solo vivo se ha probado en un móvil real.** El emulador se identifica como Google, así que de las demás solo se han probado las pantallas de la app, no los menús que nombran.
- **Los menús cambian** con la versión del sistema y con el modelo. La pantalla lo dice: «Si no ves uno igual, busca uno parecido».
- Los textos de los pasos están en `strings.xml` (`ayuda_pasos_…`). La marca se elige en `shared`, en `MarcaMovil.kt`.

## Cómo añadir o cambiar una marca

1. Busca los pasos en la ayuda oficial del fabricante, mejor la de España. Un medio especializado solo sirve para contrastar. Sin fuente oficial, la marca se queda con los pasos generales.
2. Añade la marca y los nombres que declara Android a `MarcaMovil`, con su caso en `MarcaMovilTest`.
3. Añade su lista a `strings.xml` y la línea de `pasosDe`, en `PantallaAyuda.kt`, que el compilador exige.
4. Anota aquí el enlace, la fecha, la versión y los nombres de los menús.

## Samsung

- **Fuentes:**
    - [Cómo optimizar la duración de la batería en un smartphone Galaxy](https://www.samsung.com/es/support/mobile-devices/how-to-optimise-the-battery-life-on-a-galaxy-smartphone/) (Samsung España, actualizada el 27/11/2025).
    - [Optimización del tiempo de uso](https://www.samsung.com/latin/support/galaxy-battery/optimization/) (Samsung Latinoamérica, sin fecha): «Aplicaciones sin autosuspensión», «+» y «Añadir».
    - [Aplicaciones en segundo plano en tu teléfono Galaxy](https://www.samsung.com/co/support/mobile-devices/sleeping-apps-on-your-galaxy-phone/) (Samsung Colombia, actualizada el 02/09/2026): «Cuidado del dispositivo» también sale como «Mantenimiento y batería».
- **Versión:** ninguna de las tres la indica.
- **Menús:** «Ajustes», «Cuidado del dispositivo», «Batería», «Límites de uso en segundo plano», «Aplicaciones que nunca entran en reposo», «Aplicaciones sin autosuspensión».
- El paso 5, para quien no vea esos menús, **no es de Samsung**: sale de la fuente de los pasos generales.
- Estas fuentes no nombran ningún ajuste de inicio automático, así que los pasos tampoco.
- No probado en un móvil real.

## Xiaomi, Redmi y POCO

- **Fuentes:**
    - [Guía de usuario genérica para MIUI 14](https://alsgp0.fds.api.xiaomi.com/gl123/Generic%20User%20Guide%20for%20MIUI%2014/Generic%20User%20Guide%20for%20MIUI%2014%20es.pdf) (Xiaomi, en español, fichero del 06/04/2023), «Activar encendido automático»: pasos 1 y 2.
    - El paso 3, el de la batería, **no es de Xiaomi**: sale de la fuente de los pasos generales, con sus mismos nombres.
- **Versión:** MIUI 14. No se ha encontrado una guía oficial de HyperOS, que es el sistema de los móviles más nuevos.
- **Menús:** «Ajustes», «Aplicaciones», «Permisos», «Inicio automático».
- Las preguntas frecuentes de `mi.com/es` no se pudieron leer (la web rechaza las peticiones automáticas).
- No probado en un móvil real.

## OPPO, realme y OnePlus

Comparten los pasos porque las tres ayudas nombran lo mismo: un apartado de inicio automático dentro de las aplicaciones, que en algunas versiones no está, y la actividad en segundo plano dentro de la batería.

- **Fuentes, todas en inglés:**
    - OPPO: [How to Improve OPPO Phone's Battery Life](https://support.oppo.com/en/self-service/#/articleDetail/?aid=2167255) (sin fecha). ColorOS 14 y 15 o posterior: «Settings > Battery > Power saving settings > App battery management > Allow background activity». Otras versiones: «Settings > Apps > Auto launch».
    - OnePlus: [manual de OxygenOS 14](https://service.oneplus.com/content/dam/support/user-manuals/common/OxygenOS_14.0_User_Manual.pdf): «Settings > Apps > Auto launch» y «Settings > Battery > More settings > App battery management».
    - realme: [How to set app auto launch?](https://www.realme.com/in/support/kw/doc/2082930) (22/12/2025): el inicio automático está en realme UI 4.0 y anteriores, no en 5.0, 6.0 ni 7.0.
    - realme: [How to disable apps from running in the background](https://www.realme.com/global/support/kw/doc/2083586) (sin fecha): en la información de la app, «Battery Usage» y «Allow background activity». El paso 4 sale de aquí.
- **Menús:** la app los da **traducidos al castellano** («Inicio automático», «Ajustes de ahorro de energía», «Más ajustes», «Administración de batería de aplicaciones», «Permitir actividad en segundo plano», «Uso de batería»). No se ha comprobado que el móvil los escriba así.
- No probado en un móvil real.

## Motorola

- **Fuente:** [Ampliación de la duración de la batería](https://help.motorola.com/hc/3656/16/global/es-es/CGd0e521.html) (Motorola España, guía del moto g56 5G, sin fecha), pasos 1 a 3. El paso 4 sale de la fuente de los pasos generales.
- **Versión:** Android 16. La [guía del moto g37 power](https://help.motorola.com/hc/3739/16/global/es-es/CGd0e521.html) añade que la gestión del segundo plano solo está en modelos con más de 4 GB de memoria.
- **Menús:** «Ajustes», «Batería», «Gestionar aplicaciones en segundo plano», «Uso en segundo plano», «Uso inteligente», «Permitir siempre».
- Estas fuentes no nombran ningún ajuste de inicio automático.
- No probado en un móvil real.

## Honor

- **Fuentes:**
    - [Una aplicación en ejecución en segundo plano se reinicia cuando se vuelve a acceder a ella](https://www.honor.com/es/support/content/es-es00406916/) (Honor España, sin fecha): pasos 1 a 4. El 5, para quien no vea esos menús, **no es de Honor**: sale de la fuente de los pasos generales.
    - [Cierre forzoso de las aplicaciones en segundo plano](https://www.honor.com/es/support/content/es-es00428704/) (Honor España, sin fecha): nombra «Gestor / Optimizador» y llama «Iniciar» al apartado de inicio.
- **Versión:** ninguna la indica.
- **Menús:** «Gestor», «Inicio de aplicaciones», «Gestionar automáticamente», «Ejecutar en segundo plano», «Continuar», «Optimización de batería», «Todas las aplicaciones», «No permitir».
- Estas fuentes no nombran ningún «inicio automático». «Inicio de aplicaciones» gestiona, según ellas, si la app se cierra en segundo plano.
- No probado en un móvil real.

## vivo e iQOO

- **Fuentes:**
    - Los pasos 1 a 3, **un móvil real**: vivo X300 Pro con OriginOS 7 (Android 17), en español, el 29/12/2026. La ficha de la app lleva a «Ver todos los permisos», y ahí está «Inicio automático» («Activado en segundo plano»), que viene desactivado. «Uso de la batería», en esa misma ficha, solo enseña el consumo: no hay nada que elegir.
    - El paso 4, para otras versiones: [manual de usuario de vivo en español](https://eu-exstatic-vivofs.vivo.com/8Xa6evfY85lu15Pb/1665478750607/346855d61ac0d10aa628ff7c62d3fe59.pdf) (vivo Europa, consultado el 29/12/2026), «Batería», «Gestión del consumo de energía en segundo plano». En el móvil probado ese menú se llama «Control de energía en segundo plano».
- **Versión:** OriginOS 7. El manual no la indica en ese apartado.
- Android no puede decir si «Inicio automático» está activado: al volver de los ajustes, la ayuda dice que no se puede comprobar.
- En este móvil, el sistema congela a los pocos segundos el proceso de una app sin nada en pantalla, también si está excluida del ahorro de batería de Android. Se vio al pasar en él las pruebas de pantalla (ver `docs/pruebas-manuales.md`).

## Las demás marcas: pasos generales

- **Fuentes (Google, en español, sin fecha):**
    - [Ayuda de Teléfono Pixel](https://support.google.com/pixelphone/answer/7015477?hl=es): la información de la app tiene «Uso de batería de la aplicación» y «Permitir uso en segundo plano».
    - [Ayuda de Google Health](https://support.google.com/googlehealth/answer/14236532?hl=es): «Permitir en segundo plano» y «Sin restricciones».
- **Versión:** Android 14 o posterior según la primera. Android 10 no tiene esos nombres: su información de la app dice «Batería».
- El paso 4, «Si tu móvil tiene un ajuste llamado “Inicio automático”», es condicional: Android no tiene ese ajuste y solo lo añaden algunos fabricantes, como se ve en las fuentes de Xiaomi y OPPO.
- No probado en un móvil real.
