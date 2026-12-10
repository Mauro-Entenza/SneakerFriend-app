package com.sneakerfriend.app.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sneakerfriend.app.MainActivity
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.ChatResumen

/**
 * Muestra una notificación del sistema por cada chat con mensajes nuevos.
 * Recuerda el último mensaje notificado de cada chat para no avisar dos veces del mismo.
 */
class NotificadorMensajes(context: Context) {

    private val contexto = context.applicationContext
    private val prefs = contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun notificarNuevos(chats: List<ChatResumen>) {
        if (!permitido()) return

        chats.forEach { chat ->
            val ultimo = chat.ultimoMensaje ?: return@forEach
            val clave = "ultimo_notificado_${chat.acuerdoId}"

            val esNuevo = !ultimo.propio &&
                chat.mensajesSinLeer > 0 &&
                ultimo.id > prefs.getLong(clave, 0L)
            // Si el chat está abierto en pantalla, no hace falta avisar
            val visible = ChatVisible.acuerdoId == chat.acuerdoId

            if (esNuevo && !visible) {
                mostrar(chat)
            }
            if (esNuevo) {
                prefs.edit().putLong(clave, ultimo.id).apply()
            }
        }
    }

    /** Quita la notificación de un chat (al abrirlo). */
    fun quitar(acuerdoId: Long) {
        NotificationManagerCompat.from(contexto).cancel(acuerdoId.toInt())
    }

    /** Borra lo recordado (al cerrar sesión). */
    fun olvidarTodo() {
        prefs.edit().clear().apply()
        NotificationManagerCompat.from(contexto).cancelAll()
    }

    fun permitido(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // se comprueba en permitido()
    private fun mostrar(chat: ChatResumen) {
        val ultimo = chat.ultimoMensaje ?: return
        val texto = if (chat.mensajesSinLeer > 1) {
            "${ultimo.texto}  (+${chat.mensajesSinLeer - 1} más)"
        } else {
            ultimo.texto
        }

        // Al tocarla se abre la app directamente en ese chat
        val intent = Intent(contexto, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ACUERDO_ID, chat.acuerdoId)
        }
        val alPulsar = PendingIntent.getActivity(
            contexto,
            chat.acuerdoId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(chat.otroUsuario.nombre)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setSubText(chat.modelo.nombreCompleto)
            .setNumber(chat.mensajesSinLeer.toInt())
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(alPulsar)
            .build()

        NotificationManagerCompat.from(contexto).notify(chat.acuerdoId.toInt(), notificacion)
    }

    companion object {
        const val CANAL = "mensajes"
        const val EXTRA_ACUERDO_ID = "abrir_chat_acuerdo_id"
        private const val PREFS = "notificaciones_sneakerfriend"

        /** El canal es obligatorio desde Android 8. Se crea al arrancar la app. */
        fun crearCanal(context: Context) {
            val canal = NotificationChannel(
                CANAL,
                context.getString(R.string.canal_mensajes),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.canal_mensajes_descripcion)
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }
}

/** Qué chat está abierto en pantalla ahora mismo (para no notificar sus mensajes). */
object ChatVisible {
    @Volatile
    var acuerdoId: Long? = null
}
