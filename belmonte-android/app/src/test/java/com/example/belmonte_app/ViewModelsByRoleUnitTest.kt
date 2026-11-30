package com.example.belmonte_app

import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.data.remote.CoordenadaDto
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.NotificacionDto
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.data.remote.UsuarioDto
import com.example.belmonte_app.data.remote.ViajeDto
import com.example.belmonte_app.viewmodel.AdministradorViewModel
import com.example.belmonte_app.viewmodel.AuthViewModel
import com.example.belmonte_app.viewmodel.ConductorViewModel
import com.example.belmonte_app.viewmodel.NotificacionesViewModel
import com.example.belmonte_app.viewmodel.SolicitanteViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsByRoleUnitTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var db: AppDatabase
    private lateinit var server: MockWebServer
    private lateinit var repo: BelmonteRepository

    private val sampleViajeJson = """
        {
          "id": 10,
          "codigo": "V-0010",
          "solicitanteId": 7,
          "nombrePasajero": "Camila Soto",
          "fechaViaje": "2026-12-05",
          "horaPartida": "10:30:00",
          "origen": {"direccion": "Aeropuerto AMB", "lat": -33.3929, "lng": -70.7858},
          "destino": {"direccion": "Hotel W Santiago", "lat": -33.4146, "lng": -70.6},
          "numeroVuelo": "LA 531",
          "cantidadPasajeros": 1,
          "estado": "ASIGNADO",
          "qrToken": "belmonte://viaje/qr-10",
          "tieneModificacionPendiente": false
        }
    """.trimIndent()

    @Before
    fun setUp() {
        db = crearRoomInMemoryJvm()
        server = MockWebServer()
        server.start()
        val session = SessionManager(db.sesionDao(), CoroutineScope(UnconfinedTestDispatcher()))
        val client = OkHttpClient.Builder().addInterceptor(ApiClient.AuthInterceptor(session)).build()
        val api = ApiClient.createWithClient(client, server.url("/api/v1/").toString())
        repo = BelmonteRepository(api, session)
    }

    @After
    fun tearDown() {
        server.shutdown()
        db.close()
    }

    @Test
    fun `AuthViewModel valida campos maneja error de credenciales login exitoso y modo oscuro`() = runTest {
        val vm = AuthViewModel(repo)
        vm.restaurada.awaitUntil { it }

        // Validación local sin golpear la red
        vm.login("invalido", "")
        assertNotNull(vm.ui.value.errores["correo"])
        assertNotNull(vm.ui.value.errores["contrasena"])

        // Error 401 desde servidor
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"message":"Credenciales inválidas"}"""))
        vm.login("admin@belmonte.com", "malaclave")
        vm.ui.awaitUntil { !it.cargando && it.error != null }
        assertEquals("Credenciales inválidas", vm.ui.value.error)
        assertNull(vm.sesion.value)

        // Login exitoso
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """{"token":"jwt-admin","tipo":"Bearer","expiraEnMs":86400000,"usuario":{"id":1,"nombreCompleto":"Administrador Belmonte","correo":"admin@belmonte.com","rol":"ADMINISTRADOR"}}"""
            )
        )
        vm.login("admin@belmonte.com", "admin123")
        vm.sesion.awaitUntil { it != null }
        assertNull(vm.ui.value.error)
        assertEquals(RolUsuario.ADMINISTRADOR, vm.sesion.value?.rolUsuario())

        // Preferencia modo oscuro y cierre de sesión
        vm.toggleModoOscuro(true)
        vm.esModoOscuro.awaitUntil { it }
        assertTrue(vm.esModoOscuro.value)

        vm.cerrarSesion()
        vm.sesion.awaitUntil { it == null }
        assertNull(vm.sesion.value)
    }

    @Test
    fun `SolicitanteViewModel carga viajes maneja error e inicia carrera por QR`() = runTest {
        val vm = SolicitanteViewModel(repo)

        server.enqueue(MockResponse().setResponseCode(503).setBody("""{"message":"Servicio temporalmente fuera de línea"}"""))
        vm.refresh()
        vm.viajes.awaitUntil { it.cargado && !it.cargando }
        assertEquals("Servicio temporalmente fuera de línea", vm.viajes.value.error)

        server.enqueue(MockResponse().setResponseCode(200).setBody("[$sampleViajeJson]"))
        vm.refresh()
        vm.viajes.awaitUntil { !it.cargando && it.items.size == 1 }
        assertNull(vm.viajes.value.error)

        // Iniciar por QR actualiza viajeIniciado y refresca listado
        val enCursoJson = sampleViajeJson.replace("\"ASIGNADO\"", "\"EN_CURSO\"")
        server.enqueue(MockResponse().setResponseCode(200).setBody(enCursoJson))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[$enCursoJson]"))

        vm.iniciarPorQr("belmonte://viaje/qr-10")
        vm.viajeIniciado.awaitUntil { it != null }
        assertEquals(EstadoViaje.EN_CURSO, vm.viajeIniciado.value?.estado)
        vm.descartarViajeIniciado()
        assertNull(vm.viajeIniciado.value)
    }

    @Test
    fun `ConductorViewModel alterna Hoy y Todos e inicia y finaliza viajes`() = runTest {
        val vm = ConductorViewModel(repo)

        server.enqueue(MockResponse().setResponseCode(200).setBody("[$sampleViajeJson]"))
        vm.refresh()
        vm.viajes.awaitUntil { it.cargado && !it.cargando }
        assertTrue(server.takeRequest().path!!.contains("soloHoy=true"))
        assertEquals(1, vm.viajes.value.items.size)

        server.enqueue(MockResponse().setResponseCode(200).setBody("[$sampleViajeJson]"))
        vm.setSoloHoy(false)
        assertFalse(vm.soloHoy.value)
        val reqTodos = server.takeRequest()
        assertTrue(reqTodos.path!!.contains("soloHoy=false"))
        vm.viajes.awaitUntil { !it.cargando }

        val viaje = vm.viajes.value.items.first()
        val enCursoJson = sampleViajeJson.replace("\"ASIGNADO\"", "\"EN_CURSO\"")
        server.enqueue(MockResponse().setResponseCode(200).setBody(enCursoJson))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[$enCursoJson]"))
        vm.iniciar(viaje)
        vm.viajes.awaitUntil { it.items.firstOrNull()?.estado == EstadoViaje.EN_CURSO }

        val finalizadoJson = sampleViajeJson.replace("\"ASIGNADO\"", "\"FINALIZADO\"")
        server.enqueue(MockResponse().setResponseCode(200).setBody(finalizadoJson))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[$finalizadoJson]"))
        vm.finalizar(vm.viajes.value.items.first())
        vm.viajes.awaitUntil { it.items.firstOrNull()?.estado == EstadoViaje.FINALIZADO }
    }

    @Test
    fun `AdministradorViewModel filtra flota carga conductores disponibles y asigna`() = runTest {
        val vm = AdministradorViewModel(repo)

        server.enqueue(MockResponse().setResponseCode(200).setBody("[$sampleViajeJson]"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"total":4,"pendientes":1,"asignados":1,"enCurso":1,"finalizados":1,"rechazados":0}"""))
        vm.setFiltroFecha("2026-12-05")

        assertEquals("2026-12-05", vm.filtroFecha.value)
        vm.resumen.awaitUntil { it.total == 4L }

        val viaje = ViajeDto(
            id = 10L, codigo = "V-0010", solicitanteId = 7L, nombrePasajero = "Camila Soto",
            fechaViaje = "2026-12-05", horaPartida = "10:30",
            origen = CoordenadaDto("AMB", -33.39, -70.78), destino = CoordenadaDto("Hotel W", -33.41, -70.6),
            estado = EstadoViaje.PENDIENTE
        )

        server.enqueue(MockResponse().setResponseCode(200).setBody("""[{"id":2,"nombreCompleto":"Sebastián Olivares","correo":"seb@belmonte.com","rol":"CONDUCTOR"}]"""))
        vm.cargarDisponibles(viaje)
        vm.disponibles.awaitUntil { it[10L]?.cargado == true }
        assertEquals("Sebastián Olivares", vm.disponibles.value[10L]?.items?.first()?.nombreCompleto)

        // Asignar dispara PUT /asignar y luego refreshTodo (pendientes, modificaciones, flota, resumen)
        server.enqueue(MockResponse().setResponseCode(200).setBody(sampleViajeJson))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("[$sampleViajeJson]"))
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"total":4,"pendientes":0,"asignados":2,"enCurso":1,"finalizados":1,"rechazados":0}"""))

        val conductor = UsuarioDto(id = 2L, nombreCompleto = "Sebastián Olivares", correo = "seb@belmonte.com", rol = RolUsuario.CONDUCTOR)
        vm.asignar(viaje, conductor)
        vm.resumen.awaitUntil { it.asignados == 2L }
        assertEquals(2L, vm.resumen.value.asignados)
    }

    @Test
    fun `NotificacionesViewModel emite solo notificaciones nuevas no leidas y actualiza contador`() = runTest {
        val vm = NotificacionesViewModel(repo)
        val n1 = NotificacionDto(1L, 7L, 10L, "Solicitud creada", "V-0010", "SOLICITUD_CREADA", leida = false)
        val n2 = NotificacionDto(2L, 7L, 10L, "Viaje asignado", "Chofer asignado", "VIAJE_ASIGNADO", leida = false)

        vm.procesar(listOf(n1))
        assertEquals(1, vm.noLeidas.value)

        val recibidaDeferred = async(UnconfinedTestDispatcher()) { vm.nuevas.first() }
        vm.procesar(listOf(n2, n1))
        assertEquals(2L, recibidaDeferred.await().id)
        assertEquals(2, vm.noLeidas.value)

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"id":1,"usuarioDestinoId":7,"titulo":"Solicitud creada","mensaje":"V-0010","tipo":"SOLICITUD_CREADA","leida":true}"""))
        vm.marcarLeida(1L)
        assertEquals(1, vm.noLeidas.value)

        server.enqueue(MockResponse().setResponseCode(200).setBody("""{"actualizadas":1}"""))
        vm.marcarTodasLeidas()
        assertEquals(0, vm.noLeidas.value)
    }
}
