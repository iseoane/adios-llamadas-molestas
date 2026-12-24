// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.datos

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

/** Base SQLite en memoria con el esquema de la app. */
fun driverEnMemoria(): SqlDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { BaseDatos.Schema.create(it) }

fun <T> SqlDriver.filas(
    sql: String,
    leer: (SqlCursor) -> T,
): List<T> = executeQuery(
    identifier = null,
    sql = sql,
    mapper = { cursor ->
        QueryResult.Value(buildList { while (cursor.next().value) add(leer(cursor)) })
    },
    parameters = 0,
).value
