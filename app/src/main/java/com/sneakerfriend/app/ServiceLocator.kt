package com.sneakerfriend.app

import android.content.Context
import com.sneakerfriend.app.data.api.ApiClient
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.repository.AcuerdoRepository
import com.sneakerfriend.app.data.repository.AuthRepository
import com.sneakerfriend.app.data.repository.ModeloRepository
import com.sneakerfriend.app.data.repository.PublicacionRepository
import com.sneakerfriend.app.data.repository.UsuarioRepository
import com.sneakerfriend.app.notificaciones.MonitorMensajes
import com.sneakerfriend.app.notificaciones.NotificadorMensajes
import com.sneakerfriend.app.util.SessionManager
import okhttp3.OkHttpClient

/**
 * Punto único donde se crean las dependencias (inyección de dependencias manual).
 * Cada objeto se crea una sola vez, la primera vez que se usa.
 */
object ServiceLocator {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val sessionManager: SessionManager by lazy { SessionManager(appContext) }

    /** Cliente HTTP compartido por Retrofit y por Coil (fotos). */
    val okHttp: OkHttpClient by lazy { ApiClient.crearCliente(sessionManager) }

    private val api: ApiService by lazy { ApiClient.crear(okHttp) }

    val authRepository: AuthRepository by lazy { AuthRepository(api, sessionManager) }

    val usuarioRepository: UsuarioRepository by lazy { UsuarioRepository(api, sessionManager) }

    val modeloRepository: ModeloRepository by lazy { ModeloRepository(api) }

    val publicacionRepository: PublicacionRepository by lazy { PublicacionRepository(api) }

    val acuerdoRepository: AcuerdoRepository by lazy { AcuerdoRepository(api) }

    val notificador: NotificadorMensajes by lazy { NotificadorMensajes(appContext) }

    val monitorMensajes: MonitorMensajes by lazy { MonitorMensajes(acuerdoRepository, notificador) }
}
