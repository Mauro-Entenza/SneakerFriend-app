package com.sneakerfriend.app.data.api

import com.sneakerfriend.app.BuildConfig
import com.sneakerfriend.app.util.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Crea el cliente HTTP y el servicio Retrofit que usa toda la app. */
object ApiClient {

    /**
     * Cliente HTTP con el token y el registro de peticiones.
     * Lo comparten Retrofit y Coil (las fotos de perfil también necesitan el token).
     */
    fun crearCliente(session: SessionManager): OkHttpClient {
        // Muestra las peticiones y respuestas en el Logcat (filtra por "okhttp")
        val log = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .addInterceptor(log)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    fun crear(cliente: OkHttpClient): ApiService =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
}
