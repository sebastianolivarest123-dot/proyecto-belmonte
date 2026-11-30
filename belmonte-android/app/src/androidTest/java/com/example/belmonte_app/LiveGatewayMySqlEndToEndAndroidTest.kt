package com.example.belmonte_app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.InMemoryThemePreferences
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.CrearViajeRequest
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.data.remote.SolicitarModificacionRequest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import kotlin.random.Random

/**
 * Prueba de integración real extremo a extremo:
 * Emulador Android (10.0.2.2:8080) -> API Gateway -> Microservicios (8081/8082/8083) -> MySQL/XAMPP (3306).
 */
@RunWith(AndroidJUnit4::class)
class LiveGatewayMySqlEndToEndAndroidTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: BelmonteRepository

    @Before
    fun setUp() {
        val context: Context = ApplicationProvider.getApplicationContext()
        db = AppDatabase.inMemory(context)
        val sessionManager = SessionManager(db.sesionDao())
        val api = ApiClient.create(sessionManager, BuildConfig.BASE_URL, debug = true)
        repo = BelmonteRepository(api, sessionManager, InMemoryThemePreferences())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun flujoIntegralRealAppGatewayMicroserviciosYMySqlConUsuariosDataSeeder() = runBlocking {
        // 1. Login Solicitante precargado por AuthDataSeeder
        val loginPasajero = repo.login("pasajero@belmonte.com", "pasajero123")
        assertTrue("Login pasajero falló: $loginPasajero", loginPasajero is ApiResult.Ok)
        assertEquals(RolUsuario.SOLICITANTE, (loginPasajero as ApiResult.Ok).data.usuario.rol)
        assertNotNull(db.sesionDao().obtener())

        // 2. Consultar catálogo de ubicaciones georreferenciadas en MySQL
        val ubicacionesRes = repo.ubicaciones()
        assertTrue("Consulta ubicaciones falló: $ubicacionesRes", ubicacionesRes is ApiResult.Ok)
        val ubicaciones = (ubicacionesRes as ApiResult.Ok).data
        assertTrue("Se esperaban ubicaciones del DataSeeder", ubicaciones.size >= 6)
        val origen = ubicaciones.first { it.nombre.contains("Aeropuerto") }
        val destinoInicial = ubicaciones.first { it.nombre.contains("Hotel W") }
        val destinoNuevo = ubicaciones.first { it.nombre.contains("Costanera") }

        // Fecha futura única para evitar colisiones horarias entre corridas repetidas
        val diasExtra = Random.nextLong(30, 360)
        val minutoRandom = Random.nextInt(0, 59)
        val fechaViaje = LocalDate.now().plusDays(diasExtra).toString()
        val horaViaje = "14:%02d".format(minutoRandom)

        // 3. Crear solicitud de traslado georreferenciada con vuelo -> PENDIENTE en MySQL
        val crearRes = repo.crearViaje(
            CrearViajeRequest(
                nombrePasajero = "Camila Soto",
                telefonoPasajero = "+56 9 7222 3301",
                fechaViaje = fechaViaje,
                horaPartida = horaViaje,
                origenDireccion = origen.nombre,
                origenLat = origen.latitud,
                origenLng = origen.longitud,
                destinoDireccion = destinoInicial.nombre,
                destinoLat = destinoInicial.latitud,
                destinoLng = destinoInicial.longitud,
                numeroVuelo = "LA 531",
                cantidadPasajeros = 2,
                observaciones = "Verificación integral Android-Gateway-MySQL"
            )
        )
        assertTrue("Crear viaje falló: $crearRes", crearRes is ApiResult.Ok)
        val viajeCreado = (crearRes as ApiResult.Ok).data
        assertEquals(EstadoViaje.PENDIENTE, viajeCreado.estado)
        assertTrue(!viajeCreado.qrToken.isNullOrBlank())

        // 4. Login Administrador precargado -> verificar notificación, disponibilidad y asignar conductor
        val loginAdmin = repo.login("admin@belmonte.com", "admin123")
        assertTrue("Login admin falló: $loginAdmin", loginAdmin is ApiResult.Ok)
        assertEquals(RolUsuario.ADMINISTRADOR, (loginAdmin as ApiResult.Ok).data.usuario.rol)

        val bandejaAdmin = repo.bandeja()
        assertTrue(bandejaAdmin is ApiResult.Ok)
        assertTrue((bandejaAdmin as ApiResult.Ok).data.notificaciones.any { it.viajeId == viajeCreado.id })

        val disponiblesRes = repo.conductoresDisponibles(fechaViaje, horaViaje, viajeCreado.id)
        assertTrue("Conductores disponibles falló: $disponiblesRes", disponiblesRes is ApiResult.Ok)
        val sebastian = (disponiblesRes as ApiResult.Ok).data.first { it.correo == "sebastianolivares@belmonte.com" }

        val asignarRes = repo.asignar(viajeCreado.id, sebastian)
        assertTrue("Asignar conductor falló: $asignarRes", asignarRes is ApiResult.Ok)
        assertEquals(EstadoViaje.ASIGNADO, (asignarRes as ApiResult.Ok).data.estado)

        // 5. Solicitante pide modificación de destino y vuelo -> Admin la aprueba -> MySQL persiste cambios
        repo.login("pasajero@belmonte.com", "pasajero123")
        val modRes = repo.solicitarModificacion(
            viajeCreado.id,
            SolicitarModificacionRequest(
                nuevoDestinoDireccion = destinoNuevo.nombre,
                nuevoDestinoLat = destinoNuevo.latitud,
                nuevoDestinoLng = destinoNuevo.longitud,
                nuevoNumeroVuelo = "LA 900",
                motivo = "Cambio de sede de reunión"
            )
        )
        assertTrue("Solicitar modificación falló: $modRes", modRes is ApiResult.Ok)
        val modId = (modRes as ApiResult.Ok).data.id

        repo.login("admin@belmonte.com", "admin123")
        val aprobarModRes = repo.aprobarModificacion(modId)
        assertTrue("Aprobar modificación falló: $aprobarModRes", aprobarModRes is ApiResult.Ok)
        assertEquals("APROBADA", (aprobarModRes as ApiResult.Ok).data.estado)

        // 6. Solicitante verifica cambios aplicados e inicia el viaje mediante el QR único -> EN_CURSO
        repo.login("pasajero@belmonte.com", "pasajero123")
        val misViajes = (repo.misViajes() as ApiResult.Ok).data
        val actualizado = misViajes.first { it.id == viajeCreado.id }
        assertEquals(destinoNuevo.nombre, actualizado.destino.direccion)
        assertEquals("LA 900", actualizado.numeroVuelo)

        val iniciarQrRes = repo.iniciarPorQr(viajeCreado.qrToken!!)
        assertTrue("Iniciar por QR falló: $iniciarQrRes", iniciarQrRes is ApiResult.Ok)
        assertEquals(EstadoViaje.EN_CURSO, (iniciarQrRes as ApiResult.Ok).data.estado)

        // 7. Conductor precargado inicia sesión, consulta carreras y finaliza el viaje -> FINALIZADO
        val loginConductor = repo.login("sebastianolivares@belmonte.com", "seb123")
        assertTrue("Login conductor falló: $loginConductor", loginConductor is ApiResult.Ok)
        assertEquals(RolUsuario.CONDUCTOR, (loginConductor as ApiResult.Ok).data.usuario.rol)

        val carrerasConductor = (repo.viajesConductor(soloHoy = false) as ApiResult.Ok).data
        assertTrue(carrerasConductor.any { it.id == viajeCreado.id && it.estado == EstadoViaje.EN_CURSO })

        val finalizarRes = repo.finalizarViaje(viajeCreado.id)
        assertTrue("Finalizar viaje falló: $finalizarRes", finalizarRes is ApiResult.Ok)
        assertEquals(EstadoViaje.FINALIZADO, (finalizarRes as ApiResult.Ok).data.estado)

        // 8. Solicitante recibe notificaciones del ciclo en MySQL y marca todas como leídas
        repo.login("pasajero@belmonte.com", "pasajero123")
        val bandejaPasajero = (repo.bandeja() as ApiResult.Ok).data
        assertTrue(
            "El pasajero debe tener notificaciones del viaje en su bandeja",
            bandejaPasajero.notificaciones.any { it.viajeId == viajeCreado.id }
        )
        assertTrue(repo.marcarTodasLeidas() is ApiResult.Ok)
        val bandejaDespues = (repo.bandeja() as ApiResult.Ok).data
        assertEquals(0L, bandejaDespues.noLeidas)
    }
}
