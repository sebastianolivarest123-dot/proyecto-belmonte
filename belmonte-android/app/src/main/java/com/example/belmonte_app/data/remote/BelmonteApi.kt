package com.example.belmonte_app.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Contrato REST contra el API Gateway (`/api/v1/`). */
interface BelmonteApi {

    // Auth y usuarios
    @POST("auth/login") suspend fun login(@Body request: LoginRequest): AuthResponse
    @POST("auth/register") suspend fun register(@Body request: RegisterRequest): AuthResponse
    @GET("auth/me") suspend fun me(): UsuarioDto
    @GET("usuarios/conductores") suspend fun conductores(): List<UsuarioDto>

    // Ubicaciones georreferenciadas
    @GET("ubicaciones") suspend fun ubicaciones(): List<UbicacionDto>

    // Viajes
    @POST("viajes") suspend fun crearViaje(@Body request: CrearViajeRequest): ViajeDto
    @GET("viajes/mios") suspend fun misViajes(@Query("estado") estado: String? = null): List<ViajeDto>

    @GET("viajes/conductor")
    suspend fun viajesConductor(
        @Query("soloHoy") soloHoy: Boolean,
        @Query("fecha") fecha: String? = null,
        @Query("estado") estado: String? = null
    ): List<ViajeDto>

    @GET("viajes")
    suspend fun viajesAdmin(
        @Query("estado") estado: String? = null,
        @Query("fecha") fecha: String? = null,
        @Query("conductorId") conductorId: Long? = null
    ): List<ViajeDto>

    @GET("viajes/resumen") suspend fun resumen(@Query("fecha") fecha: String? = null): ResumenDto

    @GET("viajes/conductores-disponibles")
    suspend fun conductoresDisponibles(
        @Query("fecha") fecha: String,
        @Query("hora") hora: String,
        @Query("excluirViajeId") excluirViajeId: Long? = null
    ): List<UsuarioDto>

    @GET("viajes/{id}") suspend fun detalleViaje(@Path("id") id: Long): ViajeDto
    @PUT("viajes/{id}/asignar") suspend fun asignar(@Path("id") id: Long, @Body request: AsignarRequest): ViajeDto
    @PUT("viajes/{id}/rechazar") suspend fun rechazarViaje(@Path("id") id: Long): ViajeDto
    @PATCH("viajes/{id}/iniciar") suspend fun iniciarViaje(@Path("id") id: Long): ViajeDto
    @PATCH("viajes/{id}/finalizar") suspend fun finalizarViaje(@Path("id") id: Long): ViajeDto
    @POST("viajes/iniciar-qr") suspend fun iniciarPorQr(@Body request: IniciarQrRequest): ViajeDto

    // Modificaciones
    @POST("viajes/{id}/modificaciones")
    suspend fun solicitarModificacion(@Path("id") id: Long, @Body request: SolicitarModificacionRequest): ModificacionDto

    @GET("modificaciones/pendientes") suspend fun modificacionesPendientes(): List<ModificacionDto>
    @PUT("modificaciones/{id}/aprobar") suspend fun aprobarModificacion(@Path("id") id: Long): ModificacionDto
    @PUT("modificaciones/{id}/rechazar") suspend fun rechazarModificacion(@Path("id") id: Long): ModificacionDto

    // Notificaciones
    @GET("notificaciones") suspend fun bandeja(): BandejaDto
    @PATCH("notificaciones/{id}/leer") suspend fun leerNotificacion(@Path("id") id: Long): NotificacionDto
    @PATCH("notificaciones/leer-todas") suspend fun leerTodas(): Map<String, Int>
}
