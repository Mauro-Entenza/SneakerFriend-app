package com.sneakerfriend.app.util

import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.EstadoAcuerdo

/** Textos y colores de los acuerdos. */
object FormatoAcuerdo {

    /** Estados en los que el acuerdo sigue abierto. */
    val EN_CURSO = setOf(
        EstadoAcuerdo.PENDIENTE, EstadoAcuerdo.ACEPTADO, EstadoAcuerdo.COMPRADO, EstadoAcuerdo.ENTREGADO
    )

    fun estado(estado: EstadoAcuerdo): String = when (estado) {
        EstadoAcuerdo.PENDIENTE -> "Pendiente"
        EstadoAcuerdo.ACEPTADO -> "Aceptado"
        EstadoAcuerdo.RECHAZADO -> "Rechazado"
        EstadoAcuerdo.COMPRADO -> "Comprado"
        EstadoAcuerdo.ENTREGADO -> "Entregado"
        EstadoAcuerdo.FINALIZADO -> "Finalizado"
        EstadoAcuerdo.CANCELADO -> "Cancelado"
    }

    /** Texto del botón que lleva el acuerdo a ese estado. */
    fun accion(estado: EstadoAcuerdo): String = when (estado) {
        EstadoAcuerdo.ACEPTADO -> "Aceptar propuesta"
        EstadoAcuerdo.RECHAZADO -> "Rechazar propuesta"
        EstadoAcuerdo.COMPRADO -> "Marcar como comprado"
        EstadoAcuerdo.ENTREGADO -> "Marcar como entregado"
        EstadoAcuerdo.FINALIZADO -> "Confirmar que todo ha ido bien"
        EstadoAcuerdo.CANCELADO -> "Cancelar acuerdo"
        EstadoAcuerdo.PENDIENTE -> "Pendiente"
    }

    /** Acciones que no tienen vuelta atrás y piden confirmación. */
    fun esDestructiva(estado: EstadoAcuerdo): Boolean =
        estado == EstadoAcuerdo.RECHAZADO || estado == EstadoAcuerdo.CANCELADO

    /** Frase que explica en qué punto está el acuerdo y qué toca hacer. */
    fun explicacion(a: Acuerdo): String {
        val otro = a.otroUsuario.nombre
        return when (a.estado) {
            EstadoAcuerdo.PENDIENTE ->
                if (a.propuestoPorMi) "Esperando a que $otro acepte tu propuesta."
                else "$otro te propone compartir el par. ¿Aceptas?"
            EstadoAcuerdo.ACEPTADO ->
                "¡Trato hecho! Hablad por el chat para decidir quién compra el par. Cuando esté comprado, marcadlo aquí."
            EstadoAcuerdo.COMPRADO ->
                "El par está comprado. Cuando cada uno tenga su zapato, marcad el acuerdo como entregado."
            EstadoAcuerdo.ENTREGADO -> when {
                a.confirmacionFinal.yo && !a.confirmacionFinal.otro -> "Has confirmado. Falta que $otro confirme."
                !a.confirmacionFinal.yo && a.confirmacionFinal.otro -> "$otro ya ha confirmado. Confirma tú para cerrar el acuerdo."
                else -> "Confirmad los dos que todo ha ido bien para cerrar el acuerdo."
            }
            EstadoAcuerdo.FINALIZADO -> "¡Acuerdo completado! Cada uno tiene su zapato."
            EstadoAcuerdo.RECHAZADO -> "La propuesta fue rechazada."
            EstadoAcuerdo.CANCELADO -> "El acuerdo se canceló."
        }
    }

    /** Versión corta de la explicación, para el aviso de arriba del chat. */
    fun pasoCorto(a: Acuerdo): String {
        val otro = a.otroUsuario.nombre
        return when (a.estado) {
            EstadoAcuerdo.PENDIENTE ->
                if (a.propuestoPorMi) "Esperando a que $otro acepte" else "$otro te propone compartir el par"
            EstadoAcuerdo.ACEPTADO -> "Decidid quién compra el par"
            EstadoAcuerdo.COMPRADO -> "Cuando cada uno tenga su zapato, marcadlo"
            EstadoAcuerdo.ENTREGADO ->
                if (a.confirmacionFinal.yo) "Falta que $otro confirme" else "Confirma que todo ha ido bien"
            else -> explicacion(a)
        }
    }

    /** Texto corto del botón para el aviso del chat. */
    fun accionCorta(estado: EstadoAcuerdo): String = when (estado) {
        EstadoAcuerdo.ACEPTADO -> "Aceptar"
        EstadoAcuerdo.COMPRADO -> "Ya está comprado"
        EstadoAcuerdo.ENTREGADO -> "Ya lo tenemos"
        EstadoAcuerdo.FINALIZADO -> "Confirmar"
        else -> accion(estado)
    }

    /** Aviso corto para la lista cuando el usuario tiene algo pendiente. */
    fun aviso(a: Acuerdo): String? = when {
        EstadoAcuerdo.ACEPTADO in a.accionesDisponibles && a.estado == EstadoAcuerdo.PENDIENTE -> "Te toca responder"
        EstadoAcuerdo.FINALIZADO in a.accionesDisponibles && a.confirmacionFinal.otro -> "Falta tu confirmación"
        else -> null
    }

    /** "2026-11-25T17:56:57" → "17:56" */
    fun hora(iso: String?): String = if (iso != null && iso.length >= 16) iso.substring(11, 16) else ""

    /** "2026-11-25T17:56:57" → "25/11/2026 17:56" */
    fun fechaHora(iso: String?): String = listOfNotNull(Formato.fecha(iso), hora(iso).ifBlank { null }).joinToString(" ")
}
