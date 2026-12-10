package com.sneakerfriend.app.ui.buscar

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.databinding.FragmentBuscarBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.publicaciones.PublicacionAdapter
import com.sneakerfriend.app.util.Formato

/** Búsqueda de publicaciones de otras personas con filtros de marca, talla y pie. */
class BuscarFragment : Fragment(R.layout.fragment_buscar) {

    private var _binding: FragmentBuscarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BuscarViewModel by viewModels()

    private val adapter = PublicacionAdapter { publicacion ->
        findNavController().navigate(
            R.id.action_global_detalle,
            bundleOf("publicacionId" to publicacion.id)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentBuscarBinding.bind(view)

        binding.lista.adapter = adapter
        binding.botonBuscar.setOnClickListener { buscar() }
        val buscarAlPulsarIntro = TextView.OnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                buscar()
                true
            } else {
                false
            }
        }
        binding.campoMarca.setOnEditorActionListener(buscarAlPulsarIntro)
        binding.campoTalla.setOnEditorActionListener(buscarAlPulsarIntro)

        // La primera vez se proponen mi talla y el pie contrario al mío, y se busca directamente
        viewModel.perfil.observe(viewLifecycleOwner) { perfil ->
            if (!viewModel.filtrosIniciales) {
                viewModel.filtrosIniciales = true
                proponerFiltros(perfil)
                buscar()
            }
        }
        viewModel.pedirPerfil()

        viewModel.resultados.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            binding.botonBuscar.isEnabled = estado !is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Exito -> {
                    adapter.submitList(estado.datos)
                    mostrarMensaje(if (estado.datos.isEmpty()) getString(R.string.sin_resultados) else null)
                }
                is EstadoUi.Error -> {
                    adapter.submitList(emptyList())
                    mostrarMensaje(estado.mensaje)
                }
                else -> mostrarMensaje(null)
            }
        }
    }

    private fun proponerFiltros(perfil: Usuario?) {
        if (perfil == null) return
        Formato.talla(perfil.tallaHabitual)?.let { binding.campoTalla.setText(it) }
        when (perfil.pie?.contrario()) {
            Pie.IZQUIERDO -> binding.grupoPie.check(R.id.chip_izquierdo)
            Pie.DERECHO -> binding.grupoPie.check(R.id.chip_derecho)
            null -> Unit
        }
    }

    private fun buscar() {
        val pie = when (binding.grupoPie.checkedChipId) {
            R.id.chip_izquierdo -> Pie.IZQUIERDO
            R.id.chip_derecho -> Pie.DERECHO
            else -> null
        }
        viewModel.buscar(binding.campoMarca.text.toString(), binding.campoTalla.text.toString(), pie)
    }

    private fun mostrarMensaje(texto: String?) {
        binding.textoMensaje.isVisible = texto != null
        binding.textoMensaje.text = texto
    }

    private fun Pie.contrario(): Pie = if (this == Pie.IZQUIERDO) Pie.DERECHO else Pie.IZQUIERDO

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lista.adapter = null
        _binding = null
    }
}
