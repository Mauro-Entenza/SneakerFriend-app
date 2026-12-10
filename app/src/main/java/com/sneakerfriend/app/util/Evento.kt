package com.sneakerfriend.app.util

/**
 * Envoltorio para valores de LiveData que solo deben procesarse una vez
 * (por ejemplo, una navegación), aunque la pantalla se vuelva a crear al girar el móvil.
 */
class Evento<out T>(private val contenido: T) {

    var gestionado: Boolean = false
        private set

    fun obtenerSiNoGestionado(): T? =
        if (gestionado) {
            null
        } else {
            gestionado = true
            contenido
        }
}
