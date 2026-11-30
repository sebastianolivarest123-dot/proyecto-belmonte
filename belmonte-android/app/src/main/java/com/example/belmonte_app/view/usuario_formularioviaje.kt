package com.example.belmonte_app.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.ui.theme.*
import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun usuario_formularioviaje(
    onEnviarSolicitud: () -> Unit = {},
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    val context = LocalContext.current
    var origen by remember { mutableStateOf("") }
    var destino by remember { mutableStateOf("") }
    var fechaViaje by remember { mutableStateOf("") }
    var horaSalida by remember { mutableStateOf("") }
    var cantidadPasajeros by remember { mutableStateOf("1") }
    var observaciones by remember { mutableStateOf("") }
    var solicitudEnviada by remember { mutableStateOf(false) }
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var viajeBuenViaje by remember { mutableStateOf<com.example.belmonte_app.model.ViajeEntity?>(null) }
    
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Solicitar Nuevo Viaje",
                esModoOscuro = esModoOscuro,
                onDarkModeToggle = onDarkModeToggle,
                onNotificationsClick = { mostrarNotificaciones = !mostrarNotificaciones },
                onSalirClick = onSalirClick,
                onHomeClick = onHomeClick,
                cantidadNotificacionesNoLeidas = unreadCount
            )
        },
        bottomBar = {
            usuario_BottomBar(
                onHomeClick = onHomeClick,
                onQrScannerClick = {
                    viewModel?.escanearQrEIniciarCarrera(
                        context = context,
                        onExito = { viaje -> viajeBuenViaje = viaje },
                        onError = { msg -> android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show() }
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Formulario de Solicitud de Viaje",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Campo Origen
                CampoFormulario(
                    label = "Punto de Origen",
                    value = origen,
                    onValueChange = { origen = it },
                    placeholder = "Ej: Av. Vicuña Mackenna 4686",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.Red)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Destino
                CampoFormulario(
                    label = "Punto de Destino",
                    value = destino,
                    onValueChange = { destino = it },
                    placeholder = "Ej: Campus DuocUC San Joaquín",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Fecha Viaje (SEPARADO)
                CampoFormulario(
                    label = "Fecha viaje",
                    value = fechaViaje,
                    onValueChange = { fechaViaje = it },
                    placeholder = "Ej: 11/11/2025",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Hora de Salida (SEPARADO)
                CampoFormulario(
                    label = "Hora de salida",
                    value = horaSalida,
                    onValueChange = { horaSalida = it },
                    placeholder = "Ej: 10:50",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Cantidad de Pasajeros
                CampoFormulario(
                    label = "Cantidad de Pasajeros",
                    value = cantidadPasajeros,
                    onValueChange = { cantidadPasajeros = it },
                    placeholder = "Ej: 2",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Campo Observaciones
                CampoFormulario(
                    label = "Observaciones o Notas",
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    placeholder = "Ej: Cargar equipaje liviano",
                    singleLine = false,
                    modifier = Modifier.height(90.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val cantidad = cantidadPasajeros.toIntOrNull() ?: 1
                        viewModel?.solicitarViaje(
                            destino = destino,
                            puntoPartida = origen,
                            fecha = fechaViaje,
                            horaPartida = horaSalida,
                            cantidadPasajeros = cantidad,
                            observaciones = observaciones
                        )
                        solicitudEnviada = true
                        onEnviarSolicitud()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlueHeader),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Enviar Solicitud de Viaje",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            if (solicitudEnviada) {
                AlertDialog(
                    onDismissRequest = { solicitudEnviada = false },
                    title = { Text(text = "¡Solicitud Registrada!", fontWeight = FontWeight.Bold) },
                    text = { Text(text = "Tu viaje ha sido enviado al administrador para la asignación de chofer.") },
                    confirmButton = {
                        TextButton(onClick = { solicitudEnviada = false }) {
                            Text(text = "Entendido", color = DarkBlueHeader, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (viajeBuenViaje != null) {
                AlertDialog(
                    onDismissRequest = { viajeBuenViaje = null },
                    title = {
                        Text(
                            text = "¡Buen viaje!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF2E7D32)
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = "El viaje ha sido iniciado correctamente.",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(text = "Origen: ${viajeBuenViaje?.puntoPartida}", fontSize = 13.sp)
                            Text(text = "Destino: ${viajeBuenViaje?.destino}", fontSize = 13.sp)
                            Text(text = "Fecha: ${viajeBuenViaje?.fecha}", fontSize = 13.sp)
                            Text(text = "Hora: ${viajeBuenViaje?.horaPartida}", fontSize = 13.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { viajeBuenViaje = null }) {
                            Text(text = "Aceptar", fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (mostrarNotificaciones) {
                compartido_BandejaNotificaciones(
                    onDismiss = { mostrarNotificaciones = false },
                    notificaciones = notificaciones,
                    onNotificacionClick = { id -> viewModel?.marcarNotificacionLeida(id) }
                )
            }
        }
    }
}

@Composable
private fun CampoFormulario(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(text = placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) },
            leadingIcon = leadingIcon,
            modifier = modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = singleLine
        )
    }
}

@Preview(name = "Modo Claro", showBackground = true)
@Composable
fun usuario_formularioviajeClaroPreview() {
    Belmonte_appTheme(darkTheme = false) {
        usuario_formularioviaje()
    }
}

@Preview(name = "Modo Oscuro", showBackground = true)
@Composable
fun usuario_formularioviajeOscuroPreview() {
    Belmonte_appTheme(darkTheme = true) {
        usuario_formularioviaje()
    }
}
