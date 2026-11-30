package com.example.belmonte_app.data.remote

import com.google.gson.annotations.SerializedName

enum class RolUsuario { SOLICITANTE, CONDUCTOR, ADMINISTRADOR }

enum class EstadoViaje(val label: String) {
    PENDIENTE("Pendiente"),
    ASIGNADO("Asignado"),
    EN_CURSO("En curso"),
    FINALIZADO("Finalizado"),
    RECHAZADO("Rechazado");

    val esActivo: Boolean get() = this == PENDIENTE || this == ASIGNADO || this == EN_CURSO
}

// ---------- Auth / Usuarios ----------
data class LoginRequest(val correo: String, val contrasena: String)

data class RegisterRequest(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val telefono: String?,
    val fechaNacimiento: String?,
    val contrasena: String
)

data class UsuarioDto(
    val id: Long,
    val nombre: String? = null,
    val apellido: String? = null,
    val nombreCompleto: String,
    val correo: String,
    val telefono: String? = null,
    val fechaNacimiento: String? = null,
    val rol: RolUsuario,
    val activo: Boolean = true
)

data class AuthResponse(
    val token: String,
    val tipo: String,
    val expiraEnMs: Long,
    val usuario: UsuarioDto
)

// ---------- Viajes ----------
data class CoordenadaDto(val direccion: String, val lat: Double, val lng: Double)

data class ConductorResumenDto(val id: Long, val nombreCompleto: String?, val telefono: String?)

data class ViajeDto(
    val id: Long,
    val codigo: String,
    val solicitanteId: Long,
    val nombrePasajero: String,
    val telefonoPasajero: String? = null,
    val conductor: ConductorResumenDto? = null,
    val fechaViaje: String,
    val horaPartida: String,
    val origen: CoordenadaDto,
    val destino: CoordenadaDto,
    val numeroVuelo: String? = null,
    val cantidadPasajeros: Int = 1,
    val observaciones: String? = null,
    val estado: EstadoViaje,
    val qrToken: String? = null,
    val tieneModificacionPendiente: Boolean = false,
    val iniciadoEn: String? = null,
    val finalizadoEn: String? = null
)

data class CrearViajeRequest(
    val nombrePasajero: String?,
    val telefonoPasajero: String?,
    val fechaViaje: String,
    val horaPartida: String,
    val origenDireccion: String,
    val origenLat: Double,
    val origenLng: Double,
    val destinoDireccion: String,
    val destinoLat: Double,
    val destinoLng: Double,
    val numeroVuelo: String?,
    val cantidadPasajeros: Int,
    val observaciones: String?
)

data class AsignarRequest(
    val conductorId: Long,
    val nombreConductor: String? = null,
    val telefonoConductor: String? = null
)

data class IniciarQrRequest(val qrToken: String)

data class ResumenDto(
    val total: Long = 0,
    val pendientes: Long = 0,
    val asignados: Long = 0,
    val enCurso: Long = 0,
    val finalizados: Long = 0,
    val rechazados: Long = 0
)

data class UbicacionDto(
    val id: Long,
    val nombre: String,
    val direccion: String,
    val latitud: Double,
    val longitud: Double,
    val categoria: String
)

// ---------- Modificaciones ----------
data class SolicitarModificacionRequest(
    val nuevoDestinoDireccion: String? = null,
    val nuevoDestinoLat: Double? = null,
    val nuevoDestinoLng: Double? = null,
    val nuevaFechaViaje: String? = null,
    val nuevaHoraPartida: String? = null,
    val nuevoNumeroVuelo: String? = null,
    val motivo: String? = null
)

data class ModificacionDto(
    val id: Long,
    val viajeId: Long,
    val codigoViaje: String,
    val nombrePasajero: String,
    val destinoActual: String,
    val fechaActual: String,
    val horaActual: String,
    val numeroVueloActual: String? = null,
    val nuevoDestinoDireccion: String? = null,
    val nuevoDestinoLat: Double? = null,
    val nuevoDestinoLng: Double? = null,
    val nuevaFechaViaje: String? = null,
    val nuevaHoraPartida: String? = null,
    val nuevoNumeroVuelo: String? = null,
    val motivo: String? = null,
    val estado: String,
    val creadaEn: String? = null
)

// ---------- Notificaciones ----------
data class NotificacionDto(
    val id: Long,
    val usuarioDestinoId: Long,
    val viajeId: Long? = null,
    val titulo: String,
    val mensaje: String,
    val tipo: String,
    val leida: Boolean,
    val creadaEn: String? = null
)

data class BandejaDto(
    val noLeidas: Long = 0,
    val notificaciones: List<NotificacionDto> = emptyList()
)

// ---------- Errores del backend (ApiErrorResponse) ----------
data class ApiErrorBody(
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val path: String? = null,
    @SerializedName("fieldErrors") val fieldErrors: Map<String, String>? = null
)
