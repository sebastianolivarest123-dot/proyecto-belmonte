package com.example.belmonte_app.data.local

import com.example.belmonte_app.data.remote.AuthResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Fuente de verdad de la sesión: mantiene el JWT en memoria (para el interceptor HTTP)
 * y lo persiste en Room para sobrevivir reinicios de la app.
 */
class SessionManager(
    private val dao: SesionDao,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) {
    @Volatile
    var token: String? = null
        private set

    private val _sesion = MutableStateFlow<SesionEntity?>(null)
    val sesion: StateFlow<SesionEntity?> = _sesion.asStateFlow()

    private val _restaurada = MutableStateFlow(false)
    val restaurada: StateFlow<Boolean> = _restaurada.asStateFlow()

    /** Lee la sesión guardada; descarta la sesión si el token ya expiró. */
    suspend fun restaurar() {
        val guardada = dao.obtener()
        if (guardada != null && guardada.estaVigente()) {
            token = guardada.token
            _sesion.value = guardada
        } else if (guardada != null) {
            dao.limpiar()
        }
        _restaurada.value = true
    }

    suspend fun iniciar(auth: AuthResponse, ahoraMs: Long = System.currentTimeMillis()) {
        val u = auth.usuario
        val entidad = SesionEntity(
            token = auth.token,
            userId = u.id,
            nombreCompleto = u.nombreCompleto,
            correo = u.correo,
            telefono = u.telefono,
            rol = u.rol.name,
            expiraEnEpochMs = ahoraMs + auth.expiraEnMs
        )
        dao.guardar(entidad)
        token = entidad.token
        _sesion.value = entidad
    }

    suspend fun cerrar() {
        token = null
        _sesion.value = null
        dao.limpiar()
    }

    /** Llamado desde el interceptor HTTP (hilo no suspendible) ante un 401. */
    fun sesionExpirada() {
        token = null
        _sesion.value = null
        scope.launch { dao.limpiar() }
    }
}
