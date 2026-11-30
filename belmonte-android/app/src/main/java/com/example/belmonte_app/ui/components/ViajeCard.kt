package com.example.belmonte_app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.belmonte_app.data.remote.ViajeDto
import com.example.belmonte_app.util.Formato
import androidx.compose.foundation.background

@Composable
fun InfoRow(icono: ImageVector, texto: String, modifier: Modifier = Modifier, destacado: Boolean = false) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (destacado) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Línea de tiempo visual Origen -> Destino. */
@Composable
fun RouteTimeline(origen: String, destino: String, modifier: Modifier = Modifier) {
    Row(modifier.height(IntrinsicSize.Min)) {
        Column(Modifier.fillMaxHeight().width(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.padding(top = 4.dp).size(12.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
            Box(
                Modifier.weight(1f).width(2.dp).padding(vertical = 2.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Icon(Icons.Default.Place, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.secondary)
        }
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Text("Origen", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(origen, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
            Column {
                Text("Destino", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(destino, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** Tarjeta de viaje compartida por los tres roles. [acciones] se dibuja al final. */
@Composable
fun ViajeCard(
    viaje: ViajeDto,
    modifier: Modifier = Modifier,
    mostrarPasajero: Boolean = false,
    mostrarConductor: Boolean = true,
    acciones: @Composable ColumnScope.() -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth().animateContentSize().testTag("viaje_${viaje.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(viaje.codigo, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${Formato.fecha(viaje.fechaViaje)} · ${Formato.hora(viaje.horaPartida)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstadoBadge(viaje.estado)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            RouteTimeline(viaje.origen.direccion, viaje.destino.direccion)

            if (!viaje.numeroVuelo.isNullOrBlank()) InfoRow(Icons.Default.Flight, "Vuelo ${viaje.numeroVuelo}", destacado = true)
            if (mostrarPasajero) {
                val tel = viaje.telefonoPasajero?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                InfoRow(Icons.Default.Person, "${viaje.nombrePasajero}$tel")
            }
            InfoRow(Icons.Default.Group, "${viaje.cantidadPasajeros} pasajero${if (viaje.cantidadPasajeros == 1) "" else "s"}")
            if (mostrarConductor) {
                InfoRow(
                    Icons.Default.DirectionsCar,
                    viaje.conductor?.nombreCompleto?.let { "Conductor: $it" } ?: "Conductor por asignar"
                )
            }
            if (!viaje.observaciones.isNullOrBlank()) InfoRow(Icons.Default.Info, viaje.observaciones)
            if (viaje.tieneModificacionPendiente) InfoRow(Icons.Default.Schedule, "Modificación pendiente de revisión", destacado = true)
            acciones()
        }
    }
}
