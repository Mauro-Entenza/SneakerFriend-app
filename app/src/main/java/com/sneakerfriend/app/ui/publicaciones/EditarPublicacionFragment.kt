package com.sneakerfriend.app.ui.publicaciones

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.ModeloCalzado
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.databinding.DialogoNuevoModeloBinding
import com.sneakerfriend.app.databinding.FragmentEditarPublicacionBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Formato

/** Formulario para crear (publicacionId = -1) o editar una publicación. */
class EditarPublicacionFragment : Fragment(R.layout.fragment_editar_publicacion) {

    private var _binding: FragmentEditarPublicacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditarPublicacionViewModel by viewModels()

    /** null si es una publicación nueva. */
    private val publicacionId: Long?
        get() = arguments?.getLong("publicacionId", -1L)?.takeIf { it > 0 }

    private var modelos: List<ModeloCalzado> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentEditarPublicacionBinding.bind(view)

        if (publicacionId != null) {
            (requireActivity() as AppCompatActivity).supportActionBar?.title =
                getString(R.string.titulo_editar_publicacion)
            binding.botonGuardar.setText(R.string.boton_guardar)
        }

        binding.campoModelo.setOnItemClickListener { _, _, posicion, _ ->
            viewModel.modeloSeleccionadoId = modelos.getOrNull(posicion)?.id
        }
        binding.botonAnadirModelo.setOnClickListener { mostrarDialogoNuevoModelo() }
        binding.botonGuardar.setOnClickListener {
            viewModel.guardar(
                publicacionId = publicacionId,
                tallaTexto = binding.campoTalla.text.toString(),
                pie = pieSeleccionado(),
                descripcion = binding.campoDescripcion.text.toString()
            )
        }

        observar()
        viewModel.cargar(publicacionId)
    }

    private fun observar() {
        viewModel.modelos.observe(viewLifecycleOwner) { lista ->
            modelos = lista
            // setSimpleItems muestra siempre la lista completa (sin filtrar por lo escrito)
            binding.campoModelo.setSimpleItems(lista.map { it.nombreCompleto }.toTypedArray())
            mostrarModeloSeleccionado()
        }

        viewModel.inicial.observe(viewLifecycleOwner) { estado ->
            binding.progreso.isVisible = estado is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Exito -> if (!viewModel.formularioRellenado) {
                    viewModel.formularioRellenado = true
                    rellenar(estado.datos)
                }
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
                    alGuardar(estado.datos.id)
                }
                else -> binding.textoError.isVisible = false
            }
        }

        viewModel.mensaje.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun rellenar(datos: EditarPublicacionViewModel.DatosIniciales) {
        datos.modeloId?.let { viewModel.modeloSeleccionadoId = it }
        mostrarModeloSeleccionado()
        binding.campoTalla.setText(Formato.talla(datos.talla) ?: "")
        binding.campoDescripcion.setText(datos.descripcion ?: "")
        when (datos.pie) {
            Pie.IZQUIERDO -> binding.grupoPie.check(R.id.boton_pie_izquierdo)
            Pie.DERECHO -> binding.grupoPie.check(R.id.boton_pie_derecho)
            null -> Unit
        }
    }

    /** Escribe en el desplegable el nombre del modelo elegido (sin abrir la lista). */
    private fun mostrarModeloSeleccionado() {
        val elegido = modelos.find { it.id == viewModel.modeloSeleccionadoId } ?: return
        binding.campoModelo.setText(elegido.nombreCompleto, false)
    }

    private fun alGuardar(idGuardada: Long) {
        if (publicacionId == null) {
            // Nueva: se abre su detalle para ver las coincidencias al momento
            Toast.makeText(requireContext(), R.string.publicacion_creada, Toast.LENGTH_SHORT).show()
            findNavController().navigate(
                R.id.action_editar_to_detalle,
                bundleOf("publicacionId" to idGuardada)
            )
        } else {
            Toast.makeText(requireContext(), R.string.publicacion_guardada, Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    private fun mostrarDialogoNuevoModelo() {
        val dialogo = DialogoNuevoModeloBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.titulo_nuevo_modelo)
            .setView(dialogo.root)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.boton_anadir) { _, _ ->
                viewModel.crearModelo(
                    dialogo.campoMarca.text.toString(),
                    dialogo.campoModelo.text.toString()
                )
            }
            .show()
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
