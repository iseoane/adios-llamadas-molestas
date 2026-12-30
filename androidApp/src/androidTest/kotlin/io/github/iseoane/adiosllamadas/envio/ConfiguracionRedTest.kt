// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.iseoane.adiosllamadas.envio

import android.security.NetworkSecurityPolicy
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConfiguracionRedTest {
    @Test
    fun laVersionDeDepuracionSoloAdmiteHttpHaciaElOrdenador() {
        val red = NetworkSecurityPolicy.getInstance()
        val admitidos =
            listOf("127.0.0.1", "localhost", "ip6-localhost", "::1", "10.0.2.2", "192.168.1.10", "example.invalid")
                .filter(red::isCleartextTrafficPermitted)

        assertEquals(listOf("127.0.0.1"), admitidos)
    }
}
