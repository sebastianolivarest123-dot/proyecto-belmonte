package com.example.belmonte_app.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.remote.CrearViajeRequest
import com.example.belmonte_app.data.remote.SolicitarModificacionRequest
import com.example.belmonte_app.data.remote.UbicacionDto
import com.example.belmonte_app.data.remote.ViajeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SolicitanteViewModel(private val repo: BelmonteRepository) : BaseViewModel() {

    private val _viajes = MutableStateFlow(ListaUi<ViajeDto>())
    val viajes: StateFlow<ListaUi<ViajeDto>> = _viajes.asStateFlow()

    private val _ubicaciones = MutableStateFlow(ListaUi<UbicacionDto>())
    val ubicaciones: StateFlow<ListaUi<UbicacionDto>> = _ubicaciones.asStateFlow()

    /** Viaje recién iniciado mediante QR (muestra el diálogo "¡Buen viaje!"). */
    private val _viajeIniciado = MutableStateFlow<ViajeDto?>(null)
    val viajeIniciado: StateFlow<ViajeDto?> = _viajeIniciado.asStateFlow()

    fun refresh() = _viajes.cargar { repo.misViajes() }

    fun cargarUbicaciones() {
        if (_ubicaciones.value.items.isEmpty()) _ubicaciones.cargar { repo.ubicaciones() }
    }

    fun crearViaje(request: CrearViajeRequest, onCreado: (ViajeDto) -> Unit) =
        accion<ViajeDto>(onOk = { viaje ->
            refresh()
            onCreado(viaje)
        }) { repo.crearViaje(request) }

    fun solicitarModificacion(viajeId: Long, request: SolicitarModificacionRequest, onOk: () -> Unit) =
        accion(onOk = { _: Any ->
            mensaje("Solicitud de modificación enviada al administrador")
            refresh()
            onOk()
        }) { repo.solicitarModificacion(viajeId, request) }

    fun iniciarPorQr(token: String) =
        accion<ViajeDto>(onOk = { viaje ->
            _viajeIniciado.value = viaje
            refresh()
        }) { repo.iniciarPorQr(token) }

    fun errorEscaneo(texto: String) = mensaje(texto, esError = true)

    fun descartarViajeIniciado() {
        _viajeIniciado.value = null
    }

    override fun reset() {
        _viajes.value = ListaUi()
        _viajeIniciado.value = null
    }
}
