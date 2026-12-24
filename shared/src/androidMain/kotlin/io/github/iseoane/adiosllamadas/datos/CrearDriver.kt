// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Driver de la base del móvil, que se crea o se migra al usarla por primera vez. */
fun crearDriver(contexto: Context): SqlDriver {
    val aplicacion = contexto.applicationContext
    return AndroidSqliteDriver(BaseDatos.Schema, aplicacion, NOMBRE_BASE_DATOS)
}
