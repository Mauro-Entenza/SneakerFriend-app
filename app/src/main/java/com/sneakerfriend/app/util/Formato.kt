package com.sneakerfriend.app.util

import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import java.util.Locale

/** Utilidades para mostrar datos en pantalla. */
object Formato {

    private val ESPANOL = Locale("es", "ES")

    /** 42.0 → "42", 42.5 → "42,5" */
    fun talla(talla: Double?): String? {
        if (talla == null) return null
        return if (talla % 1.0 == 0.0) {
            talla.toInt().toString()
        } else {
            String.format(ESPANOL, "%.1f", talla)
        }
    }

    fun pie(pie: Pie?): String? = when (pie) {
        Pie.IZQUIERDO -> "Izquierdo"
        Pie.DERECHO -> "Derecho"
        null -> null
    }

    /** "Talla 42,5 · Pie izquierdo" */
    fun tallaYPie(publicacion: Publicacion): String =
        "Talla ${talla(publicacion.talla)} · Pie ${pie(publicacion.pie)?.lowercase(ESPANOL)}"

    /** Convierte lo escrito por el usuario ("42,5" o "42.5") en número. */
    fun leerTalla(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()

    fun estado(estado: EstadoPublicacion): String = when (estado) {
        EstadoPublicacion.ACTIVA -> "Activa"
        EstadoPublicacion.EMPAREJADA -> "Emparejada"
        EstadoPublicacion.CERRADA -> "Cerrada"
    }

    /** Letra de la insignia del pie: L (izquierdo) o R (derecho). */
    fun letra(pie: Pie?): String = if (pie == Pie.DERECHO) "R" else "L"

    fun contrario(pie: Pie): Pie = if (pie == Pie.IZQUIERDO) Pie.DERECHO else Pie.IZQUIERDO

    /** Primera letra del nombre en mayúscula, para el círculo del usuario. */
    fun inicial(nombre: String?): String = nombre?.trim()?.firstOrNull()?.uppercase() ?: "?"

    /** "2026-11-25T17:56:57.123" → "25/11/2026" */
    fun fecha(iso: String?): String? {
        if (iso == null || iso.length < 10) return null
        val (anio, mes, dia) = iso.substring(0, 10).split("-")
        return "$dia/$mes/$anio"
    }
}
