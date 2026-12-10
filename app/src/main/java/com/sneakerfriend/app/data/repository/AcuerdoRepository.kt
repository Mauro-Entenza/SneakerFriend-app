package com.sneakerfriend.app.data.repository

import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.llamarApi
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.CambiarEstadoRequest
import com.sneakerfriend.app.data.model.ChatResumen
import com.sneakerfriend.app.data.model.EntradaHistorial
import com.sneakerfriend.app.data.model.EnviarMensajeRequest
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.data.model.Mensaje
import com.sneakerfriend.app.data.model.ProponerAcuerdoRequest

/** Acuerdos de compra compartida y su chat. */
class AcuerdoRepository(private val api: ApiService) {

    suspend fun proponer(publicacionPropiaId: Long, publicacionAjenaId: Long): Resultado<Acuerdo> =
        llamarApi { api.proponerAcuerdo(ProponerAcuerdoRequest(publicacionPropiaId, publicacionAjenaId)) }

    suspend fun mios(): Resultado<List<Acuerdo>> = llamarApi { api.misAcuerdos() }

    suspend fun detalle(id: Long): Resultado<Acuerdo> = llamarApi { api.acuerdo(id) }

    suspend fun cambiarEstado(id: Long, estado: EstadoAcuerdo): Resultado<Acuerdo> =
        llamarApi { api.cambiarEstado(id, CambiarEstadoRequest(estado)) }

    suspend fun historial(id: Long): Resultado<List<EntradaHistorial>> = llamarApi { api.historial(id) }

    suspend fun mensajes(acuerdoId: Long): Resultado<List<Mensaje>> = llamarApi { api.mensajes(acuerdoId) }

    suspend fun enviarMensaje(acuerdoId: Long, texto: String): Resultado<Mensaje> =
        llamarApi { api.enviarMensaje(acuerdoId, EnviarMensajeRequest(texto.trim())) }

    suspend fun chats(): Resultado<List<ChatResumen>> = llamarApi { api.chats() }
}
