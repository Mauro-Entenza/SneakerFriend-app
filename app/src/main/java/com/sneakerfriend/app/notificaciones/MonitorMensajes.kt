package com.sneakerfriend.app.notificaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.ChatResumen
import com.sneakerfriend.app.data.repository.AcuerdoRepository
import com.sneakerfriend.app.ui.EstadoUi

/**
 * Fuente única de la lista de chats. La usan:
 * - MainActivity, que la refresca cada 15 s con la app abierta y pinta el contador de la pestaña Chats.
 * - La pestaña Chats, que la muestra.
 * - El trabajo en segundo plano (cada ~15 min), que solo lanza notificaciones.
 */
class MonitorMensajes(
    private val acuerdoRepository: AcuerdoRepository,
    private val notificador: NotificadorMensajes
) {

    private val _chats = MutableLiveData<EstadoUi<List<ChatResumen>>>(EstadoUi.Inactivo)
    val chats: LiveData<EstadoUi<List<ChatResumen>>> = _chats

    /** Total de mensajes sin leer (para el contador de la pestaña). */
    val totalSinLeer: LiveData<Int> = _chats.map { estado ->
        (estado as? EstadoUi.Exito)?.datos?.sumOf { it.mensajesSinLeer }?.toInt() ?: 0
    }

    /** Pide los chats a la API y notifica los mensajes nuevos. Se puede llamar desde cualquier hilo. */
    suspend fun actualizar() {
        when (val r = acuerdoRepository.chats()) {
            is Resultado.Exito -> {
                _chats.postValue(EstadoUi.Exito(r.datos))
                notificador.notificarNuevos(r.datos)
            }
            is Resultado.Error -> {
                // Si ya había datos, se mantienen; solo se muestra el error si no hay nada
                if (_chats.value !is EstadoUi.Exito) _chats.postValue(EstadoUi.Error(r.mensaje))
            }
        }
    }

    /** Al cerrar sesión se vacía la lista y se olvidan las notificaciones. */
    fun reiniciar() {
        _chats.postValue(EstadoUi.Inactivo)
        notificador.olvidarTodo()
    }
}
