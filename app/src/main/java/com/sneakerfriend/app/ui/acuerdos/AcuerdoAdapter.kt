package com.sneakerfriend.app.ui.acuerdos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.databinding.ItemAcuerdoBinding
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Etiquetas
import com.sneakerfriend.app.util.FormatoAcuerdo
import com.sneakerfriend.app.util.pintarEtiqueta

class AcuerdoAdapter(
    private val alPulsar: (Acuerdo) -> Unit
) : ListAdapter<Acuerdo, AcuerdoAdapter.Tarjeta>(Comparador) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tarjeta =
        Tarjeta(ItemAcuerdoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Tarjeta, position: Int) {
        holder.pintar(getItem(position))
    }

    inner class Tarjeta(private val binding: ItemAcuerdoBinding) : RecyclerView.ViewHolder(binding.root) {

        fun pintar(a: Acuerdo) {
            binding.textoModelo.text = a.modelo.nombreCompleto
            binding.textoDetalle.text =
                "Talla ${Formato.talla(a.talla)} · Con ${a.otroUsuario.nombre} · Te quedas el ${Formato.pie(a.miPie)?.lowercase()}"

            binding.etiquetaEstado.pintarEtiqueta(FormatoAcuerdo.estado(a.estado), Etiquetas.de(a.estado))

            binding.contadorMensajes.isVisible = a.mensajesSinLeer > 0
            binding.contadorMensajes.text = if (a.mensajesSinLeer > 9) "9+" else a.mensajesSinLeer.toString()

            val aviso = FormatoAcuerdo.aviso(a)
            binding.textoAviso.isVisible = aviso != null
            binding.textoAviso.text = aviso

            binding.root.setOnClickListener { alPulsar(a) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<Acuerdo>() {
        override fun areItemsTheSame(a: Acuerdo, b: Acuerdo) = a.id == b.id
        override fun areContentsTheSame(a: Acuerdo, b: Acuerdo) = a == b
    }
}
