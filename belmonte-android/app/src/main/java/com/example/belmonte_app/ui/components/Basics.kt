package com.example.belmonte_app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.ui.theme.LocalExtraColors
import com.example.belmonte_app.util.Formato
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

// ---------------------------------------------------------------- Botones

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content)
    ) {
        AnimatedContent(targetState = loading, label = "boton-carga") { cargando ->
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = LocalContentColor.current
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    icon?.let {
                        Icon(it, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(text, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.secondary
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
    ) {
        icon?.let {
            Icon(it, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- Campos

@Composable
fun CampoTexto(
    valor: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    error: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    ime: ImeAction = ImeAction.Next,
    esPassword: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    testTag: String = "",
    onDone: (() -> Unit)? = null
) {
    var visible by remember { mutableStateOf(false) }
    val trailing: (@Composable () -> Unit)? = if (esPassword) {
        {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña"
                )
            }
        }
    } else null
    val leading: (@Composable () -> Unit)? = icono?.let { { Icon(it, contentDescription = null) } }

    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(label) },
        leadingIcon = leading,
        trailingIcon = trailing,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        visualTransformation = if (esPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado, imeAction = ime),
        keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth().testTag(testTag)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> CampoSeleccion(
    label: String,
    seleccionado: T?,
    opciones: List<T>,
    textoDe: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    error: String? = null,
    testTag: String = "",
    enabled: Boolean = true
) {
    var expandido by remember { mutableStateOf(false) }
    val leading: (@Composable () -> Unit)? = icono?.let { { Icon(it, contentDescription = null) } }
    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { if (enabled) expandido = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = seleccionado?.let(textoDe).orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            leadingIcon = leading,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag)
        )
        ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(textoDe(opcion)) },
                    onClick = {
                        onSeleccion(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoFecha(
    label: String,
    valorIso: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    permitirPasado: Boolean = false,
    permitirFuturo: Boolean = true,
    testTag: String = ""
) {
    var abrir by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth().testTag(testTag)) {
        OutlinedTextField(
            value = Formato.fecha(valorIso),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { abrir = true })
    }
    if (abrir) {
        val hoyMs = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val inicialMs = valorIso.takeIf { it.isNotBlank() }
            ?.let { runCatching { LocalDate.parse(it).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull() }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = inicialMs,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    (permitirPasado || utcTimeMillis >= hoyMs) && (permitirFuturo || utcTimeMillis <= hoyMs)
            }
        )
        DatePickerDialog(
            onDismissRequest = { abrir = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    abrir = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abrir = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoHora(
    label: String,
    valor: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    testTag: String = ""
) {
    var abrir by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth().testTag(testTag)) {
        OutlinedTextField(
            value = Formato.hora(valor),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { abrir = true })
    }
    if (abrir) {
        val inicial = runCatching { LocalTime.parse(valor.take(5)) }.getOrDefault(LocalTime.of(9, 0))
        val state = rememberTimePickerState(initialHour = inicial.hour, initialMinute = inicial.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { abrir = false },
            confirmButton = {
                TextButton(onClick = {
                    onChange("%02d:%02d".format(state.hour, state.minute))
                    abrir = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { abrir = false }) { Text("Cancelar") } },
            text = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TimePicker(state = state) } }
        )
    }
}

// ---------------------------------------------------------------- Estados

@Composable
fun ErrorBanner(mensaje: String?, modifier: Modifier = Modifier) {
    var ultimo by remember { mutableStateOf("") }
    if (mensaje != null) ultimo = mensaje
    AnimatedVisibility(visible = mensaje != null, modifier = modifier) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().testTag("error_banner")
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(Modifier.width(10.dp))
                Text(ultimo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    }
}

@Composable
fun ErrorState(mensaje: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CloudOff, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text("No pudimos cargar la información", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Reintentar", onRetry, Modifier.width(200.dp))
    }
}

@Composable
fun EmptyState(icono: ImageVector, titulo: String, subtitulo: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(80.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icono, null, Modifier.size(38.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- Skeleton

@Composable
fun shimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f, targetValue = 1200f,
        animationSpec = infiniteRepeat(),
        label = "shimmer-x"
    )
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    val destello = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.9f)
    return Brush.linearGradient(listOf(base, destello, base), start = Offset(x - 400f, 0f), end = Offset(x, 0f))
}

private fun infiniteRepeat() = infiniteRepeatable<Float>(tween(1200, easing = LinearEasing), RepeatMode.Restart)

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, alto: Int = 14) {
    Box(modifier.height(alto.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush()))
}

@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().testTag("skeleton"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SkeletonBlock(Modifier.width(120.dp), 18)
                SkeletonBlock(Modifier.width(80.dp), 22)
            }
            SkeletonBlock(Modifier.fillMaxWidth(), 14)
            SkeletonBlock(Modifier.fillMaxWidth(0.7f), 14)
            SkeletonBlock(Modifier.fillMaxWidth(0.5f), 12)
        }
    }
}

@Composable
fun SkeletonList(cantidad: Int = 4) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(cantidad) { SkeletonCard() }
    }
}

// ---------------------------------------------------------------- Estado de viaje

@Composable
fun EstadoBadge(estado: EstadoViaje, modifier: Modifier = Modifier) {
    val extra = LocalExtraColors.current
    val (fondo, texto) = when (estado) {
        EstadoViaje.PENDIENTE -> extra.pendiente to extra.onPendiente
        EstadoViaje.ASIGNADO -> extra.asignado to extra.onAsignado
        EstadoViaje.EN_CURSO -> extra.enCurso to extra.onEnCurso
        EstadoViaje.FINALIZADO -> extra.finalizado to extra.onFinalizado
        EstadoViaje.RECHAZADO -> extra.rechazado to extra.onRechazado
    }
    val alfa = if (estado == EstadoViaje.EN_CURSO) {
        val pulso = rememberInfiniteTransition(label = "pulso")
        val anim by pulso.animateFloat(
            initialValue = 1f,
            targetValue = 0.25f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "pulso-alfa"
        )
        anim
    } else 1f
    Surface(shape = CircleShape, color = fondo, modifier = modifier.testTag("estado_${estado.name}")) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(texto.copy(alpha = alfa)))
            Spacer(Modifier.width(6.dp))
            Text(estado.label, style = MaterialTheme.typography.labelMedium, color = texto)
        }
    }
}

@Composable
fun ConfirmDialog(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructivo: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo, style = MaterialTheme.typography.titleLarge) },
        text = { Text(mensaje, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    textoConfirmar,
                    color = if (destructivo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        shape = MaterialTheme.shapes.extraLarge
    )
}
