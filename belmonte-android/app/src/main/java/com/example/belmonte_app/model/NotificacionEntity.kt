package com.example.belmonte_app.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "notificaciones")
data class NotificacionEntity(
    @PrimaryKey(autoGenerate = true)
    val idNotificacion: Int = 0,
    val idUsuarioDestino: Int,
    val mensaje: String,
    val fecha: String,
    val leida: Boolean = false
)
