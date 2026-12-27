#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: arrancar.sh <avd> [opciones]. Si el emulador se cierra al arrancar, lo repite: hasta 3 intentos.
AVD=$1; shift; G=$HOME/.cache/i0009-j011; ADB=$HOME/Android/Sdk/platform-tools/adb; mkdir -p $G/tmp
for i in 1 2 3; do
  ANDROID_TMP=$G/tmp setsid nohup $HOME/Android/Sdk/emulator/emulator -avd $AVD -no-window -no-audio -no-boot-anim -no-snapshot -read-only "$@" > $G/$AVD.log 2>&1 < /dev/null &
  p=$!; echo $p > $G/$AVD.pid; fin=$((SECONDS+300))
  while kill -0 $p 2>/dev/null && [ $SECONDS -lt $fin ]; do
    [ "$(timeout 10 $ADB shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && { echo "arrancado $AVD (intento $i)"; exit 0; }
    sleep 2
  done
  echo "intento $i: $AVD no arrancó"; kill $p 2>/dev/null; timeout 30 tail --pid=$p -f /dev/null
done
exit 1
