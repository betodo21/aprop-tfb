package com.aprop.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ReservaUtilsTest {

    @Test
    fun `cuando status es accepted se muestra Aceptada`() {
        val texto = ReservaUtils.formatEstado("accepted")
        assertEquals("Aceptada", texto)
    }

    @Test
    fun `cuando status es rejected se muestra Rechazada`() {
        val texto = ReservaUtils.formatEstado("rejected")
        assertEquals("Rechazada", texto)
    }


}
