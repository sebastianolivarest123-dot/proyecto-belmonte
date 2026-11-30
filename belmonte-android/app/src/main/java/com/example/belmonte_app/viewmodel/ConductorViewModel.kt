package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.NotificacionEntity
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface ConductorOperationState {
    object Idle : ConductorOperationState
    object Loading : ConductorOperationState
    data class Success(val mensaje: String) : ConductorOperationState
    data class Error(val mensaje: String) : ConductorOperationState
}

class ConductorViewModel(
    private val repository: BelmonteRepository
) : ViewModel() {

    private val _carrerasAsignadas = MutableStateFlow<List<ViajeEntity>>(emptyList())
    val carrerasAsignadas: StateFlow<List<ViajeEntity>> = _carrerasAsignadas.asStateFlow()

    private val _operationState = MutableStateFlow<ConductorOperationState>(ConductorOperationState.Idle)
    val operationState: StateFlow<ConductorOperationState> = _operationState.asStateFlow()

    fun cargarCarrerasConductor(idConductor: Int) {
        viewModelScope.launch {
            repository.obtenerViajesPorConductor(idConductor).collectLatest { viajes ->
                _carrerasAsignadas.value = viajes
            }
        }
    }

    fun actualizarEstadoViaje(idViaje: Int, idUsuarioDestino: Int, nuevoEstado: EstadoViaje) {
        viewModelScope.launch {
            _operationState.value = ConductorOperationState.Loading
            try {
                repository.actualizarEstadoViaje(idViaje, nuevoEstado)
                
                val mensajeNotificacion = when (nuevoEstado) {
                    EstadoViaje.EN_CURSO -> "Tu viaje #$idViaje ha iniciado. El chofer está en camino."
                    EstadoViaje.CONCLUIDO -> "Tu viaje #$idViaje ha finalizado con éxito. ¡Gracias por viajar con Belmonte!"
                    else -> "El estado de tu viaje #$idViaje ha cambiado a ${nuevoEstado.name}."
                }

                repository.crearNotificacion(
                    NotificacionEntity(
                        idUsuarioDestino = idUsuarioDestino,
                        mensaje = mensajeNotificacion,
                        fecha = "Hoy"
                    )
                )

                _operationState.value = ConductorOperationState.Success("Estado de viaje actualizado a ${nuevoEstado.name}")
            } catch (e: Exception) {
                _operationState.value = ConductorOperationState.Error("Error al actualizar estado: ${e.localizedMessage}")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = ConductorOperationState.Idle
    }
}
