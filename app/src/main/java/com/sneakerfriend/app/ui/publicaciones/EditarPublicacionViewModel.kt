package com.sneakerfriend.app.ui.publicaciones

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sneakerfriend.app.ServiceLocator
import com.sneakerfriend.app.data.Resultado
import com.sneakerfriend.app.data.model.ModeloCalzado
import com.sneakerfriend.app.data.model.Pie
import com.sneakerfriend.app.data.model.Publicacion
import com.sneakerfriend.app.ui.EstadoUi
import com.sneakerfriend.app.ui.aEstadoUi
import com.sneakerfriend.app.util.Evento
import com.sneakerfriend.app.util.Formato
import kotlinx.coroutines.launch

/** Crear una publicación nueva o editar una existente. */
class EditarPublicacionViewModel : ViewModel() {

    private val publicacionRepository = ServiceLocator.publicacionRepository
    private val modeloRepository = ServiceLocator.modeloRepository
    private val usuarioRepository = ServiceLocator.usuarioRepository

    /** Valores con los que se rellena el formulario al abrirlo. */
    data class DatosIniciales(
        val modeloId: Long?,
        val talla: Double?,
        val pie: Pie?,
        val descripcion: String?
    )

    private val _modelos = MutableLiveData<List<ModeloCalzado>>(emptyList())
    val modelos: LiveData<List<ModeloCalzado>> = _modelos

    private val _inicial = MutableLiveData<EstadoUi<DatosIniciales>>(EstadoUi.Inactivo)
    val inicial: LiveData<EstadoUi<DatosIniciales>> = _inicial

    private val _guardado = MutableLiveData<EstadoUi<Publicacion>>(EstadoUi.Inactivo)
    val guardado: LiveData<EstadoUi<Publicacion>> = _guardado

    private val _mensaje = MutableLiveData<Evento<String>>()
    val mensaje: LiveData<Evento<String>> = _mensaje

    /** Modelo elegido en el desplegable. Se guarda aquí para no perderlo al girar la pantalla. */
    var modeloSeleccionadoId: Long? = null

    /** Para rellenar el formulario solo una vez (y no pisar lo que el usuario escribe). */
    var formularioRellenado = false

    private var cargado = false

    fun cargar(publicacionId: Long?) {
        if (cargado) return
        cargado = true
        _inicial.value = EstadoUi.Cargando

        viewModelScope.launch {
            when (val catalogo = modeloRepository.listar()) {
                is Resultado.Exito -> _modelos.value = catalogo.datos
                is Resultado.Error -> {
                    _inicial.value = EstadoUi.Error(catalogo.mensaje)
                    cargado = false
                    return@launch
                }
            }

            _inicial.value = if (publicacionId != null) {
                // Editar: datos de la publicación
                when (val p = publicacionRepository.detalle(publicacionId)) {
                    is Resultado.Exito -> EstadoUi.Exito(
                        DatosIniciales(p.datos.modelo.id, p.datos.talla, p.datos.pie, p.datos.descripcion)
                    )
                    is Resultado.Error -> EstadoUi.Error(p.mensaje)
                }
            } else {
                // Crear: se proponen el pie y la talla del perfil
                val perfil = (usuarioRepository.miPerfil() as? Resultado.Exito)?.datos
                EstadoUi.Exito(DatosIniciales(null, perfil?.tallaHabitual, perfil?.pie, null))
            }
        }
    }

    fun guardar(publicacionId: Long?, tallaTexto: String, pie: Pie?, descripcion: String) {
        val modeloId = modeloSeleccionadoId
        val talla = Formato.leerTalla(tallaTexto)
        val error = when {
            modeloId == null -> "Elige el modelo"
            pie == null -> "Elige qué zapato necesitas"
            talla == null -> "Escribe la talla (por ejemplo 42 o 42,5)"
            talla < 15 || talla > 50 -> "La talla debe estar entre 15 y 50"
            else -> null
        }
        if (error != null || modeloId == null || pie == null || talla == null) {
            _guardado.value = EstadoUi.Error(error ?: "Revisa los datos")
            return
        }

        _guardado.value = EstadoUi.Cargando
        viewModelScope.launch {
            val resultado = if (publicacionId == null) {
                publicacionRepository.crear(modeloId, talla, pie, descripcion)
            } else {
                publicacionRepository.editar(publicacionId, modeloId, talla, pie, descripcion)
            }
            _guardado.value = resultado.aEstadoUi()
        }
    }

    fun guardadoGestionado() {
        _guardado.value = EstadoUi.Inactivo
    }

    /** Añade un modelo al catálogo y lo deja seleccionado. */
    fun crearModelo(marca: String, modelo: String) {
        if (marca.isBlank() || modelo.isBlank()) {
            _mensaje.value = Evento("Escribe la marca y el modelo")
            return
        }
        viewModelScope.launch {
            when (val r = modeloRepository.crear(marca, modelo)) {
                is Resultado.Exito -> {
                    _modelos.value = (_modelos.value.orEmpty() + r.datos)
                        .sortedWith(compareBy({ it.marca.lowercase() }, { it.modelo.lowercase() }))
                    modeloSeleccionadoId = r.datos.id
                    _mensaje.value = Evento("Modelo añadido: ${r.datos.nombreCompleto}")
                }
                is Resultado.Error -> _mensaje.value = Evento(r.mensaje)
            }
        }
    }
}
