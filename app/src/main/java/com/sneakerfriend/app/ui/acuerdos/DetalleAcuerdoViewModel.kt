package com.sneakerfriend.app.ui.acuerdos

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.EntradaHistorial
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Evento
import kotlinx.coroutines.launch

class DetalleAcuerdoViewModel : ViewModel() {

    private val acuerdoRepository = ServiceLocator.acuerdoRepository

    private val _acuerdo = MutableLiveData<EstadoUi<Acuerdo>>(EstadoUi.Inactivo)
    val acuerdo: LiveData<EstadoUi<Acuerdo>> = _acuerdo

    private val _cambiando = MutableLiveData(false)
    val cambiando: LiveData<Boolean> = _cambiando

    private val _mensaje = MutableLiveData<Evento<String>>()
    val mensaje: LiveData<Evento<String>> = _mensaje

    private val _historial = MutableLiveData<Evento<List<EntradaHistorial>>>()
    val historial: LiveData<Evento<List<EntradaHistorial>>> = _historial

    fun cargar(id: Long) {
        // Si ya se está mostrando, se recarga sin vaciar la pantalla
        if (_acuerdo.value !is EstadoUi.Exito) _acuerdo.value = EstadoUi.Cargando
        viewModelScope.launch {
            _acuerdo.value = acuerdoRepository.detalle(id).aEstadoUi()
        }
    }

    fun cambiarEstado(id: Long, nuevo: EstadoAcuerdo) {
        _cambiando.value = true
        viewModelScope.launch {
            when (val r = acuerdoRepository.cambiarEstado(id, nuevo)) {
                is Resultado.Exito -> _acuerdo.value = EstadoUi.Exito(r.datos)
                is Resultado.Error -> _mensaje.value = Evento(r.mensaje)
            }
            _cambiando.value = false
        }
    }

    fun pedirHistorial(id: Long) {
        viewModelScope.launch {
            when (val r = acuerdoRepository.historial(id)) {
                is Resultado.Exito -> _historial.value = Evento(r.datos)
                is Resultado.Error -> _mensaje.value = Evento(r.mensaje)
            }
        }
    }
}
