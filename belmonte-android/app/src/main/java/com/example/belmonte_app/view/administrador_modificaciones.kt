package com.example.belmonte_app.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.model.ViajeEntity
import com.example.belmonte_app.ui.theme.*
import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun administrador_modificaciones(
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }

    val solicitudesModificacion by viewModel?.obtenerSolicitudesModificacion()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Admin - Modificaciones",
                esModoOscuro = esModoOscuro,
                onDarkModeToggle = onDarkModeToggle,
                onNotificationsClick = { mostrarNotificaciones = !mostrarNotificaciones },
                onSalirClick = onSalirClick,
                onHomeClick = onHomeClick,
                cantidadNotificacionesNoLeidas = unreadCount
            )
        },
        bottomBar = {
            compartido_BottomBar(onHomeClick = onHomeClick)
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
                    text = "Solicitudes de Modificación de Viaje",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (solicitudesModificacion.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No hay solicitudes de modificación pendientes",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(solicitudesModificacion, key = { it.idViaje }) { viaje ->
                            TarjetaModificacionDesplegable(
                                viaje = viaje,
                                onAprobarModificacion = {
                                    viewModel?.aprobarModificacionViaje(viaje.idViaje, viaje.idUsuario)
                                },
                                onRechazarModificacion = {
                                    // REGLA: Si rechaza, NO se cancela el viaje original (se mantiene intacto),
                                    // solo se envía notificación "Modificación de viaje rechazada"
                                    viewModel?.rechazarModificacionViaje(viaje.idViaje, viaje.idUsuario)
                                }
                            )
                        }
                    }
                }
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
private fun TarjetaModificacionDesplegable(
    viaje: ViajeEntity,
    onAprobarModificacion: () -> Unit,
    onRechazarModificacion: () -> Unit
) {
    var expandido by remember { mutableStateOf(true) }
    var estadoProcesado by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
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
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Modificación Viaje #V-${viaje.idViaje}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = { expandido = !expandido }) {
                    Icon(
                        imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Desplegar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "Pasajero ID: ${viaje.idUsuario}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expandido) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                    // Datos Originales vs Propuestos
                    Text(
                        text = "Datos Actuales del Viaje:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(text = "Destino: ${viaje.destino}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = "Fecha: ${viaje.fecha} - ${viaje.horaPartida}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Cambios Solicitados por el Pasajero:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Nuevo Destino: ${viaje.nuevoDestinoModificacion ?: viaje.destino}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Nueva Fecha/Hora: ${viaje.nuevaFechaModificacion ?: viaje.fecha} - ${viaje.nuevaHoraModificacion ?: viaje.horaPartida}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (estadoProcesado != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (estadoProcesado == "APROBADO") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (estadoProcesado == "APROBADO") "✓ Modificación aprobada y aplicada" else "✕ Modificación rechazada (Se mantiene viaje original)",
                                color = if (estadoProcesado == "APROBADO") Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    estadoProcesado = "APROBADO"
                                    onAprobarModificacion()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Aprobar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    estadoProcesado = "RECHAZADO"
                                    onRechazarModificacion()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Rechazar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Modo Claro", showBackground = true)
@Composable
fun administrador_modificacionesClaroPreview() {
    Belmonte_appTheme(darkTheme = false) {
        administrador_modificaciones()
    }
}

@Preview(name = "Modo Oscuro", showBackground = true)
@Composable
fun administrador_modificacionesOscuroPreview() {
    Belmonte_appTheme(darkTheme = true) {
        administrador_modificaciones()
    }
}
