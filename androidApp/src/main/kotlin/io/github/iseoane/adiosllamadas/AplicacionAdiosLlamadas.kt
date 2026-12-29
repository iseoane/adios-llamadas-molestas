// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import android.app.Application
import android.util.Log
import androidx.work.Configuration

class AplicacionAdiosLlamadas :
    Application(),
    Configuration.Provider {
    val dependencias by lazy { Dependencias(this) }

    // La pide WorkManager la primera vez que se usa: arrancar el proceso no lo prepara.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setMinimumLoggingLevel(Log.WARN).build()
}
