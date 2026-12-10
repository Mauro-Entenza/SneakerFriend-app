package com.sneakerfriend.app.data.model

/*
 * Clases de datos que se envían y reciben de la API.
 * Los nombres de los campos coinciden con el JSON del backend (Gson los convierte solo).
 * Las fechas llegan como texto ISO (por ejemplo "2026-11-25T17:56:57").
 */

enum class Pie { IZQUIERDO, DERECHO }

enum class EstadoPublicacion { ACTIVA, EMPAREJADA, CERRADA }

// ---------- Usuarios y autenticación ----------

data class Usuario(
    val id: Long,
    val nombre: String,
    val email: String,
    val pie: Pie?,
    val tallaHabitual: Double?,
    val ciudad: String?,
    val fechaRegistro: String?,
    val perfilCompleto: Boolean,
    val fotoUrl: String?
)

data class AuthResponse(
    val token: String,
    val tipo: String,
    val expiraEnMs: Long,
    val usuario: Usuario
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val aceptaPrivacidad: Boolean
)

/** Para eliminar la cuenta se vuelve a pedir la contraseña. */
data class EliminarCuentaRequest(
    val password: String
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val pie: Pie,
    val tallaHabitual: Double,
    val ciudad: String?
)

// ---------- Catálogo ----------

data class ModeloCalzado(
    val id: Long,
    val marca: String,
    val modelo: String
) {
    /** Texto que se muestra en listas y desplegables: "Nike Air Force 1". */
    val nombreCompleto: String get() = "$marca $modelo"
}

data class CrearModeloRequest(
    val marca: String,
    val modelo: String
)

// ---------- Publicaciones ----------

data class Autor(
    val id: Long,
    val nombre: String,
    val ciudad: String?,
    val fotoUrl: String?
)

data class Publicacion(
    val id: Long,
    val modelo: ModeloCalzado,
    val talla: Double,
    val pie: Pie,
    val descripcion: String?,
    val estado: EstadoPublicacion,
    val fechaCreacion: String?,
    val autor: Autor,
    val propia: Boolean
)

data class PublicacionRequest(
    val modeloId: Long,
    val talla: Double,
    val pie: Pie,
    val descripcion: String?
)

// ---------- Acuerdos ----------

enum class EstadoAcuerdo { PENDIENTE, ACEPTADO, RECHAZADO, COMPRADO, ENTREGADO, FINALIZADO, CANCELADO }

/** La otra persona del acuerdo. El email solo llega cuando el acuerdo está aceptado. */
data class Participante(
    val id: Long,
    val nombre: String,
    val ciudad: String?,
    val email: String?,
    val fotoUrl: String?
)

data class ConfirmacionFinal(
    val yo: Boolean,
    val otro: Boolean
)

data class Acuerdo(
    val id: Long,
    val estado: EstadoAcuerdo,
    val publicacionIzquierda: Publicacion,
    val publicacionDerecha: Publicacion,
    val miPie: Pie,
    val otroUsuario: Participante,
    val propuestoPorMi: Boolean,
    val confirmacionFinal: ConfirmacionFinal,
    val accionesDisponibles: List<EstadoAcuerdo>,
    val mensajesSinLeer: Long,
    val chatAbierto: Boolean,
    val fechaCreacion: String?,
    val fechaActualizacion: String?
) {
    /** Las dos publicaciones son del mismo modelo y talla. */
    val modelo: ModeloCalzado get() = publicacionIzquierda.modelo
    val talla: Double get() = publicacionIzquierda.talla

    fun usaPublicacion(publicacionId: Long): Boolean =
        publicacionIzquierda.id == publicacionId || publicacionDerecha.id == publicacionId
}

data class ProponerAcuerdoRequest(
    val publicacionPropiaId: Long,
    val publicacionAjenaId: Long
)

data class CambiarEstadoRequest(
    val estado: EstadoAcuerdo
)

data class EntradaHistorial(
    val estado: EstadoAcuerdo,
    val fecha: String?,
    val usuarioId: Long,
    val usuarioNombre: String
)

// ---------- Chat ----------

data class Mensaje(
    val id: Long,
    val emisorId: Long,
    val emisorNombre: String,
    val texto: String,
    val fechaEnvio: String?,
    val leido: Boolean,
    val propio: Boolean
)

data class EnviarMensajeRequest(
    val texto: String
)

/** Una conversación en la pestaña Chats. */
data class ChatResumen(
    val acuerdoId: Long,
    val estado: EstadoAcuerdo,
    val modelo: ModeloCalzado,
    val otroUsuario: Interlocutor,
    val ultimoMensaje: UltimoMensaje?,
    val mensajesSinLeer: Long,
    val chatAbierto: Boolean,
    val fechaActividad: String?
)

data class Interlocutor(
    val id: Long,
    val nombre: String,
    val fotoUrl: String?
)

data class UltimoMensaje(
    val id: Long,
    val texto: String,
    val fechaEnvio: String?,
    val propio: Boolean
)

// ---------- Errores ----------

/** Formato común de error que devuelve la API. */
data class ApiError(
    val status: Int?,
    val error: String?,
    val message: String?
)
