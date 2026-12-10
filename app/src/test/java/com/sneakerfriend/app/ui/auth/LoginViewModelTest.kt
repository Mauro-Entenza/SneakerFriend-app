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

class LoginViewModelTest {

    /** LiveData actualiza su valor al momento, sin hilo principal de Android. */
    @get:Rule
    val instantRule = InstantTaskExecutorRule()

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val authRepository = mockk<AuthRepository>()
    private val viewModel = LoginViewModel(authRepository)

    @Test
    fun `al empezar no hay nada en marcha`() {
        assertEquals(EstadoUi.Inactivo, viewModel.estado.value)
    }

    @Test
    fun `con campos vacios no se llama a la API`() {
        viewModel.login("  ", "")

        assertEquals(EstadoUi.Error("Escribe tu email y tu contraseña"), viewModel.estado.value)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun `login correcto devuelve el usuario`() {
        val ana = Datos.usuario("Ana")
        coEvery { authRepository.login("ana@test.com", "secreta123") } returns Resultado.Exito(ana)

        viewModel.login("ana@test.com", "secreta123")

        assertEquals(EstadoUi.Exito(ana), viewModel.estado.value)
    }

    @Test
    fun `login incorrecto muestra el mensaje de la API`() {
        coEvery { authRepository.login(any(), any()) } returns Resultado.Error("Email o contraseña incorrectos", 401)

        viewModel.login("ana@test.com", "mala")

        assertEquals(EstadoUi.Error("Email o contraseña incorrectos"), viewModel.estado.value)
    }

    @Test
    fun `tras navegar se vuelve a inactivo`() {
        coEvery { authRepository.login(any(), any()) } returns Resultado.Exito(Datos.usuario())
        viewModel.login("ana@test.com", "secreta123")

        viewModel.exitoGestionado()

        assertEquals(EstadoUi.Inactivo, viewModel.estado.value)
    }
}
