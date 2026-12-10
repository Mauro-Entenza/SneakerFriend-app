package com.sneakerfriend.app.data

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** llamarApi convierte cualquier fallo de red en un mensaje que se puede enseñar al usuario. */
class ResultadoTest {

    private fun errorHttp(codigo: Int, cuerpo: String): HttpException =
        HttpException(Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType())))

    @Test
    fun `respuesta correcta`() = runBlocking {
        val resultado = llamarApi { "hola" }
        assertEquals(Resultado.Exito("hola"), resultado)
    }

    @Test
    fun `error HTTP usa el mensaje de la API y guarda el codigo`() = runBlocking {
        val resultado = llamarApi<String> {
            throw errorHttp(409, """{"status":409,"error":"Conflict","message":"Ya existe una cuenta con ese email"}""")
        }
        assertEquals(Resultado.Error("Ya existe una cuenta con ese email", 409), resultado)
    }

    @Test
    fun `error HTTP sin JSON da un mensaje generico`() = runBlocking {
        val resultado = llamarApi<String> { throw errorHttp(500, "<html>Error</html>") }
        assertEquals(Resultado.Error("Error 500 del servidor", 500), resultado)
    }

    @Test
    fun `sin conexion avisa de que la API puede estar apagada`() = runBlocking {
        val resultado = llamarApi<String> { throw IOException("Connection refused") }
        assertEquals(
            Resultado.Error("No se puede conectar con el servidor. Comprueba que la API está arrancada."),
            resultado
        )
    }

    @Test
    fun `cualquier otro fallo no rompe la app`() = runBlocking {
        val resultado = llamarApi<String> { throw IllegalStateException("algo raro") }
        assertEquals(Resultado.Error("Error inesperado: algo raro"), resultado)
    }

    @Test
    fun `mapear transforma solo los resultados correctos`() {
        assertEquals(Resultado.Exito(4), Resultado.Exito("hola").mapear { it.length })

        val error: Resultado<String> = Resultado.Error("fallo", 400)
        assertEquals(error, error.mapear { it.length })
    }
}
