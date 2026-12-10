package com.sneakerfriend.app.data.api

import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.ActualizarPerfilRequest
import com.sneakerfriend.app.data.model.AuthResponse
import com.sneakerfriend.app.data.model.CambiarEstadoRequest
import com.sneakerfriend.app.data.model.ChatResumen
import com.sneakerfriend.app.data.model.CrearModeloRequest
import com.sneakerfriend.app.data.model.EliminarCuentaRequest
import com.sneakerfriend.app.data.model.EntradaHistorial
import com.sneakerfriend.app.data.model.EnviarMensajeRequest
import com.sneakerfriend.app.data.model.LoginRequest
import com.sneakerfriend.app.data.model.Mensaje
import com.sneakerfriend.app.data.model.ModeloCalzado
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.ProponerAcuerdoRequest
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.data.model.PublicacionRequest
import com.sneakerfriend.app.data.model.RegistroRequest
import com.sneakerfriend.app.data.model.Usuario
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Endpoints de la API de SneakerFriend (Retrofit).
 * El token JWT lo añade AuthInterceptor, así que aquí no aparece.
 */
interface ApiService {

    // ---------- Autenticación ----------

    @POST("api/auth/register")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    // ---------- Usuarios ----------

    @GET("api/usuarios/me")
    suspend fun miPerfil(): Usuario

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body request: ActualizarPerfilRequest): Usuario

    /** Sube la foto de perfil como formulario multipart (campo "foto"). */
    @Multipart
    @POST("api/usuarios/me/foto")
    suspend fun subirFoto(@Part foto: MultipartBody.Part): Usuario

    @DELETE("api/usuarios/me/foto")
    suspend fun borrarFoto(): Usuario

    /** Elimina la cuenta: cancela acuerdos, cierra publicaciones y anonimiza los datos (204). */
    @POST("api/usuarios/me/baja")
    suspend fun eliminarCuenta(@Body request: EliminarCuentaRequest)

    // ---------- Catálogo de modelos ----------

    @GET("api/modelos")
    suspend fun modelos(@Query("marca") marca: String? = null): List<ModeloCalzado>

    @POST("api/modelos")
    suspend fun crearModelo(@Body request: CrearModeloRequest): ModeloCalzado

    // ---------- Publicaciones ----------

    @GET("api/publicaciones/mias")
    suspend fun misPublicaciones(): List<Publicacion>

    /** Los parámetros a null no se envían (filtro desactivado). */
    @GET("api/publicaciones")
    suspend fun buscarPublicaciones(
        @Query("marca") marca: String?,
        @Query("talla") talla: Double?,
        @Query("pie") pie: Pie?
    ): List<Publicacion>

    @GET("api/publicaciones/{id}")
    suspend fun publicacion(@Path("id") id: Long): Publicacion

    @POST("api/publicaciones")
    suspend fun crearPublicacion(@Body request: PublicacionRequest): Publicacion

    @PUT("api/publicaciones/{id}")
    suspend fun editarPublicacion(@Path("id") id: Long, @Body request: PublicacionRequest): Publicacion

    @DELETE("api/publicaciones/{id}")
    suspend fun cerrarPublicacion(@Path("id") id: Long)

    @GET("api/publicaciones/{id}/coincidencias")
    suspend fun coincidencias(@Path("id") id: Long): List<Publicacion>

    // ---------- Acuerdos ----------

    @POST("api/acuerdos")
    suspend fun proponerAcuerdo(@Body request: ProponerAcuerdoRequest): Acuerdo

    @GET("api/acuerdos")
    suspend fun misAcuerdos(): List<Acuerdo>

    @GET("api/acuerdos/{id}")
    suspend fun acuerdo(@Path("id") id: Long): Acuerdo

    @PATCH("api/acuerdos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body request: CambiarEstadoRequest): Acuerdo

    @GET("api/acuerdos/{id}/historial")
    suspend fun historial(@Path("id") id: Long): List<EntradaHistorial>

    // ---------- Chat ----------

    /** Todas mis conversaciones con el último mensaje y los no leídos. */
    @GET("api/chats")
    suspend fun chats(): List<ChatResumen>

    /** Devuelve los mensajes y marca como leídos los recibidos. */
    @GET("api/acuerdos/{id}/mensajes")
    suspend fun mensajes(@Path("id") acuerdoId: Long): List<Mensaje>

    @POST("api/acuerdos/{id}/mensajes")
    suspend fun enviarMensaje(@Path("id") acuerdoId: Long, @Body request: EnviarMensajeRequest): Mensaje
}
