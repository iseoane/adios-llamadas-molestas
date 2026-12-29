// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.llamadas

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import io.github.iseoane.adiosllamadas.Motivos
import io.github.iseoane.adiosllamadas.NivelAviso
import io.github.iseoane.adiosllamadas.TipoNumero
import io.github.iseoane.adiosllamadas.datos.EventoLlamada
import io.github.iseoane.adiosllamadas.datos.Modo400
import io.github.iseoane.adiosllamadas.datos.ModoAplicado
import io.github.iseoane.adiosllamadas.datos.Respuesta
import io.github.iseoane.adiosllamadas.datos.ResultadoLlamada
import io.github.iseoane.adiosllamadas.datos.ResultadoSaliente
import io.github.iseoane.adiosllamadas.historial.Detalle
import io.github.iseoane.adiosllamadas.historial.Pregunta
import io.github.iseoane.adiosllamadas.ui.tema.TemaAdiosLlamadas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private const val POR_QUE_400 =
    "Empieza por 400, el prefijo de las llamadas comerciales: desde el 17 de octubre de 2026 tienen que " +
        "usarlo las grandes empresas y las de servicios como luz, teléfono o bancos."

class PantallaDetalleTest {
    @get:Rule
    val compose = createComposeRule()

    private val cambios = mutableListOf<Pair<String, Boolean>>()
    private val respondidas = mutableListOf<Respuesta>()
    private var avisos = 0
    private val devoluciones = mutableListOf<ResultadoSaliente?>()

    private val acciones =
        AccionesDetalle(
            volver = {},
            cambiarSilencio = { numero, silenciar -> cambios += numero to silenciar },
            responder = { respondidas += it },
            noEraPublicidad = { avisos++ },
            anotarDevolucion = { devoluciones += it },
        )

    private fun mostrar(
        estado: EstadoDetalle,
        fallos: FallosDetalle = FallosDetalle(),
        escalaLetra: Float = 1f,
    ) = compose.setContent {
        DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(escalaLetra)) {
            TemaAdiosLlamadas { PantallaDetalle(estado, fallos, acciones) }
        }
    }

    private fun mostrar(
        llamada: EventoLlamada,
        otras: List<EventoLlamada> = emptyList(),
        silenciado: Boolean = false,
        sinGuardar: Boolean = false,
    ) = mostrar(
        estado(llamada, silenciado).copy(detalle = Detalle(llamada, otras)),
        FallosDetalle(silencio = sinGuardar),
    )

    @Test
    fun explicaElNivelConLosMotivosEnFrasesCompletas() {
        val llamada =
            fijo().let {
                val motivos = listOf(Motivos.HORA_PARECIDA, Motivos.HORARIO_LABORAL)
                it.copy(datos = it.datos.copy(nivel = NivelAviso.AMARILLO, motivos = motivos))
            }
        mostrar(llamada)

        noSale(Motivos.HORA_PARECIDA)
        pulsar("Por qué es sospechosa")
        ver("${Motivos.HORA_PARECIDA}.")
        ver("${Motivos.HORARIO_LABORAL}.")
        compose.onAllNodesWithText("norma", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("permitido", substring = true).assertCountEquals(0)
    }

    @Test
    fun sinMotivosQueAniadirSoloDiceElNivel() {
        val llamada =
            contestada().let {
                val datos =
                    it.datos.copy(
                        nivel = NivelAviso.ROJO,
                        modoAplicado = ModoAplicado.SILENCIAR,
                        motivos = listOf(Motivos.MARCASTE_PUBLICIDAD, Motivos.SILENCIADO_PUBLICIDAD),
                    )
                it.copy(datos = datos)
            }
        mostrar(llamada)

        compose.onNodeWithText("Llamada muy sospechosa").assertExists()
        noSale("Por qué es")
        compose.onAllNodesWithText("Marcaste este número", substring = true).assertCountEquals(0)
    }

    private fun fijo() = contestada().let {
        val datos =
            it.datos.copy(
                numeroOriginal = "912345678",
                numeroNacional = "912345678",
                tipoNumero = TipoNumero.GEOGRAFICO,
            )
        it.copy(datos = datos)
    }

    private fun noSale(texto: String) {
        compose.onAllNodesWithText(texto, substring = true).assertCountEquals(0)
    }

    private fun pulsar(texto: String) {
        compose.onNodeWithText(texto).performScrollTo().assertHeightIsAtLeast(56.dp).performClick()
    }

    private fun abrirMas() = pulsar("Más opciones")

    // El segundo en que no se atiende otra pulsación va con el reloj del sistema, no con el de la prueba.
    private fun esperarPausa() {
        // Cuenta desde que se pinta el cambio.
        compose.waitForIdle()
        SystemClock.sleep(1_100)
    }

    private fun noHayNadaDeSilencio() {
        compose.onNodeWithText("Silenciar este número").assertDoesNotExist()
        compose.onNodeWithText("Silenciado").assertDoesNotExist()
        compose.onNodeWithText("Dejar de silenciar").assertDoesNotExist()
    }

    private fun ver(texto: String) {
        compose.onNodeWithText(texto, substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun unaDePublicidadSilenciadaDiceQueHizoYPorQueSinCuantoSono() {
        val otras =
            listOf(
                publicidad(3, "2026-12-19T17:02:00"),
                publicidad(2, "2026-12-15T10:20:00"),
                publicidad(1, "2026-12-03T09:00:00"),
            )

        mostrar(publicidad(4, "2026-12-20T10:14:00"), otras)

        compose.onNodeWithText("Volver").assertHeightIsAtLeast(56.dp)
        ver("Publicidad")
        ver("400\u00A0123\u00A0456")
        ver("Hoy a las 10:14.")
        ver("Tu móvil no sonó.")
        noSale(POR_QUE_400)
        pulsar("Por qué es publicidad")
        ver(POR_QUE_400)
        abrirMas()
        compose.onNodeWithText("Cuánto sonó").assertDoesNotExist()
        noHayNadaDeSilencio()
        ver("Este número ha llamado 4 veces")
        ver("Ayer, 17:02")
        ver("Martes, 10:20")
        ver("3 de diciembre, 9:00")
    }

    @Test
    fun conLaLetraAl200SeLeeQuienTieneQueUsarUn400() {
        mostrar(estado(publicidad(4, "2026-12-20T10:14:00")), escalaLetra = 2f)

        pulsar("Por qué es publicidad")
        ver(POR_QUE_400)
    }

    @Test
    fun unDesconocidoSinMedidaNoDiceSiHabloNiQueNoContesto() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        ver("612\u00A0345\u00A0678")
        ver("El viernes a la 1:05.")
        noSale("Hablaste")
        noSale("No contestaste.")
        noSale("no estaba en tus contactos")
        abrirMas()
        ver("Este número no estaba en tus contactos. La app dejó sonar la llamada.")
        ver("No disponible")
        ver("No hay más llamadas de este número en la app.")
        compose.onNodeWithText("Por qué es publicidad").assertDoesNotExist()
        noSale("No era publicidad")
    }

    @Test
    fun trasUnaLlamadaContestadaPreguntaQuienEraConLasCuatroOpciones() {
        mostrar(estado(contestada()))

        ver("612\u00A0345\u00A0678")
        ver("Hoy a las 10:41. Hablaste 1 minuto.")
        ver("¿Quién era?")
        noSale("Solo puedes marcar")
        ver("Puedes responder hasta mañana a las 10:41.")
        listOf("Publicidad", "Estafa", "La conozco", "No lo sé").forEach {
            pulsar(it)
            esperarPausa()
        }
        assertEquals(Respuesta.entries, respondidas)
        abrirMas()
        ver("Silenciar este número")
    }

    @Test
    fun unaNoContestadaSoloOfreceAlguienQueConozco() {
        val perdida = desconocida(1, "2026-12-20T10:41:00", resultado = ResultadoLlamada.PERDIDA)

        mostrar(estado(perdida))

        ver("Hoy a las 10:41. No contestaste.")
        ver("Solo puedes marcar publicidad o estafa si contestaste.")
        ver("La conozco")
        noSale("No lo sé")
        compose.onNode(hasText("Estafa") and hasClickAction()).assertDoesNotExist()
        compose.onNode(hasText("Publicidad") and hasClickAction()).assertDoesNotExist()
    }

    @Test
    fun unaMuyCortaOSinMedirNoDiceQueNoContestaste() {
        val corta = contestada()
        var estado by mutableStateOf(estado(corta.copy(datos = corta.datos.copy(duracionMs = 3_000))))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        ver("Hablaste 3 segundos.")
        ver("Solo puedes marcar publicidad o estafa si hablaste un poco más.")
        ver("La conozco")
        noSale("si contestaste")

        estado = estado(corta.copy(datos = corta.datos.copy(duracionMs = null)))

        ver("La app no pudo medir si hablaste")
        ver("La conozco")
        noSale("Hablaste")
    }

    @Test
    fun unaSegundaPulsacionNoSilenciaAlConocidoNiLeCambiaLaRespuesta() {
        var estado by mutableStateOf(estado(contestada()))
        val alResponder =
            AccionesDetalle(
                volver = {},
                cambiarSilencio = { numero, silenciar -> cambios += numero to silenciar },
                responder = {
                    respondidas += it
                    estado = estado(contestada(), respuesta = it)
                },
                noEraPublicidad = {},
                anotarDevolucion = {},
            )
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), alResponder) } }

        abrirMas()
        pulsar("La conozco")
        pulsar("Silenciar este número")
        assertEquals(emptyList<Pair<String, Boolean>>(), cambios)

        esperarPausa()
        pulsar("Cambiar respuesta")
        pulsar("Estafa")
        assertEquals(listOf(Respuesta.CONOCIDO), respondidas)

        esperarPausa()
        pulsar("No lo sé")
        esperarPausa()
        pulsar("Silenciar este número")
        assertEquals(listOf(Respuesta.CONOCIDO, Respuesta.NO_LO_SE), respondidas)
        assertEquals(listOf("612345678" to true), cambios)
    }

    @Test
    fun conElNumeroSilenciadoNoPrometePreguntarNiDejarDeAvisar() {
        val tarde = instante("2026-12-21T10:42:00")
        var estado by mutableStateOf(estado(contestada(), silenciado = true, respuesta = Respuesta.NO_LO_SE))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        ver("De acuerdo")
        ver("Está silenciado: tu móvil no sonará cuando llame.")
        noSale("preguntar")

        estado = estado(contestada(), silenciado = true, respuesta = Respuesta.CONOCIDO)
        ver("Entendido")
        noSale("No te avisaremos")

        estado = estado(contestada(), silenciado = true, ahora = tarde)
        ver("El número está silenciado: tu móvil no sonará cuando llame.")
        noSale("preguntar")
    }

    @Test
    fun publicidadDesdeUnMovilSilenciadoLoDiceYQueNoEstaPermitido() {
        mostrar(estado(contestada(), silenciado = true, respuesta = Respuesta.PUBLICIDAD))

        ver("Gracias")
        ver("Ya no sonará cuando llame.")
        ver("Las empresas no pueden llamar con publicidad desde un móvil")
        ver("si quieres denunciarlo")
        ver("Dejar de silenciar")
        noSale("¿Quién era?")
    }

    @Test
    fun publicidadDesdeUnFijoNoDiceNadaDeLaNorma() {
        mostrar(estado(fijo(), silenciado = true, respuesta = Respuesta.PUBLICIDAD))

        ver("Ya no sonará cuando llame.")
        ver("Dejar de silenciar")
        noSale("permitido")
        noSale("no pueden")
        noSale("denunciar")
    }

    @Test
    fun publicidadDesdeUnExtranjeroNoPrometeSilencioNiCitaLaNorma() {
        val llamada = contestada()
        val datos =
            llamada.datos.copy(
                numeroOriginal = "+10000000000",
                numeroNacional = null,
                tipoNumero = TipoNumero.INTERNACIONAL,
            )

        mostrar(estado(llamada.copy(datos = datos), respuesta = Respuesta.PUBLICIDAD))

        ver("Gracias")
        noSale("Ya no sonará")
        abrirMas()
        noSale("Silencia")
        noSale("permitido")
    }

    @Test
    fun siElNumeroNoHaQuedadoSilenciadoNoLoPromete() {
        mostrar(estado(contestada(), silenciado = false, respuesta = Respuesta.ESTAFA))

        ver("Gracias")
        noSale("Ya no sonará")
        ver("No des ninguna información y cuelga")
        ver("llama gratis al 017")
        abrirMas()
        ver("Silenciar este número")
    }

    @Test
    fun conocidoYNoLoSeTienenSuConfirmacion() {
        var estado by mutableStateOf(estado(contestada(), respuesta = Respuesta.CONOCIDO))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        ver("Entendido")
        ver("No te avisaremos de este número. Puedes guardarlo en tus contactos.")

        estado = estado(contestada(), respuesta = Respuesta.NO_LO_SE)

        ver("De acuerdo")
        ver("Si vuelve a llamar, te lo volveremos a preguntar.")
    }

    @Test
    fun cambiarRespuestaVuelveAOfrecerLasOpcionesTambienTrasRecrearLaPantalla() {
        val recreacion = StateRestorationTester(compose)
        val estado = estado(contestada(), respuesta = Respuesta.PUBLICIDAD)
        recreacion.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        pulsar("Cambiar respuesta")
        ver("¿Quién era?")
        recreacion.emulateSavedInstanceStateRestore()

        ver("¿Quién era?")
        esperarPausa()
        pulsar("No lo sé")
        assertEquals(listOf(Respuesta.NO_LO_SE), respondidas)
    }

    @Test
    fun pasadoElPlazoDiceQueYaNoSePuedeResponder() {
        mostrar(estado(contestada(), ahora = instante("2026-12-21T10:42:00")))

        ver("Ya no se puede responder")
        ver("Solo se puede decir quién era durante el día siguiente a la llamada.")
        noSale("¿Quién era?")
        noSale("La conozco")
        abrirMas()
        ver("Silenciar este número")
    }

    @Test
    fun pasadoElPlazoLaRespuestaSigueALaVistaSinPoderCambiarla() {
        val tarde = instante("2026-12-21T10:42:00")

        mostrar(estado(contestada(), respuesta = Respuesta.CONOCIDO, ahora = tarde))

        ver("Entendido")
        noSale("Cambiar respuesta")
    }

    @Test
    fun siLaRespuestaNoSeGuardaLoDice() {
        var fallos by mutableStateOf(FallosDetalle(respuesta = FalloRespuesta.NO_SE_PUDO_GUARDAR))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado(contestada()), fallos, acciones) } }

        ver("No se ha podido guardar el cambio.")

        fallos = FallosDetalle(respuesta = FalloRespuesta.FUERA_DE_PLAZO)

        ver("Se ha acabado el plazo y tu respuesta no se ha guardado.")
    }

    @Test
    fun laConfirmacionSeAnuncia() {
        mostrar(estado(contestada(), respuesta = Respuesta.CONOCIDO))

        val anunciado = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        compose.onNode(anunciado and hasAnyDescendant(hasText("Entendido", substring = true))).assertExists()
    }

    @Test
    fun elSilencioDeUnNumeroMarcadoDicePorQue() {
        val llamada = desconocida(1, "2026-12-20T10:41:00", resultado = ResultadoLlamada.SILENCIADA)
        val datos =
            llamada.datos.copy(modoAplicado = ModoAplicado.SILENCIAR, motivos = listOf(Motivos.SILENCIADO_ESTAFA))

        mostrar(estado(llamada.copy(datos = datos), silenciado = true))

        ver("Lo marcaste como posible estafa: tu móvil no sonó.")
        noSale("Silenciaste este número")
    }

    private fun silenciadaAMano(duracionMs: Long?) = estado(
        contestada().let {
            val resultado = if (duracionMs == null) ResultadoLlamada.SILENCIADA else ResultadoLlamada.CONTESTADA
            val datos =
                it.datos.copy(
                    resultado = resultado,
                    modoAplicado = ModoAplicado.SILENCIAR,
                    motivos = listOf(Motivos.SILENCIADO_A_MANO),
                    duracionMs = duracionMs,
                    timbreMs = 20_000,
                )
            it.copy(datos = datos)
        },
        silenciado = true,
    )

    @Test
    fun unaSilenciadaQueSeCogioDiceCuantoSeHablo() {
        mostrar(silenciadaAMano(duracionMs = 61_000))

        ver("Hoy a las 10:41. Hablaste 1 minuto.")
        ver("Silenciaste este número: tu móvil no sonó.")
    }

    @Test
    fun unaSilenciadaSinCogerNoDiceQueNoSePudoMedir() {
        mostrar(silenciadaAMano(duracionMs = null))

        ver("Hoy a las 10:41.")
        ver("Solo puedes marcar publicidad o estafa si contestaste.")
        noSale("no pudo medir")
        noSale("No contestaste.")
    }

    @Test
    fun un400PermiteAvisarDeQueNoEraPublicidad() {
        mostrar(estado(publicidad(4, "2026-12-20T10:14:00")))

        noSale("¿Quién era?")
        noSale("Ya no se puede responder")
        pulsar("No era publicidad")
        assertEquals(1, avisos)
    }

    @Test
    fun trasAvisarElTextoDependeDeLoQueSeHaceConLos400() {
        val avisado = estado(publicidad(4, "2026-12-20T10:14:00")).copy(pregunta = Pregunta.Publicidad(avisado = true))

        fun de(modo: Modo400) = avisado.copy(modo400 = modo)
        var estado by mutableStateOf(de(Modo400.SILENCIAR))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        ver("Gracias")
        ver("No volveremos a silenciar este número.")
        noSale("No era publicidad")

        estado = de(Modo400.RECHAZAR)
        ver("No volveremos a colgar las llamadas de este número.")

        estado = de(Modo400.AVISAR)
        ver("No volveremos a avisarte de publicidad de este número.")
    }

    @Test
    fun unDesconocidoSinSilenciarSePuedeSilenciar() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"))

        noSale("Silenciar este número")
        abrirMas()
        pulsar("Silenciar este número")
        compose.onNodeWithText("Dejar de silenciar").assertDoesNotExist()
        compose.onNodeWithText("No se ha podido guardar el cambio.").assertDoesNotExist()
        assertEquals(listOf("612345678" to true), cambios)
    }

    @Test
    fun unDesconocidoSilenciadoLoDiceYSePuedeDejarDeSilenciar() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"), silenciado = true)

        // Se ve sin abrir «Más opciones».
        ver("Silenciado")
        pulsar("Dejar de silenciar")
        abrirMas()
        compose.onNodeWithText("Silenciar este número").assertDoesNotExist()
        assertEquals(listOf("612345678" to false), cambios)
    }

    @Test
    fun elCambioDeSilencioSeAnuncia() {
        val llamada = desconocida(1, "2026-12-18T01:05:00")
        var estado by mutableStateOf(estado(llamada))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }
        val anunciado = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)

        abrirMas()
        pulsar("Silenciar este número")
        estado = estado(llamada, silenciado = true)

        compose.onNode(anunciado and hasAnyDescendant(hasText("Silenciado"))).assertExists()
        esperarPausa()
        pulsar("Dejar de silenciar")
        estado = estado(llamada)

        // Queda en el mismo sitio, sin volver a «Más opciones».
        compose.onNode(anunciado and hasAnyDescendant(hasText("Silenciar este número"))).assertExists()
    }

    @Test
    fun siElCambioNoSePuedeGuardarLoDice() {
        mostrar(desconocida(1, "2026-12-18T01:05:00"), sinGuardar = true)

        abrirMas()
        ver("No se ha podido guardar el cambio.")
    }

    @Test
    fun unNumeroOcultoNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.OCULTO, null))

        abrirMas()
        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    @Test
    fun unNumeroInternacionalNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.INTERNACIONAL, "+10000000000"))

        abrirMas()
        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    @Test
    fun unNumeroSinIdentificarNoSePuedeSilenciar() {
        mostrar(sinNumeroNacional(TipoNumero.DESCONOCIDO, "#"))

        abrirMas()
        ver("No hay más llamadas de este número en la app.")
        noHayNadaDeSilencio()
    }

    @Test
    fun conLaLetraAl200SeDiceQueSeDevolvioLaLlamadaYQuePaso() {
        mostrar(estado(conAviso()), escalaLetra = 2f)
        noSale("¿Qué pasó?")

        abrirMas()
        pulsar("Le devolví la llamada")
        ver("¿Qué pasó?")
        esperarPausa()
        pulsar("Cerrar sin responder")
        noSale("¿Qué pasó?")
        assertEquals(emptyList<ResultadoSaliente?>(), devoluciones)

        val respuestas =
            listOf("Hablamos más de un minuto", "Hablamos poco", "Nadie contestó", "No dio tono o se cortó")
        esperarPausa()
        pulsar("Le devolví la llamada")
        // Aquí no se guarda nada, así que la pregunta sigue a la vista.
        respuestas.forEach {
            esperarPausa()
            pulsar(it)
        }
        assertEquals(ResultadoSaliente.entries, devoluciones)
    }

    @Test
    fun loRespondidoSeVeYSePuedeCambiarOQuitar() {
        var estado by mutableStateOf(estado(conAviso(ResultadoSaliente.SIN_RESPUESTA)))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        abrirMas()
        ver("Le devolviste la llamada")
        ver("Dijiste: Nadie contestó.")
        ver("Lo tendremos en cuenta si vuelve a llamar.")
        pulsar("Cambiar lo que pasó")
        ver("Cerrar sin cambiar")
        esperarPausa()
        pulsar("Hablamos poco")
        estado = estado(conAviso(ResultadoSaliente.DESCONOCIDO))
        ver("Esto no cambia los avisos de este número.")
        noSale("Lo tendremos en cuenta")
        esperarPausa()
        pulsar("Quitar esta respuesta")
        assertEquals(listOf(ResultadoSaliente.DESCONOCIDO, null), devoluciones)
    }

    @Test
    fun noPrometeTenerEnCuentaLoQueNoCambiaraLosAvisos() {
        val trasHablar = conAviso(ResultadoSaliente.SIN_RESPUESTA, duracionMs = 61_000)
        val meses = instante("2027-02-20T11:00:00")
        var estado by mutableStateOf(estado(trasHablar))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }

        abrirMas()
        ver("Dijiste: Nadie contestó.")
        ver("Esto no cambia los avisos de este número.")
        noSale("Lo tendremos en cuenta")

        estado = estado(conAviso(ResultadoSaliente.CONVERSACION), ahora = meses)
        ver("Dijiste: Hablamos más de un minuto.")
        ver("Esto no cambia los avisos de este número.")
        noSale("Lo tendremos en cuenta")
    }

    @Test
    fun soloSePreguntaPorUnaLlamadaConAvisoQueSonoDeUnNumeroSinMarcar() {
        val conAviso = conAviso()
        val sinDevolucion =
            listOf(
                estado(contestada()),
                estado(conAviso.copy(datos = conAviso.datos.copy(modoAplicado = ModoAplicado.SILENCIAR))),
                estado(conAviso.copy(datos = conAviso.datos.copy(modoAplicado = ModoAplicado.RECHAZAR))),
                estado(publicidad(4, "2026-12-20T10:14:00")),
                estado(conAviso, respuesta = Respuesta.PUBLICIDAD),
                estado(conAviso, respuesta = Respuesta.ESTAFA),
                estado(conAviso, respuesta = Respuesta.CONOCIDO),
            )
        var estado by mutableStateOf(estado(conAviso, respuesta = Respuesta.NO_LO_SE))
        compose.setContent { TemaAdiosLlamadas { PantallaDetalle(estado, FallosDetalle(), acciones) } }
        abrirMas()
        ver("Le devolví la llamada")

        sinDevolucion.forEach {
            estado = it
            compose.waitForIdle()
            noSale("Le devolví la llamada")
        }
    }

    @Test
    fun siLaDevolucionNoSeGuardaLoDiceYSeAnunciaElCambio() {
        mostrar(estado(conAviso()), FallosDetalle(devolucion = true))

        abrirMas()
        ver("No se ha podido guardar el cambio.")
        val anunciado = SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)
        compose.onNode(anunciado and hasAnyDescendant(hasText("Le devolví la llamada"))).assertExists()
    }

    private fun sinNumeroNacional(
        tipo: TipoNumero,
        original: String?,
    ): EventoLlamada {
        val llamada = desconocida(1, "2026-12-18T01:05:00")
        val datos = llamada.datos.copy(tipoNumero = tipo, numeroOriginal = original, numeroNacional = null)
        return llamada.copy(datos = datos)
    }

    @Test
    fun siNoSePuedeLeerLoDiceYSePuedeVolver() {
        compose.setContent {
            TemaAdiosLlamadas {
                PantallaDetalle(EstadoDetalle.NoSePuedeLeer, FallosDetalle(), acciones)
            }
        }

        ver("No se han podido leer tus llamadas.")
        compose.onNodeWithText("Volver").assertIsDisplayed()
    }
}
