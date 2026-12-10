package com.sneakerfriend.app.ui.publicaciones

import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.sneakerfriend.app.R
import com.sneakerfriend.app.ServiceLocator
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.databinding.FragmentMisPublicacionesBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Fotos

/** Pantalla de Inicio: saludo, aviso de coincidencias, mis publicaciones y el botón para crear. */
class MisPublicacionesFragment : Fragment(R.layout.fragment_mis_publicaciones) {

    private var _binding: FragmentMisPublicacionesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MisPublicacionesViewModel by viewModels()

    private val adapter = PublicacionAdapter { publicacion -> abrirDetalle(publicacion.id) }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMisPublicacionesBinding.bind(view)

        // Nombre guardado en la sesión: se ve al momento, sin esperar a la API
        val nombre = ServiceLocator.sessionManager.nombre
        binding.textoNombre.text = nombre
        binding.avatar.text = Formato.inicial(nombre)

        binding.lista.adapter = adapter
        binding.refrescar.setOnRefreshListener { viewModel.cargar() }
        binding.botonNueva.setOnClickListener {
            findNavController().navigate(R.id.action_inicio_to_editar)
        }
        // El círculo de arriba lleva a la pestaña Perfil (igual que la barra inferior)
        binding.botonPerfil.setOnClickListener {
            requireActivity().findViewById<BottomNavigationView>(R.id.barra_inferior)
                .selectedItemId = R.id.miPerfilFragment
        }

        viewModel.estado.observe(viewLifecycleOwner) { estado ->
            binding.refrescar.isRefreshing = estado is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error

            when (estado) {
                is EstadoUi.Exito -> {
                    adapter.submitList(estado.datos)
                    binding.textoVacio.isVisible = estado.datos.isEmpty()
                    binding.textoContador.text = estado.datos.size.toString()
                }
                is EstadoUi.Error -> {
                    binding.textoError.text = estado.mensaje
                    binding.textoVacio.isVisible = false
                }
                else -> Unit
            }
        }

        viewModel.perfil.observe(viewLifecycleOwner) { perfil -> perfil?.let { pintarPerfil(it) } }

        viewModel.coincidencias.observe(viewLifecycleOwner) { mapa -> adapter.coincidencias = mapa }

        viewModel.pareja.observe(viewLifecycleOwner) { pareja ->
            binding.avisoPareja.isVisible = pareja != null
            if (pareja == null) return@observe
            binding.textoAviso.text = getString(
                R.string.aviso_pareja_texto,
                pareja.suya.autor.nombre,
                Formato.pie(pareja.suya.pie)?.lowercase(),
                pareja.miPublicacion.modelo.modelo
            )
            binding.avisoPareja.setOnClickListener { abrirDetalle(pareja.miPublicacion.id) }
        }
    }

    /** Se recarga al volver a la pantalla (por ejemplo, tras crear o cerrar una publicación). */
    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    private fun pintarPerfil(usuario: Usuario) {
        binding.textoNombre.text = usuario.nombre
        Fotos.mostrarAvatar(binding.foto, binding.avatar, usuario.nombre, usuario.fotoUrl)

        val pie = usuario.pie ?: return
        binding.insigniaPie.isVisible = true
        binding.insigniaPie.text = Formato.letra(pie)
        if (pie == Pie.DERECHO) {
            binding.insigniaPie.setBackgroundResource(R.drawable.fondo_pie_r)
            binding.insigniaPie.setTextColor(ContextCompat.getColor(requireContext(), R.color.tinta))
        }
        binding.filaMiPie.isVisible = true
        binding.chipPie.text = getString(R.string.necesito_pie, Formato.pie(pie)?.lowercase())
        binding.chipTalla.text = getString(R.string.talla_valor, Formato.talla(usuario.tallaHabitual))
    }

    private fun abrirDetalle(publicacionId: Long) {
        findNavController().navigate(R.id.action_global_detalle, bundleOf("publicacionId" to publicacionId))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.lista.adapter = null
        _binding = null
    }
}
