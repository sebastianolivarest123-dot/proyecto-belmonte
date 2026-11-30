package com.example.belmonte_app.data

import androidx.room.TypeConverter
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.RolUsuario

class Converters {
    @TypeConverter
    fun fromRolUsuario(rol: RolUsuario): String = rol.name

    @TypeConverter
    fun toRolUsuario(rolStr: String): RolUsuario = RolUsuario.valueOf(rolStr)

    @TypeConverter
    fun fromEstadoViaje(estado: EstadoViaje): String = estado.name

    @TypeConverter
    fun toEstadoViaje(estadoStr: String): EstadoViaje = EstadoViaje.valueOf(estadoStr)
}
