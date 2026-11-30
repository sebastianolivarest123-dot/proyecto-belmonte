package com.example.belmonte_app.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belmonte_app.ui.theme.*

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

enum class EstadoViajeUsuario(val label: String, val color: Color) {
    COMPLETADO("Completado", Color(0xFF2E7D32)), // Verde
    EN_CURSO("En Curso", Color(0xFF1976D2)),    // Azul
    CANCELADO("Cancelado", Color(0xFFD32F2F)),  // Rojo
    PENDIENTE("Pendiente", Color(0xFF757575))   // Gris
}

data class ViajeUsuarioDummy(
    val id: String,
    val fecha: String,
    val hora: String,
    val origen: String,
    val destino: String,
    val chofer: String,
    val estado: EstadoViajeUsuario
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun usuario_listaviajes(
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: com.example.belmonte_app.viewmodel.LoginViewModel? = null
) {
    val context = LocalContext.current
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var estadoFiltroSeleccionado by remember { mutableStateOf<com.example.belmonte_app.model.EstadoViaje?>(null) }
    var viajeBuenViaje by remember { mutableStateOf<com.example.belmonte_app.model.ViajeEntity?>(null) }

    val viajesFlow by viewModel?.obtenerMisViajes()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    val viajesFiltrados = remember(estadoFiltroSeleccionado, viajesFlow) {
        if (estadoFiltroSeleccionado == null) viajesFlow else viajesFlow.filter { it.estado.name == estadoFiltroSeleccionado?.name }
    }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Mis Viajes Solicitados",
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
                    .padding(16.dp)
            ) {
                Text(
                    text = "Historial y Estado de Viajes",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Filtros de estado (Chips)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = estadoFiltroSeleccionado == null,
                        onClick = { estadoFiltroSeleccionado = null },
                        label = { Text("Todos", fontSize = 12.sp) }
                    )
                    com.example.belmonte_app.model.EstadoViaje.entries.forEach { estado ->
                        FilterChip(
                            selected = estadoFiltroSeleccionado == estado,
                            onClick = {
                                estadoFiltroSeleccionado = if (estadoFiltroSeleccionado == estado) null else estado
                            },
                            label = { Text(estado.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (estado.name == "EN_CONFIRMACION") Color(0xFF1976D2) else if (estado.name == "ACEPTADO") Color(0xFF4CAF50) else if (estado.name == "RECHAZADO") Color(0xFFD32F2F) else Color.Gray,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viajesFiltrados, key = { it.idViaje }) { viaje ->
                        TarjetaViajeUsuario(
                            viaje = viaje,
                            onSolicitarModificacion = { nuevoDestino, nuevaFecha, nuevaHora ->
                                viewModel?.solicitarModificacionViaje(
                                    idViaje = viaje.idViaje,
                                    nuevoDestino = nuevoDestino,
                                    nuevaFecha = nuevaFecha,
                                    nuevaHora = nuevaHora
                                )
                            }
                        )
                    }
                }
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
private fun TarjetaViajeUsuario(
    viaje: com.example.belmonte_app.model.ViajeEntity,
    onSolicitarModificacion: (String, String, String) -> Unit = { _, _, _ -> }
) {
    var mostrarModalModificar by remember { mutableStateOf(false) }
    var nuevoDestino by remember { mutableStateOf(viaje.destino) }
    var nuevaFecha by remember { mutableStateOf(viaje.fecha) }
    var nuevaHora by remember { mutableStateOf(viaje.horaPartida) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Código: V-${viaje.idViaje}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val colorEstado = remember(viaje.estado) {
                    when (viaje.estado) {
                        com.example.belmonte_app.model.EstadoViaje.EN_CONFIRMACION -> Color(0xFF1976D2)
                        com.example.belmonte_app.model.EstadoViaje.ACEPTADO -> Color(0xFF4CAF50)
                        com.example.belmonte_app.model.EstadoViaje.RECHAZADO -> Color(0xFFD32F2F)
                        com.example.belmonte_app.model.EstadoViaje.EN_CURSO -> Color(0xFF00897B)
                        com.example.belmonte_app.model.EstadoViaje.CONCLUIDO -> Color(0xFF757575)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colorEstado
                ) {
                    Text(
                        text = viaje.estado.label.uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "${viaje.fecha} - ${viaje.horaPartida}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Origen: ${viaje.puntoPartida}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Destino: ${viaje.destino}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chofer Asignado: ${if (viaje.idConductor != null) "Asignado" else "Pendiente"}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )

                // Botón o estado de modificación para el usuario
                if (viaje.tieneSolicitudModificacion) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "Modificación Pendiente",
                            color = Color(0xFFE65100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (viaje.estado == com.example.belmonte_app.model.EstadoViaje.EN_CONFIRMACION || viaje.estado == com.example.belmonte_app.model.EstadoViaje.ACEPTADO) {
                    OutlinedButton(
                        onClick = { mostrarModalModificar = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(text = "Modificar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (mostrarModalModificar) {
        AlertDialog(
            onDismissRequest = { mostrarModalModificar = false },
            title = { Text(text = "Solicitar Modificación de Viaje", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nuevoDestino,
                        onValueChange = { nuevoDestino = it },
                        label = { Text("Nuevo Destino") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nuevaFecha,
                        onValueChange = { nuevaFecha = it },
                        label = { Text("Nueva Fecha") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = nuevaHora,
                        onValueChange = { nuevaHora = it },
                        label = { Text("Nueva Hora") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarModalModificar = false
                        onSolicitarModificacion(nuevoDestino, nuevaFecha, nuevaHora)
                    }
                ) {
                    Text(text = "Enviar a Admin", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarModalModificar = false }) {
                    Text(text = "Cancelar")
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun usuario_listaviajesPreview() {
    usuario_listaviajes()
}
