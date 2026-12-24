# Icono

<img src="icono-redondeado-512.png" width="160" alt="Icono de Adiós Llamadas Molestas: un auricular azul y una mano amarilla que dice adiós">

Un auricular azul (el color de la app) y una mano que saluda: el «adiós» del nombre. Fondo claro, del blanco a un azul muy suave.

## Origen y licencia

El auricular y la mano son los emojis 3D de [Fluent Emoji](https://github.com/microsoft/fluentui-emoji), de Microsoft, con **licencia MIT** (compatible con la GPLv3). El auricular original es rojo; el azul se obtiene cambiándole el color con `generar_icono.py`, que conserva las luces y las sombras.

La licencia MIT obliga a conservar el aviso de copyright: está en `fuente/LICENSE-fluent-emoji.txt` y debe seguir en el repositorio, y la pantalla «Acerca de» de la app debe citarlo junto a las demás licencias.

## Qué hay aquí

| Fichero | Para qué |
|---|---|
| `android/res/mipmap-anydpi-v26/ic_launcher.xml` y `ic_launcher_round.xml` | Icono adaptativo: fondo, dibujo y capa de un solo color |
| `android/res/mipmap-*/ic_launcher_foreground.png` | Capa del dibujo, de 108 dp, en las cinco densidades |
| `android/res/drawable/ic_launcher_background.xml` | Capa del fondo: degradado vectorial |
| `android/res/drawable/ic_launcher_monochrome.xml` | Capa de un solo color para los iconos temáticos (Android 13+): auricular macizo y mano de línea |
| `android/res/drawable/ic_notificacion.xml` | Icono pequeño de las notificaciones (24 dp, blanco; Android lo tiñe) |
| `play-store-512.png` | Icono de la ficha de Google Play (cuadrado: la tienda redondea las esquinas) |
| `icono-redondeado-512.png` | Para el README y la web |
| `vista-previa-mascaras.png` | Cómo queda con las máscaras redonda, squircle y cuadrada de los fabricantes |
| `fuente/` | Emojis originales y su licencia |
| `generar_icono.py` | Regenera todo lo anterior (necesita Pillow y NumPy; es una herramienta, no una dependencia de la app) |

## Cómo se usa en la app

1. Copia el contenido de `android/res/` en `androidApp/src/main/res/`. Como `minSdk` es 29, basta con el icono adaptativo: no hacen falta los PNG del formato antiguo.
2. En `AndroidManifest.xml`:
   ```xml
   <application
       android:icon="@mipmap/ic_launcher"
       android:roundIcon="@mipmap/ic_launcher_round"
       ... >
   ```
3. En todas las notificaciones: `.setSmallIcon(R.drawable.ic_notificacion)`.

## Cambiarlo

Las posiciones, los colores y el tono del auricular están al principio de `generar_icono.py`. Después de cambiarlos:

```bash
python3 recursos/icono/generar_icono.py
```

El dibujo se coloca solo dentro de la zona segura del icono adaptativo (un círculo de 66 dp en un lienzo de 108 dp), para que ningún fabricante lo recorte.
