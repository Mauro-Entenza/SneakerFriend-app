package com.sneakerfriend.app.ui.publicaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

class MisPublicacionesViewModel : ViewModel() {

    private val publicacionRepository = ServiceLocator.publicacionRepository
    private val usuarioRepository = ServiceLocator.usuarioRepository

    /** Primera coincidencia encontrada, para el aviso "¡Tienes pareja de par!". */
    data class Pareja(val miPublicacion: Publicacion, val suya: Publicacion)

    private val _estado = MutableLiveData<EstadoUi<List<Publicacion>>>(EstadoUi.Inactivo)
    val estado: LiveData<EstadoUi<List<Publicacion>>> = _estado

    private val _perfil = MutableLiveData<Usuario?>()
    val perfil: LiveData<Usuario?> = _perfil

    private val _coincidencias = MutableLiveData<Map<Long, Int>>(emptyMap())
    val coincidencias: LiveData<Map<Long, Int>> = _coincidencias

    private val _pareja = MutableLiveData<Pareja?>()
    val pareja: LiveData<Pareja?> = _pareja

    fun cargar() {
        _estado.value = EstadoUi.Cargando
        viewModelScope.launch {
            val resultado = publicacionRepository.mias()
            _estado.value = resultado.aEstadoUi()

            (usuarioRepository.miPerfil() as? Resultado.Exito)?.let { _perfil.value = it.datos }

            val publicaciones = (resultado as? Resultado.Exito)?.datos ?: return@launch
            cargarCoincidencias(publicaciones)
        }
    }

    /** Pide a la vez las coincidencias de cada publicación activa. */
    private suspend fun cargarCoincidencias(publicaciones: List<Publicacion>) {
        val activas = publicaciones.filter { it.estado == EstadoPublicacion.ACTIVA }
        val porPublicacion = activas.map { pub ->
            viewModelScope.async {
                val lista = (publicacionRepository.coincidencias(pub.id) as? Resultado.Exito)?.datos.orEmpty()
                pub to lista
            }
        }.awaitAll()

        _coincidencias.value = porPublicacion.associate { (pub, lista) -> pub.id to lista.size }
        _pareja.value = porPublicacion.firstOrNull { it.second.isNotEmpty() }
            ?.let { (pub, lista) -> Pareja(pub, lista.first()) }
    }
}
