package com.example.belmonte_app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.ModificacionDto
import com.example.belmonte_app.data.remote.UsuarioDto
import com.example.belmonte_app.data.remote.ViajeDto
import com.example.belmonte_app.navigation.Screen
import com.example.belmonte_app.ui.components.BelmonteScaffold
import com.example.belmonte_app.ui.components.ConfirmDialog
import com.example.belmonte_app.ui.components.EmptyState
import com.example.belmonte_app.ui.components.ErrorBanner
import com.example.belmonte_app.ui.components.ListaRefrescable
import com.example.belmonte_app.ui.components.PrimaryButton
import com.example.belmonte_app.ui.components.RecolectarMensajes
import com.example.belmonte_app.ui.components.SecondaryButton
import com.example.belmonte_app.ui.components.ShellActions
import com.example.belmonte_app.ui.components.SkeletonBlock
import com.example.belmonte_app.ui.components.ViajeCard
import com.example.belmonte_app.ui.theme.BelmonteNavy
import com.example.belmonte_app.ui.theme.BelmonteRoyal
import com.example.belmonte_app.util.Formato
import com.example.belmonte_app.viewmodel.AdministradorViewModel
import java.time.Instant
import java.time.ZoneOffset

@Composable
private fun MetricaTile(valor: Long, etiqueta: String, fondo: Color, contenido: Color, modifier: Modifier = Modifier) {
    Surface(color = fondo, shape = MaterialTheme.shapes.medium, modifier = modifier.testTag("metrica_$etiqueta")) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor.toString(), style = MaterialTheme.typography.headlineSmall, color = contenido)
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = contenido)
        }
    }
}

// ============================================================ INICIO

@Composable
fun AdminHomeScreen(vm: AdministradorViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val pendientes by vm.pendientes.collectAsStateWithLifecycle()
    val modificaciones by vm.modificaciones.collectAsStateWithLifecycle()
    val resumen by vm.resumen.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refreshTodo() }
    val nPend = pendientes.items.size
    val nMod = modificaciones.items.size

    BelmonteScaffold(
        titulo = "Panel de administración", shell = shell, snackbarHostState = snack,
        bottomItems = adminItems(Screen.AdminHome.route, onNavigate, nPend, nMod)
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                    .background(Brush.linearGradient(listOf(BelmonteNavy, BelmonteRoyal))).padding(20.dp)
            ) {
                Column {
                    Text("Hola, ${shell.nombreUsuario.substringBefore(' ')}", style = MaterialTheme.typography.headlineMedium, color = Color.White, modifier = Modifier.testTag("saludo"))
                    Text("Gestión de traslados y flota", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricaTile(resumen.total, "Total", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f))
                MetricaTile(resumen.pendientes, "Pendientes", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                MetricaTile(resumen.enCurso, "En curso", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Modifier.weight(1f))
                MetricaTile(resumen.finalizados, "Finalizados", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            }
            MenuCard("Solicitudes", "Revisar y asignar conductores", Icons.AutoMirrored.Filled.Assignment, nPend, { onNavigate(Screen.AdminSolicitudes.route) }, Modifier.testTag("menu_solicitudes"))
            MenuCard("Modificaciones", "Cambios de destino, fecha y hora", Icons.Default.EditCalendar, nMod, { onNavigate(Screen.AdminModificaciones.route) }, Modifier.testTag("menu_modificaciones"))
            MenuCard("Estado de la flota", "Monitoreo, filtros por fecha y reasignación", Icons.Default.Timeline, 0, { onNavigate(Screen.AdminFlota.route) }, Modifier.testTag("menu_flota"))
        }
    }
}

@Composable
private fun MenuCard(titulo: String, subtitulo: String, icono: ImageVector, badge: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick, modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    BadgedBox(badge = { if (badge > 0) Badge { Text(badge.toString()) } }) {
                        Icon(icono, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

// ============================================================ SOLICITUDES

@Composable
fun AdminSolicitudesScreen(vm: AdministradorViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val pendientes by vm.pendientes.collectAsStateWithLifecycle()
    val modificaciones by vm.modificaciones.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refreshInicio() }

    BelmonteScaffold(
        titulo = "Solicitudes pendientes", shell = shell, snackbarHostState = snack,
        bottomItems = adminItems(Screen.AdminSolicitudes.route, onNavigate, pendientes.items.size, modificaciones.items.size)
    ) { padding ->
        ListaRefrescable(
            estado = pendientes, onRefresh = vm::refreshPendientes, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.CheckCircle, vacioTitulo = "Todo al día",
            vacioSubtitulo = "No hay solicitudes pendientes por revisar."
        ) { lista ->
            items(lista, key = { it.id }) { viaje -> SolicitudCard(viaje, vm) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SolicitudCard(viaje: ViajeDto, vm: AdministradorViewModel) {
    val disponibles by vm.disponibles.collectAsStateWithLifecycle()
    val procesando by vm.procesando.collectAsStateWithLifecycle()
    val estadoDisp = disponibles[viaje.id]
    var seleccionado by remember(viaje.id) { mutableStateOf<UsuarioDto?>(null) }
    var confirmarRechazo by remember { mutableStateOf(false) }
    LaunchedEffect(viaje.id) { vm.cargarDisponibles(viaje) }

    ViajeCard(viaje, mostrarPasajero = true, mostrarConductor = false) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Asignar conductor", style = MaterialTheme.typography.titleSmall)
        when {
            estadoDisp == null || estadoDisp.cargando -> SkeletonBlock(Modifier.fillMaxWidth(), 36)
            estadoDisp.error != null -> {
                ErrorBanner(estadoDisp.error)
                TextButton(onClick = { vm.cargarDisponibles(viaje) }) { Text("Reintentar") }
            }
            estadoDisp.items.isEmpty() -> Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                Text(
                    "No hay conductores disponibles en esa fecha y hora.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp)
                )
            }
            else -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                estadoDisp.items.forEach { conductor ->
                    val activo = seleccionado?.id == conductor.id
                    FilterChip(
                        selected = activo, onClick = { seleccionado = conductor },
                        label = { Text(conductor.nombreCompleto) },
                        leadingIcon = if (activo) ({ Icon(Icons.Default.Check, null, Modifier.size(18.dp)) }) else ({ Icon(Icons.Default.Person, null, Modifier.size(18.dp)) }),
                        modifier = Modifier.testTag("conductor_${viaje.id}_${conductor.id}")
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(
                "Aprobar", onClick = { seleccionado?.let { vm.asignar(viaje, it) } }, modifier = Modifier.weight(1f).testTag("btn_aprobar_${viaje.id}"),
                enabled = seleccionado != null, loading = procesando, icon = Icons.Default.CheckCircle,
                container = MaterialTheme.colorScheme.tertiary, content = MaterialTheme.colorScheme.onTertiary
            )
            SecondaryButton(
                "Rechazar", { confirmarRechazo = true }, Modifier.weight(1f).testTag("btn_rechazar_${viaje.id}"),
                icon = Icons.Default.Close, color = MaterialTheme.colorScheme.error
            )
        }
    }
    if (confirmarRechazo) {
        ConfirmDialog(
            titulo = "Rechazar solicitud", mensaje = "Se notificará al solicitante que ${viaje.codigo} fue rechazada.",
            textoConfirmar = "Rechazar", destructivo = true,
            onConfirm = { confirmarRechazo = false; vm.rechazar(viaje) }, onDismiss = { confirmarRechazo = false }
        )
    }
}

// ============================================================ MODIFICACIONES

@Composable
fun AdminModificacionesScreen(vm: AdministradorViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val pendientes by vm.pendientes.collectAsStateWithLifecycle()
    val modificaciones by vm.modificaciones.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refreshInicio() }

    BelmonteScaffold(
        titulo = "Solicitudes de modificación", shell = shell, snackbarHostState = snack,
        bottomItems = adminItems(Screen.AdminModificaciones.route, onNavigate, pendientes.items.size, modificaciones.items.size)
    ) { padding ->
        ListaRefrescable(
            estado = modificaciones, onRefresh = vm::refreshModificaciones, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.EditCalendar, vacioTitulo = "Sin cambios por revisar",
            vacioSubtitulo = "Aquí aparecerán las modificaciones que pidan los pasajeros."
        ) { lista ->
            items(lista, key = { it.id }) { mod -> ModificacionCard(mod, vm) }
        }
    }
}

@Composable
private fun CambioRow(etiqueta: String, actual: String, nuevo: String?) {
    if (nuevo.isNullOrBlank()) return
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(actual.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(horizontal = 8.dp).size(16.dp), tint = MaterialTheme.colorScheme.secondary)
            Text(nuevo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ModificacionCard(mod: ModificacionDto, vm: AdministradorViewModel) {
    val procesando by vm.procesando.collectAsStateWithLifecycle()
    var confirmarRechazo by remember { mutableStateOf(false) }
    Card(
        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth().testTag("modificacion_${mod.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Modificación de ${mod.codigoViaje}", style = MaterialTheme.typography.titleMedium)
            Text("Pasajero: ${mod.nombrePasajero}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            CambioRow("Destino", mod.destinoActual, mod.nuevoDestinoDireccion)
            CambioRow("Fecha", Formato.fecha(mod.fechaActual), mod.nuevaFechaViaje?.let { Formato.fecha(it) })
            CambioRow("Hora", Formato.hora(mod.horaActual), mod.nuevaHoraPartida?.let { Formato.hora(it) })
            CambioRow("Vuelo", mod.numeroVueloActual.orEmpty(), mod.nuevoNumeroVuelo)
            if (!mod.motivo.isNullOrBlank()) Text("Motivo: ${mod.motivo}", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(
                    "Aprobar", { vm.aprobarModificacion(mod) }, Modifier.weight(1f).testTag("btn_aprobar_mod_${mod.id}"),
                    loading = procesando, icon = Icons.Default.CheckCircle,
                    container = MaterialTheme.colorScheme.tertiary, content = MaterialTheme.colorScheme.onTertiary
                )
                SecondaryButton("Rechazar", { confirmarRechazo = true }, Modifier.weight(1f).testTag("btn_rechazar_mod_${mod.id}"), icon = Icons.Default.Close, color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (confirmarRechazo) {
        ConfirmDialog(
            titulo = "Rechazar modificación", mensaje = "El viaje ${mod.codigoViaje} se mantendrá sin cambios.",
            textoConfirmar = "Rechazar", destructivo = true,
            onConfirm = { confirmarRechazo = false; vm.rechazarModificacion(mod) }, onDismiss = { confirmarRechazo = false }
        )
    }
}

// ============================================================ FLOTA

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminFlotaScreen(vm: AdministradorViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val flota by vm.flota.collectAsStateWithLifecycle()
    val resumen by vm.resumen.collectAsStateWithLifecycle()
    val pendientes by vm.pendientes.collectAsStateWithLifecycle()
    val modificaciones by vm.modificaciones.collectAsStateWithLifecycle()
    val filtroFecha by vm.filtroFecha.collectAsStateWithLifecycle()
    val filtroEstado by vm.filtroEstado.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    var elegirFecha by remember { mutableStateOf(false) }
    var reasignar by remember { mutableStateOf<ViajeDto?>(null) }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refreshInicio(); vm.refreshFlota() }
    val hoy = Formato.hoyIso()

    BelmonteScaffold(
        titulo = "Estado de la flota", shell = shell, snackbarHostState = snack,
        bottomItems = adminItems(Screen.AdminFlota.route, onNavigate, pendientes.items.size, modificaciones.items.size)
    ) { padding ->
        ListaRefrescable(
            estado = flota, onRefresh = vm::refreshFlota, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.DirectionsCar, vacioTitulo = "Sin viajes para este filtro",
            vacioSubtitulo = "Prueba con otra fecha o estado.",
            cabecera = {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricaTile(resumen.total, "Total", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f))
                        MetricaTile(resumen.pendientes, "Pendientes", MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                        MetricaTile(resumen.asignados, "Asignados", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, Modifier.weight(1f))
                        MetricaTile(resumen.enCurso, "En curso", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer, Modifier.weight(1f))
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = filtroFecha == null, onClick = { vm.setFiltroFecha(null) }, label = { Text("Todas las fechas") }, modifier = Modifier.testTag("chip_fecha_todas")) }
                        item { FilterChip(selected = filtroFecha == hoy, onClick = { vm.setFiltroFecha(hoy) }, label = { Text("Hoy") }, modifier = Modifier.testTag("chip_fecha_hoy")) }
                        item {
                            FilterChip(
                                selected = filtroFecha != null && filtroFecha != hoy, onClick = { elegirFecha = true },
                                label = { Text(if (filtroFecha != null && filtroFecha != hoy) Formato.fecha(filtroFecha) else "Elegir fecha") },
                                modifier = Modifier.testTag("chip_fecha_elegir")
                            )
                        }
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { FilterChip(selected = filtroEstado == null, onClick = { vm.setFiltroEstado(null) }, label = { Text("Todos") }, modifier = Modifier.testTag("chip_estado_todos")) }
                        items(EstadoViaje.entries) { estado ->
                            FilterChip(
                                selected = filtroEstado == estado,
                                onClick = { vm.setFiltroEstado(if (filtroEstado == estado) null else estado) },
                                label = { Text(estado.label) }, modifier = Modifier.testTag("chip_estado_${estado.name}")
                            )
                        }
                    }
                }
            }
        ) { lista ->
            items(lista, key = { it.id }) { viaje ->
                ViajeCard(viaje, mostrarPasajero = true) {
                    if (viaje.estado == EstadoViaje.ASIGNADO) {
                        SecondaryButton("Reasignar conductor", { reasignar = viaje }, Modifier.fillMaxWidth().testTag("btn_reasignar_${viaje.id}"), icon = Icons.Default.SwapHoriz)
                    }
                }
            }
        }
    }

    if (elegirFecha) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { elegirFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { vm.setFiltroFecha(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()) }
                    elegirFecha = false
                }) { Text("Aplicar") }
            },
            dismissButton = { TextButton(onClick = { elegirFecha = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }
    reasignar?.let { viaje -> ReasignarSheet(viaje, vm) { reasignar = null } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReasignarSheet(viaje: ViajeDto, vm: AdministradorViewModel, onDismiss: () -> Unit) {
    val disponibles by vm.disponibles.collectAsStateWithLifecycle()
    val estado = disponibles[viaje.id]
    LaunchedEffect(viaje.id) { vm.cargarDisponibles(viaje) }

    ModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.testTag("sheet_reasignar")) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reasignar ${viaje.codigo}", style = MaterialTheme.typography.titleLarge)
            Text(
                "Actual: ${viaje.conductor?.nombreCompleto ?: "sin conductor"} · ${Formato.fecha(viaje.fechaViaje)} ${Formato.hora(viaje.horaPartida)}",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val opciones = estado?.items.orEmpty().filter { it.id != viaje.conductor?.id }
            when {
                estado == null || estado.cargando -> SkeletonBlock(Modifier.fillMaxWidth(), 48)
                estado.error != null -> ErrorBanner(estado.error)
                opciones.isEmpty() -> EmptyState(Icons.Default.DirectionsCar, "Sin conductores libres", "No hay otros conductores disponibles en ese horario.")
                else -> opciones.forEach { conductor ->
                    Surface(
                        onClick = { vm.asignar(viaje, conductor); onDismiss() },
                        shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth().testTag("reasignar_${conductor.id}")
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Text(conductor.nombreCompleto, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
