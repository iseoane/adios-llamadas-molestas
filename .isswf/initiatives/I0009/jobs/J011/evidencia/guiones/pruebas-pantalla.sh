#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Uso: pruebas-pantalla.sh <carpeta-apk> [opciones de am instrument]
ADB=$HOME/Android/Sdk/platform-tools/adb
P=io.github.iseoane.adiosllamadas
D=$1; shift
timeout 120 $ADB install -r -t $D/androidApp-debug.apk >/dev/null || exit 1
timeout 120 $ADB install -r -t $D/androidApp-debug-androidTest.apk >/dev/null || exit 1
timeout 30 $ADB shell pm clear $P >/dev/null
timeout 30 $ADB shell cmd role add-role-holder android.app.role.CALL_SCREENING $P
for x in READ_CONTACTS READ_PHONE_STATE POST_NOTIFICATIONS; do timeout 30 $ADB shell pm grant $P android.permission.$x 2>/dev/null; done
timeout 1700 $ADB shell am instrument -w -r "$@" $P.test/androidx.test.runner.AndroidJUnitRunner
