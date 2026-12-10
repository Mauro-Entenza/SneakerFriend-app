package com.sneakerfriend.app.ui.chat

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.ChatResumen
import com.sneakerfriend.app.databinding.ItemChatBinding
import com.sneakerfriend.app.util.FormatoAcuerdo
import com.sneakerfriend.app.util.Fotos
import java.time.LocalDate

/** Filas de la pestaña Chats. Las conversaciones con mensajes sin leer se resaltan en negrita. */
class ChatResumenAdapter(
    private val alPulsar: (ChatResumen) -> Unit
) : ListAdapter<ChatResumen, ChatResumenAdapter.Fila>(Comparador) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila =
        Fila(ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Fila, position: Int) {
        holder.pintar(getItem(position))
    }

    inner class Fila(private val binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root) {

        fun pintar(chat: ChatResumen) {
            val contexto = binding.root.context
            val nombre = chat.otroUsuario.nombre
            val sinLeer = chat.mensajesSinLeer > 0

            Fotos.mostrarAvatar(binding.foto, binding.avatar, nombre, chat.otroUsuario.fotoUrl)
            binding.textoNombre.text = nombre
            binding.textoNombre.setTypeface(null, if (sinLeer) Typeface.BOLD else Typeface.NORMAL)

            val ultimo = chat.ultimoMensaje
            binding.textoUltimo.text = when {
                ultimo == null -> contexto.getString(R.string.sin_mensajes_aun)
                ultimo.propio -> contexto.getString(R.string.tu_prefijo, ultimo.texto)
                else -> ultimo.texto
            }
            binding.textoUltimo.setTypeface(null, if (sinLeer) Typeface.BOLD else Typeface.NORMAL)
            binding.textoUltimo.setTextColor(
                ContextCompat.getColor(contexto, if (sinLeer) R.color.texto else R.color.texto_secundario)
            )

            binding.textoHora.text = cuando(ultimo?.fechaEnvio ?: chat.fechaActividad)
            binding.textoModelo.text = "${chat.modelo.nombreCompleto} · ${FormatoAcuerdo.estado(chat.estado)}"

            binding.contador.isVisible = sinLeer
            binding.contador.text = if (chat.mensajesSinLeer > 9) "9+" else chat.mensajesSinLeer.toString()

            binding.root.setOnClickListener { alPulsar(chat) }
        }

        /** Hoy → "17:56"; otro día → "25/11". */
        private fun cuando(iso: String?): String {
            if (iso == null || iso.length < 16) return ""
            val hoy = LocalDate.now().toString() // "2026-11-25"
            return if (iso.startsWith(hoy)) iso.substring(11, 16) else "${iso.substring(8, 10)}/${iso.substring(5, 7)}"
        }
    }

    private object Comparador : DiffUtil.ItemCallback<ChatResumen>() {
        override fun areItemsTheSame(a: ChatResumen, b: ChatResumen) = a.acuerdoId == b.acuerdoId
        override fun areContentsTheSame(a: ChatResumen, b: ChatResumen) = a == b
    }
}
