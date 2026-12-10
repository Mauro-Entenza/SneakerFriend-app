package com.sneakerfriend.app.ui

import com.sneakerfriend.app.data.Resultado

/** Estado de una operación tal y como lo pinta la pantalla. */
sealed class EstadoUi<out T> {
    object Inactivo : EstadoUi<Nothing>()
    object Cargando : EstadoUi<Nothing>()
    data class Exito<out T>(val datos: T) : EstadoUi<T>()
    data class Error(val mensaje: String) : EstadoUi<Nothing>()
}

fun <T> Resultado<T>.aEstadoUi(): EstadoUi<T> = when (this) {
    is Resultado.Exito -> EstadoUi.Exito(datos)
    is Resultado.Error -> EstadoUi.Error(mensaje)
}
