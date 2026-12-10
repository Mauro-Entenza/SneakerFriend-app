package com.sneakerfriend.app.data.repository

import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.llamarApi
import com.sneakerfriend.app.data.mapear
import com.sneakerfriend.app.data.model.ActualizarPerfilRequest
import com.sneakerfriend.app.data.model.EliminarCuentaRequest
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.util.SessionManager
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Perfil del usuario autenticado. */
class UsuarioRepository(
    private val api: ApiService,
    private val session: SessionManager
) {

    suspend fun miPerfil(): Resultado<Usuario> = llamarApi { api.miPerfil() }

    suspend fun actualizarPerfil(nombre: String, pie: Pie, talla: Double, ciudad: String?): Resultado<Usuario> =
        llamarApi {
            api.actualizarPerfil(ActualizarPerfilRequest(nombre.trim(), pie, talla, ciudad?.trim()?.ifBlank { null }))
        }.mapear { usuario ->
            session.actualizarNombre(usuario.nombre)
            usuario
        }

    /** Sube la foto ya preparada (JPG reducido). */
    suspend fun subirFoto(jpg: ByteArray): Resultado<Usuario> = llamarApi {
        val cuerpo = jpg.toRequestBody("image/jpeg".toMediaType())
        api.subirFoto(MultipartBody.Part.createFormData("foto", "perfil.jpg", cuerpo))
    }

    suspend fun borrarFoto(): Resultado<Usuario> = llamarApi { api.borrarFoto() }

    suspend fun eliminarCuenta(password: String): Resultado<Unit> =
        llamarApi { api.eliminarCuenta(EliminarCuentaRequest(password)) }
}
