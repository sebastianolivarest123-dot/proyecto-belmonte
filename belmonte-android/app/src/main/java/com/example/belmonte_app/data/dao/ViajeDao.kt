package com.example.belmonte_app.data.dao

import androidx.room.*
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ViajeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarViaje(viaje: ViajeEntity): Long

    @Update
    suspend fun actualizarViaje(viaje: ViajeEntity)

    @Query("UPDATE viajes SET estado = :nuevoEstado WHERE idViaje = :idViaje")
    suspend fun actualizarEstadoViaje(idViaje: Int, nuevoEstado: EstadoViaje)

    @Query("UPDATE viajes SET idConductor = :idConductor, estado = :nuevoEstado WHERE idViaje = :idViaje")
    suspend fun asignarConductor(idViaje: Int, idConductor: Int, nuevoEstado: EstadoViaje)

    @Query("SELECT * FROM viajes ORDER BY idViaje DESC")
    fun obtenerTodosLosViajes(): Flow<List<ViajeEntity>>

    @Query("SELECT * FROM viajes WHERE idUsuario = :idUsuario ORDER BY idViaje DESC")
    fun obtenerViajesPorUsuario(idUsuario: Int): Flow<List<ViajeEntity>>

    @Query("SELECT * FROM viajes WHERE idConductor = :idConductor ORDER BY idViaje DESC")
    fun obtenerViajesPorConductor(idConductor: Int): Flow<List<ViajeEntity>>

    @Query("SELECT * FROM viajes WHERE estado = 'EN_CONFIRMACION' ORDER BY idViaje DESC")
    fun obtenerViajesPendientes(): Flow<List<ViajeEntity>>

    @Query("UPDATE viajes SET tieneSolicitudModificacion = 1, nuevoDestinoModificacion = :nuevoDestino, nuevaFechaModificacion = :nuevaFecha, nuevaHoraModificacion = :nuevaHora WHERE idViaje = :idViaje")
    suspend fun solicitarModificacion(idViaje: Int, nuevoDestino: String, nuevaFecha: String, nuevaHora: String)

    @Query("UPDATE viajes SET destino = COALESCE(nuevoDestinoModificacion, destino), fecha = COALESCE(nuevaFechaModificacion, fecha), horaPartida = COALESCE(nuevaHoraModificacion, horaPartida), tieneSolicitudModificacion = 0, nuevoDestinoModificacion = NULL, nuevaFechaModificacion = NULL, nuevaHoraModificacion = NULL WHERE idViaje = :idViaje")
    suspend fun aprobarModificacion(idViaje: Int)

    @Query("UPDATE viajes SET tieneSolicitudModificacion = 0, nuevoDestinoModificacion = NULL, nuevaFechaModificacion = NULL, nuevaHoraModificacion = NULL WHERE idViaje = :idViaje")
    suspend fun rechazarModificacion(idViaje: Int)

    @Query("SELECT * FROM viajes WHERE tieneSolicitudModificacion = 1 ORDER BY idViaje DESC")
    fun obtenerSolicitudesModificacion(): Flow<List<ViajeEntity>>

    @Query("SELECT * FROM viajes WHERE idViaje = :idViaje LIMIT 1")
    suspend fun obtenerViajePorIdSync(idViaje: Int): ViajeEntity?

    @Delete
    suspend fun eliminarViaje(viaje: ViajeEntity)
}
