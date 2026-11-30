package com.example.belmonte_app.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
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
import com.example.belmonte_app.model.ViajeEntity
import com.example.belmonte_app.ui.theme.*
import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun administrador_estadoviajes(
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var filtroSeleccionado by remember { mutableStateOf<EstadoViaje?>(null) }

    val todosLosViajes by viewModel?.obtenerTodosLosViajes()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    val viajesFiltrados = remember(filtroSeleccionado, todosLosViajes) {
        if (filtroSeleccionado == null) todosLosViajes else todosLosViajes.filter { it.estado == filtroSeleccionado }
    }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Admin - Estado de Viajes",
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
                    text = "Monitoreo General de la Flota (Itinerario)",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Resumen de Métricas Rápidas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricaCard("Total", "${todosLosViajes.size}", DarkBlueHeader, Modifier.weight(1f))
                    MetricaCard("En Ruta", "${todosLosViajes.count { it.estado == EstadoViaje.EN_CURSO }}", Color(0xFF2E7D32), Modifier.weight(1f))
                    MetricaCard("Inactivos", "${todosLosViajes.count { it.estado == EstadoViaje.ACEPTADO || it.estado == EstadoViaje.EN_CONFIRMACION }}", Color(0xFFD32F2F), Modifier.weight(1f))
                    MetricaCard("Finalizados", "${todosLosViajes.count { it.estado == EstadoViaje.CONCLUIDO }}", Color(0xFF757575), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Filtros (Chips)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = filtroSeleccionado == null,
                        onClick = { filtroSeleccionado = null },
                        label = { Text("Todos", fontSize = 11.sp) }
                    )
                    EstadoViaje.entries.forEach { estado ->
                        FilterChip(
                            selected = filtroSeleccionado == estado,
                            onClick = {
                                filtroSeleccionado = if (filtroSeleccionado == estado) null else estado
                            },
                            label = { Text(estado.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (estado == EstadoViaje.EN_CURSO) Color(0xFF2E7D32) else if (estado == EstadoViaje.CONCLUIDO) Color(0xFF757575) else Color(0xFFD32F2F),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(viajesFiltrados, key = { it.idViaje }) { viaje ->
                        TarjetaMonitorViajeAdmin(viaje = viaje)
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
private fun MetricaCard(
    titulo: String,
    valor: String,
    colorFondo: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(68.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = valor, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(text = titulo, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun TarjetaMonitorViajeAdmin(viaje: ViajeEntity) {
    val (colorEstado, labelEstado) = remember(viaje.estado) {
        when (viaje.estado) {
            EstadoViaje.EN_CURSO -> Pair(Color(0xFF2E7D32), "EN RUTA")        // VERDE
            EstadoViaje.CONCLUIDO -> Pair(Color(0xFF757575), "FINALIZADO")    // GRIS
            EstadoViaje.RECHAZADO -> Pair(Color(0xFFD32F2F), "RECHAZADO")    // ROJO
            else -> Pair(Color(0xFFD32F2F), "INACTIVO")                     // ROJO (ACEPTADO/EN_CONFIRMACION)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timeline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "V-${viaje.idViaje}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = viaje.fecha, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colorEstado
                ) {
                    Text(
                        text = labelEstado,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Chofer: ${viaje.idConductor ?: "N/A"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Pasajero ID: ${viaje.idUsuario}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "De: ${viaje.puntoPartida}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = "A: ${viaje.destino}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Preview(name = "Modo Claro", showBackground = true)
@Composable
fun administrador_estadoviajesClaroPreview() {
    Belmonte_appTheme(darkTheme = false) {
        administrador_estadoviajes()
    }
}

@Preview(name = "Modo Oscuro", showBackground = true)
@Composable
fun administrador_estadoviajesOscuroPreview() {
    Belmonte_appTheme(darkTheme = true) {
        administrador_estadoviajes()
    }
}
