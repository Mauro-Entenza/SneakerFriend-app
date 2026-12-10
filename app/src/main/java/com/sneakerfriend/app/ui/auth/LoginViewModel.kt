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
import kotlinx.coroutines.launch

/** El repositorio llega por el constructor para poder pasar uno simulado en los tests. */
class LoginViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    private val _estado = MutableLiveData<EstadoUi<Usuario>>(EstadoUi.Inactivo)
    val estado: LiveData<EstadoUi<Usuario>> = _estado

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _estado.value = EstadoUi.Error("Escribe tu email y tu contraseña")
            return
        }
        _estado.value = EstadoUi.Cargando
        viewModelScope.launch {
            _estado.value = authRepository.login(email, password).aEstadoUi()
        }
    }

    /** Se llama tras navegar, para no repetir la navegación al volver a la pantalla. */
    fun exitoGestionado() {
        _estado.value = EstadoUi.Inactivo
    }
}
