package com.sneakerfriend.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.sneakerfriend.app.notificaciones.ComprobarMensajesWorker
import com.sneakerfriend.app.notificaciones.NotificadorMensajes
import com.sneakerfriend.app.util.PreferenciaTema

/** Clase Application: prepara las dependencias, el tema y las notificaciones al arrancar la app. */
class SneakerFriendApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        PreferenciaTema.aplicar(this)
        NotificadorMensajes.crearCanal(this)
        ComprobarMensajesWorker.programar(this)
    }

    /** Coil descarga las fotos con nuestro cliente HTTP, que añade el token. */
    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .okHttpClient { ServiceLocator.okHttp }
            .crossfade(true)
            .build()
}
