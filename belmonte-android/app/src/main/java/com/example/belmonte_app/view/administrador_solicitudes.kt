package com.example.belmonte_app.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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
import com.example.belmonte_app.model.EstadoViaje
import com.example.belmonte_app.model.UsuarioEntity
import com.example.belmonte_app.model.ViajeEntity
import com.example.belmonte_app.ui.theme.*
import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun administrador_solicitudes(
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }

    val solicitudes by viewModel?.obtenerSolicitudesPendientes()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val choferesList by viewModel?.obtenerChoferes()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val todosLosViajes by viewModel?.obtenerTodosLosViajes()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    // Limpieza de choferes para garantizar estrictamente los 5 conductores oficiales sin duplicados de nombres
    val choferesUnicos = remember(choferesList) {
        val nombresOficiales = setOf(
            "SEBASTIÁN OLIVARES", "VERÓNICA ESPINOSA", "ALEXIS PARRA", "TOMÁS OLIVARES", "DANIELA LEÓN",
            "SEBASTIAN OLIVARES", "VERONICA ESPINOSA", "TOMAS OLIVARES", "DANIELA LEON"
        )
        choferesList
            .filter { chofer ->
                nombresOficiales.contains(chofer.nombre.uppercase().trim())
            }
            .distinctBy { chofer ->
                chofer.nombre.uppercase().trim()
                    .replace("Á", "A").replace("É", "E").replace("Í", "I").replace("Ó", "O").replace("Ú", "U")
            }
    }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Admin - Solicitudes Pendientes",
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
                    text = "Gestión de Solicitudes de Viaje",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (solicitudes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No hay solicitudes pendientes por revisar",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(solicitudes, key = { it.idViaje }) { solicitud ->
                            // Filtrado por disponibilidad en la fecha/hora de esta solicitud
                            val choferesDisponibles = remember(choferesUnicos, todosLosViajes, solicitud) {
                                val ocupadosIds = todosLosViajes.filter {
                                    (it.estado == EstadoViaje.ACEPTADO || it.estado == EstadoViaje.EN_CURSO) &&
                                    it.fecha == solicitud.fecha &&
                                    it.horaPartida == solicitud.horaPartida
                                }.mapNotNull { it.idConductor }.toSet()

                                choferesUnicos.filter { chofer -> !ocupadosIds.contains(chofer.id) }
                            }

                            TarjetaSolicitudDesplegableAdmin(
                                solicitud = solicitud,
                                choferesDisponibles = choferesDisponibles,
                                viewModel = viewModel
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaSolicitudDesplegableAdmin(
    solicitud: ViajeEntity,
    choferesDisponibles: List<UsuarioEntity>,
    viewModel: LoginViewModel?
) {
    var expandido by remember { mutableStateOf(true) }
    var selectedChofer by remember { mutableStateOf<UsuarioEntity?>(null) }
    var estadoProcesado by remember { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header desplegable
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Solicitud #V-${solicitud.idViaje}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pasajero ID: ${solicitud.idUsuario}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

            AnimatedVisibility(visible = expandido) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "${solicitud.fecha} - ${solicitud.horaPartida}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Origen: ${solicitud.puntoPartida}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Destino: ${solicitud.destino}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // SECCIÓN SELECCIÓN DE CHOFER
                    Text(
                        text = "Seleccione chofer:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (choferesDisponibles.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFEBEE),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "No hay choferes disponibles para este viaje",
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            choferesDisponibles.forEach { chofer ->
                                val esSeleccionado = (selectedChofer?.id == chofer.id)
                                val chipColor = if (esSeleccionado) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondaryContainer
                                val textColor = if (esSeleccionado) Color.White else MaterialTheme.colorScheme.onSecondaryContainer

                                Button(
                                    onClick = { selectedChofer = chofer },
                                    colors = ButtonDefaults.buttonColors(containerColor = chipColor),
                                    shape = RoundedCornerShape(20.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = textColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = chofer.nombre,
                                            color = textColor,
                                            fontWeight = if (esSeleccionado) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (estadoProcesado != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (estadoProcesado == "APROBADO") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (estadoProcesado == "APROBADO") "✓ Solicitud asignada a ${selectedChofer?.nombre}" else "✕ Solicitud rechazada",
                                color = if (estadoProcesado == "APROBADO") Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        // Botones de Aprobar y Rechazar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Aprobar: Habilitado ÚNICAMENTE si hay choferes disponibles y uno ha sido seleccionado
                            Button(
                                onClick = {
                                    estadoProcesado = "APROBADO"
                                    selectedChofer?.let {
                                        viewModel?.asignarChofer(solicitud.idViaje, it.id, solicitud.idUsuario)
                                    }
                                },
                                enabled = selectedChofer != null && choferesDisponibles.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2E7D32),
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Aprobar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // Rechazar: Siempre HABILITADO en ROJO
                            Button(
                                onClick = {
                                    estadoProcesado = "RECHAZADO"
                                    viewModel?.rechazarViaje(solicitud.idViaje, solicitud.idUsuario)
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
fun administrador_solicitudesClaroPreview() {
    Belmonte_appTheme(darkTheme = false) {
        administrador_solicitudes()
    }
}

@Preview(name = "Modo Oscuro", showBackground = true)
@Composable
fun administrador_solicitudesOscuroPreview() {
    Belmonte_appTheme(darkTheme = true) {
        administrador_solicitudes()
    }
}
