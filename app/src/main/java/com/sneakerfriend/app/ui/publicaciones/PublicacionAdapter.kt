package com.sneakerfriend.app.ui.publicaciones

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.databinding.ItemPublicacionBinding
import com.sneakerfriend.app.util.Etiquetas
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.pintarEtiqueta

/**
 * Lista de publicaciones. Se reutiliza en "Mis publicaciones", "Buscar" y en las coincidencias.
 * @param alPulsar qué hacer al tocar una tarjeta
 */
class PublicacionAdapter(
    private val alPulsar: (Publicacion) -> Unit
) : ListAdapter<Publicacion, PublicacionAdapter.Tarjeta>(Comparador) {

    /** Número de coincidencias de cada publicación (solo en "Mis publicaciones"). */
    var coincidencias: Map<Long, Int> = emptyMap()
        @SuppressLint("NotifyDataSetChanged")
        set(valor) {
            field = valor
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Tarjeta {
        val binding = ItemPublicacionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Tarjeta(binding)
    }

    override fun onBindViewHolder(holder: Tarjeta, position: Int) {
        holder.pintar(getItem(position))
    }

    inner class Tarjeta(private val binding: ItemPublicacionBinding) : RecyclerView.ViewHolder(binding.root) {

        fun pintar(publicacion: Publicacion) {
            val contexto = binding.root.context

            // Casilla con la letra del pie: L en gris azulado, R en naranja suave
            val derecho = publicacion.pie == Pie.DERECHO
            binding.casillaPie.text = Formato.letra(publicacion.pie)
            binding.casillaPie.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(contexto, if (derecho) R.color.naranja_suave else R.color.superficie_alta)
            )
            binding.casillaPie.setTextColor(
                ContextCompat.getColor(contexto, if (derecho) R.color.naranja_suave_texto else R.color.texto)
            )

            binding.textoMarca.text = publicacion.modelo.marca
            binding.textoModelo.text = publicacion.modelo.modelo
            binding.textoTallaPie.text = Formato.tallaYPie(publicacion)

            binding.etiquetaEstado.pintarEtiqueta(
                Formato.estado(publicacion.estado),
                Etiquetas.de(publicacion.estado)
            )

            // Autor: solo en publicaciones de otras personas
            binding.textoAutor.isVisible = !publicacion.propia
            binding.textoAutor.text =
                listOfNotNull(publicacion.autor.nombre, publicacion.autor.ciudad).joinToString(" · ")

            val numero = coincidencias[publicacion.id] ?: 0
            binding.etiquetaCoincidencias.isVisible = numero > 0
            binding.etiquetaCoincidencias.text =
                contexto.resources.getQuantityString(R.plurals.n_coincidencias, numero, numero)

            binding.root.setOnClickListener { alPulsar(publicacion) }
        }
    }

    private object Comparador : DiffUtil.ItemCallback<Publicacion>() {
        override fun areItemsTheSame(a: Publicacion, b: Publicacion) = a.id == b.id
        override fun areContentsTheSame(a: Publicacion, b: Publicacion) = a == b
    }
}
