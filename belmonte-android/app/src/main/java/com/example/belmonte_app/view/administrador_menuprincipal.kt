package com.example.belmonte_app.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Timeline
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
import com.example.belmonte_app.R
import com.example.belmonte_app.ui.theme.*
import com.example.belmonte_app.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun administrador_menuprincipal(
    onSolicitudesClick: () -> Unit = {},
    onModificacionesClick: () -> Unit = {},
    onEstadoViajesClick: () -> Unit = {},
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    viewModel: LoginViewModel? = null
) {
    var mostrarNotificaciones by remember { mutableStateOf(false) }
    val notificaciones by viewModel?.obtenerMisNotificaciones()?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }

    Scaffold(
        topBar = {
            val unreadCount = notificaciones.count { !it.leida }
            compartido_TopBar(
                titulo = "Menú Administrador",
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_belmonte),
                    contentDescription = "Logo Belmonte",
                    modifier = Modifier.size(100.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Panel de Administración",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Gestión de Transporte y Flota",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Botón 1: Solicitudes
                BotonMenuAdmin(
                    titulo = "Solicitudes",
                    subtitulo = "Revisar y asignar choferes a viajes",
                    icono = Icons.AutoMirrored.Filled.Assignment,
                    colorBoton = DarkBlueHeader,
                    onClick = onSolicitudesClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Botón 2: Modificaciones
                BotonMenuAdmin(
                    titulo = "Modificaciones",
                    subtitulo = "Gestionar cambios de horario y destino",
                    icono = Icons.Default.EditCalendar,
                    colorBoton = DarkBlueHeader,
                    onClick = onModificacionesClick
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Botón 3: Estado de los viajes
                BotonMenuAdmin(
                    titulo = "Estado de los viajes",
                    subtitulo = "Monitoreo del itinerario en tiempo real",
                    icono = Icons.Default.Timeline,
                    colorBoton = DarkBlueHeader,
                    onClick = onEstadoViajesClick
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
private fun BotonMenuAdmin(
    titulo: String,
    subtitulo: String,
    icono: ImageVector,
    colorBoton: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = colorBoton),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = titulo,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitulo,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Preview(name = "Modo Claro", showBackground = true)
@Composable
fun administrador_menuprincipalClaroPreview() {
    Belmonte_appTheme(darkTheme = false) {
        administrador_menuprincipal()
    }
}

@Preview(name = "Modo Oscuro", showBackground = true)
@Composable
fun administrador_menuprincipalOscuroPreview() {
    Belmonte_appTheme(darkTheme = true) {
        administrador_menuprincipal()
    }
}
