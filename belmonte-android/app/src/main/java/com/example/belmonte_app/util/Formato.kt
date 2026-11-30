package com.example.belmonte_app.util

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Formateadores y helpers de fecha/hora (puros, testeables en JVM). */
object Formato {

    /** "2026-12-05" -> "05/12/2026" */
    fun fecha(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return runCatching { LocalDate.parse(iso.take(10)) }
            .map { "%02d/%02d/%04d".format(it.dayOfMonth, it.monthValue, it.year) }
            .getOrDefault(iso)
    }

    /** "10:30:00" -> "10:30" */
    fun hora(valor: String?): String = valor?.take(5).orEmpty()

    fun hoyIso(): String = LocalDate.now().toString()

    /** Indica si fecha+hora (ISO) ya pasaron respecto de [ahora]. */
    fun esPasado(fechaIso: String, hora: String, ahora: LocalDateTime = LocalDateTime.now()): Boolean =
        runCatching { LocalDateTime.of(LocalDate.parse(fechaIso), LocalTime.parse(hora.take(5))).isBefore(ahora) }
            .getOrDefault(false)

    /** Tiempo relativo para la bandeja de notificaciones ("Hace 5 min"). */
    fun tiempoRelativo(isoInstant: String?, ahora: Instant = Instant.now()): String {
        if (isoInstant.isNullOrBlank()) return ""
        val instante = runCatching { Instant.parse(isoInstant) }.getOrNull() ?: return ""
        val d = Duration.between(instante, ahora)
        return when {
            d.isNegative || d.toMinutes() < 1 -> "Ahora"
            d.toMinutes() < 60 -> "Hace ${d.toMinutes()} min"
            d.toHours() < 24 -> "Hace ${d.toHours()} h"
            d.toDays() < 7 -> "Hace ${d.toDays()} d"
            else -> fecha(instante.toString())
        }
    }
}
