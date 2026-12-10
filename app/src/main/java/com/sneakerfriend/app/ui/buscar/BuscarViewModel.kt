package com.sneakerfriend.app.ui.buscar

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Formato
import kotlinx.coroutines.launch

class BuscarViewModel : ViewModel() {

    private val publicacionRepository = ServiceLocator.publicacionRepository
    private val usuarioRepository = ServiceLocator.usuarioRepository

    private val _resultados = MutableLiveData<EstadoUi<List<Publicacion>>>(EstadoUi.Inactivo)
    val resultados: LiveData<EstadoUi<List<Publicacion>>> = _resultados

    /** Perfil del usuario, para proponer los filtros iniciales (una sola vez). */
    private val _perfil = MutableLiveData<Usuario?>()
    val perfil: LiveData<Usuario?> = _perfil

    var filtrosIniciales = false
    private var perfilPedido = false

    fun pedirPerfil() {
        if (perfilPedido) return
        perfilPedido = true
        viewModelScope.launch {
            _perfil.value = (usuarioRepository.miPerfil() as? Resultado.Exito)?.datos
        }
    }

    fun buscar(marca: String, tallaTexto: String, pie: Pie?) {
        val talla = if (tallaTexto.isBlank()) null else Formato.leerTalla(tallaTexto)
        if (tallaTexto.isNotBlank() && talla == null) {
            _resultados.value = EstadoUi.Error("La talla no es válida (por ejemplo 42 o 42,5)")
            return
        }
        _resultados.value = EstadoUi.Cargando
        viewModelScope.launch {
            _resultados.value = publicacionRepository.buscar(marca, talla, pie).aEstadoUi()
        }
    }
}
