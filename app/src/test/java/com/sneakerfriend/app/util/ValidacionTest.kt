package com.sneakerfriend.app.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionTest {

    @Test
    fun `emails validos`() {
        assertTrue(Validacion.esEmail("mauro@test.com"))
        assertTrue(Validacion.esEmail("  lucia.garcia+app@correo.es "))
    }

    @Test
    fun `emails no validos`() {
        assertFalse(Validacion.esEmail(""))
        assertFalse(Validacion.esEmail("mauro"))
        assertFalse(Validacion.esEmail("mauro@test"))
        assertFalse(Validacion.esEmail("mauro@@test.com"))
        assertFalse(Validacion.esEmail("mau ro@test.com"))
    }
}
