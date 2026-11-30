package com.example.belmonte_app.data.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Ok<T>(val data: T) : ApiResult<T>
    data class Fail(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>
}

/** Traduce errores HTTP / de red a mensajes amigables para la UI. */
object ApiErrors {
    private val gson = Gson()

    fun fromHttp(code: Int, rawBody: String?): ApiResult.Fail {
        val body = runCatching { gson.fromJson(rawBody, ApiErrorBody::class.java) }.getOrNull()
        val message = body?.message?.takeIf { it.isNotBlank() } ?: when (code) {
            401 -> "Credenciales o sesión inválidas."
            403 -> "No tienes permisos para realizar esta acción."
            404 -> "No se encontró el recurso solicitado."
            503 -> "El servicio no está disponible temporalmente."
            else -> "Error del servidor ($code)."
        }
        return ApiResult.Fail(message, code, body?.fieldErrors ?: emptyMap())
    }

    fun fromThrowable(t: Throwable): ApiResult.Fail = when (t) {
        is HttpException -> fromHttp(t.code(), runCatching { t.response()?.errorBody()?.string() }.getOrNull())
        is IOException -> ApiResult.Fail("No se pudo conectar con el servidor. Verifica tu conexión y que el backend esté activo.")
        else -> ApiResult.Fail(t.localizedMessage ?: "Ocurrió un error inesperado.")
    }
}
