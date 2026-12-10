package com.sneakerfriend.app.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.data.model.Mensaje
import com.sneakerfriend.app.util.Evento
import kotlinx.coroutines.launch

/**
 * Chat sencillo: la pantalla pide los mensajes cada pocos segundos mientras está abierta.
 * Al pedirlos, la API marca como leídos los que ha recibido el usuario.
 */
class ChatViewModel : ViewModel() {

    private val acuerdoRepository = ServiceLocator.acuerdoRepository

    private val _acuerdo = MutableLiveData<Acuerdo?>()
    val acuerdo: LiveData<Acuerdo?> = _acuerdo

    private val _mensajes = MutableLiveData<List<Mensaje>?>()
    val mensajes: LiveData<List<Mensaje>?> = _mensajes

    private val _enviando = MutableLiveData(false)
    val enviando: LiveData<Boolean> = _enviando

    /** Se emite cuando el mensaje se ha enviado, para vaciar la caja de texto. */
    private val _enviado = MutableLiveData<Evento<Unit>>()
    val enviado: LiveData<Evento<Unit>> = _enviado

    private val _error = MutableLiveData<Evento<String>>()
    val error: LiveData<Evento<String>> = _error

    private var ultimoErrorMostrado: String? = null

    fun cargarAcuerdo(id: Long) {
        viewModelScope.launch {
            (acuerdoRepository.detalle(id) as? Resultado.Exito)?.let {
                if (it.datos != _acuerdo.value) _acuerdo.value = it.datos
            }
        }
    }

    /** Avanza el acuerdo desde el aviso del chat (por ejemplo, "Ya está comprado"). */
    fun cambiarEstado(id: Long, nuevo: EstadoAcuerdo) {
        viewModelScope.launch {
            when (val r = acuerdoRepository.cambiarEstado(id, nuevo)) {
                is Resultado.Exito -> _acuerdo.value = r.datos
                is Resultado.Error -> _error.value = Evento(r.mensaje)
            }
        }
    }

    fun refrescar(id: Long) {
        cargarAcuerdo(id) // por si la otra persona ha cambiado el estado
        viewModelScope.launch {
            when (val r = acuerdoRepository.mensajes(id)) {
                is Resultado.Exito -> {
                    ultimoErrorMostrado = null
                    if (r.datos != _mensajes.value) _mensajes.value = r.datos
                }
                is Resultado.Error -> {
                    // Al refrescar cada pocos segundos, el mismo error solo se muestra una vez
                    if (r.mensaje != ultimoErrorMostrado) {
                        ultimoErrorMostrado = r.mensaje
                        _error.value = Evento(r.mensaje)
                    }
                }
            }
        }
    }

    fun enviar(id: Long, texto: String) {
        if (texto.isBlank() || _enviando.value == true) return
        _enviando.value = true
        viewModelScope.launch {
            when (val r = acuerdoRepository.enviarMensaje(id, texto)) {
                is Resultado.Exito -> {
                    _mensajes.value = _mensajes.value.orEmpty() + r.datos
                    _enviado.value = Evento(Unit)
                }
                is Resultado.Error -> _error.value = Evento(r.mensaje)
            }
            _enviando.value = false
        }
    }
}
