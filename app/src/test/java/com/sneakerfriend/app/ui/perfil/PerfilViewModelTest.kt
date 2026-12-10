package com.sneakerfriend.app.ui.perfil

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.sneakerfriend.app.Datos
import com.sneakerfriend.app.MainDispatcherRule
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.repository.AuthRepository
import com.sneakerfriend.app.data.repository.UsuarioRepository
import com.sneakerfriend.app.notificaciones.MonitorMensajes
import com.sneakerfriend.app.ui.EstadoUi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PerfilViewModelTest {

    @get:Rule
    val instantRule = InstantTaskExecutorRule()

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val usuarioRepository = mockk<UsuarioRepository>()
    private val authRepository = mockk<AuthRepository>(relaxUnitFun = true)
    private val monitor = mockk<MonitorMensajes>(relaxUnitFun = true)
    private val viewModel = PerfilViewModel(usuarioRepository, authRepository, monitor)

    // ---------- Cargar y editar el perfil ----------

    @Test
    fun `cargar muestra el perfil`() {
        val ana = Datos.usuario()
        coEvery { usuarioRepository.miPerfil() } returns Resultado.Exito(ana)

        viewModel.cargar()

        assertEquals(EstadoUi.Exito(ana), viewModel.perfil.value)
    }

    @Test
    fun `guardar valida nombre, pie y talla`() {
        fun error() = (viewModel.guardado.value as EstadoUi.Error).mensaje

        viewModel.guardar("", Pie.IZQUIERDO, "42", "")
        assertEquals("Escribe tu nombre", error())

        viewModel.guardar("Ana", null, "42", "")
        assertEquals("Elige qué zapato necesitas", error())

        viewModel.guardar("Ana", Pie.IZQUIERDO, "cuarenta", "")
        assertEquals("Escribe tu talla (por ejemplo 42 o 42,5)", error())

        viewModel.guardar("Ana", Pie.IZQUIERDO, "60", "")
        assertEquals("La talla debe estar entre 15 y 50", error())

        coVerify(exactly = 0) { usuarioRepository.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `guardar convierte la talla con coma y llama a la API`() {
        val ana = Datos.usuario()
        coEvery { usuarioRepository.actualizarPerfil("Ana", Pie.IZQUIERDO, 42.5, "Zaragoza") } returns Resultado.Exito(ana)

        viewModel.guardar("Ana", Pie.IZQUIERDO, "42,5", "Zaragoza")

        assertEquals(EstadoUi.Exito(ana), viewModel.guardado.value)
    }

    // ---------- Foto ----------

    @Test
    fun `quitar la foto actualiza el perfil en pantalla`() {
        val sinFoto = Datos.usuario(fotoUrl = null)
        coEvery { usuarioRepository.borrarFoto() } returns Resultado.Exito(sinFoto)

        viewModel.quitarFoto()

        assertEquals(EstadoUi.Exito(sinFoto), viewModel.foto.value)
        assertEquals(EstadoUi.Exito(sinFoto), viewModel.perfil.value)
    }

    @Test
    fun `si falla la foto el perfil no cambia`() {
        coEvery { usuarioRepository.borrarFoto() } returns Resultado.Error("No se puede conectar con el servidor.")

        viewModel.quitarFoto()

        assertEquals(EstadoUi.Error("No se puede conectar con el servidor."), viewModel.foto.value)
        assertEquals(EstadoUi.Inactivo, viewModel.perfil.value)
    }

    // ---------- Eliminar cuenta ----------

    @Test
    fun `eliminar cuenta sin contrasena no llama a la API`() {
        viewModel.eliminarCuenta("   ")

        assertEquals(EstadoUi.Error("Escribe tu contraseña para confirmar"), viewModel.baja.value)
        coVerify(exactly = 0) { usuarioRepository.eliminarCuenta(any()) }
    }

    @Test
    fun `eliminar cuenta correcto cierra la sesion`() {
        coEvery { usuarioRepository.eliminarCuenta("secreta123") } returns Resultado.Exito(Unit)

        viewModel.eliminarCuenta("secreta123")

        assertEquals(EstadoUi.Exito(Unit), viewModel.baja.value)
        verify { authRepository.cerrarSesion() }
        verify { monitor.reiniciar() }
    }

    @Test
    fun `contrasena incorrecta no cierra la sesion`() {
        coEvery { usuarioRepository.eliminarCuenta(any()) } returns Resultado.Error("La contraseña no es correcta", 400)

        viewModel.eliminarCuenta("mala")

        assertEquals(EstadoUi.Error("La contraseña no es correcta"), viewModel.baja.value)
        verify(exactly = 0) { authRepository.cerrarSesion() }
    }
}
