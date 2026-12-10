package com.sneakerfriend.app.util

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.sneakerfriend.app.data.model.Usuario

/**
 * Guarda la sesión (token JWT y datos básicos del usuario) en SharedPreferences
 * para que el usuario no tenga que iniciar sesión cada vez que abre la app.
 */
class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(NOMBRE_PREFS, Context.MODE_PRIVATE)

    private val _sesionExpirada = MutableLiveData<Evento<Unit>>()

    /** Avisa a la interfaz cuando la API rechaza el token (401). */
    val sesionExpirada: LiveData<Evento<Unit>> = _sesionExpirada

    val token: String?
        get() = prefs.getString(CLAVE_TOKEN, null)

    val usuarioId: Long
        get() = prefs.getLong(CLAVE_ID, -1L)

    val nombre: String?
        get() = prefs.getString(CLAVE_NOMBRE, null)

    fun estaLogueado(): Boolean = token != null

    fun guardar(token: String, usuario: Usuario) {
        prefs.edit()
            .putString(CLAVE_TOKEN, token)
            .putLong(CLAVE_ID, usuario.id)
            .putString(CLAVE_NOMBRE, usuario.nombre)
            .apply()
    }

    fun actualizarNombre(nombre: String) {
        prefs.edit().putString(CLAVE_NOMBRE, nombre).apply()
    }

    fun cerrar() {
        prefs.edit().clear().apply()
    }

    /** Lo llama el interceptor de red; puede ejecutarse fuera del hilo principal. */
    fun notificarExpirada() {
        cerrar()
        _sesionExpirada.postValue(Evento(Unit))
    }

    private companion object {
        const val NOMBRE_PREFS = "sesion_sneakerfriend"
        const val CLAVE_TOKEN = "token"
        const val CLAVE_ID = "usuario_id"
        const val CLAVE_NOMBRE = "usuario_nombre"
    }
}
