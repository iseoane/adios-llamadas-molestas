// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

/** Textos de los motivos, que la app muestra tal cual. */
object Motivos {
    const val PREFIJO_COMERCIAL = "Prefijo 400: llamada comercial"
    const val SILENCIADO_A_MANO = "Silenciaste este número"

    /** De una llamada silenciada por lo que el usuario respondió. */
    const val SILENCIADO_PUBLICIDAD = "Lo marcaste como publicidad"
    const val SILENCIADO_ESTAFA = "Lo marcaste como posible estafa"

    const val MARCASTE_PUBLICIDAD = "Marcaste este número como publicidad"
    const val MARCASTE_ESTAFA = "Marcaste este número como posible estafa"

    /** El número está en la lista del servidor. No dice cuántas personas. */
    const val VARIAS_PERSONAS = "Varias personas marcaron este número como publicidad o estafa"

    // Los del motor se leen días después, así que hablan respecto a la llamada. Cuentan lo que ha pasado
    // sin decir qué quería quien llamaba: también se muestran de los fijos.
    const val HORA_PARECIDA = "Esta llamada llegó a una hora parecida a la de una llamada 400"
    const val MISMO_TIMBRE = "Antes, este número dejó sonar tu teléfono casi el mismo tiempo que una llamada 400"
    const val EL_400_PARA =
        "Antes de esta llamada te llamó otro número desconocido, y no llegaron más llamadas 400"
    const val HORARIO_LABORAL = "Llamó un día de diario, en horario de trabajo"
    const val INTERVALOS_REGULARES = "Este número te ha llamado varias veces, dejando pasar un tiempo parecido"
    const val DEVOLUCION_SIN_TONO = "Cuando devolviste la llamada a este número, no dio tono o se cortó"
    const val DEVOLUCION_SIN_RESPUESTA = "Cuando devolviste la llamada a este número, nadie contestó"

    // Con letras: junto a «400», otra cifra se lee mal.
    private val DIAS_ANTES =
        listOf(
            "el mismo día, antes de esta llamada",
            "el día antes de esta llamada",
            "dos días antes de esta llamada",
            "tres días antes de esta llamada",
        )

    /** [dias] son los días del calendario entre la llamada 400 y la que se avisa. */
    fun comercialAnterior(dias: Int): String {
        val cuando = DIAS_ANTES.getOrElse(dias) { "varios días antes de esta llamada" }
        return "Recibiste una llamada 400 $cuando"
    }

    fun otrosNumeros(cuantos: Int): String = if (cuantos == 1) {
        "Después de una llamada 400 te llamó también otro número desconocido"
    } else {
        "Después de una llamada 400 te llamaron también otros $cuantos números desconocidos"
    }
}
