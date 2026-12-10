package com.sneakerfriend.app.ui.chat

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.sneakerfriend.app.R
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.databinding.FragmentChatBinding
import com.sneakerfriend.app.notificaciones.ChatVisible
import com.sneakerfriend.app.util.FormatoAcuerdo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ChatFragment : Fragment(R.layout.fragment_chat) {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ChatViewModel by viewModels()
    private val adapter = MensajeAdapter()

    private val acuerdoId: Long
        get() = requireArguments().getLong("acuerdoId")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentChatBinding.bind(view)

        // Los mensajes nuevos aparecen abajo, como en cualquier chat
        binding.lista.layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        binding.lista.adapter = adapter

        binding.botonEnviar.setOnClickListener {
            viewModel.enviar(acuerdoId, binding.campoMensaje.text.toString())
        }

        viewModel.acuerdo.observe(viewLifecycleOwner) { acuerdo ->
            if (acuerdo == null) return@observe
            (requireActivity() as AppCompatActivity).supportActionBar?.title =
                getString(R.string.chat_con, acuerdo.otroUsuario.nombre)
            binding.barraEscribir.isVisible = acuerdo.chatAbierto
            binding.textoSoloLectura.isVisible = !acuerdo.chatAbierto
            pintarPaso(acuerdo)
        }

        viewModel.mensajes.observe(viewLifecycleOwner) { mensajes ->
            if (mensajes == null) return@observe
            binding.textoVacio.isVisible = mensajes.isEmpty()
            adapter.submitList(mensajes) {
                if (mensajes.isNotEmpty()) binding.lista.scrollToPosition(mensajes.size - 1)
            }
        }

        viewModel.enviando.observe(viewLifecycleOwner) { enviando ->
            binding.botonEnviar.isEnabled = !enviando
        }

        viewModel.enviado.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let { binding.campoMensaje.text?.clear() }
        }

        viewModel.error.observe(viewLifecycleOwner) { evento ->
            evento.obtenerSiNoGestionado()?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }

        viewModel.cargarAcuerdo(acuerdoId)

        // Mientras la pantalla está visible, se piden los mensajes cada 5 segundos
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    viewModel.refrescar(acuerdoId)
                    delay(INTERVALO_MS)
                }
            }
        }
    }

    /** Aviso de arriba: en qué punto está el acuerdo y, si toca, el botón para avanzar. */
    private fun pintarPaso(acuerdo: Acuerdo) {
        binding.avisoPaso.isVisible = acuerdo.chatAbierto
        binding.textoPaso.text = FormatoAcuerdo.pasoCorto(acuerdo)

        // La primera acción que no sea rechazar o cancelar (esas están en el detalle del acuerdo)
        val accion = acuerdo.accionesDisponibles.firstOrNull { !FormatoAcuerdo.esDestructiva(it) }
        binding.botonPaso.isVisible = accion != null
        if (accion != null) {
            binding.botonPaso.text = FormatoAcuerdo.accionCorta(accion)
            binding.botonPaso.setOnClickListener { viewModel.cambiarEstado(acuerdoId, accion) }
        }
    }

    /** Mientras el chat está en pantalla no se notifican sus mensajes y se quita su aviso. */
    override fun onResume() {
        super.onResume()
        ChatVisible.acuerdoId = acuerdoId
        ServiceLocator.notificador.quitar(acuerdoId)
    }

    override fun onPause() {
        super.onPause()
        ChatVisible.acuerdoId = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lista.adapter = null
        _binding = null
    }

    private companion object {
        const val INTERVALO_MS = 5_000L
    }
}
