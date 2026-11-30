package com.example.belmonte_app.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.belmonte_app.R
import com.example.belmonte_app.ui.theme.*

import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun usuario_menuprincipal(
    onSolicitarViajeClick: () -> Unit = {},
    onVerMisViajesClick: () -> Unit = {},
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    val context = LocalContext.current
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    var viajeBuenViaje by remember { mutableStateOf<com.example.belmonte_app.model.ViajeEntity?>(null) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }
    val ultimoViaje by viewModel?.obtenerMisViajes()?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }
    val usuarioActual by viewModel?.usuarioActual?.collectAsState() ?: remember { mutableStateOf(null) }

    val viajeActivo = ultimoViaje.firstOrNull()

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Menú Usuario",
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_belmonte),
                    contentDescription = "Logo Belmonte",
                    modifier = Modifier.size(90.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val nombreUsuario = usuarioActual?.nombre ?: "Usuario"

                Text(
                    text = "¡Hola, $nombreUsuario!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )
                Text(
                    text = "Panel de Pasajero - Belmonte App",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action cards grid / list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OpcionMenuCard(
                        titulo = "Nuevo Viaje",
                        subtitulo = "Solicitar transporte",
                        icono = Icons.Default.Add,
                        backgroundColor = DarkBlueHeader,
                        modifier = Modifier.weight(1f),
                        onClick = onSolicitarViajeClick
                    )

                    OpcionMenuCard(
                        titulo = "Mis Viajes",
                        subtitulo = "Ver estado y viajes",
                        icono = Icons.Default.History,
                        backgroundColor = DarkBlueHeader,
                        modifier = Modifier.weight(1f),
                        onClick = onVerMisViajesClick
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Estado del último viaje / Viaje activo
                if (viajeActivo != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = LightGrayInput),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsCar,
                                        contentDescription = null,
                                        tint = DarkBlueHeader
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Último Viaje Solicitado",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = DarkBlueText
                                    )
                                }
                                val colorEstado = if (viajeActivo.estado.name == "EN_CONFIRMACION") Color(0xFF1976D2) else if (viajeActivo.estado.name == "ACEPTADO") Color(0xFF4CAF50) else Color.Gray
                                Badge(containerColor = colorEstado) {
                                    Text(
                                        text = viajeActivo.estado.label.uppercase(),
                                        color = Color.White,
                                        modifier = Modifier.padding(4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(text = "Origen: ${viajeActivo.puntoPartida}", fontSize = 13.sp, color = Color.Black)
                            Text(text = "Destino: ${viajeActivo.destino}", fontSize = 13.sp, color = Color.Black)
                            // Mostrar chofer real cuando haya tabla relacionada o pasar estado
                        }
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
private fun OpcionMenuCard(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Column {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun usuario_menuprincipalPreview() {
    usuario_menuprincipal()
}
