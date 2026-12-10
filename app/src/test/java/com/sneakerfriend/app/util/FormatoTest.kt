package com.sneakerfriend.app.util

import com.sneakerfriend.app.Datos
import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.Pie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatoTest {

    @Test
    fun `la talla entera se muestra sin decimales`() {
        assertEquals("42", Formato.talla(42.0))
    }

    @Test
    fun `la media talla se muestra con coma`() {
        assertEquals("42,5", Formato.talla(42.5))
    }

    @Test
    fun `sin talla no se muestra nada`() {
        assertNull(Formato.talla(null))
    }

    @Test
    fun `leerTalla acepta coma, punto y espacios`() {
        assertEquals(42.5, Formato.leerTalla("42,5")!!, 0.0)
        assertEquals(42.5, Formato.leerTalla(" 42.5 ")!!, 0.0)
        assertEquals(40.0, Formato.leerTalla("40")!!, 0.0)
    }

    @Test
    fun `leerTalla devuelve null si no es un numero`() {
        assertNull(Formato.leerTalla("cuarenta"))
        assertNull(Formato.leerTalla(""))
    }

    @Test
    fun `talla y pie en una linea`() {
        val publicacion = Datos.publicacion(1, Pie.IZQUIERDO, talla = 42.5)
        assertEquals("Talla 42,5 · Pie izquierdo", Formato.tallaYPie(publicacion))
    }

    @Test
    fun `nombres de pie, letra de la insignia y pie contrario`() {
        assertEquals("Izquierdo", Formato.pie(Pie.IZQUIERDO))
        assertEquals("Derecho", Formato.pie(Pie.DERECHO))
        assertNull(Formato.pie(null))

        assertEquals("L", Formato.letra(Pie.IZQUIERDO))
        assertEquals("R", Formato.letra(Pie.DERECHO))

        assertEquals(Pie.DERECHO, Formato.contrario(Pie.IZQUIERDO))
        assertEquals(Pie.IZQUIERDO, Formato.contrario(Pie.DERECHO))
    }

    @Test
    fun `estado de la publicacion`() {
        assertEquals("Activa", Formato.estado(EstadoPublicacion.ACTIVA))
        assertEquals("Emparejada", Formato.estado(EstadoPublicacion.EMPAREJADA))
        assertEquals("Cerrada", Formato.estado(EstadoPublicacion.CERRADA))
    }

    @Test
    fun `inicial del nombre en mayuscula`() {
        assertEquals("M", Formato.inicial("mauro"))
        assertEquals("L", Formato.inicial("  Lucía"))
        assertEquals("?", Formato.inicial(""))
        assertEquals("?", Formato.inicial(null))
    }

    @Test
    fun `fecha ISO a formato espanol`() {
        assertEquals("25/11/2026", Formato.fecha("2026-11-25T17:56:57.123"))
        assertNull(Formato.fecha(null))
        assertNull(Formato.fecha("2026"))
    }
}
