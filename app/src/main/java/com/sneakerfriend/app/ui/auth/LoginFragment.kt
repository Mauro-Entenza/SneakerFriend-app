package com.sneakerfriend.app.ui.auth

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.databinding.FragmentLoginBinding
import com.sneakerfriend.app.ui.EstadoUi

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        binding.botonEntrar.setOnClickListener { entrar() }
        binding.campoPassword.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_DONE) {
                entrar()
                true
            } else {
                false
            }
        }
        binding.enlaceRegistro.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registro)
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            binding.botonEntrar.isEnabled = estado !is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error

            when (estado) {
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                is EstadoUi.Exito -> {
                    viewModel.exitoGestionado()
                    irTrasLogin(estado.datos)
                }
                else -> Unit
            }
        }
    }

    private fun entrar() {
        viewModel.login(
            binding.campoEmail.text.toString(),
            binding.campoPassword.text.toString()
        )
    }

    /** Si el usuario aún no ha indicado su pie y talla, se le lleva a configurar el perfil. */
    private fun irTrasLogin(usuario: Usuario) {
        val accion = if (usuario.perfilCompleto) R.id.action_login_to_inicio else R.id.action_login_to_configurar
        findNavController().navigate(accion)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
