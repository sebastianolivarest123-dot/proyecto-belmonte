package com.example.belmonte_app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ---- Marca ----
val BelmonteNavy = Color(0xFF0B2E52)
val BelmonteRoyal = Color(0xFF1D63DC)
val BelmonteSky = Color(0xFFDCE8FF)

// ---- Claro ----
val LightBackground = Color(0xFFF6F8FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEDF1F7)
val LightOutlineVariant = Color(0xFFD5DDE8)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)

// ---- Oscuro ----
val DarkBackground = Color(0xFF08121E)
val DarkSurface = Color(0xFF0F1D2E)
val DarkSurfaceVariant = Color(0xFF172A40)
val DarkOutlineVariant = Color(0xFF29405B)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

/** Pares contenedor/contenido por estado de viaje + color de barra superior. */
@Immutable
data class BelmonteExtraColors(
    val topBar: Color,
    val pendiente: Color, val onPendiente: Color,
    val asignado: Color, val onAsignado: Color,
    val enCurso: Color, val onEnCurso: Color,
    val finalizado: Color, val onFinalizado: Color,
    val rechazado: Color, val onRechazado: Color
)

val LightExtraColors = BelmonteExtraColors(
    topBar = BelmonteNavy,
    pendiente = Color(0xFFFEF3C7), onPendiente = Color(0xFF92400E),
    asignado = Color(0xFFDBEAFE), onAsignado = Color(0xFF1E40AF),
    enCurso = Color(0xFFD1FAE5), onEnCurso = Color(0xFF047857),
    finalizado = Color(0xFFE2E8F0), onFinalizado = Color(0xFF334155),
    rechazado = Color(0xFFFEE2E2), onRechazado = Color(0xFFB91C1C)
)

val DarkExtraColors = BelmonteExtraColors(
    topBar = Color(0xFF0B1A2E),
    pendiente = Color(0xFF452B06), onPendiente = Color(0xFFFCD34D),
    asignado = Color(0xFF172E5C), onAsignado = Color(0xFF93C5FD),
    enCurso = Color(0xFF063B2C), onEnCurso = Color(0xFF6EE7B7),
    finalizado = Color(0xFF1E293B), onFinalizado = Color(0xFFCBD5E1),
    rechazado = Color(0xFF4C1111), onRechazado = Color(0xFFFCA5A5)
)
