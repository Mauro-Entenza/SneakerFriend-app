package com.sneakerfriend.app

import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.data.model.Autor
import com.sneakerfriend.app.data.model.ConfirmacionFinal
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.ModeloCalzado
import com.sneakerfriend.app.data.model.Participante
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.data.model.Usuario

/** Objetos de ejemplo para los tests. */
object Datos {

    val airForce = ModeloCalzado(10, "Nike", "Air Force 1")

    fun usuario(nombre: String = "Ana", pie: Pie? = Pie.IZQUIERDO, fotoUrl: String? = null) = Usuario(
        id = 1,
        nombre = nombre,
        email = "${nombre.lowercase()}@test.com",
        pie = pie,
        tallaHabitual = 42.5,
        ciudad = "Zaragoza",
        fechaRegistro = "2026-11-20T10:00:00",
        perfilCompleto = pie != null,
        fotoUrl = fotoUrl
    )

    fun publicacion(id: Long, pie: Pie, talla: Double = 42.5, autor: String = "Ana") = Publicacion(
        id = id,
        modelo = airForce,
        talla = talla,
        pie = pie,
        descripcion = null,
        estado = EstadoPublicacion.ACTIVA,
        fechaCreacion = "2026-11-20T10:00:00",
        autor = Autor(id, autor, "Zaragoza", null),
        propia = false
    )

    fun acuerdo(
        estado: EstadoAcuerdo,
        propuestoPorMi: Boolean = false,
        yoConfirmo: Boolean = false,
        otroConfirma: Boolean = false,
        acciones: List<EstadoAcuerdo> = emptyList()
    ) = Acuerdo(
        id = 5,
        estado = estado,
        publicacionIzquierda = publicacion(1, Pie.IZQUIERDO),
        publicacionDerecha = publicacion(2, Pie.DERECHO, autor = "Beto"),
        miPie = Pie.IZQUIERDO,
        otroUsuario = Participante(2, "Beto", "Huesca", null, null),
        propuestoPorMi = propuestoPorMi,
        confirmacionFinal = ConfirmacionFinal(yoConfirmo, otroConfirma),
        accionesDisponibles = acciones,
        mensajesSinLeer = 0,
        chatAbierto = true,
        fechaCreacion = "2026-11-20T10:00:00",
        fechaActualizacion = "2026-11-21T18:30:00"
    )
}
