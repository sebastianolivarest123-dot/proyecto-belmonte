package com.example.belmonte_app

import android.Manifest
import android.app.Activity
import android.app.Instrumentation
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.hasAction
import androidx.test.espresso.intent.matcher.IntentMatchers.hasDataString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.InMemoryThemePreferences
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.data.remote.AuthResponse
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.data.remote.UsuarioDto
import com.example.belmonte_app.navigation.AppNavigation
import com.example.belmonte_app.util.NotificationHelper
import com.example.belmonte_app.viewmodel.BelmonteViewModelFactory
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.hamcrest.CoreMatchers.containsString
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BelmonteInstrumentedUiAndSystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var sessionManager: SessionManager
    private lateinit var server: MockWebServer
    private lateinit var factory: BelmonteViewModelFactory

    private val viajesMockJson = """
        [
          {
            "id": 101,
            "codigo": "V-0101",
            "solicitanteId": 7,
            "nombrePasajero": "Camila Soto",
            "telefonoPasajero": "+56 9 7222 3301",
            "conductor": {"id": 2, "nombreCompleto": "Sebastián Olivares", "telefono": "+56 9 8111 2201"},
            "fechaViaje": "2026-12-10",
            "horaPartida": "09:30:00",
            "origen": {"direccion": "Aeropuerto AMB", "lat": -33.3929, "lng": -70.7858},
            "destino": {"direccion": "Hotel W Santiago", "lat": -33.4146, "lng": -70.6},
            "numeroVuelo": "LA 531",
            "cantidadPasajeros": 2,
            "estado": "ASIGNADO",
            "qrToken": "belmonte://viaje/token-101",
            "tieneModificacionPendiente": false
          },
          {
            "id": 102,
            "codigo": "V-0102",
            "solicitanteId": 7,
            "nombrePasajero": "Rodrigo Vargas",
            "conductor": {"id": 2, "nombreCompleto": "Sebastián Olivares", "telefono": "+56 9 8111 2201"},
            "fechaViaje": "2026-12-10",
            "horaPartida": "11:00:00",
            "origen": {"direccion": "Costanera Center", "lat": -33.4172, "lng": -70.6067},
            "destino": {"direccion": "DuocUC San Joaquín", "lat": -33.5001, "lng": -70.6166},
            "cantidadPasajeros": 1,
            "estado": "EN_CURSO",
            "qrToken": "belmonte://viaje/token-102",
            "tieneModificacionPendiente": false
          }
        ]
    """.trimIndent()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = AppDatabase.inMemory(context)
        sessionManager = SessionManager(db.sesionDao())
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val path = request.path.orEmpty()
                return when {
                    path.endsWith("/auth/login") -> MockResponse().setResponseCode(200).setBody(
                        """{"token":"jwt-ui","tipo":"Bearer","expiraEnMs":86400000,"usuario":{"id":7,"nombreCompleto":"Camila Soto","correo":"pasajero@belmonte.com","rol":"SOLICITANTE"}}"""
                    )
                    path.contains("/ubicaciones") -> MockResponse().setResponseCode(200).setBody(
                        """[
                          {"id":1,"nombre":"Aeropuerto AMB","direccion":"Pudahuel","latitud":-33.3929,"longitud":-70.7858,"categoria":"Aeropuerto"},
                          {"id":2,"nombre":"Hotel W Santiago","direccion":"Las Condes","latitud":-33.4146,"longitud":-70.6,"categoria":"Hotel"}
                        ]"""
                    )
                    path.contains("/viajes/mios") || path.contains("/viajes/conductor") ->
                        MockResponse().setResponseCode(200).setBody(viajesMockJson)
                    path.endsWith("/notificaciones/leer-todas") ->
                        MockResponse().setResponseCode(200).setBody("""{"actualizadas":1}""")
                    path.contains("/notificaciones") ->
                        MockResponse().setResponseCode(200).setBody(
                            """{"noLeidas":1,"notificaciones":[{"id":50,"usuarioDestinoId":7,"viajeId":101,"titulo":"Viaje aprobado","mensaje":"Conductor asignado a V-0101","tipo":"VIAJE_ASIGNADO","leida":false,"creadaEn":"2026-11-30T18:00:00Z"}]}"""
                        )
                    else -> MockResponse().setResponseCode(200).setBody("[]")
                }
            }
        }
        server.start()

        val client = OkHttpClient.Builder().addInterceptor(ApiClient.AuthInterceptor(sessionManager)).build()
        val api = ApiClient.createWithClient(client, server.url("/api/v1/").toString())
        val repo = BelmonteRepository(api, sessionManager, InMemoryThemePreferences())
        factory = BelmonteViewModelFactory(repo)
    }

    @After
    fun tearDown() {
        server.shutdown()
        db.close()
    }

    @Test
    fun navegacionCompletaSolicitanteAnimacionEnCursoBandejaYLogout() {
        composeRule.setContent {
            AppNavigation(factory = factory)
        }

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("btn_login").fetchSemanticsNodes().isNotEmpty()
        }

        // Navegar a Registro y volver a Login
        composeRule.onNodeWithTag("btn_crear_cuenta").performClick()
        composeRule.onNodeWithTag("btn_volver_login").assertIsDisplayed().performClick()

        // Iniciar sesión como Solicitante
        composeRule.onNodeWithTag("campo_correo").performTextInput("pasajero@belmonte.com")
        composeRule.onNodeWithTag("campo_contrasena").performTextInput("pasajero123")
        composeRule.onNodeWithTag("btn_login").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("saludo").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("¡Hola, Camila!").assertIsDisplayed()

        // Alternar modo oscuro sin bloqueos
        composeRule.onNodeWithTag("btn_tema").performClick()
        composeRule.waitForIdle()

        // Navegar a Solicitar viaje y probar stepper de pasajeros
        composeRule.onNodeWithTag("accion_nuevo_viaje").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("btn_mas_pasajeros").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_mas_pasajeros").performClick()
        composeRule.onNodeWithText("2").assertIsDisplayed()

        // Ir a Mis Viajes y verificar tarjetas + animación pulsante EN_CURSO sin bloqueos
        composeRule.onNodeWithTag("nav_viajes").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("estado_EN_CURSO").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("estado_ASIGNADO").assertIsDisplayed()
        composeRule.onNodeWithTag("estado_EN_CURSO").assertIsDisplayed()

        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(950)
        composeRule.mainClock.autoAdvance = true
        composeRule.onNodeWithTag("estado_EN_CURSO").assertIsDisplayed()

        // Abrir bandeja de notificaciones, marcar todas como leídas y cerrar
        composeRule.onNodeWithTag("btn_notificaciones").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("bandeja_notificaciones").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_leer_todas").performClick()
        composeRule.waitForIdle()
        // Cerrar bandeja tocando fuera o cerrando sesión tras cerrar diálogo: cerramos primero el sheet con back o clic
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        composeRule.waitForIdle()

        // Cerrar sesión y confirmar limpieza en Room
        composeRule.onNodeWithTag("btn_salir").performClick()
        composeRule.onNodeWithText("Salir").performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("btn_login").fetchSemanticsNodes().isNotEmpty()
        }
        runBlocking {
            assertNull(db.sesionDao().obtener())
        }
    }

    @Test
    fun conductorMuestraQrYDisparaIntentsDeGoogleMapsYWazeConCoordenadas() {
        runBlocking {
            sessionManager.iniciar(
                AuthResponse(
                    token = "jwt-conductor",
                    tipo = "Bearer",
                    expiraEnMs = 86_400_000L,
                    usuario = UsuarioDto(id = 2L, nombreCompleto = "Sebastián Olivares", correo = "seb@belmonte.com", rol = RolUsuario.CONDUCTOR)
                )
            )
        }

        Intents.init()
        try {
            intending(hasAction(Intent.ACTION_VIEW))
                .respondWith(Instrumentation.ActivityResult(Activity.RESULT_OK, null))

            composeRule.setContent {
                AppNavigation(factory = factory)
            }

            composeRule.waitUntil(10_000) {
                composeRule.onAllNodesWithTag("btn_qr_101").fetchSemanticsNodes().isNotEmpty()
            }

            // Verificar generación y visualización del QR real con ZXing
            composeRule.onNodeWithTag("btn_qr_101").performClick()
            composeRule.onNodeWithTag("dialogo_qr").assertIsDisplayed()
            composeRule.onNodeWithTag("imagen_qr").assertIsDisplayed()
            composeRule.onNodeWithTag("btn_cerrar_qr").performClick()

            // Navegar al ORIGEN (-33.3929, -70.7858) eligiendo Google Maps
            composeRule.onNodeWithTag("btn_nav_origen_101").performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithTag("opcion_GOOGLE_MAPS").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("opcion_GOOGLE_MAPS").performClick()

            intended(hasAction(Intent.ACTION_VIEW))
            intended(hasDataString(containsString("-33.3929,-70.7858")))

            // Navegar al DESTINO (-33.4146, -70.6) eligiendo Waze
            composeRule.onNodeWithTag("btn_nav_destino_101").performClick()
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithTag("opcion_WAZE").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("opcion_WAZE").performClick()

            intended(hasDataString(containsString("https://waze.com/ul?ll=-33.4146,-70.6&navigate=yes")))
        } finally {
            Intents.release()
        }
    }

    @Test
    fun canalBelmonteTrasladosYEmisionDeNotificacionEnSistemaAndroid() {
        NotificationHelper.crearCanal(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        val canal = manager.getNotificationChannel(NotificationHelper.CANAL_ID)
        assertNotNull(canal)
        assertEquals(NotificationHelper.CANAL_ID, canal.id)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, canal.importance)

        val notifId = 88421
        val enviada = NotificationHelper.mostrar(
            context = context,
            id = notifId,
            titulo = "Viaje V-0101 asignado",
            mensaje = "Sebastián Olivares fue asignado a tu traslado"
        )
        assertTrue(enviada)

        // Esperar brevemente a que NotificationManager registre la notificación activa
        var activa = false
        for (i in 0 until 20) {
            if (manager.activeNotifications.any { it.id == notifId && it.notification.channelId == NotificationHelper.CANAL_ID }) {
                activa = true
                break
            }
            Thread.sleep(100)
        }
        manager.cancel(notifId)
        assertTrue("La notificación debe figurar activa en el canal belmonte_traslados", activa)
    }
}
