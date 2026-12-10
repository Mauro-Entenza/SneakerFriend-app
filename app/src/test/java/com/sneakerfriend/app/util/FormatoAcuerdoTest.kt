package com.sneakerfriend.app.util

import com.sneakerfriend.app.Datos
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatoAcuerdoTest {

    @Test
    fun `todos los estados tienen texto`() {
        EstadoAcuerdo.entries.forEach { estado ->
            assertTrue(FormatoAcuerdo.estado(estado).isNotBlank())
            assertTrue(FormatoAcuerdo.accion(estado).isNotBlank())
        }
    }

    @Test
    fun `solo rechazar y cancelar piden confirmacion`() {
        val destructivas = EstadoAcuerdo.entries.filter { FormatoAcuerdo.esDestructiva(it) }
        assertEquals(listOf(EstadoAcuerdo.RECHAZADO, EstadoAcuerdo.CANCELADO), destructivas)
    }

    @Test
    fun `los estados en curso son los que no han terminado`() {
        assertTrue(EstadoAcuerdo.PENDIENTE in FormatoAcuerdo.EN_CURSO)
        assertTrue(EstadoAcuerdo.ENTREGADO in FormatoAcuerdo.EN_CURSO)
        assertFalse(EstadoAcuerdo.FINALIZADO in FormatoAcuerdo.EN_CURSO)
        assertFalse(EstadoAcuerdo.CANCELADO in FormatoAcuerdo.EN_CURSO)
    }

    @Test
    fun `pendiente se explica distinto a quien propone y a quien recibe`() {
        val propuesta = Datos.acuerdo(EstadoAcuerdo.PENDIENTE, propuestoPorMi = true)
        val recibida = Datos.acuerdo(EstadoAcuerdo.PENDIENTE, propuestoPorMi = false)

        assertEquals("Esperando a que Beto acepte tu propuesta.", FormatoAcuerdo.explicacion(propuesta))
        assertEquals("Beto te propone compartir el par. ¿Aceptas?", FormatoAcuerdo.explicacion(recibida))
    }

    @Test
    fun `entregado explica quien falta por confirmar`() {
        val yaConfirme = Datos.acuerdo(EstadoAcuerdo.ENTREGADO, yoConfirmo = true)
        val confirmoElOtro = Datos.acuerdo(EstadoAcuerdo.ENTREGADO, otroConfirma = true)
        val nadie = Datos.acuerdo(EstadoAcuerdo.ENTREGADO)

        assertEquals("Has confirmado. Falta que Beto confirme.", FormatoAcuerdo.explicacion(yaConfirme))
        assertEquals("Beto ya ha confirmado. Confirma tú para cerrar el acuerdo.", FormatoAcuerdo.explicacion(confirmoElOtro))
        assertEquals("Confirmad los dos que todo ha ido bien para cerrar el acuerdo.", FormatoAcuerdo.explicacion(nadie))
    }

    @Test
    fun `aviso cuando te toca responder una propuesta`() {
        val acuerdo = Datos.acuerdo(
            EstadoAcuerdo.PENDIENTE,
            acciones = listOf(EstadoAcuerdo.ACEPTADO, EstadoAcuerdo.RECHAZADO)
        )
        assertEquals("Te toca responder", FormatoAcuerdo.aviso(acuerdo))
    }

    @Test
    fun `aviso cuando falta tu confirmacion final`() {
        val acuerdo = Datos.acuerdo(
            EstadoAcuerdo.ENTREGADO,
            otroConfirma = true,
            acciones = listOf(EstadoAcuerdo.FINALIZADO)
        )
        assertEquals("Falta tu confirmación", FormatoAcuerdo.aviso(acuerdo))
    }

    @Test
    fun `sin aviso si no tienes nada que hacer`() {
        assertNull(FormatoAcuerdo.aviso(Datos.acuerdo(EstadoAcuerdo.PENDIENTE, propuestoPorMi = true)))
        assertNull(FormatoAcuerdo.aviso(Datos.acuerdo(EstadoAcuerdo.FINALIZADO)))
    }

    @Test
    fun `hora y fecha con hora`() {
        assertEquals("17:56", FormatoAcuerdo.hora("2026-11-25T17:56:57"))
        assertEquals("", FormatoAcuerdo.hora(null))
        assertEquals("25/11/2026 17:56", FormatoAcuerdo.fechaHora("2026-11-25T17:56:57"))
        assertEquals("", FormatoAcuerdo.fechaHora(null))
    }
}
