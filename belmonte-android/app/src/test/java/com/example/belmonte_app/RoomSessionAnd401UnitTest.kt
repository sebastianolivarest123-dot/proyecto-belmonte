package com.example.belmonte_app

import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.AuthResponse
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.data.remote.UsuarioDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class RoomSessionAnd401UnitTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var db: AppDatabase
    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        db = crearRoomInMemoryJvm()
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
        db.close()
    }

    @Test
    fun `persiste y restaura sesion JWT vigente en Room SQLite in-memory`() = runTest {
        val dao = db.sesionDao()
        val manager1 = SessionManager(dao, CoroutineScope(UnconfinedTestDispatcher()))
        val auth = AuthResponse(
            token = "eyJhbGciOiJIUzI1NiJ9.testjwt",
            tipo = "Bearer",
            expiraEnMs = 3_600_000L,
            usuario = UsuarioDto(
                id = 7L,
                nombre = "Camila",
                apellido = "Soto",
                nombreCompleto = "Camila Soto",
                correo = "pasajero@belmonte.com",
                telefono = "+56 9 7222 3301",
                rol = RolUsuario.SOLICITANTE
            )
        )

        manager1.iniciar(auth)

        // Verificar persistencia real en SQLite vía Flow y query directa
        val enRoom = dao.observar().first()
        assertNotNull(enRoom)
        assertEquals("eyJhbGciOiJIUzI1NiJ9.testjwt", enRoom?.token)
        assertEquals(RolUsuario.SOLICITANTE, enRoom?.rolUsuario())
        assertTrue(enRoom!!.estaVigente())

        // Simular reinicio de app con una nueva instancia de SessionManager leyendo de Room
        val manager2 = SessionManager(dao, CoroutineScope(UnconfinedTestDispatcher()))
        manager2.restaurar()
        assertTrue(manager2.restaurada.value)
        assertEquals("eyJhbGciOiJIUzI1NiJ9.testjwt", manager2.token)
        assertEquals("Camila Soto", manager2.sesion.value?.nombreCompleto)

        // Cerrar sesión limpia memoria y tabla SQLite
        manager2.cerrar()
        assertNull(manager2.token)
        assertNull(manager2.sesion.value)
        assertNull(dao.obtener())
    }

    @Test
    fun `descarta y limpia automaticamente en Room un token JWT expirado al restaurar`() = runTest {
        val dao = db.sesionDao()
        val manager1 = SessionManager(dao, CoroutineScope(UnconfinedTestDispatcher()))
        val authExpirado = AuthResponse(
            token = "jwt.expirado",
            tipo = "Bearer",
            expiraEnMs = 1_000L,
            usuario = UsuarioDto(id = 1L, nombreCompleto = "Admin Belmonte", correo = "admin@belmonte.com", rol = RolUsuario.ADMINISTRADOR)
        )
        // Guardado con fecha en el pasado
        manager1.iniciar(authExpirado, ahoraMs = System.currentTimeMillis() - 60_000L)
        assertFalse(dao.obtener()!!.estaVigente())

        val managerReinicio = SessionManager(dao, CoroutineScope(UnconfinedTestDispatcher()))
        managerReinicio.restaurar()

        assertNull(managerReinicio.token)
        assertNull(managerReinicio.sesion.value)
        assertNull(dao.obtener())
    }

    @Test
    fun `respuesta HTTP 401 cierra automaticamente la sesion activa y limpia Room`() = runTest {
        val dao = db.sesionDao()
        val sessionManager = SessionManager(dao, CoroutineScope(UnconfinedTestDispatcher()))
        sessionManager.iniciar(
            AuthResponse(
                token = "jwt.activo.123",
                tipo = "Bearer",
                expiraEnMs = 3_600_000L,
                usuario = UsuarioDto(id = 2L, nombreCompleto = "Sebastián Olivares", correo = "seb@belmonte.com", rol = RolUsuario.CONDUCTOR)
            )
        )

        val client = OkHttpClient.Builder()
            .addInterceptor(ApiClient.AuthInterceptor(sessionManager))
            .build()
        val api = ApiClient.createWithClient(client, server.url("/api/v1/").toString())
        val repo = BelmonteRepository(api, sessionManager)

        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("""{"status":401,"error":"Unauthorized","message":"Token inválido o expirado"}""")
        )

        val result = repo.viajesConductor(soloHoy = true)

        val recorded = server.takeRequest()
        assertEquals("Bearer jwt.activo.123", recorded.getHeader("Authorization"))
        assertTrue(result is ApiResult.Fail)
        assertEquals(401, (result as ApiResult.Fail).code)

        // El interceptor debe haber revocado la sesión en memoria y limpiado Room asíncronamente
        assertNull(sessionManager.token)
        assertNull(sessionManager.sesion.value)
        awaitCondition { dao.obtener() == null }
        assertNull(dao.obtener())
    }
}
