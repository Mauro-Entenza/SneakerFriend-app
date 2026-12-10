package com.sneakerfriend.app.ui.auth

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.sneakerfriend.app.Datos
import com.sneakerfriend.app.MainDispatcherRule
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.repository.AuthRepository
import com.sneakerfriend.app.ui.EstadoUi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RegistroViewModelTest {

    @get:Rule
    val instantRule = InstantTaskExecutorRule()

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val authRepository = mockk<AuthRepository>()
    private val viewModel = RegistroViewModel(authRepository)

    /** Registra con datos válidos salvo el que se cambie. */
    private fun registrar(
        nombre: String = "Ana",
        email: String = "ana@test.com",
        password: String = "secreta123",
        repetir: String = password,
        privacidad: Boolean = true
    ) = viewModel.registrar(nombre, email, password, repetir, privacidad)

    private fun error(): String? = (viewModel.estado.value as? EstadoUi.Error)?.mensaje

    @Test
    fun `valida cada campo antes de llamar a la API`() {
        registrar(nombre = " ")
        assertEquals("Escribe tu nombre", error())

        registrar(email = "ana@test")
        assertEquals("El email no tiene un formato válido", error())

        registrar(password = "1234567")
        assertEquals("La contraseña debe tener al menos 8 caracteres", error())

        registrar(repetir = "otra-distinta")
        assertEquals("Las contraseñas no coinciden", error())

        registrar(privacidad = false)
        assertEquals("Debes aceptar la política de privacidad", error())

        coVerify(exactly = 0) { authRepository.registrar(any(), any(), any()) }
    }

    @Test
    fun `con datos correctos se registra`() {
        val ana = Datos.usuario("Ana", pie = null)
        coEvery { authRepository.registrar("Ana", "ana@test.com", "secreta123") } returns Resultado.Exito(ana)

        registrar()

        assertEquals(EstadoUi.Exito(ana), viewModel.estado.value)
    }

    @Test
    fun `email repetido muestra el error de la API`() {
        coEvery { authRepository.registrar(any(), any(), any()) } returns
            Resultado.Error("Ya existe una cuenta con ese email", 409)

        registrar()

        assertEquals("Ya existe una cuenta con ese email", error())
    }
}
