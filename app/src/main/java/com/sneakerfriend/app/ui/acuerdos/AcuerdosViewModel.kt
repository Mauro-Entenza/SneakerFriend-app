package com.sneakerfriend.app.ui.acuerdos

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.model.Acuerdo
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import kotlinx.coroutines.launch

class AcuerdosViewModel : ViewModel() {

    private val acuerdoRepository = ServiceLocator.acuerdoRepository

    private val _estado = MutableLiveData<EstadoUi<List<Acuerdo>>>(EstadoUi.Inactivo)
    val estado: LiveData<EstadoUi<List<Acuerdo>>> = _estado

    fun cargar() {
        _estado.value = EstadoUi.Cargando
        viewModelScope.launch {
            _estado.value = acuerdoRepository.mios().aEstadoUi()
        }
    }
}
