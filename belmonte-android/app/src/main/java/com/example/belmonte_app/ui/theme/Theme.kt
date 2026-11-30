package com.example.belmonte_app.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BelmonteNavy, onPrimary = Color.White,
    primaryContainer = BelmonteSky, onPrimaryContainer = BelmonteNavy,
    secondary = BelmonteRoyal, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3EDFF), onSecondaryContainer = BelmonteNavy,
    tertiary = Color(0xFF059669), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5), onTertiaryContainer = Color(0xFF064E3B),
    background = LightBackground, onBackground = LightOnSurface,
    surface = LightSurface, onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant, onSurfaceVariant = LightOnSurfaceVariant,
    outline = Color(0xFF94A3B8), outlineVariant = LightOutlineVariant,
    error = Color(0xFFDC2626), onError = Color.White,
    errorContainer = Color(0xFFFEE2E2), onErrorContainer = Color(0xFF7F1D1D),
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF1F4F9),
    surfaceContainer = Color(0xFFEDF1F7), surfaceContainerHigh = Color(0xFFE6EBF3),
    surfaceContainerHighest = Color(0xFFDFE5EF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6EA2FF), onPrimary = Color(0xFF06224A),
    primaryContainer = Color(0xFF133463), onPrimaryContainer = BelmonteSky,
    secondary = Color(0xFF8AB4FF), onSecondary = Color(0xFF06224A),
    secondaryContainer = Color(0xFF1B3A66), onSecondaryContainer = BelmonteSky,
    tertiary = Color(0xFF34D399), onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF063B2C), onTertiaryContainer = Color(0xFFA7F3D0),
    background = DarkBackground, onBackground = DarkOnSurface,
    surface = DarkSurface, onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant, onSurfaceVariant = DarkOnSurfaceVariant,
    outline = Color(0xFF64748B), outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171), onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF4C1111), onErrorContainer = Color(0xFFFEE2E2),
    surfaceContainerLowest = Color(0xFF060E18), surfaceContainerLow = Color(0xFF0D1A2A),
    surfaceContainer = Color(0xFF132338), surfaceContainerHigh = Color(0xFF182C45),
    surfaceContainerHighest = Color(0xFF1E3552)
)

private val BelmonteShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalExtraColors = staticCompositionLocalOf { LightExtraColors }

@Composable
fun Belmonte_appTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extra = if (darkTheme) DarkExtraColors else LightExtraColors

    // La barra superior es oscura en ambos temas: íconos de estado siempre claros.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = BelmonteShapes,
            content = content
        )
    }
}
