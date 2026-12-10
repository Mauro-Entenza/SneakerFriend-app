package com.sneakerfriend.app.ui.publicaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.EstadoAcuerdo
import com.sneakerfriend.app.data.model.EstadoPublicacion
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Evento
import com.sneakerfriend.app.util.FormatoAcuerdo
import kotlinx.coroutines.launch

class DetallePublicacionViewModel : ViewModel() {

    private val publicacionRepository = ServiceLocator.publicacionRepository
    private val acuerdoRepository = ServiceLocator.acuerdoRepository

    /**
     * Qué se puede hacer con la publicación en relación con los acuerdos.
     * @param acuerdoId acuerdo en curso que usa esta publicación (botón "Ver acuerdo")
     * @param miPublicacion mi publicación compatible, con la que puedo proponer un acuerdo
     * @param faltaMiPublicacion es de otra persona, pero no tengo ninguna publicación compatible
     */
    data class Relacion(
        val acuerdoId: Long? = null,
        val miPublicacion: Publicacion? = null,
        val faltaMiPublicacion: Boolean = false
    )

    private val _publicacion = MutableLiveData<EstadoUi<Publicacion>>(EstadoUi.Inactivo)
    val publicacion: LiveData<EstadoUi<Publicacion>> = _publicacion

    private val _coincidencias = MutableLiveData<EstadoUi<List<Publicacion>>>(EstadoUi.Inactivo)
    val coincidencias: LiveData<EstadoUi<List<Publicacion>>> = _coincidencias

    private val _relacion = MutableLiveData(Relacion())
    val relacion: LiveData<Relacion> = _relacion

    private val _mensaje = MutableLiveData<Evento<String>>()
    val mensaje: LiveData<Evento<String>> = _mensaje

    /** Id del acuerdo recién propuesto, para abrirlo. */
    private val _acuerdoCreado = MutableLiveData<Evento<Long>>()
    val acuerdoCreado: LiveData<Evento<Long>> = _acuerdoCreado

    private val _proponiendo = MutableLiveData(false)
    val proponiendo: LiveData<Boolean> = _proponiendo

    /** Carga la publicación; si es mía y está activa, sus coincidencias; y su relación con mis acuerdos. */
    fun cargar(id: Long) {
        _publicacion.value = EstadoUi.Cargando
        viewModelScope.launch {
            val resultado = publicacionRepository.detalle(id)
            _publicacion.value = resultado.aEstadoUi()

            val pub = (resultado as? Resultado.Exito)?.datos ?: return@launch
            if (pub.propia && pub.estado == EstadoPublicacion.ACTIVA) {
                _coincidencias.value = EstadoUi.Cargando
                _coincidencias.value = publicacionRepository.coincidencias(id).aEstadoUi()
            } else {
                _coincidencias.value = EstadoUi.Inactivo
            }

            _relacion.value = calcularRelacion(pub)
        }
    }

    private suspend fun calcularRelacion(pub: Publicacion): Relacion {
        val acuerdos = (acuerdoRepository.mios() as? Resultado.Exito)?.datos.orEmpty()
        val enCurso = acuerdos.filter { it.estado in FormatoAcuerdo.EN_CURSO && it.usaPublicacion(pub.id) }

        // Mía: solo se enlaza el acuerdo aceptado (las propuestas pendientes se ven en Acuerdos)
        if (pub.propia) {
            return Relacion(acuerdoId = enCurso.firstOrNull { it.estado != EstadoAcuerdo.PENDIENTE }?.id)
        }

        // De otra persona: si ya hay un acuerdo con ella, se enlaza
        enCurso.firstOrNull()?.let { return Relacion(acuerdoId = it.id) }
        if (pub.estado != EstadoPublicacion.ACTIVA) return Relacion()

        // Si no, busco entre mis publicaciones una compatible para poder proponer
        val mias = (publicacionRepository.mias() as? Resultado.Exito)?.datos.orEmpty()
        val compatible = mias.firstOrNull {
            it.estado == EstadoPublicacion.ACTIVA &&
                it.modelo.id == pub.modelo.id &&
                it.talla == pub.talla &&
                it.pie != pub.pie
        }
        return if (compatible != null) Relacion(miPublicacion = compatible) else Relacion(faltaMiPublicacion = true)
    }

    fun proponer(publicacionAjenaId: Long) {
        val mia = _relacion.value?.miPublicacion ?: return
        _proponiendo.value = true
        viewModelScope.launch {
            when (val r = acuerdoRepository.proponer(mia.id, publicacionAjenaId)) {
                is Resultado.Exito -> {
                    _mensaje.value = Evento("Propuesta enviada")
                    _acuerdoCreado.value = Evento(r.datos.id)
                }
                is Resultado.Error -> _mensaje.value = Evento(r.mensaje)
            }
            _proponiendo.value = false
        }
    }

    fun cerrar(id: Long) {
        viewModelScope.launch {
            when (val r = publicacionRepository.cerrar(id)) {
                is Resultado.Exito -> {
                    _mensaje.value = Evento("Publicación cerrada")
                    cargar(id)
                }
                is Resultado.Error -> _mensaje.value = Evento(r.mensaje)
            }
        }
    }
}
