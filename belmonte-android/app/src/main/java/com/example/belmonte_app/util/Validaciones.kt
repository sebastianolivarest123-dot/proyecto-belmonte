package com.example.belmonte_app.util

/** Validaciones de formularios (puras, testeables en JVM). Devuelven mapa campo -> mensaje. */
object Validaciones {
    private val EMAIL = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun correoValido(correo: String): Boolean = EMAIL.matches(correo.trim())

    fun validarLogin(correo: String, contrasena: String): Map<String, String> = buildMap {
        if (correo.isBlank()) put("correo", "Ingresa tu correo")
        else if (!correoValido(correo)) put("correo", "Formato de correo no válido")
        if (contrasena.isBlank()) put("contrasena", "Ingresa tu contraseña")
    }

    fun validarRegistro(
        nombre: String,
        apellido: String,
        correo: String,
        contrasena: String,
        confirmacion: String
    ): Map<String, String> = buildMap {
        if (nombre.isBlank()) put("nombre", "El nombre es obligatorio")
        if (apellido.isBlank()) put("apellido", "El apellido es obligatorio")
        if (correo.isBlank()) put("correo", "El correo es obligatorio")
        else if (!correoValido(correo)) put("correo", "Formato de correo no válido")
        if (contrasena.length < 6) put("contrasena", "Mínimo 6 caracteres")
        if (confirmacion != contrasena) put("confirmacion", "Las contraseñas no coinciden")
    }

    fun validarSolicitudViaje(
        origenSeleccionado: Boolean,
        destinoSeleccionado: Boolean,
        mismoLugar: Boolean,
        fecha: String,
        hora: String,
        fechaHoraPasada: Boolean
    ): Map<String, String> = buildMap {
        if (!origenSeleccionado) put("origen", "Selecciona el punto de origen")
        if (!destinoSeleccionado) put("destino", "Selecciona el punto de destino")
        else if (mismoLugar) put("destino", "El destino debe ser distinto al origen")
        if (fecha.isBlank()) put("fecha", "Selecciona la fecha")
        if (hora.isBlank()) put("hora", "Selecciona la hora")
        else if (fecha.isNotBlank() && fechaHoraPasada) put("hora", "La fecha y hora ya pasaron")
    }
}
