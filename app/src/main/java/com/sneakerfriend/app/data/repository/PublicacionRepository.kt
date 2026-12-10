package com.sneakerfriend.app.data.repository

import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.llamarApi
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.data.model.PublicacionRequest

/** Publicaciones propias, búsqueda y coincidencias. */
class PublicacionRepository(private val api: ApiService) {

    suspend fun mias(): Resultado<List<Publicacion>> = llamarApi { api.misPublicaciones() }

    suspend fun detalle(id: Long): Resultado<Publicacion> = llamarApi { api.publicacion(id) }

    suspend fun buscar(marca: String?, talla: Double?, pie: Pie?): Resultado<List<Publicacion>> =
        llamarApi { api.buscarPublicaciones(marca?.trim()?.ifBlank { null }, talla, pie) }

    suspend fun crear(modeloId: Long, talla: Double, pie: Pie, descripcion: String?): Resultado<Publicacion> =
        llamarApi { api.crearPublicacion(PublicacionRequest(modeloId, talla, pie, limpiar(descripcion))) }

    suspend fun editar(id: Long, modeloId: Long, talla: Double, pie: Pie, descripcion: String?): Resultado<Publicacion> =
        llamarApi { api.editarPublicacion(id, PublicacionRequest(modeloId, talla, pie, limpiar(descripcion))) }

    suspend fun cerrar(id: Long): Resultado<Unit> = llamarApi { api.cerrarPublicacion(id) }

    suspend fun coincidencias(id: Long): Resultado<List<Publicacion>> = llamarApi { api.coincidencias(id) }

    private fun limpiar(texto: String?): String? = texto?.trim()?.ifBlank { null }
}
