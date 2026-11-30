package com.example.belmonte_app.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RolUsuario {
    USUARIO,
    CONDUCTOR,
    ADMINISTRADOR
}

@Immutable
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: RolUsuario
)
