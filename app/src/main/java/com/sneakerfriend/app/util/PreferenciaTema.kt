package com.sneakerfriend.app.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

/** Opciones del selector de tema del perfil. */
enum class ModoTema(val modoNoche: Int) {
    AUTOMATICO(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    CLARO(AppCompatDelegate.MODE_NIGHT_NO),
    OSCURO(AppCompatDelegate.MODE_NIGHT_YES)
}

/** Guarda el tema elegido y lo aplica a toda la app. */
object PreferenciaTema {

    private const val PREFS = "preferencias_sneakerfriend"
    private const val CLAVE = "modo_tema"

    fun leer(context: Context): ModoTema {
        val guardado = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(CLAVE, null)
        return ModoTema.entries.firstOrNull { it.name == guardado } ?: ModoTema.AUTOMATICO
    }

    fun guardar(context: Context, modo: ModoTema) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(CLAVE, modo.name).apply()
        AppCompatDelegate.setDefaultNightMode(modo.modoNoche)
    }

    /** Se llama al arrancar la app. */
    fun aplicar(context: Context) {
        AppCompatDelegate.setDefaultNightMode(leer(context).modoNoche)
    }
}
