package com.example.belmonte_app.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.data.remote.CoordenadaDto
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.ViajeDto
import com.example.belmonte_app.ui.components.BelmonteScaffold
import com.example.belmonte_app.ui.components.ConfirmDialog
import com.example.belmonte_app.ui.components.ListaRefrescable
import com.example.belmonte_app.ui.components.PrimaryButton
import com.example.belmonte_app.ui.components.RecolectarMensajes
import com.example.belmonte_app.ui.components.SecondaryButton
import com.example.belmonte_app.ui.components.ShellActions
import com.example.belmonte_app.ui.components.ViajeCard
import com.example.belmonte_app.util.AppMapa
import com.example.belmonte_app.util.NavigationIntentHelper
import com.example.belmonte_app.util.QrGenerator
import com.example.belmonte_app.viewmodel.ConductorViewModel

private data class DestinoNavegacion(val titulo: String, val coordenada: CoordenadaDto)

@Composable
fun ConductorScreen(vm: ConductorViewModel, shell: ShellActions) {
    val viajes by vm.viajes.collectAsStateWithLifecycle()
    val soloHoy by vm.soloHoy.collectAsStateWithLifecycle()
    val procesando by vm.procesando.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    var qrViajeId by remember { mutableStateOf<Long?>(null) }
    var destinoNav by remember { mutableStateOf<DestinoNavegacion?>(null) }
    var confirmarFin by remember { mutableStateOf<ViajeDto?>(null) }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refresh() }

    val viajeQr = viajes.items.find { it.id == qrViajeId }
    // El pasajero escaneó el QR (el viaje ya no está ASIGNADO): cerrar el diálogo automáticamente.
    LaunchedEffect(viajeQr?.estado) {
        if (qrViajeId != null && viajeQr?.estado != EstadoViaje.ASIGNADO) qrViajeId = null
    }

    BelmonteScaffold(
        titulo = if (soloHoy) "Carreras de hoy" else "Todas mis carreras", shell = shell, snackbarHostState = snack,
        bottomItems = conductorItems(soloHoy, { vm.setSoloHoy(true) }, { vm.setSoloHoy(false) })
    ) { padding ->
        ListaRefrescable(
            estado = viajes, onRefresh = vm::refresh, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.DirectionsCar,
            vacioTitulo = if (soloHoy) "Sin carreras para hoy" else "Sin carreras asignadas",
            vacioSubtitulo = "Cuando el administrador te asigne un traslado aparecerá aquí.",
            cabecera = {
                item {
                    Text(
                        if (soloHoy) "Tus carreras de hoy" else "Todas tus carreras",
                        style = MaterialTheme.typography.headlineSmall, modifier = Modifier.testTag("titulo_carreras")
                    )
                }
            }
        ) { lista ->
            val proximoId = lista.firstOrNull { it.estado == EstadoViaje.EN_CURSO || it.estado == EstadoViaje.ASIGNADO }?.id
            items(lista, key = { it.id }) { viaje ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (viaje.id == proximoId) {
                        Text(
                            if (viaje.estado == EstadoViaje.EN_CURSO) "EN CURSO AHORA" else "PRÓXIMO VIAJE",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    ViajeCard(viaje, mostrarPasajero = true, mostrarConductor = false) {
                        when (viaje.estado) {
                            EstadoViaje.ASIGNADO -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryButton(
                                    "Iniciar viaje", { vm.iniciar(viaje) }, Modifier.weight(1f).testTag("btn_iniciar_${viaje.id}"),
                                    loading = procesando, icon = Icons.Default.PlayArrow
                                )
                                SecondaryButton("Mostrar QR", { qrViajeId = viaje.id }, Modifier.weight(1f).testTag("btn_qr_${viaje.id}"), icon = Icons.Default.QrCode2)
                            }
                            EstadoViaje.EN_CURSO -> PrimaryButton(
                                "Finalizar viaje", { confirmarFin = viaje }, Modifier.testTag("btn_finalizar_${viaje.id}"),
                                loading = procesando, icon = Icons.Default.Stop,
                                container = MaterialTheme.colorScheme.error, content = MaterialTheme.colorScheme.onError
                            )
                            else -> {}
                        }
                        if (viaje.estado == EstadoViaje.ASIGNADO || viaje.estado == EstadoViaje.EN_CURSO) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SecondaryButton(
                                    "Ir al origen", { destinoNav = DestinoNavegacion("Navegar al origen", viaje.origen) },
                                    Modifier.weight(1f).testTag("btn_nav_origen_${viaje.id}"), icon = Icons.Default.TripOrigin
                                )
                                SecondaryButton(
                                    "Ir al destino", { destinoNav = DestinoNavegacion("Navegar al destino", viaje.destino) },
                                    Modifier.weight(1f).testTag("btn_nav_destino_${viaje.id}"), icon = Icons.Default.Place
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (qrViajeId != null && viajeQr != null) {
        val token = viajeQr.qrToken.orEmpty()
        AlertDialog(
            onDismissRequest = { qrViajeId = null },
            title = { Text("Código QR de inicio", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
            text = {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Muestra este código a ${viajeQr.nombrePasajero} para que lo escanee y el viaje ${viajeQr.codigo} comience.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    if (token.isBlank()) {
                        Text("Este viaje no tiene código QR disponible.", color = MaterialTheme.colorScheme.error)
                    } else {
                        val bitmap = remember(token) { QrGenerator.generar(token).asImageBitmap() }
                        Surface(shape = MaterialTheme.shapes.large, color = androidx.compose.ui.graphics.Color.White, shadowElevation = 2.dp) {
                            Image(bitmap, "Código QR del viaje ${viajeQr.codigo}", Modifier.padding(12.dp).size(230.dp).testTag("imagen_qr"))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { qrViajeId = null }, modifier = Modifier.testTag("btn_cerrar_qr")) { Text("Cerrar") } },
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.testTag("dialogo_qr")
        )
    }

    destinoNav?.let { destino ->
        ElegirNavegacionSheet(
            titulo = destino.titulo, coordenada = destino.coordenada,
            onDismiss = { destinoNav = null },
            onError = { vm.avisar(it, esError = true) }
        )
    }

    confirmarFin?.let { viaje ->
        ConfirmDialog(
            titulo = "Finalizar viaje", mensaje = "¿Confirmas que el traslado ${viaje.codigo} llegó a su destino?",
            textoConfirmar = "Finalizar", destructivo = true,
            onConfirm = { confirmarFin = null; vm.finalizar(viaje) }, onDismiss = { confirmarFin = null }
        )
    }
}

/** Selector Google Maps / Waze que abre la navegación hacia las coordenadas indicadas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElegirNavegacionSheet(
    titulo: String,
    coordenada: CoordenadaDto,
    onDismiss: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.testTag("sheet_navegacion")) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge)
            Text(coordenada.direccion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            AppMapa.entries.forEach { app ->
                val instalada = NavigationIntentHelper.estaInstalada(context, app)
                Surface(
                    onClick = {
                        val ok = NavigationIntentHelper.abrir(context, app, coordenada.lat, coordenada.lng, coordenada.direccion)
                        if (!ok) onError("No se encontró una aplicación para abrir ${app.etiqueta}.")
                        onDismiss()
                    },
                    shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth().testTag("opcion_${app.name}")
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Navigation, null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(app.etiqueta, style = MaterialTheme.typography.titleMedium)
                            if (!instalada) Text("No instalada: se abrirá una alternativa", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
