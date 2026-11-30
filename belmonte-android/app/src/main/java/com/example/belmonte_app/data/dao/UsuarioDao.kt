package com.example.belmonte_app.data.dao

import androidx.room.*
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.model.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND contrasena = :contrasena LIMIT 1")
    suspend fun login(correo: String, contrasena: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    fun obtenerUsuarioPorId(id: Int): Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuarios WHERE rol = :rol")
    fun obtenerUsuariosPorRol(rol: RolUsuario): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuarios WHERE rol = :rol")
    suspend fun obtenerUsuariosPorRolSync(rol: RolUsuario): List<UsuarioEntity>

    @Query("DELETE FROM usuarios WHERE rol = 'CONDUCTOR'")
    suspend fun eliminarConductores()

    @Query("SELECT * FROM usuarios")
    fun obtenerTodosLosUsuarios(): Flow<List<UsuarioEntity>>
}
