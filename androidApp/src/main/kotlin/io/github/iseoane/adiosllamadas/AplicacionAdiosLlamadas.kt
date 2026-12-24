// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.app.Application

class AplicacionAdiosLlamadas : Application() {
    val dependencias by lazy { Dependencias(this) }
}
