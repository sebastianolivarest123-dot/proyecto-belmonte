package com.example.belmonte_app.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belmonte_app.R
import com.example.belmonte_app.ui.theme.DarkBlueHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun compartido_TopBar(
    titulo: String = "Belmonte",
    esModoOscuro: Boolean = false,
    onDarkModeToggle: (Boolean) -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onSalirClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    cantidadNotificacionesNoLeidas: Int = 0
) {
    TopAppBar(
        title = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onHomeClick() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_topbar),
                    contentDescription = "Logo Belmonte Home",
                    modifier = Modifier.height(36.dp)
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = {
                onDarkModeToggle(!esModoOscuro)
            }) {
                Icon(
                    imageVector = if (esModoOscuro) Icons.Default.Brightness4 else Icons.Default.DarkMode,
                    contentDescription = "Alternar modo oscuro/claro",
                    tint = Color.White
                )
            }
        },
        actions = {
            IconButton(onClick = onNotificationsClick) {
                if (cantidadNotificacionesNoLeidas > 0) {
                    BadgedBox(
                        badge = {
                            Badge { Text(cantidadNotificacionesNoLeidas.toString()) }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Bandeja de notificaciones",
                            tint = Color.White
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Bandeja de notificaciones",
                        tint = Color.White
                    )
                }
            }
            IconButton(onClick = onSalirClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Salir",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkBlueHeader
        )
    )
}

@Preview(showBackground = true)
@Composable
fun compartido_TopBarPreview() {
    compartido_TopBar()
}
