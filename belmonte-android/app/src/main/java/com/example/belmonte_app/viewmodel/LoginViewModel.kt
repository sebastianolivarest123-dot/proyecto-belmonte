package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.NotificacionEntity
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.model.UsuarioEntity
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LoginUiState {
    object Idle : LoginUiState
    object Loading : LoginUiState
    data class Success(val usuario: UsuarioEntity) : LoginUiState
    object RegistroExitoso : LoginUiState
    data class Error(val mensaje: String) : LoginUiState
}

class LoginViewModel(
    private val repository: BelmonteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _usuarioActual = MutableStateFlow<UsuarioEntity?>(null)
    val usuarioActual: StateFlow<UsuarioEntity?> = _usuarioActual.asStateFlow()

    val esModoOscuro: StateFlow<Boolean> = repository.esModoOscuro
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun login(correo: String, contrasena: String) {
        val correoClean = correo.trim()
        val contrasenaClean = contrasena.trim()

        if (correoClean.isBlank() || contrasenaClean.isBlank()) {
            _uiState.value = LoginUiState.Error("Por favor ingrese correo y contraseña.")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val usuario = repository.login(correoClean, contrasenaClean)
                if (usuario != null) {
                    _usuarioActual.value = usuario
                    _uiState.value = LoginUiState.Success(usuario)
                } else {
                    _uiState.value = LoginUiState.Error("Credenciales inválidas. Verifique su correo y contraseña.")
                }
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error("Error al iniciar sesión: ${e.localizedMessage}")
            }
        }
    }

    fun registrarUsuario(
        correo: String,
        nombre: String,
        apellido: String,
        fechaNacimiento: String,
        contrasena: String
    ) {
        val correoClean = correo.trim()
        val nombreClean = nombre.trim()
        val apellidoClean = apellido.trim()
        val contrasenaClean = contrasena.trim()

        if (correoClean.isBlank() || nombreClean.isBlank() || contrasenaClean.isBlank()) {
            _uiState.value = LoginUiState.Error("Todos los campos obligatorios deben ser completados.")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                // Verificar si el correo ya existe
                val existente = repository.buscarPorCorreo(correoClean)
                if (existente != null) {
                    _uiState.value = LoginUiState.Error(
                        "Este correo ya se encuentra en uso. Ingrese un nuevo correo"
                    )
                    return@launch
                }

                val nuevoUsuario = UsuarioEntity(
                    nombre = if (apellidoClean.isNotBlank()) "$nombreClean $apellidoClean" else nombreClean,
                    correo = correoClean,
                    contrasena = contrasenaClean,
                    rol = RolUsuario.USUARIO
                )

                repository.registrarUsuario(nuevoUsuario)
                _uiState.value = LoginUiState.RegistroExitoso
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error("Error en el registro: ${e.localizedMessage}")
            }
        }
    }

    fun toggleModoOscuro(esOscuro: Boolean) {
        viewModelScope.launch {
            repository.setModoOscuro(esOscuro)
        }
    }

    // --- LOGICA DE VIAJES Y NOTIFICACIONES ---

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val misViajes: StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = _usuarioActual
        .flatMapLatest { usuario ->
            val emptyViajes: List<com.example.belmonte_app.model.ViajeEntity> = emptyList()
            if (usuario != null) repository.obtenerViajesPorUsuario(usuario.id)
            else flowOf(emptyViajes)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val viajesConductor: StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = _usuarioActual
        .flatMapLatest { usuario ->
            val emptyViajes: List<com.example.belmonte_app.model.ViajeEntity> = emptyList()
            if (usuario != null) repository.obtenerViajesPorConductor(usuario.id)
            else flowOf(emptyViajes)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solicitudesPendientes: StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = repository.obtenerViajesPendientes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todosLosViajes: StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = repository.obtenerTodosLosViajes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val choferes: StateFlow<List<UsuarioEntity>> = repository.obtenerUsuariosPorRol(RolUsuario.CONDUCTOR)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val misNotificaciones: StateFlow<List<com.example.belmonte_app.model.NotificacionEntity>> = _usuarioActual
        .flatMapLatest { usuario ->
            val emptyNotif: List<com.example.belmonte_app.model.NotificacionEntity> = emptyList()
            if (usuario != null) repository.obtenerNotificacionesPorUsuario(usuario.id)
            else flowOf(emptyNotif)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val solicitudesModificacion: StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = repository.obtenerSolicitudesModificacion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun solicitarViaje(destino: String, puntoPartida: String, fecha: String, horaPartida: String, cantidadPasajeros: Int, observaciones: String) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            val nuevoViaje = com.example.belmonte_app.model.ViajeEntity(
                idUsuario = usuario.id,
                destino = destino,
                fecha = fecha,
                puntoPartida = puntoPartida,
                horaPartida = horaPartida,
                cantidadPasajeros = cantidadPasajeros,
                estado = com.example.belmonte_app.model.EstadoViaje.EN_CONFIRMACION
            )
            repository.solicitarViaje(nuevoViaje)
            
            // Generar notificación para el administrador: "Nueva solicitud de viaje en bandeja"
            val admins = repository.obtenerUsuariosPorRolSync(RolUsuario.ADMINISTRADOR)
            admins.forEach { admin ->
                repository.crearNotificacion(
                    com.example.belmonte_app.model.NotificacionEntity(
                        idUsuarioDestino = admin.id,
                        mensaje = "Nueva solicitud de viaje en bandeja",
                        fecha = fecha
                    )
                )
            }
        }
    }

    fun solicitarModificacionViaje(idViaje: Int, nuevoDestino: String, nuevaFecha: String, nuevaHora: String) {
        viewModelScope.launch {
            repository.solicitarModificacion(idViaje, nuevoDestino, nuevaFecha, nuevaHora)
            
            // Notificación al Administrador
            val admins = repository.obtenerUsuariosPorRolSync(RolUsuario.ADMINISTRADOR)
            admins.forEach { admin ->
                repository.crearNotificacion(
                    com.example.belmonte_app.model.NotificacionEntity(
                        idUsuarioDestino = admin.id,
                        mensaje = "Nueva modificación de viaje en bandeja",
                        fecha = "Hoy"
                    )
                )
            }
        }
    }

    fun obtenerMisViajes(): StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = misViajes

    fun obtenerViajesConductor(): StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = viajesConductor

    fun obtenerSolicitudesPendientes(): StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = solicitudesPendientes

    fun obtenerSolicitudesModificacion(): StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = solicitudesModificacion

    fun obtenerTodosLosViajes(): StateFlow<List<com.example.belmonte_app.model.ViajeEntity>> = todosLosViajes

    fun obtenerChoferes(): StateFlow<List<UsuarioEntity>> = choferes

    fun obtenerMisNotificaciones(): StateFlow<List<com.example.belmonte_app.model.NotificacionEntity>> = misNotificaciones

    fun asignarChofer(idViaje: Int, idConductor: Int, idUsuarioCliente: Int) {
        viewModelScope.launch {
            repository.asignarConductor(idViaje, idConductor, com.example.belmonte_app.model.EstadoViaje.ACEPTADO)
            
            // Notificar al chofer: "Nuevo viaje asignado en itinerario"
            repository.crearNotificacion(
                com.example.belmonte_app.model.NotificacionEntity(
                    idUsuarioDestino = idConductor,
                    mensaje = "Nuevo viaje asignado en itinerario",
                    fecha = "Hoy"
                )
            )
            // Notificar al usuario: "Nuevo viaje aprobado en Mis viajes"
            repository.crearNotificacion(
                com.example.belmonte_app.model.NotificacionEntity(
                    idUsuarioDestino = idUsuarioCliente,
                    mensaje = "Nuevo viaje aprobado en Mis viajes",
                    fecha = "Hoy"
                )
            )
        }
    }

    fun rechazarViaje(idViaje: Int, idUsuarioCliente: Int) {
        viewModelScope.launch {
            repository.actualizarEstadoViaje(idViaje, com.example.belmonte_app.model.EstadoViaje.RECHAZADO)
            // Notificar al usuario: "Nuevo viaje rechazado en Mis viajes"
            repository.crearNotificacion(
                com.example.belmonte_app.model.NotificacionEntity(
                    idUsuarioDestino = idUsuarioCliente,
                    mensaje = "Nuevo viaje rechazado en Mis viajes",
                    fecha = "Hoy"
                )
            )
        }
    }

    fun aprobarModificacionViaje(idViaje: Int, idUsuarioCliente: Int) {
        viewModelScope.launch {
            repository.aprobarModificacion(idViaje)
            // Notificar al usuario: "Modificación de viaje aprobada"
            repository.crearNotificacion(
                com.example.belmonte_app.model.NotificacionEntity(
                    idUsuarioDestino = idUsuarioCliente,
                    mensaje = "Modificación de viaje aprobada",
                    fecha = "Hoy"
                )
            )
        }
    }

    fun rechazarModificacionViaje(idViaje: Int, idUsuarioCliente: Int) {
        viewModelScope.launch {
            repository.rechazarModificacion(idViaje)
            // Notificar al usuario: "Modificación de viaje rechazada"
            repository.crearNotificacion(
                com.example.belmonte_app.model.NotificacionEntity(
                    idUsuarioDestino = idUsuarioCliente,
                    mensaje = "Modificación de viaje rechazada",
                    fecha = "Hoy"
                )
            )
        }
    }

    fun modificarEstadoViaje(idViaje: Int, nuevoEstado: com.example.belmonte_app.model.EstadoViaje) {
        viewModelScope.launch {
            repository.actualizarEstadoViaje(idViaje, nuevoEstado)
            
            // Notificar al pasajero sobre el inicio o fin del viaje
            val viajeActual = repository.obtenerViajePorIdSync(idViaje)
            if (viajeActual != null) {
                val mensajeNotif = when (nuevoEstado) {
                    com.example.belmonte_app.model.EstadoViaje.EN_CURSO -> "El viaje ha iniciado"
                    com.example.belmonte_app.model.EstadoViaje.CONCLUIDO -> "El viaje ha finalizado con éxito"
                    else -> null
                }
                if (mensajeNotif != null) {
                    repository.crearNotificacion(
                        com.example.belmonte_app.model.NotificacionEntity(
                            idUsuarioDestino = viajeActual.idUsuario,
                            mensaje = mensajeNotif,
                            fecha = "Hoy"
                        )
                    )
                }
            }
        }
    }

    fun eliminarViaje(viaje: com.example.belmonte_app.model.ViajeEntity) {
        viewModelScope.launch {
            repository.eliminarViaje(viaje)
        }
    }

    fun marcarNotificacionLeida(idNotificacion: Int) {
        viewModelScope.launch {
            repository.marcarNotificacionComoLeida(idNotificacion)
        }
    }

    fun escanearQrEIniciarCarrera(
        context: android.content.Context,
        onExito: (com.example.belmonte_app.model.ViajeEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        val options = com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE
        val scannerOptions = com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(options)
            .build()
        val scanner = com.google.mlkit.vision.codescanner.GmsBarcodeScanning.getClient(context, scannerOptions)

        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val rawValue = barcode.rawValue
                if (rawValue == "belmonte://iniciar_carrera") {
                    viewModelScope.launch {
                        val usuario = _usuarioActual.value
                        if (usuario != null) {
                            val misViajes = repository.obtenerViajesPorUsuario(usuario.id).first()
                            val viajeActivo = misViajes.firstOrNull { 
                                it.estado == com.example.belmonte_app.model.EstadoViaje.ACEPTADO || 
                                it.estado == com.example.belmonte_app.model.EstadoViaje.EN_CONFIRMACION ||
                                it.estado == com.example.belmonte_app.model.EstadoViaje.EN_CURSO
                            }
                            if (viajeActivo != null) {
                                repository.actualizarEstadoViaje(viajeActivo.idViaje, com.example.belmonte_app.model.EstadoViaje.EN_CURSO)
                                onExito(viajeActivo.copy(estado = com.example.belmonte_app.model.EstadoViaje.EN_CURSO))
                            } else {
                                onError("No se encontró un viaje activo para este usuario")
                            }
                        } else {
                            onError("Sesión no válida")
                        }
                    }
                } else {
                    onError("Código QR inválido para este viaje")
                }
            }
            .addOnFailureListener { e ->
                onError("Error al escanear QR: ${e.localizedMessage}")
            }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _uiState.value = LoginUiState.Idle
    }


    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }
}
