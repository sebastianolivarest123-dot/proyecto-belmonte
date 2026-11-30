package com.example.belmonte_app.data

import com.example.belmonte_app.data.dao.NotificacionDao
import com.example.belmonte_app.data.dao.UsuarioDao
import com.example.belmonte_app.data.dao.ViajeDao
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.NotificacionEntity
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.model.UsuarioEntity
import com.example.belmonte_app.model.ViajeEntity
import kotlinx.coroutines.flow.Flow

class BelmonteRepository(
    private val usuarioDao: UsuarioDao,
    private val viajeDao: ViajeDao,
    private val notificacionDao: NotificacionDao,
    private val preferenciasLocalStore: PreferenciasLocalStore
) {
    // --- USUARIOS ---
    suspend fun registrarUsuario(usuario: UsuarioEntity): Long = usuarioDao.insertarUsuario(usuario)

    suspend fun buscarPorCorreo(correo: String): UsuarioEntity? = usuarioDao.buscarPorCorreo(correo)

    suspend fun login(correo: String, contrasena: String): UsuarioEntity? = usuarioDao.login(correo, contrasena)

    fun obtenerUsuarioPorId(id: Int): Flow<UsuarioEntity?> = usuarioDao.obtenerUsuarioPorId(id)

    fun obtenerUsuariosPorRol(rol: RolUsuario): Flow<List<UsuarioEntity>> = usuarioDao.obtenerUsuariosPorRol(rol)

    suspend fun obtenerUsuariosPorRolSync(rol: RolUsuario): List<UsuarioEntity> = usuarioDao.obtenerUsuariosPorRolSync(rol)

    fun obtenerTodosLosUsuarios(): Flow<List<UsuarioEntity>> = usuarioDao.obtenerTodosLosUsuarios()

    // --- VIAJES ---
    suspend fun solicitarViaje(viaje: ViajeEntity): Long = viajeDao.insertarViaje(viaje)

    suspend fun actualizarViaje(viaje: ViajeEntity) = viajeDao.actualizarViaje(viaje)

    suspend fun actualizarEstadoViaje(idViaje: Int, nuevoEstado: EstadoViaje) = viajeDao.actualizarEstadoViaje(idViaje, nuevoEstado)

    suspend fun asignarConductor(idViaje: Int, idConductor: Int, nuevoEstado: EstadoViaje = EstadoViaje.ACEPTADO) =
        viajeDao.asignarConductor(idViaje, idConductor, nuevoEstado)

    suspend fun eliminarViaje(viaje: ViajeEntity) = viajeDao.eliminarViaje(viaje)

    suspend fun obtenerViajePorIdSync(idViaje: Int): ViajeEntity? = viajeDao.obtenerViajePorIdSync(idViaje)

    fun obtenerTodosLosViajes(): Flow<List<ViajeEntity>> = viajeDao.obtenerTodosLosViajes()

    fun obtenerViajesPorUsuario(idUsuario: Int): Flow<List<ViajeEntity>> = viajeDao.obtenerViajesPorUsuario(idUsuario)

    fun obtenerViajesPorConductor(idConductor: Int): Flow<List<ViajeEntity>> = viajeDao.obtenerViajesPorConductor(idConductor)

    fun obtenerViajesPendientes(): Flow<List<ViajeEntity>> = viajeDao.obtenerViajesPendientes()

    suspend fun solicitarModificacion(idViaje: Int, nuevoDestino: String, nuevaFecha: String, nuevaHora: String) =
        viajeDao.solicitarModificacion(idViaje, nuevoDestino, nuevaFecha, nuevaHora)

    suspend fun aprobarModificacion(idViaje: Int) = viajeDao.aprobarModificacion(idViaje)

    suspend fun rechazarModificacion(idViaje: Int) = viajeDao.rechazarModificacion(idViaje)

    fun obtenerSolicitudesModificacion(): Flow<List<ViajeEntity>> = viajeDao.obtenerSolicitudesModificacion()

    // --- NOTIFICACIONES ---
    suspend fun crearNotificacion(notificacion: NotificacionEntity): Long = notificacionDao.insertarNotificacion(notificacion)

    fun obtenerNotificacionesPorUsuario(idUsuario: Int): Flow<List<NotificacionEntity>> =
        notificacionDao.obtenerNotificacionesPorUsuario(idUsuario)

    suspend fun marcarNotificacionComoLeida(idNotificacion: Int) = notificacionDao.marcarComoLeida(idNotificacion)

    // --- PREFERENCIAS DATASTORE ---
    val esModoOscuro: Flow<Boolean> = preferenciasLocalStore.esModoOscuroFlow

    suspend fun setModoOscuro(esOscuro: Boolean) = preferenciasLocalStore.guardarModoOscuro(esOscuro)
}
