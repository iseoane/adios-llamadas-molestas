// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import io.github.iseoane.adiosllamadas.NormalizadorTelefono
import io.github.iseoane.adiosllamadas.Senal
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/** Los mismos ejemplos que comprueba el servidor en `backend/pruebas/contrato.test.ts`. */
class CasosContratoTest {
    private val carpeta = File(checkNotNull(System.getProperty("casosContrato")))

    private fun leer(nombre: String) = Json.parseToJsonElement(File(carpeta, nombre).readText())

    private fun JsonElement.texto(campo: String) = jsonObject.getValue(campo).jsonPrimitive.contentOrNull

    @Test
    fun losValoresSonLosMismos() {
        val valores = leer("valores.json").jsonObject.mapValues { (_, lista) ->
            lista.jsonArray.map { it.jsonPrimitive.content }
        }
        val esperados =
            mapOf(
                "resultado" to ResultadoLlamada.entries.map { it.name },
                "conversacion" to ConversacionCompartida.entries.map { it.name },
                "respuesta" to LlamadaCompartida.RESPUESTAS.map { it.name },
                "senales" to LlamadaCompartida.SENALES.map { it.name },
            )

        assertEquals(esperados, valores)
    }

    @Test
    fun losNumerosSeClasificanIgual() {
        val admitidos = setOf(TipoNumero.COMERCIAL_400, TipoNumero.MOVIL, TipoNumero.GEOGRAFICO)
        for (caso in leer("numeros.json").jsonArray) {
            val numero = checkNotNull(caso.texto("numero"))
            val normalizado = NormalizadorTelefono.normalizar(numero)
            // El servidor solo admite el número ya limpio, que es como lo guarda la app.
            val tipo = normalizado.tipo.takeIf { it in admitidos && normalizado.nacional == numero }

            assertEquals(caso.texto("tipo"), tipo?.name, "«$numero»")
        }
    }

    @Test
    fun loQueEscribeLaAppEsLoQueAdmiteElServidor() {
        val casos = leer("llamadas.json").jsonObject.getValue("validas").jsonArray
        for (caso in casos) {
            val esperada = caso.jsonObject.getValue("llamada")
            assertEquals(esperada, leerLlamada(esperada).aJson(), caso.texto("caso"))
        }
    }

    private fun leerLlamada(json: JsonElement) = LlamadaCompartida(
        id = checkNotNull(json.texto("id")),
        numero = checkNotNull(json.texto("numero")),
        hora = checkNotNull(json.texto("hora")),
        orden = checkNotNull(json.texto("orden")).toInt(),
        resultado = ResultadoLlamada.valueOf(checkNotNull(json.texto("resultado"))),
        conversacion = ConversacionCompartida.valueOf(checkNotNull(json.texto("conversacion"))),
        timbreSegundos = json.jsonObject["timbre_s"]?.jsonPrimitive?.content?.toInt(),
        respuesta = json.jsonObject["respuesta"]?.jsonPrimitive?.content?.let(Respuesta::valueOf),
        puntuacion = json.jsonObject["puntuacion"]?.jsonPrimitive?.content?.toInt(),
        senales = json.jsonObject.getValue("senales").jsonArray.map { Senal.valueOf(it.jsonPrimitive.content) }.toSet(),
    )

    @Test
    fun elLoteLlevaSiempreLasDosListas() {
        assertEquals("""{"llamadas":[],"bajas":["abc"]}""", cuerpoDelLote(emptyList(), listOf("abc")).toString())
    }
}
