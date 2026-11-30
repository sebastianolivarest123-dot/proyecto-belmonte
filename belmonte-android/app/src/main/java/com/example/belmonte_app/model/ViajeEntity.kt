package com.example.belmonte_app.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EstadoViaje(val label: String) {
    EN_CONFIRMACION("En confirmación"),
    ACEPTADO("Aceptado"),
    RECHAZADO("Rechazado"),
    EN_CURSO("En curso"),
    CONCLUIDO("Concluido")
}

@Immutable
@Entity(tableName = "viajes")
data class ViajeEntity(
    @PrimaryKey(autoGenerate = true)
    val idViaje: Int = 0,
    val idUsuario: Int,
    val idConductor: Int? = null,
    val destino: String,
    val fecha: String,
    val puntoPartida: String,
    val horaPartida: String,
    val cantidadPasajeros: Int,
    val estado: EstadoViaje,
    val tieneSolicitudModificacion: Boolean = false,
    val nuevoDestinoModificacion: String? = null,
    val nuevaFechaModificacion: String? = null,
    val nuevaHoraModificacion: String? = null
)
