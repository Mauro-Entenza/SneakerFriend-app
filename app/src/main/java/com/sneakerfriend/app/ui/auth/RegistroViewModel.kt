package com.sneakerfriend.app.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.model.Usuario
import com.sneakerfriend.app.data.repository.AuthRepository
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Validacion
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    private val _estado = MutableLiveData<EstadoUi<Usuario>>(EstadoUi.Inactivo)
    val estado: LiveData<EstadoUi<Usuario>> = _estado

    fun registrar(nombre: String, email: String, password: String, repetir: String, aceptaPrivacidad: Boolean) {
        val error = validar(nombre, email, password, repetir, aceptaPrivacidad)
        if (error != null) {
            _estado.value = EstadoUi.Error(error)
            return
        }
        _estado.value = EstadoUi.Cargando
        viewModelScope.launch {
            _estado.value = authRepository.registrar(nombre, email, password).aEstadoUi()
        }
    }

    fun exitoGestionado() {
        _estado.value = EstadoUi.Inactivo
    }

    /** Comprobaciones rápidas antes de llamar a la API (la API vuelve a validar). */
    private fun validar(
        nombre: String, email: String, password: String, repetir: String, aceptaPrivacidad: Boolean
    ): String? = when {
        nombre.isBlank() -> "Escribe tu nombre"
        !Validacion.esEmail(email) -> "El email no tiene un formato válido"
        password.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
        password != repetir -> "Las contraseñas no coinciden"
        !aceptaPrivacidad -> "Debes aceptar la política de privacidad"
        else -> null
    }
}
