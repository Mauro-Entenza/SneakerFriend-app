package com.sneakerfriend.app.ui.auth

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.databinding.FragmentRegistroBinding
import com.sneakerfriend.app.ui.EstadoUi

class RegistroFragment : Fragment(R.layout.fragment_registro) {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegistroViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentRegistroBinding.bind(view)

        binding.botonCrearCuenta.setOnClickListener {
            viewModel.registrar(
                nombre = binding.campoNombre.text.toString(),
                email = binding.campoEmail.text.toString(),
                password = binding.campoPassword.text.toString(),
                repetir = binding.campoRepetirPassword.text.toString(),
                aceptaPrivacidad = binding.checkPrivacidad.isChecked
            )
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            binding.botonCrearCuenta.isEnabled = estado !is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error

            when (estado) {
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                is EstadoUi.Exito -> {
                    viewModel.exitoGestionado()
                    // Cuenta creada: el siguiente paso es indicar pie y talla
                    findNavController().navigate(R.id.action_registro_to_configurar)
                }
                else -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
