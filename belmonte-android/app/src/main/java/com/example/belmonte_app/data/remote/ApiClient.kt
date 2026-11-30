package com.example.belmonte_app.data.remote

import com.example.belmonte_app.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /** Agrega `Authorization: Bearer <jwt>` y cierra la sesión local si el backend responde 401. */
    class AuthInterceptor(private val sessionManager: SessionManager) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val token = sessionManager.token
            val request = chain.request().newBuilder().apply {
                if (token != null) header("Authorization", "Bearer $token")
            }.build()
            val response = chain.proceed(request)
            val esAuthPublico = request.url.encodedPath.let { it.endsWith("auth/login") || it.endsWith("auth/register") }
            if (response.code == 401 && token != null && !esAuthPublico) {
                sessionManager.sesionExpirada()
            }
            return response
        }
    }

    fun create(sessionManager: SessionManager, baseUrl: String, debug: Boolean): BelmonteApi {
        val logging = HttpLoggingInterceptor().apply {
            level = if (debug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(sessionManager))
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
        return createWithClient(client, baseUrl)
    }

    /** Permite inyectar un cliente propio (p. ej. MockWebServer en pruebas). */
    fun createWithClient(client: OkHttpClient, baseUrl: String): BelmonteApi =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BelmonteApi::class.java)
}
