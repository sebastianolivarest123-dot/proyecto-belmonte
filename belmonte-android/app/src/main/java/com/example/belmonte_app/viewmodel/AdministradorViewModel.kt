package com.example.belmonte_app.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.ModificacionDto
import com.example.belmonte_app.data.remote.ResumenDto
import com.example.belmonte_app.data.remote.UsuarioDto
import com.example.belmonte_app.data.remote.ViajeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdministradorViewModel(private val repo: BelmonteRepository) : BaseViewModel() {

    private val _pendientes = MutableStateFlow(ListaUi<ViajeDto>())
    val pendientes: StateFlow<ListaUi<ViajeDto>> = _pendientes.asStateFlow()

    private val _modificaciones = MutableStateFlow(ListaUi<ModificacionDto>())
    val modificaciones: StateFlow<ListaUi<ModificacionDto>> = _modificaciones.asStateFlow()

    private val _flota = MutableStateFlow(ListaUi<ViajeDto>())
    val flota: StateFlow<ListaUi<ViajeDto>> = _flota.asStateFlow()

    private val _resumen = MutableStateFlow(ResumenDto())
    val resumen: StateFlow<ResumenDto> = _resumen.asStateFlow()

    /** Filtro de fecha ISO (null = todas las fechas) y de estado para la pantalla de flota. */
    private val _filtroFecha = MutableStateFlow<String?>(null)
    val filtroFecha: StateFlow<String?> = _filtroFecha.asStateFlow()

    private val _filtroEstado = MutableStateFlow<EstadoViaje?>(null)
    val filtroEstado: StateFlow<EstadoViaje?> = _filtroEstado.asStateFlow()

    /** Conductores disponibles por viaje (clave = id del viaje). */
    private val _disponibles = MutableStateFlow<Map<Long, ListaUi<UsuarioDto>>>(emptyMap())
    val disponibles: StateFlow<Map<Long, ListaUi<UsuarioDto>>> = _disponibles.asStateFlow()

    fun refreshInicio() {
        refreshPendientes()
        refreshModificaciones()
    }

    fun refreshPendientes() = _pendientes.cargar { repo.viajesAdmin(estado = EstadoViaje.PENDIENTE) }

    fun refreshModificaciones() = _modificaciones.cargar { repo.modificacionesPendientes() }

    fun refreshFlota() {
        _flota.cargar { repo.viajesAdmin(_filtroEstado.value, _filtroFecha.value) }
        viewModelScope.launch {
            (repo.resumen(_filtroFecha.value) as? ApiResult.Ok)?.let { _resumen.value = it.data }
        }
    }

    fun refreshTodo() {
        refreshInicio()
        refreshFlota()
    }

    fun setFiltroFecha(fecha: String?) {
        _filtroFecha.value = fecha
        refreshFlota()
    }

    fun setFiltroEstado(estado: EstadoViaje?) {
        _filtroEstado.value = estado
        refreshFlota()
    }

    fun cargarDisponibles(viaje: ViajeDto) {
        viewModelScope.launch {
            _disponibles.update { it + (viaje.id to ListaUi(cargando = true)) }
            val r = repo.conductoresDisponibles(viaje.fechaViaje, viaje.horaPartida.take(5), viaje.id)
            _disponibles.update {
                it + (viaje.id to when (r) {
                    is ApiResult.Ok -> ListaUi(items = r.data, cargado = true)
                    is ApiResult.Fail -> ListaUi(error = r.message, cargado = true)
                })
            }
        }
    }

    fun asignar(viaje: ViajeDto, conductor: UsuarioDto) = accion<ViajeDto>(onOk = {
        mensaje("Viaje ${it.codigo} asignado a ${conductor.nombreCompleto}")
        refreshTodo()
    }) { repo.asignar(viaje.id, conductor) }

    fun rechazar(viaje: ViajeDto) = accion<ViajeDto>(onOk = {
        mensaje("Solicitud ${it.codigo} rechazada")
        refreshTodo()
    }) { repo.rechazarViaje(viaje.id) }

    fun aprobarModificacion(mod: ModificacionDto) = accion<ModificacionDto>(onOk = {
        mensaje("Modificación de ${mod.codigoViaje} aprobada y aplicada")
        refreshTodo()
    }) { repo.aprobarModificacion(mod.id) }

    fun rechazarModificacion(mod: ModificacionDto) = accion<ModificacionDto>(onOk = {
        mensaje("Modificación rechazada. El viaje ${mod.codigoViaje} se mantiene sin cambios")
        refreshModificaciones()
    }) { repo.rechazarModificacion(mod.id) }

    override fun reset() {
        _pendientes.value = ListaUi()
        _modificaciones.value = ListaUi()
        _flota.value = ListaUi()
        _resumen.value = ResumenDto()
        _filtroFecha.value = null
        _filtroEstado.value = null
        _disponibles.value = emptyMap()
    }
}
