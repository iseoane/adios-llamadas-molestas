#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
#
# Compila la sonda, la instala en el emulador conectado y la activa. Uso: construir.sh
# Desactivar: adb shell settings delete secure enabled_accessibility_services
set -euo pipefail
origen=$(cd "$(dirname "$0")" && pwd)
salida=$(mktemp -d)
plataforma=$(ls -d "$ANDROID_HOME"/platforms/android-* | sort -V | tail -1)/android.jar
herramientas=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
javac -source 17 -target 17 -classpath "$plataforma" -d "$salida/clases" "$origen/Sonda.java"
"$herramientas/d8" --min-api 29 --lib "$plataforma" --output "$salida" "$salida"/clases/ejemplo/sonda/*.class
"$herramientas/aapt2" compile --dir "$origen/res" -o "$salida/res.zip"
"$herramientas/aapt2" link -I "$plataforma" --manifest "$origen/AndroidManifest.xml" -o "$salida/sonda.apk" "$salida/res.zip"
(cd "$salida" && zip -q sonda.apk classes.dex)
"$herramientas/zipalign" -f 4 "$salida/sonda.apk" "$salida/alineado.apk"
"$herramientas/apksigner" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android "$salida/alineado.apk"
adb="$ANDROID_HOME/platform-tools/adb"
"$adb" install -r "$salida/alineado.apk"
# Android 17 descarta la activación si llega nada más instalar un paquete nuevo.
sleep 10
"$adb" shell settings put secure enabled_accessibility_services ejemplo.sonda/.Sonda
"$adb" shell settings put secure accessibility_enabled 1
sleep 3
"$adb" shell dumpsys accessibility | grep -q 'label=Sonda' || {
  echo "La sonda no está activa: vuelve a ejecutar este guion." >&2
  exit 1
}
rm -rf "$salida"
