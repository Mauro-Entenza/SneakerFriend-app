package com.sneakerfriend.app.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Mensaje
import com.sneakerfriend.app.util.FormatoAcuerdo

/** Mensajes del chat: los míos a la derecha (azules) y los de la otra persona a la izquierda (blancos). */
class MensajeAdapter : ListAdapter<Mensaje, MensajeAdapter.Burbuja>(Comparador) {

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).propio) TIPO_PROPIO else TIPO_AJENO

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Burbuja {
        val layout = if (viewType == TIPO_PROPIO) R.layout.item_mensaje_propio else R.layout.item_mensaje_ajeno
        val vista = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return Burbuja(vista)
    }

    override fun onBindViewHolder(holder: Burbuja, position: Int) {
        val mensaje = getItem(position)
        holder.texto.text = mensaje.texto
        // En mis mensajes se indica si la otra persona ya los ha leído
        val hora = FormatoAcuerdo.hora(mensaje.fechaEnvio)
        holder.hora.text = if (mensaje.propio && mensaje.leido) "$hora · Leído" else hora
    }

    class Burbuja(vista: android.view.View) : RecyclerView.ViewHolder(vista) {
        val texto: TextView = vista.findViewById(R.id.texto)
        val hora: TextView = vista.findViewById(R.id.texto_hora)
    }

    private object Comparador : DiffUtil.ItemCallback<Mensaje>() {
        override fun areItemsTheSame(a: Mensaje, b: Mensaje) = a.id == b.id
        override fun areContentsTheSame(a: Mensaje, b: Mensaje) = a == b
    }

    private companion object {
        const val TIPO_PROPIO = 1
        const val TIPO_AJENO = 2
    }
}
