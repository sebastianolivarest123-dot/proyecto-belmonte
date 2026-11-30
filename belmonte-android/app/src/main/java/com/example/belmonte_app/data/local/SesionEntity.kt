package com.example.belmonte_app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import com.example.belmonte_app.data.remote.RolUsuario
import kotlinx.coroutines.flow.Flow

/** Sesión activa (JWT + datos del usuario). Siempre una única fila (id = 1). */
@Entity(tableName = "sesion")
data class SesionEntity(
    @PrimaryKey val id: Int = 1,
    val token: String,
    val userId: Long,
    val nombreCompleto: String,
    val correo: String,
    val telefono: String?,
    val rol: String,
    val expiraEnEpochMs: Long
) {
    fun rolUsuario(): RolUsuario = RolUsuario.valueOf(rol)
    fun estaVigente(ahoraMs: Long = System.currentTimeMillis()): Boolean = ahoraMs < expiraEnEpochMs
    fun primerNombre(): String = nombreCompleto.substringBefore(' ')
}

@Dao
interface SesionDao {
    @Query("SELECT * FROM sesion WHERE id = 1")
    fun observar(): Flow<SesionEntity?>

    @Query("SELECT * FROM sesion WHERE id = 1")
    suspend fun obtener(): SesionEntity?

    @Upsert
    suspend fun guardar(sesion: SesionEntity)

    @Query("DELETE FROM sesion")
    suspend fun limpiar()
}
