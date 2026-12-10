package com.sneakerfriend.app.ui.perfil

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.databinding.FragmentConfigurarPerfilBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Formato

/**
 * Formulario de pie, talla y ciudad.
 * - Tras registrarse (primeraVez = true): al guardar se va a Inicio.
 * - Desde "Mi perfil" (primeraVez = false): al guardar se vuelve atrás.
 */
class ConfigurarPerfilFragment : Fragment(R.layout.fragment_configurar_perfil) {

    private var _binding: FragmentConfigurarPerfilBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerfilViewModel by viewModels()

    private val primeraVez: Boolean
        get() = arguments?.getBoolean("primeraVez") ?: false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentConfigurarPerfilBinding.bind(view)

        binding.botonGuardar.setOnClickListener {
            viewModel.guardar(
                nombre = binding.campoNombre.text.toString(),
                pie = pieSeleccionado(),
                tallaTexto = binding.campoTalla.text.toString(),
                ciudad = binding.campoCiudad.text.toString()
            )
        }

        // Al girar la pantalla los campos conservan lo escrito; no se vuelven a rellenar
        val restaurada = savedInstanceState != null

        // Rellenar el formulario con los datos actuales
        viewModel.perfil.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Exito -> if (!restaurada) rellenar(estado.datos)
                is EstadoUi.Error -> mostrarError(estado.mensaje)
                else -> Unit
            }
        }

        viewModel.guardado.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            binding.botonGuardar.isEnabled = estado !is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Error -> mostrarError(estado.mensaje)
                is EstadoUi.Exito -> {
                    viewModel.guardadoGestionado()
                    Toast.makeText(requireContext(), R.string.perfil_guardado, Toast.LENGTH_SHORT).show()
                    if (primeraVez) {
                        findNavController().navigate(R.id.action_configurar_to_inicio)
                    } else {
                        findNavController().popBackStack()
                    }
                }
                else -> binding.textoError.isVisible = false
            }
        }

        if (savedInstanceState == null) {
            viewModel.cargar()
        }
    }

    private fun rellenar(usuario: Usuario) {
        binding.campoNombre.setText(usuario.nombre)
        binding.campoTalla.setText(Formato.talla(usuario.tallaHabitual) ?: "")
        binding.campoCiudad.setText(usuario.ciudad ?: "")
        when (usuario.pie) {
            Pie.IZQUIERDO -> binding.grupoPie.check(R.id.boton_pie_izquierdo)
            Pie.DERECHO -> binding.grupoPie.check(R.id.boton_pie_derecho)
            null -> binding.grupoPie.clearChecked()
        }
    }

    private fun pieSeleccionado(): Pie? = when (binding.grupoPie.checkedButtonId) {
        R.id.boton_pie_izquierdo -> Pie.IZQUIERDO
        R.id.boton_pie_derecho -> Pie.DERECHO
        else -> null
    }

    private fun mostrarError(mensaje: String) {
        binding.textoError.text = mensaje
        binding.textoError.isVisible = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
