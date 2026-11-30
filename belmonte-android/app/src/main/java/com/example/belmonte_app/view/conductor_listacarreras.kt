package com.example.belmonte_app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belmonte_app.ui.theme.*

import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.R

data class CarreraConductorDummy(
    val id: String,
    val hora: String,
    val origen: String,
    val destino: String,
    val pasajero: String,
    val telefono: String,
    val esProximoViaje: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun conductor_listacarreras(
    onVerRutaClick: (String) -> Unit = {},
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: com.example.belmonte_app.viewmodel.LoginViewModel? = null
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var viajeSeleccionadoParaQr by remember { mutableStateOf<com.example.belmonte_app.model.ViajeEntity?>(null) }

    val carreras by viewModel?.obtenerViajesConductor()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(emptyList()) }

    // Cierre automático del diálogo al cambiar el estado del viaje a EN_CURSO en Room DB
    LaunchedEffect(carreras) {
        viajeSeleccionadoParaQr?.let { viajeActual ->
            val viajeActualizado = carreras.find { it.idViaje == viajeActual.idViaje }
            if (viajeActualizado != null && viajeActualizado.estado.name == "EN_CURSO") {
                viajeSeleccionadoParaQr = null
            }
        }
    }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Carreras del Día",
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
                    text = "Línea de Tiempo de Carreras",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (carreras.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Sin viajes asignados", color = Color.Gray, fontSize = 16.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(carreras, key = { _, carrera -> carrera.idViaje }) { index, carrera ->
                            LineaTiempoItemConductor(
                                carrera = carrera,
                                esUltimo = index == carreras.size - 1,
                                onVerRutaClick = onVerRutaClick,
                                onIniciarClick = { viajeSeleccionadoParaQr = carrera },
                                onTerminarClick = { viewModel?.modificarEstadoViaje(carrera.idViaje, com.example.belmonte_app.model.EstadoViaje.CONCLUIDO) }
                            )
                        }
                    }
                }
            }

            if (viajeSeleccionadoParaQr != null) {
                AlertDialog(
                    onDismissRequest = { viajeSeleccionadoParaQr = null },
                    title = {
                        Text(
                            text = "Código QR de Inicio",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Muestre este código al pasajero para iniciar la carrera.",
                                fontSize = 13.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            Image(
                                painter = painterResource(id = R.drawable.qr_init_carrera),
                                contentDescription = "Código QR inicio de carrera",
                                modifier = Modifier
                                    .size(200.dp)
                                    .padding(4.dp)
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { viajeSeleccionadoParaQr = null }) {
                            Text(text = "Cancelar", fontWeight = FontWeight.Bold)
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
private fun LineaTiempoItemConductor(
    carrera: com.example.belmonte_app.model.ViajeEntity,
    esUltimo: Boolean,
    onVerRutaClick: (String) -> Unit = {},
    onIniciarClick: () -> Unit = {},
    onTerminarClick: () -> Unit = {}
) {
    val esProximoViaje = remember(carrera.estado) {
        carrera.estado.name == "ASIGNADO" || carrera.estado.name == "ACEPTADO" || carrera.estado.name == "EN_CURSO"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Columna de Línea de Tiempo Vertical
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(32.dp)
        ) {
            // Nodo / Círculo de la línea de tiempo
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (esProximoViaje) Color(0xFFE53935) else Color.Gray)
            )

            // Línea conector vertical (si no es el último elemento)
            if (!esUltimo) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(180.dp)
                        .background(if (esProximoViaje) DarkBlueHeader else Color.LightGray)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Tarjeta de Detalle del Viaje
        Box(modifier = Modifier.weight(1f)) {
            conductor_detalleviaje(
                esProximoViaje = esProximoViaje,
                hora = carrera.horaPartida,
                origen = carrera.puntoPartida,
                destino = carrera.destino,
                pasajero = "Usuario ${carrera.idUsuario}",
                telefonoPasajero = "",
                onIniciarClick = onIniciarClick,
                onFinalizarClick = onTerminarClick,
                onVerRutaClick = { onVerRutaClick(carrera.destino) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun conductor_listacarrerasPreview() {
    conductor_listacarreras()
}
