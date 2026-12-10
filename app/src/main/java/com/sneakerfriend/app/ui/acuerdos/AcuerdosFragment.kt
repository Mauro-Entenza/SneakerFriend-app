package com.sneakerfriend.app.ui.acuerdos

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.databinding.FragmentAcuerdosBinding
import com.sneakerfriend.app.ui.EstadoUi

/** Pestaña Acuerdos: propuestos y recibidos, del más reciente al más antiguo. */
class AcuerdosFragment : Fragment(R.layout.fragment_acuerdos) {

    private var _binding: FragmentAcuerdosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AcuerdosViewModel by viewModels()

    private val adapter = AcuerdoAdapter { acuerdo ->
        findNavController().navigate(
            R.id.action_global_detalle_acuerdo,
            bundleOf("acuerdoId" to acuerdo.id)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAcuerdosBinding.bind(view)

        binding.lista.adapter = adapter
        binding.refrescar.setOnRefreshListener { viewModel.cargar() }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.refrescar.isRefreshing = estado is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error
            when (estado) {
                is EstadoUi.Exito -> {
                    adapter.submitList(estado.datos)
                    binding.textoVacio.isVisible = estado.datos.isEmpty()
                }
                is EstadoUi.Error -> {
                    binding.textoError.text = estado.mensaje
                    binding.textoVacio.isVisible = false
                }
                else -> Unit
            }
        }
    }

    /** Se recarga al volver, para ver estados y mensajes nuevos. */
    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lista.adapter = null
        _binding = null
    }
}
