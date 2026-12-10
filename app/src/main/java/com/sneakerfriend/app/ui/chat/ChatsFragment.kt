package com.sneakerfriend.app.ui.chat

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.databinding.FragmentChatsBinding
import com.sneakerfriend.app.ui.EstadoUi
import kotlinx.coroutines.launch

/**
 * Pestaña Chats: todas las conversaciones, la más reciente arriba.
 * Los datos vienen de MonitorMensajes, que MainActivity refresca cada 15 segundos.
 */
class ChatsFragment : Fragment(R.layout.fragment_chats) {

    private var _binding: FragmentChatsBinding? = null
    private val binding get() = _binding!!

    private val monitor = ServiceLocator.monitorMensajes

    private val adapter = ChatResumenAdapter { chat ->
        findNavController().navigate(R.id.action_global_chat, bundleOf("acuerdoId" to chat.acuerdoId))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentChatsBinding.bind(view)

        binding.lista.adapter = adapter
        binding.refrescar.setOnRefreshListener { refrescar() }

        monitor.chats.observe(viewLifecycleOwner) { estado ->
            binding.textoError.isVisible = estado is EstadoUi.Error
            when (estado) {
                is EstadoUi.Exito -> {
                    adapter.submitList(estado.datos)
                    binding.textoVacio.isVisible = estado.datos.isEmpty()
                }
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                else -> Unit
            }
        }
    }

    /** Al entrar en la pestaña (o al volver de un chat) se actualiza al momento. */
    override fun onResume() {
        super.onResume()
        refrescar()
    }

    private fun refrescar() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.refrescar.isRefreshing = true
            monitor.actualizar()
            _binding?.refrescar?.isRefreshing = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lista.adapter = null
        _binding = null
    }
}
