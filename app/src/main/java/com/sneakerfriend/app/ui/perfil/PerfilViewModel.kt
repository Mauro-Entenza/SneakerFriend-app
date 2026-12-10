package com.sneakerfriend.app.ui.perfil

import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.data.repository.AuthRepository
import com.sneakerfriend.app.data.repository.UsuarioRepository
import com.sneakerfriend.app.notificaciones.MonitorMensajes
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Formato
import com.sneakerfriend.app.util.Fotos
import kotlinx.coroutines.launch

/** Lo usan "Mi perfil" (ver) y "Configurar perfil" (editar). */
class PerfilViewModel(
    private val usuarioRepository: UsuarioRepository = ServiceLocator.usuarioRepository,
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
    private val monitorMensajes: MonitorMensajes = ServiceLocator.monitorMensajes
) : ViewModel() {

    private val _perfil = MutableLiveData<EstadoUi<Usuario>>(EstadoUi.Inactivo)
    val perfil: LiveData<EstadoUi<Usuario>> = _perfil

    private val _guardado = MutableLiveData<EstadoUi<Usuario>>(EstadoUi.Inactivo)
    val guardado: LiveData<EstadoUi<Usuario>> = _guardado

    fun cargar() {
        _perfil.value = EstadoUi.Cargando
        viewModelScope.launch {
            _perfil.value = usuarioRepository.miPerfil().aEstadoUi()
        }
    }

    fun guardar(nombre: String, pie: Pie?, tallaTexto: String, ciudad: String) {
        val talla = Formato.leerTalla(tallaTexto)
        val error = when {
            nombre.isBlank() -> "Escribe tu nombre"
            pie == null -> "Elige qué zapato necesitas"
            talla == null -> "Escribe tu talla (por ejemplo 42 o 42,5)"
            talla < 15 || talla > 50 -> "La talla debe estar entre 15 y 50"
            else -> null
        }
        if (error != null || pie == null || talla == null) {
            _guardado.value = EstadoUi.Error(error ?: "Revisa los datos")
            return
        }

        _guardado.value = EstadoUi.Cargando
        viewModelScope.launch {
            _guardado.value = usuarioRepository.actualizarPerfil(nombre, pie, talla, ciudad).aEstadoUi()
        }
    }

    private val _foto = MutableLiveData<EstadoUi<Usuario>>(EstadoUi.Inactivo)
    val foto: LiveData<EstadoUi<Usuario>> = _foto

    /** Reduce la foto elegida, la sube y actualiza el perfil en pantalla. */
    fun subirFoto(context: Context, uri: Uri) {
        _foto.value = EstadoUi.Cargando
        viewModelScope.launch {
            val jpg = try {
                Fotos.preparar(context.applicationContext, uri)
            } catch (e: Exception) {
                _foto.value = EstadoUi.Error("No se ha podido leer la imagen")
                return@launch
            }
            alTerminarFoto(usuarioRepository.subirFoto(jpg).aEstadoUi())
        }
    }

    fun quitarFoto() {
        _foto.value = EstadoUi.Cargando
        viewModelScope.launch { alTerminarFoto(usuarioRepository.borrarFoto().aEstadoUi()) }
    }

    private fun alTerminarFoto(estado: EstadoUi<Usuario>) {
        _foto.value = estado
        if (estado is EstadoUi.Exito) _perfil.value = estado
    }

    fun fotoGestionada() {
        _foto.value = EstadoUi.Inactivo
    }

    private val _baja = MutableLiveData<EstadoUi<Unit>>(EstadoUi.Inactivo)
    val baja: LiveData<EstadoUi<Unit>> = _baja

    /** Si la API confirma la baja, se cierra la sesión en el móvil. */
    fun eliminarCuenta(password: String) {
        if (password.isBlank()) {
            _baja.value = EstadoUi.Error("Escribe tu contraseña para confirmar")
            return
        }
        _baja.value = EstadoUi.Cargando
        viewModelScope.launch {
            val estado = usuarioRepository.eliminarCuenta(password).aEstadoUi()
            if (estado is EstadoUi.Exito) cerrarSesion()
            _baja.value = estado
        }
    }

    fun bajaGestionada() {
        _baja.value = EstadoUi.Inactivo
    }

    fun guardadoGestionado() {
        _guardado.value = EstadoUi.Inactivo
    }

    fun cerrarSesion() {
        authRepository.cerrarSesion()
        monitorMensajes.reiniciar()
    }
}
