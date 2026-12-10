package com.sneakerfriend.app.util

/** Comprobaciones de formularios que no dependen de Android (así se pueden probar en tests unitarios). */
object Validacion {

    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun esEmail(texto: String): Boolean = EMAIL.matches(texto.trim())
}
