package com.sneakerfriend.app.ui.acuerdos

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.EntradaHistorial
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.databinding.FragmentDetalleAcuerdoBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Etiquetas
import com.sneakerfriend.app.util.FormatoAcuerdo
import com.sneakerfriend.app.util.pintarEtiqueta

/**
 * Detalle de un acuerdo. Los botones de acción salen de "accionesDisponibles",
 * que calcula la API según el estado y el papel de cada usuario.
 */
class DetalleAcuerdoFragment : Fragment(R.layout.fragment_detalle_acuerdo) {

    private var _binding: FragmentDetalleAcuerdoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetalleAcuerdoViewModel by viewModels()

    private val acuerdoId: Long
        get() = requireArguments().getLong("acuerdoId")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDetalleAcuerdoBinding.bind(view)

        binding.refrescar.setOnRefreshListener { viewModel.cargar(acuerdoId) }
        binding.botonChat.setOnClickListener {
            findNavController().navigate(R.id.action_detalleAcuerdo_to_chat, bundleOf("acuerdoId" to acuerdoId))
        }
        binding.botonHistorial.setOnClickListener { viewModel.pedirHistorial(acuerdoId) }

        viewModel.acuerdo.observe(viewLifecycleOwner) { estado ->
            binding.refrescar.isRefreshing = estado is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error
            when (estado) {
                is EstadoUi.Exito -> pintar(estado.datos)
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                else -> Unit
            }
        }

        viewModel.cambiando.observe(viewLifecycleOwner) { cambiando ->
            binding.progresoAccion.isVisible = cambiando
            binding.contenedorAcciones.isEnabled = !cambiando
            for (i in 0 until binding.contenedorAcciones.childCount) {
                binding.contenedorAcciones.getChildAt(i).isEnabled = !cambiando
            }
        }

        viewModel.mensaje.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }

        viewModel.historial.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let { mostrarHistorial(it) }
        }
    }

    /** Se recarga al volver del chat o al abrir la pantalla. */
    override fun onResume() {
        super.onResume()
        viewModel.cargar(acuerdoId)
    }

    private fun pintar(a: Acuerdo) {
        binding.contenido.visibility = View.VISIBLE

        binding.textoModelo.text = a.modelo.nombreCompleto
        binding.etiquetaEstado.pintarEtiqueta(FormatoAcuerdo.estado(a.estado), Etiquetas.de(a.estado))
        binding.textoTalla.text = getString(R.string.talla_valor, Formato.talla(a.talla))
        binding.textoMiPie.text = getString(R.string.te_quedas_pie, Formato.pie(a.miPie)?.lowercase())

        binding.textoOtro.text = listOfNotNull(a.otroUsuario.nombre, a.otroUsuario.ciudad).joinToString(" · ")
        binding.textoEmail.isVisible = a.otroUsuario.email != null
        binding.textoEmail.text = a.otroUsuario.email

        binding.textoExplicacion.text = FormatoAcuerdo.explicacion(a)

        binding.botonChat.text = if (a.mensajesSinLeer > 0) {
            getString(R.string.boton_chat_sin_leer, a.mensajesSinLeer.toInt())
        } else {
            getString(R.string.boton_chat)
        }

        pintarAcciones(a.accionesDisponibles)
    }

    /** Un botón por cada acción permitida. Las destructivas (rechazar, cancelar) van con borde y piden confirmación. */
    private fun pintarAcciones(acciones: List<EstadoAcuerdo>) {
        val contenedor = binding.contenedorAcciones
        contenedor.removeAllViews()

        acciones.forEach { accion ->
            val destructiva = FormatoAcuerdo.esDestructiva(accion)
            val boton = if (destructiva) {
                MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
            } else {
                MaterialButton(requireContext())
            }
            boton.text = FormatoAcuerdo.accion(accion)
            boton.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (8 * resources.displayMetrics.density).toInt() }

            boton.setOnClickListener {
                if (destructiva) confirmar(accion) else viewModel.cambiarEstado(acuerdoId, accion)
            }
            contenedor.addView(boton)
        }
    }

    private fun confirmar(accion: EstadoAcuerdo) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(FormatoAcuerdo.accion(accion))
            .setMessage(R.string.confirmar_accion)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.si) { _, _ -> viewModel.cambiarEstado(acuerdoId, accion) }
            .show()
    }

    private fun mostrarHistorial(entradas: List<EntradaHistorial>) {
        val lineas = entradas.map {
            "${FormatoAcuerdo.fechaHora(it.fecha)} · ${FormatoAcuerdo.estado(it.estado)} · ${it.usuarioNombre}"
        }
        val dialogo = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.boton_historial)
            .setPositiveButton(android.R.string.ok, null)
        if (lineas.isEmpty()) {
            dialogo.setMessage(R.string.sin_historial)
        } else {
            dialogo.setItems(lineas.toTypedArray(), null)
        }
        dialogo.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
