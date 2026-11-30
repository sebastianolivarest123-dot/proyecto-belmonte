package com.example.belmonte_app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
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

data class NotificacionDummy(
    val id: Int,
    val titulo: String,
    val mensaje: String,
    val hora: String,
    val leida: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun compartido_BandejaNotificaciones(
    onDismiss: () -> Unit = {},
    notificaciones: List<com.example.belmonte_app.model.NotificacionEntity> = emptyList(),
    onNotificacionClick: (Int) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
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
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notificaciones",
                        tint = DarkBlueHeader
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bandeja de Notificaciones",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkBlueText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = Color.Gray
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (notificaciones.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tienes notificaciones pendientes",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.maxHeight(300.dp)
                ) {
                    items(notificaciones) { item ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (item.leida) Color(0xFFF5F5F5) else Color(0xFFE8F0FE)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNotificacionClick(item.idNotificacion) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = DarkBlueHeader,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notificación",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = DarkBlueText
                                    )
                                    Text(
                                        text = item.mensaje,
                                        fontSize = 12.sp,
                                        color = Color.DarkGray
                                    )
                                }
                                Text(
                                    text = item.fecha,
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Extension modifier for max height in lazy column container inside card
private fun Modifier.maxHeight(max: androidx.compose.ui.unit.Dp): Modifier = this.heightIn(max = max)

@Preview(showBackground = true)
@Composable
fun compartido_BandejaNotificacionesPreview() {
    compartido_BandejaNotificaciones()
}
