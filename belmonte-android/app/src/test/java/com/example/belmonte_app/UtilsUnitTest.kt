package com.example.belmonte_app

import com.example.belmonte_app.util.AppMapa
import com.example.belmonte_app.util.Formato
import com.example.belmonte_app.util.NavigationIntentHelper
import com.example.belmonte_app.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime

class UtilsUnitTest {

    @Test
    fun `validaciones de login registro y solicitud de viaje detectan errores esperados`() {
        assertTrue(Validaciones.validarLogin("admin@belmonte.com", "admin123").isEmpty())
        assertTrue(Validaciones.validarLogin("mal-correo", "").containsKey("correo"))

        val errReg = Validaciones.validarRegistro("", "Soto", "camila@belmonte.com", "123", "999")
        assertTrue(errReg.containsKey("nombre"))
        assertTrue(errReg.containsKey("contrasena"))
        assertTrue(errReg.containsKey("confirmacion"))

        val errViaje = Validaciones.validarSolicitudViaje(
            origenSeleccionado = true,
            destinoSeleccionado = true,
            mismoLugar = true,
            fecha = "2026-12-01",
            hora = "08:00",
            fechaHoraPasada = true
        )
        assertEquals("El destino debe ser distinto al origen", errViaje["destino"])
        assertEquals("La fecha y hora ya pasaron", errViaje["hora"])
    }

    @Test
    fun `formato de fecha hora y tiempo relativo`() {
        assertEquals("05/12/2026", Formato.fecha("2026-12-05"))
        assertEquals("09:30", Formato.hora("09:30:00"))
        assertTrue(Formato.esPasado("2026-01-01", "08:00", LocalDateTime.of(2026, 6, 1, 12, 0)))
        assertFalse(Formato.esPasado("2026-12-31", "23:00", LocalDateTime.of(2026, 6, 1, 12, 0)))

        val base = Instant.parse("2026-11-30T18:00:00Z")
        assertEquals("Ahora", Formato.tiempoRelativo("2026-11-30T17:59:40Z", base))
        assertEquals("Hace 15 min", Formato.tiempoRelativo("2026-11-30T17:45:00Z", base))
    }

    @Test
    fun `NavigationIntentHelper construye URIs exactas con coordenadas para Google Maps y Waze`() {
        val origenLat = -33.3929
        val origenLng = -70.7858
        val destinoLat = -33.4146
        val destinoLng = -70.6000

        assertEquals(
            "google.navigation:q=-33.3929,-70.7858",
            NavigationIntentHelper.uriNavegacion(AppMapa.GOOGLE_MAPS, origenLat, origenLng)
        )
        assertEquals(
            "https://waze.com/ul?ll=-33.4146,-70.6&navigate=yes",
            NavigationIntentHelper.uriNavegacion(AppMapa.WAZE, destinoLat, destinoLng)
        )
    }
}
