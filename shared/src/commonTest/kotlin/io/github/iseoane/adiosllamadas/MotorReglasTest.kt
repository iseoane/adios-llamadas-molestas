// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas

import kotlin.test.Test
import kotlin.test.assertEquals

class MotorReglasTest {
    private val contexto = ContextoSinHistorial
    private val motorFase1 = MotorReglas(listOf(ReglaPrefijoComercial))
    private val sinOpinion = ResultadoRegla(0, emptyList(), Categoria.NINGUNA)

    @Test
    fun unNumero400EsComercial() {
        val llamada = LlamadaEntrante("+34400123456", NormalizadorTelefono.normalizar("+34400123456"), 0L)

        assertEquals(
            ResultadoRegla(100, listOf("Prefijo 400: llamada comercial"), Categoria.COMERCIAL),
            motorFase1.evaluar(llamada, contexto),
        )
    }

    @Test
    fun losDemasTiposDeNumeroNoPuntuan() {
        TipoNumero.entries.filterNot { it == TipoNumero.COMERCIAL_400 }.forEach { tipo ->
            assertEquals(sinOpinion, motorFase1.evaluar(llamadaDeTipo(tipo), contexto), "tipo: $tipo")
        }
    }

    @Test
    fun sumaHastaCienYJuntaLosMotivosEnOrdenSinRepetir() {
        val resultado =
            evaluarCon(
                ResultadoRegla(70, listOf("segundo", "primero"), Categoria.NINGUNA),
                null,
                ResultadoRegla(60, listOf("primero", "tercero"), Categoria.NINGUNA),
            )

        assertEquals(100, resultado.puntuacion)
        assertEquals(listOf("segundo", "primero", "tercero"), resultado.motivos)
    }

    @Test
    fun lasPuntuacionesNegativasRestanSinBajarDeCero() {
        val resta = ResultadoRegla(-40, emptyList(), Categoria.NINGUNA)

        assertEquals(20, evaluarCon(ResultadoRegla(60, emptyList(), Categoria.NINGUNA), resta).puntuacion)
        assertEquals(0, evaluarCon(ResultadoRegla(30, emptyList(), Categoria.NINGUNA), resta).puntuacion)
    }

    @Test
    fun ganaLaCategoriaMasGraveSeaCualSeaElOrdenDeLasReglas() {
        val casos =
            listOf(
                Triple(Categoria.NINGUNA, Categoria.SOSPECHOSA, Categoria.SOSPECHOSA),
                Triple(Categoria.NINGUNA, Categoria.COMERCIAL, Categoria.COMERCIAL),
                Triple(Categoria.SOSPECHOSA, Categoria.COMERCIAL, Categoria.COMERCIAL),
                Triple(Categoria.COMERCIAL, Categoria.ESTAFA, Categoria.ESTAFA),
            )
        casos.forEach { (una, otra, esperada) ->
            listOf(listOf(una, otra), listOf(otra, una)).forEach { categorias ->
                val resultados = categorias.map { ResultadoRegla(0, emptyList(), it) }.toTypedArray()

                assertEquals(esperada, evaluarCon(*resultados).categoria, "categorías: $categorias")
            }
        }
    }

    @Test
    fun sinReglasNoHayOpinion() {
        assertEquals(sinOpinion, evaluarCon())
    }

    private fun evaluarCon(vararg resultados: ResultadoRegla?): ResultadoRegla {
        val reglas = resultados.mapIndexed { indice, resultado -> reglaFija("prueba_$indice", resultado) }
        return MotorReglas(reglas).evaluar(llamadaDeTipo(TipoNumero.MOVIL), contexto)
    }

    private fun reglaFija(
        identificador: String,
        resultado: ResultadoRegla?,
    ) = object : Regla {
        override val id = identificador

        override fun evaluar(
            llamada: LlamadaEntrante,
            contexto: ContextoRegla,
        ) = resultado
    }

    private fun llamadaDeTipo(tipo: TipoNumero) = LlamadaEntrante(null, NumeroNormalizado(null, null, tipo), 0L)
}
