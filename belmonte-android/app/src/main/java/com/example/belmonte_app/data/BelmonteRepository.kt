package com.example.belmonte_app.data

import com.example.belmonte_app.data.local.InMemoryThemePreferences
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.local.ThemePreferences
import com.example.belmonte_app.data.remote.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/** Única puerta de acceso a datos: API REST (vía Gateway) + sesión persistente + preferencias. */
class BelmonteRepository(
    private val api: BelmonteApi,
    val session: SessionManager,
    private val prefs: ThemePreferences = InMemoryThemePreferences()
) {
    private suspend fun <T> call(block: suspend () -> T): ApiResult<T> =
        try {
            ApiResult.Ok(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiErrors.fromThrowable(e)
        }

    // ---- Preferencias ----
    val esModoOscuro: Flow<Boolean> = prefs.esModoOscuroFlow
    suspend fun setModoOscuro(oscuro: Boolean) = prefs.guardarModoOscuro(oscuro)

    // ---- Auth ----
    suspend fun login(correo: String, contrasena: String): ApiResult<AuthResponse> =
        call { api.login(LoginRequest(correo, contrasena)) }.also { if (it is ApiResult.Ok) session.iniciar(it.data) }

    suspend fun registrar(request: RegisterRequest): ApiResult<AuthResponse> =
        call { api.register(request) }.also { if (it is ApiResult.Ok) session.iniciar(it.data) }

    suspend fun cerrarSesion() = session.cerrar()

    // ---- Ubicaciones ----
    suspend fun ubicaciones() = call { api.ubicaciones() }

    // ---- Viajes (solicitante) ----
    suspend fun crearViaje(request: CrearViajeRequest) = call { api.crearViaje(request) }
    suspend fun misViajes() = call { api.misViajes() }
    suspend fun iniciarPorQr(token: String) = call { api.iniciarPorQr(IniciarQrRequest(token)) }
    suspend fun solicitarModificacion(id: Long, request: SolicitarModificacionRequest) =
        call { api.solicitarModificacion(id, request) }

    // ---- Viajes (conductor) ----
    suspend fun viajesConductor(soloHoy: Boolean) = call { api.viajesConductor(soloHoy) }
    suspend fun iniciarViaje(id: Long) = call { api.iniciarViaje(id) }
    suspend fun finalizarViaje(id: Long) = call { api.finalizarViaje(id) }

    // ---- Viajes (administrador) ----
    suspend fun viajesAdmin(estado: EstadoViaje? = null, fecha: String? = null) =
        call { api.viajesAdmin(estado?.name, fecha, null) }

    suspend fun resumen(fecha: String? = null) = call { api.resumen(fecha) }

    suspend fun conductoresDisponibles(fecha: String, hora: String, excluirViajeId: Long?) =
        call { api.conductoresDisponibles(fecha, hora, excluirViajeId) }

    suspend fun asignar(id: Long, conductor: UsuarioDto) =
        call { api.asignar(id, AsignarRequest(conductor.id, conductor.nombreCompleto, conductor.telefono)) }

    suspend fun rechazarViaje(id: Long) = call { api.rechazarViaje(id) }

    suspend fun modificacionesPendientes() = call { api.modificacionesPendientes() }
    suspend fun aprobarModificacion(id: Long) = call { api.aprobarModificacion(id) }
    suspend fun rechazarModificacion(id: Long) = call { api.rechazarModificacion(id) }

    // ---- Notificaciones ----
    suspend fun bandeja() = call { api.bandeja() }
    suspend fun marcarLeida(id: Long) = call { api.leerNotificacion(id) }
    suspend fun marcarTodasLeidas() = call { api.leerTodas() }
}
