package com.sneakerfriend.app.data.repository

import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.llamarApi
import com.sneakerfriend.app.data.mapear
import com.sneakerfriend.app.data.model.AuthResponse
import com.sneakerfriend.app.data.model.LoginRequest
import com.sneakerfriend.app.data.model.RegistroRequest
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.util.SessionManager

/** Login, registro y cierre de sesión. Guarda el token cuando la API lo devuelve. */
class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager
) {

    suspend fun login(email: String, password: String): Resultado<Usuario> =
        llamarApi { api.login(LoginRequest(email.trim(), password)) }
            .mapear { guardarSesion(it) }

    suspend fun registrar(nombre: String, email: String, password: String): Resultado<Usuario> =
        llamarApi { api.registrar(RegistroRequest(nombre.trim(), email.trim(), password, true)) }
            .mapear { guardarSesion(it) }

    fun cerrarSesion() = session.cerrar()

    private fun guardarSesion(respuesta: AuthResponse): Usuario {
        session.guardar(respuesta.token, respuesta.usuario)
        return respuesta.usuario
    }
}
