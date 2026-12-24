// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.filtrado

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup

/** Consulta a la agenda del móvil y a la del perfil de trabajo, de las que solo se sabe si un número está. */
class Agenda(
    private val contexto: Context,
) {
    /** Devuelve nulo si no hay permiso o la agenda no responde. Bloquea: va fuera del hilo principal. */
    fun estaEnAgenda(numero: String): Boolean? {
        if (contexto.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return null
        }
        val direccion = Uri.withAppendedPath(PhoneLookup.ENTERPRISE_CONTENT_FILTER_URI, Uri.encode(numero))
        return contexto.contentResolver
            .query(direccion, arrayOf(PhoneLookup._ID), null, null, null)
            ?.use { it.moveToFirst() }
    }
}
