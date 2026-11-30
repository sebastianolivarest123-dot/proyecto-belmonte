package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.NotificacionEntity
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.model.UsuarioEntity
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AdminOperationState {
    object Idle : AdminOperationState
    object Loading : AdminOperationState
    data class Success(val mensaje: String) : AdminOperationState
    data class Error(val mensaje: String) : AdminOperationState
}

class AdministradorViewModel(
    private val repository: BelmonteRepository
) : ViewModel() {

    val viajesPendientes: StateFlow<List<ViajeEntity>> = repository.obtenerViajesPendientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosLosViajes: StateFlow<List<ViajeEntity>> = repository.obtenerTodosLosViajes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conductoresDisponibles: StateFlow<List<UsuarioEntity>> = repository.obtenerUsuariosPorRol(RolUsuario.CONDUCTOR)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _operationState = MutableStateFlow<AdminOperationState>(AdminOperationState.Idle)
    val operationState: StateFlow<AdminOperationState> = _operationState.asStateFlow()

    fun asignarChofer(idViaje: Int, idConductor: Int, idUsuarioDestino: Int) {
        viewModelScope.launch {
            _operationState.value = AdminOperationState.Loading
            try {
                repository.asignarConductor(idViaje, idConductor, EstadoViaje.ACEPTADO)
                
                repository.crearNotificacion(
                    NotificacionEntity(
                        idUsuarioDestino = idUsuarioDestino,
                        mensaje = "Tu viaje #$idViaje ha sido aprobado y se le asignó un chofer.",
                        fecha = "Hoy"
                    )
                )

                _operationState.value = AdminOperationState.Success("Chofer asignado correctamente")
            } catch (e: Exception) {
                _operationState.value = AdminOperationState.Error("Error al asignar chofer: ${e.localizedMessage}")
            }
        }
    }

    fun rechazarSolicitud(idViaje: Int, idUsuarioDestino: Int) {
        viewModelScope.launch {
            _operationState.value = AdminOperationState.Loading
            try {
                repository.actualizarEstadoViaje(idViaje, EstadoViaje.RECHAZADO)
                
                repository.crearNotificacion(
                    NotificacionEntity(
                        idUsuarioDestino = idUsuarioDestino,
                        mensaje = "Tu solicitud de viaje #$idViaje ha sido rechazada.",
                        fecha = "Hoy"
                    )
                )

                _operationState.value = AdminOperationState.Success("Solicitud rechazada")
            } catch (e: Exception) {
                _operationState.value = AdminOperationState.Error("Error al rechazar solicitud: ${e.localizedMessage}")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = AdminOperationState.Idle
    }
}
