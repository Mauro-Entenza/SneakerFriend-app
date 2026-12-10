package com.sneakerfriend.app.data

import com.google.gson.Gson
import com.sneakerfriend.app.data.model.ApiError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/** Resultado de una llamada a la API: o bien los datos, o bien un mensaje de error para el usuario. */
sealed class Resultado<out T> {
    data class Exito<out T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String, val codigo: Int? = null) : Resultado<Nothing>()
}

private val gson = Gson()

/**
 * Ejecuta una llamada a la API y convierte cualquier fallo en un Resultado.Error con un mensaje legible:
 * - Errores HTTP (400, 401, 409…): el "message" que envía la API.
 * - Sin conexión o API apagada: un aviso para comprobar que la API está arrancada.
 */
suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> = withContext(Dispatchers.IO) {
    try {
        Resultado.Exito(llamada())
    } catch (e: HttpException) {
        Resultado.Error(mensajeDe(e), e.code())
    } catch (e: IOException) {
        Resultado.Error("No se puede conectar con el servidor. Comprueba que la API está arrancada.")
    } catch (e: CancellationException) {
        throw e // la pantalla se cerró: no es un error
    } catch (e: Exception) {
        Resultado.Error("Error inesperado: ${e.message}")
    }
}

private fun mensajeDe(e: HttpException): String {
    val cuerpo = try {
        e.response()?.errorBody()?.string()
    } catch (io: IOException) {
        null
    }
    val error = try {
        gson.fromJson(cuerpo, ApiError::class.java)
    } catch (ex: Exception) {
        null
    }
    return error?.message ?: "Error ${e.code()} del servidor"
}

/** Transforma los datos de un resultado correcto, dejando los errores igual. */
inline fun <T, R> Resultado<T>.mapear(transformar: (T) -> R): Resultado<R> = when (this) {
    is Resultado.Exito -> Resultado.Exito(transformar(datos))
    is Resultado.Error -> this
}
