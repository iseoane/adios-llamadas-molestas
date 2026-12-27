// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.ui.ajustes

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AlSalirTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var dentro by mutableStateOf(true)
    private var salidas = 0

    @Before
    fun montar() = compose.setContent { if (dentro) AlSalir { salidas++ } }

    @Test
    fun alDejarLaPantallaSeHace() {
        compose.runOnIdle { assertEquals(0, salidas) }

        compose.runOnIdle { dentro = false }

        compose.runOnIdle { assertEquals(1, salidas) }
    }

    @Test
    fun alGirarNoSeHace() {
        compose.waitForIdle()

        compose.activityRule.scenario.recreate()

        compose.runOnUiThread { assertEquals(0, salidas) }
    }
}
