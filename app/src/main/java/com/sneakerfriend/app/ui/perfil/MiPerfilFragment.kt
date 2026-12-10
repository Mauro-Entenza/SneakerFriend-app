package com.sneakerfriend.app.ui.perfil

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.sneakerfriend.app.R
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.databinding.DialogoEliminarCuentaBinding
import com.sneakerfriend.app.databinding.FragmentMiPerfilBinding
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Fotos
import com.sneakerfriend.app.util.ModoTema
import com.sneakerfriend.app.util.PreferenciaTema

class MiPerfilFragment : Fragment(R.layout.fragment_mi_perfil) {

    private var _binding: FragmentMiPerfilBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerfilViewModel by viewModels()

    private var tieneFoto = false

    /** Selector de fotos de Android: no necesita pedir permisos de galería. */
    private val elegirFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.subirFoto(requireContext(), uri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMiPerfilBinding.bind(view)

        binding.refrescar.setOnRefreshListener { viewModel.cargar() }
        binding.botonEditar.setOnClickListener {
            findNavController().navigate(R.id.action_miPerfil_to_configurar)
        }
        binding.botonCerrarSesion.setOnClickListener { confirmarCierreSesion() }
        binding.botonEliminarCuenta.setOnClickListener { confirmarEliminarCuenta() }
        binding.contenedorAvatar.setOnClickListener { opcionesFoto() }
        binding.botonCamara.setOnClickListener { opcionesFoto() }
        prepararSelectorTema()

        viewModel.perfil.observe(viewLifecycleOwner) { estado ->
            binding.refrescar.isRefreshing = estado is EstadoUi.Cargando
            binding.textoError.isVisible = estado is EstadoUi.Error
            when (estado) {
                is EstadoUi.Exito -> pintar(estado.datos)
                is EstadoUi.Error -> binding.textoError.text = estado.mensaje
                else -> Unit
            }
        }

        viewModel.baja.observe(viewLifecycleOwner) { estado ->
            binding.botonEliminarCuenta.isEnabled = estado !is EstadoUi.Cargando
            when (estado) {
                is EstadoUi.Exito -> {
                    viewModel.bajaGestionada()
                    Toast.makeText(requireContext(), R.string.cuenta_eliminada, Toast.LENGTH_LONG).show()
                    findNavController().navigate(R.id.action_global_login)
                }
                is EstadoUi.Error -> {
                    viewModel.bajaGestionada()
                    Toast.makeText(requireContext(), estado.mensaje, Toast.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }

        viewModel.foto.observe(viewLifecycleOwner) { estado ->
            val subiendo = estado is EstadoUi.Cargando
            binding.progresoFoto.isVisible = subiendo
            binding.botonCamara.isEnabled = !subiendo
            when (estado) {
                is EstadoUi.Exito -> {
                    viewModel.fotoGestionada()
                    val mensaje = if (estado.datos.fotoUrl != null) R.string.foto_actualizada else R.string.foto_quitada
                    Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
                }
                is EstadoUi.Error -> {
                    viewModel.fotoGestionada()
                    Toast.makeText(requireContext(), estado.mensaje, Toast.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }
    }

    /** Se recarga cada vez que se vuelve a esta pantalla (por ejemplo, tras editar el perfil). */
    override fun onResume() {
        super.onResume()
        viewModel.cargar()
    }

    private fun pintar(usuario: Usuario) {
        tieneFoto = usuario.fotoUrl != null
        Fotos.mostrarAvatar(binding.foto, binding.avatar, usuario.nombre, usuario.fotoUrl)
        binding.textoNombre.text = usuario.nombre
        binding.textoEmail.text = usuario.email

        // Las etiquetas solo aparecen si el dato está rellenado
        binding.textoPie.isVisible = usuario.pie != null
        binding.textoPie.text = getString(R.string.pie_valor, Formato.pie(usuario.pie)?.lowercase())
        binding.textoTalla.isVisible = usuario.tallaHabitual != null
        binding.textoTalla.text = getString(R.string.talla_valor, Formato.talla(usuario.tallaHabitual))
        binding.textoCiudad.isVisible = !usuario.ciudad.isNullOrBlank()
        binding.textoCiudad.text = usuario.ciudad
    }

    /** Sin foto: se abre el selector directamente. Con foto: elegir otra o quitarla. */
    private fun opcionesFoto() {
        if (!tieneFoto) {
            abrirSelector()
            return
        }
        val opciones = arrayOf(getString(R.string.elegir_foto), getString(R.string.quitar_foto))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.foto_perfil)
            .setItems(opciones) { _, cual ->
                if (cual == 0) abrirSelector() else viewModel.quitarFoto()
            }
            .show()
    }

    private fun abrirSelector() {
        elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    /** Automático / Claro / Oscuro. El cambio se aplica al momento en toda la app. */
    private fun prepararSelectorTema() {
        val botones = mapOf(
            ModoTema.AUTOMATICO to R.id.boton_tema_automatico,
            ModoTema.CLARO to R.id.boton_tema_claro,
            ModoTema.OSCURO to R.id.boton_tema_oscuro
        )
        binding.grupoTema.check(botones.getValue(PreferenciaTema.leer(requireContext())))

        binding.grupoTema.addOnButtonCheckedListener { _, botonId, marcado ->
            if (!marcado) return@addOnButtonCheckedListener
            val modo = botones.entries.first { it.value == botonId }.key
            if (modo != PreferenciaTema.leer(requireContext())) {
                PreferenciaTema.guardar(requireContext(), modo)
            }
        }
    }

    private fun confirmarCierreSesion() {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(R.string.confirmar_cerrar_sesion)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.boton_cerrar_sesion) { _, _ ->
                viewModel.cerrarSesion()
                findNavController().navigate(R.id.action_global_login)
            }
            .show()
    }

    /** Explica qué pasará y pide la contraseña antes de eliminar la cuenta. */
    private fun confirmarEliminarCuenta() {
        val dialogo = DialogoEliminarCuentaBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.titulo_eliminar_cuenta)
            .setView(dialogo.root)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.boton_eliminar) { _, _ ->
                viewModel.eliminarCuenta(dialogo.campoPassword.text?.toString().orEmpty())
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
