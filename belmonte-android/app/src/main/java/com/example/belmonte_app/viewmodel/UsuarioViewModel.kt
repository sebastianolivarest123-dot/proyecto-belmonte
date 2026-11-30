package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface SolicitudViajeState {
    object Idle : SolicitudViajeState
    object Loading : SolicitudViajeState
    object Exito : SolicitudViajeState
    data class Error(val mensaje: String) : SolicitudViajeState
}

class UsuarioViewModel(
    private val repository: BelmonteRepository
) : ViewModel() {

    private val _misViajes = MutableStateFlow<List<ViajeEntity>>(emptyList())
    val misViajes: StateFlow<List<ViajeEntity>> = _misViajes.asStateFlow()

    private val _solicitudState = MutableStateFlow<SolicitudViajeState>(SolicitudViajeState.Idle)
    val solicitudState: StateFlow<SolicitudViajeState> = _solicitudState.asStateFlow()

    fun cargarMisViajes(idUsuario: Int) {
        viewModelScope.launch {
            repository.obtenerViajesPorUsuario(idUsuario).collectLatest { viajes ->
                _misViajes.value = viajes
            }
        }
    }

    fun solicitarNuevoViaje(
        idUsuario: Int,
        puntoPartida: String,
        destino: String,
        fecha: String,
        horaPartida: String,
        cantidadPasajeros: Int
    ) {
        if (puntoPartida.isBlank() || destino.isBlank() || fecha.isBlank() || horaPartida.isBlank()) {
            _solicitudState.value = SolicitudViajeState.Error("Complete todos los campos obligatorios")
            return
        }

        viewModelScope.launch {
            _solicitudState.value = SolicitudViajeState.Loading
            try {
                val nuevoViaje = ViajeEntity(
                    idUsuario = idUsuario,
                    puntoPartida = puntoPartida,
                    destino = destino,
                    fecha = fecha,
                    horaPartida = horaPartida,
                    cantidadPasajeros = cantidadPasajeros,
                    estado = EstadoViaje.EN_CONFIRMACION
                )
                repository.solicitarViaje(nuevoViaje)
                _solicitudState.value = SolicitudViajeState.Exito
            } catch (e: Exception) {
                _solicitudState.value = SolicitudViajeState.Error("Error al registrar solicitud: ${e.localizedMessage}")
            }
        }
    }

    fun resetSolicitudState() {
        _solicitudState.value = SolicitudViajeState.Idle
    }
}
