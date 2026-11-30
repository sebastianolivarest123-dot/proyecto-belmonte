package com.example.belmonte_app

import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.CrearViajeRequest
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.data.remote.SolicitarModificacionRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JsonContractsMockWebServerTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var db: AppDatabase
    private lateinit var server: MockWebServer
    private lateinit var repo: BelmonteRepository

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
    fun `contrato JSON de login y creacion de viaje georreferenciado con vuelo`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "token": "jwt-demo",
                  "tipo": "Bearer",
                  "expiraEnMs": 86400000,
                  "usuario": {
                    "id": 7,
                    "nombre": "Camila",
                    "apellido": "Soto",
                    "nombreCompleto": "Camila Soto",
                    "correo": "pasajero@belmonte.com",
                    "telefono": "+56 9 7222 3301",
                    "rol": "SOLICITANTE",
                    "activo": true
                  }
                }
                """.trimIndent()
            )
        )

        val loginRes = repo.login("pasajero@belmonte.com", "pasajero123")
        assertTrue(loginRes is ApiResult.Ok)
        assertEquals(RolUsuario.SOLICITANTE, (loginRes as ApiResult.Ok).data.usuario.rol)

        server.enqueue(
            MockResponse().setResponseCode(201).setBody(
                """
                {
                  "id": 14,
                  "codigo": "V-0014",
                  "solicitanteId": 7,
                  "nombrePasajero": "Camila Soto",
                  "telefonoPasajero": "+56 9 7222 3301",
                  "conductor": {"id": 2, "nombreCompleto": "Sebastián Olivares", "telefono": "+56 9 8111 2201"},
                  "fechaViaje": "2026-12-10",
                  "horaPartida": "09:30:00",
                  "origen": {"direccion": "Aeropuerto Arturo Merino Benítez", "lat": -33.3929, "lng": -70.7858},
                  "destino": {"direccion": "Hotel W Santiago", "lat": -33.4146, "lng": -70.6},
                  "numeroVuelo": "LA 531",
                  "cantidadPasajeros": 2,
                  "observaciones": "Maletas corporativas",
                  "estado": "ASIGNADO",
                  "qrToken": "belmonte://viaje/abc-123",
                  "tieneModificacionPendiente": false
                }
                """.trimIndent()
            )
        )

        val crearRes = repo.crearViaje(
            CrearViajeRequest(
                nombrePasajero = "Camila Soto",
                telefonoPasajero = "+56 9 7222 3301",
                fechaViaje = "2026-12-10",
                horaPartida = "09:30",
                origenDireccion = "Aeropuerto Arturo Merino Benítez",
                origenLat = -33.3929,
                origenLng = -70.7858,
                destinoDireccion = "Hotel W Santiago",
                destinoLat = -33.4146,
                destinoLng = -70.6,
                numeroVuelo = "LA 531",
                cantidadPasajeros = 2,
                observaciones = "Maletas corporativas"
            )
        )

        val loginReq = server.takeRequest()
        assertEquals("/api/v1/auth/login", loginReq.path)

        val viajeReq = server.takeRequest()
        assertEquals("/api/v1/viajes", viajeReq.path)
        assertEquals("Bearer jwt-demo", viajeReq.getHeader("Authorization"))
        assertTrue(viajeReq.body.readUtf8().contains("\"numeroVuelo\":\"LA 531\""))

        assertTrue(crearRes is ApiResult.Ok)
        val viaje = (crearRes as ApiResult.Ok).data
        assertEquals("V-0014", viaje.codigo)
        assertEquals(EstadoViaje.ASIGNADO, viaje.estado)
        assertEquals("LA 531", viaje.numeroVuelo)
        assertEquals(-33.3929, viaje.origen.lat, 0.0001)
        assertEquals("Sebastián Olivares", viaje.conductor?.nombreCompleto)
    }

    @Test
    fun `contrato JSON de modificaciones bandeja de notificaciones y errores de validacion`() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(201).setBody(
                """
                {
                  "id": 5,
                  "viajeId": 14,
                  "codigoViaje": "V-0014",
                  "nombrePasajero": "Camila Soto",
                  "destinoActual": "Hotel W Santiago",
                  "fechaActual": "2026-12-10",
                  "horaActual": "09:30:00",
                  "nuevoDestinoDireccion": "Costanera Center",
                  "estado": "PENDIENTE"
                }
                """.trimIndent()
            )
        )
        val modRes = repo.solicitarModificacion(14L, SolicitarModificacionRequest(nuevoDestinoDireccion = "Costanera Center"))
        assertTrue(modRes is ApiResult.Ok)
        assertEquals("Costanera Center", (modRes as ApiResult.Ok).data.nuevoDestinoDireccion)

        server.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "noLeidas": 1,
                  "notificaciones": [
                    {
                      "id": 99,
                      "usuarioDestinoId": 7,
                      "viajeId": 14,
                      "titulo": "Viaje asignado",
                      "mensaje": "Tu traslado V-0014 fue asignado",
                      "tipo": "VIAJE_ASIGNADO",
                      "leida": false,
                      "creadaEn": "2026-11-30T18:00:00Z"
                    }
                  ]
                }
                """.trimIndent()
            )
        )
        val bandejaRes = repo.bandeja()
        assertTrue(bandejaRes is ApiResult.Ok)
        assertEquals(1L, (bandejaRes as ApiResult.Ok).data.noLeidas)
        assertEquals("Viaje asignado", bandejaRes.data.notificaciones.first().titulo)

        server.enqueue(
            MockResponse().setResponseCode(400).setBody(
                """
                {
                  "status": 400,
                  "error": "Bad Request",
                  "message": "Error de validación en los datos enviados",
                  "fieldErrors": {"correo": "El formato de correo no es válido"}
                }
                """.trimIndent()
            )
        )
        val failRes = repo.login("mal-correo", "123")
        assertTrue(failRes is ApiResult.Fail)
        val fail = failRes as ApiResult.Fail
        assertEquals(400, fail.code)
        assertEquals("El formato de correo no es válido", fail.fieldErrors["correo"])
    }
}
