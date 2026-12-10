package com.sneakerfriend.app.data.api

import com.sneakerfriend.app.util.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Añade "Authorization: Bearer <token>" a todas las peticiones (menos login y registro).
 * Si la API responde 401, el token ya no vale: se cierra la sesión y se avisa a la interfaz.
 */
class AuthInterceptor(private val session: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val esRutaPublica = original.url.encodedPath.startsWith("/api/auth/")
        val token = session.token

        val peticion = if (token != null && !esRutaPublica) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        val respuesta = chain.proceed(peticion)

        if (respuesta.code == 401 && token != null && !esRutaPublica) {
            session.notificarExpirada()
        }
        return respuesta
    }
}
