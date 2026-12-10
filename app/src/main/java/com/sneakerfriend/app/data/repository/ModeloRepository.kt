package com.sneakerfriend.app.data.repository

import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.api.ApiService
import com.sneakerfriend.app.data.llamarApi
import com.sneakerfriend.app.data.model.CrearModeloRequest
import com.sneakerfriend.app.data.model.ModeloCalzado

/** Catálogo de marcas y modelos de calzado. */
class ModeloRepository(private val api: ApiService) {

    suspend fun listar(): Resultado<List<ModeloCalzado>> = llamarApi { api.modelos() }

    suspend fun crear(marca: String, modelo: String): Resultado<ModeloCalzado> =
        llamarApi { api.crearModelo(CrearModeloRequest(marca.trim(), modelo.trim())) }
}
