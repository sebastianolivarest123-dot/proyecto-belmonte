package com.example.belmonte_app.data.dao

import androidx.room.*
import com.example.belmonte_app.model.NotificacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarNotificacion(notificacion: NotificacionEntity): Long

    @Query("SELECT * FROM notificaciones WHERE idUsuarioDestino = :idUsuario ORDER BY idNotificacion DESC")
    fun obtenerNotificacionesPorUsuario(idUsuario: Int): Flow<List<NotificacionEntity>>

    @Query("UPDATE notificaciones SET leida = 1 WHERE idNotificacion = :idNotificacion")
    suspend fun marcarComoLeida(idNotificacion: Int)
}
