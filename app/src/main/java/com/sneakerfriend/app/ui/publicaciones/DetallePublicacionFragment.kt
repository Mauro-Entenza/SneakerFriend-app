package com.sneakerfriend.app.ui.publicaciones

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.databinding.FragmentDetallePublicacionBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Etiquetas
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Fotos
import com.sneakerfriend.app.util.pintarEtiqueta

/**
 * Detalle de una publicación.
 * - Si es mía: botones de editar/cerrar y la lista de coincidencias.
 * - Si es de otra persona: quién la ha publicado.
 */
class DetallePublicacionFragment : Fragment(R.layout.fragment_detalle_publicacion) {

    private var _binding: FragmentDetallePublicacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetallePublicacionViewModel by viewModels()

    private val publicacionId: Long
        get() = requireArguments().getLong("publicacionId")

    private val adapterCoincidencias = PublicacionAdapter { coincidencia ->
        findNavController().navigate(
            R.id.action_global_detalle,
            bundleOf("publicacionId" to coincidencia.id)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetallePublicacionBinding.bind(view)

        binding.listaCoincidencias.adapter = adapterCoincidencias
        binding.refrescar.setOnRefreshListener { viewModel.cargar(publicacionId) }
        binding.botonEditar.setOnClickListener {
            findNavController().navigate(
                R.id.action_detalle_to_editar,
                bundleOf("publicacionId" to publicacionId)
            )
        }
        binding.botonCerrar.setOnClickListener { confirmarCierre() }
        binding.botonProponer.setOnClickListener { viewModel.proponer(publicacionId) }
        binding.botonVerAcuerdo.setOnClickListener {
            viewModel.relacion.value?.acuerdoId?.let { abrirAcuerdo(it) }
        }

        viewModel.relacion.observe(viewLifecycleOwner) { relacion -> pintarRelacion(relacion) }

        viewModel.proponiendo.observe(viewLifecycleOwner) { proponiendo ->
            binding.botonProponer.isEnabled = !proponiendo
        }

        viewModel.acuerdoCreado.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let { abrirAcuerdo(it) }
        }

        viewModel.publicacion.observe(viewLifecycleOwner) { estado ->
            binding.refrescar.isRefreshing = estado is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error
            when (estado) {
                is EstadoUi.Exito -> pintar(estado.datos)
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                else -> Unit
            }
        }

        viewModel.coincidencias.observe(viewLifecycleOwner) { estado ->
            binding.progresoCoincidencias.isVisible = estado is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Exito -> {
                    adapterCoincidencias.submitList(estado.datos)
                    binding.textoSinCoincidencias.isVisible = estado.datos.isEmpty()
                    binding.textoSinCoincidencias.setText(R.string.sin_coincidencias)
                }
                is EstadoUi.Error -> {
                    adapterCoincidencias.submitList(emptyList())
                    binding.textoSinCoincidencias.isVisible = true
                    binding.textoSinCoincidencias.text = estado.mensaje
                }
                else -> Unit
            }
        }

        viewModel.mensaje.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Se recarga al volver (por ejemplo, tras editarla). */
    override fun onResume() {
        super.onResume()
        viewModel.cargar(publicacionId)
    }

    private fun pintar(p: Publicacion) {
        binding.tarjeta.visibility = View.VISIBLE
        binding.textoMarca.text = p.modelo.marca
        binding.textoModelo.text = p.modelo.modelo
        binding.etiquetaEstado.pintarEtiqueta(Formato.estado(p.estado), Etiquetas.de(p.estado))

        binding.etiquetaCasillaPie.setText(if (p.propia) R.string.necesitas else R.string.necesita)
        binding.textoPieValor.text = getString(R.string.pie_valor, Formato.pie(p.pie)?.lowercase())
        binding.textoTallaValor.text = getString(R.string.talla_eu, Formato.talla(p.talla))

        binding.textoDescripcion.isVisible = !p.descripcion.isNullOrBlank()
        binding.textoDescripcion.text = p.descripcion

        val fecha = Formato.fecha(p.fechaCreacion)
        binding.textoFecha.isVisible = fecha != null
        binding.textoFecha.text = fecha?.let { getString(R.string.publicada_el, it) }

        // Publicación de otra persona: quién es
        binding.bloqueAutor.isVisible = !p.propia
        Fotos.mostrarAvatar(binding.fotoAutor, binding.avatarAutor, p.autor.nombre, p.autor.fotoUrl)
        binding.textoAutor.text = listOfNotNull(p.autor.nombre, p.autor.ciudad).joinToString(" · ")

        // Publicación mía: acciones y coincidencias
        val activa = p.estado == EstadoPublicacion.ACTIVA
        binding.bloqueAcciones.isVisible = p.propia && activa
        binding.bloqueCoincidencias.isVisible = p.propia
        binding.textoExplicacionCoincidencias.text = getString(
            R.string.explicacion_coincidencias_pie,
            Formato.pie(Formato.contrario(p.pie))?.lowercase()
        )
        if (p.propia && !activa) {
            adapterCoincidencias.submitList(emptyList())
            binding.textoSinCoincidencias.isVisible = true
            binding.textoSinCoincidencias.setText(R.string.coincidencias_no_activa)
        }
    }

    /** Botón para proponer acuerdo, para ver el acuerdo existente o una pista de qué falta. */
    private fun pintarRelacion(relacion: DetallePublicacionViewModel.Relacion) {
        val publicacion = (viewModel.publicacion.value as? EstadoUi.Exito)?.datos
        binding.botonVerAcuerdo.isVisible = relacion.acuerdoId != null
        binding.botonProponer.isVisible = relacion.miPublicacion != null

        binding.textoAcuerdo.text = when {
            relacion.acuerdoId != null -> getString(R.string.acuerdo_relacionado)
            relacion.miPublicacion != null ->
                getString(R.string.explicacion_proponer, Formato.pie(relacion.miPublicacion.pie)?.lowercase())
            relacion.faltaMiPublicacion && publicacion != null ->
                getString(
                    R.string.sin_publicacion_compatible,
                    Formato.pie(Formato.contrario(publicacion.pie))?.lowercase(),
                    Formato.talla(publicacion.talla)
                )
            else -> null
        }
        binding.textoAcuerdo.isVisible = binding.textoAcuerdo.text.isNotEmpty()
        binding.bloqueAcuerdo.isVisible =
            relacion.acuerdoId != null || relacion.miPublicacion != null || relacion.faltaMiPublicacion
    }

    private fun abrirAcuerdo(acuerdoId: Long) {
        findNavController().navigate(R.id.action_global_detalle_acuerdo, bundleOf("acuerdoId" to acuerdoId))
    }

    private fun confirmarCierre() {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(R.string.confirmar_cerrar_publicacion)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.boton_cerrar_publicacion) { _, _ -> viewModel.cerrar(publicacionId) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.listaCoincidencias.adapter = null
        _binding = null
    }
}
