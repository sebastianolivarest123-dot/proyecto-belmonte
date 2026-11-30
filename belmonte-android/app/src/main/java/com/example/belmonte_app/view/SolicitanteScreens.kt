package com.example.belmonte_app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.data.remote.CrearViajeRequest
import com.example.belmonte_app.data.remote.EstadoViaje
import com.example.belmonte_app.data.remote.SolicitarModificacionRequest
import com.example.belmonte_app.data.remote.UbicacionDto
import com.example.belmonte_app.data.remote.ViajeDto
import com.example.belmonte_app.navigation.Screen
import com.example.belmonte_app.ui.components.BelmonteScaffold
import com.example.belmonte_app.ui.components.CampoFecha
import com.example.belmonte_app.ui.components.CampoHora
import com.example.belmonte_app.ui.components.CampoSeleccion
import com.example.belmonte_app.ui.components.CampoTexto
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
import com.example.belmonte_app.util.QrScanner
import com.example.belmonte_app.util.Validaciones
import com.example.belmonte_app.viewmodel.SolicitanteViewModel

/** Diálogo "¡Buen viaje!" tras iniciar un viaje escaneando el QR del conductor. */
@Composable
fun SolicitanteQrHost(vm: SolicitanteViewModel) {
    val viaje by vm.viajeIniciado.collectAsStateWithLifecycle()
    viaje?.let { v ->
        AlertDialog(
            onDismissRequest = vm::descartarViajeIniciado,
            icon = { Icon(Icons.Default.DirectionsCar, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(36.dp)) },
            title = { Text("¡Buen viaje!", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tu viaje ${v.codigo} está en curso.", style = MaterialTheme.typography.bodyLarge)
                    Text("De: ${v.origen.direccion}", style = MaterialTheme.typography.bodyMedium)
                    Text("A: ${v.destino.direccion}", style = MaterialTheme.typography.bodyMedium)
                    Text("${Formato.fecha(v.fechaViaje)} · ${Formato.hora(v.horaPartida)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = vm::descartarViajeIniciado, modifier = Modifier.testTag("btn_cerrar_buen_viaje")) { Text("Aceptar") } },
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.testTag("dialogo_buen_viaje")
        )
    }
}

@Composable
private fun SeccionCard(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            contenido()
        }
    }
}

// ============================================================ INICIO

@Composable
fun SolicitanteHomeScreen(vm: SolicitanteViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val viajes by vm.viajes.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    val context = LocalContext.current
    val escanear = remember(context) { { QrScanner.escanear(context, vm::iniciarPorQr, vm::errorEscaneo) } }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refresh() }

    BelmonteScaffold(
        titulo = "Inicio", shell = shell, snackbarHostState = snack,
        bottomItems = solicitanteItems(Screen.SolicitanteHome.route, onNavigate, escanear)
    ) { padding ->
        ListaRefrescable(
            estado = viajes, onRefresh = vm::refresh, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.DirectionsCar,
            vacioTitulo = "Aún no tienes viajes",
            vacioSubtitulo = "Solicita tu primer traslado corporativo desde el botón \"Nuevo viaje\".",
            cabecera = {
                item {
                    Box(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)
                            .background(Brush.linearGradient(listOf(BelmonteNavy, BelmonteRoyal))).padding(20.dp)
                    ) {
                        Column {
                            Text("¡Hola, ${shell.nombreUsuario.substringBefore(' ')}!", style = MaterialTheme.typography.headlineMedium, color = Color.White, modifier = Modifier.testTag("saludo"))
                            Text("¿A dónde necesitas ir hoy?", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccionCard("Nuevo viaje", "Solicitar traslado", Icons.Default.Add, { onNavigate(Screen.SolicitanteSolicitar.route) }, Modifier.weight(1f).testTag("accion_nuevo_viaje"))
                        AccionCard("Mis viajes", "Estado e historial", Icons.Default.History, { onNavigate(Screen.SolicitanteViajes.route) }, Modifier.weight(1f).testTag("accion_mis_viajes"))
                    }
                }
            }
        ) { lista ->
            val activos = lista.filter { it.estado.esActivo }.take(2)
            item { Text(if (activos.isEmpty()) "Sin viajes activos" else "Tus próximos viajes", style = MaterialTheme.typography.titleMedium) }
            items(activos, key = { it.id }) { viaje -> ViajeCard(viaje) }
        }
    }
    SolicitanteQrHost(vm)
}

@Composable
private fun AccionCard(titulo: String, subtitulo: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) { Icon(icono, null, tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            }
            Column {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ============================================================ SOLICITAR

@Composable
fun SolicitudViajeScreen(vm: SolicitanteViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val ubicaciones by vm.ubicaciones.collectAsStateWithLifecycle()
    val procesando by vm.procesando.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    val context = LocalContext.current
    val escanear = remember(context) { { QrScanner.escanear(context, vm::iniciarPorQr, vm::errorEscaneo) } }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.cargarUbicaciones() }

    var origen by remember { mutableStateOf<UbicacionDto?>(null) }
    var destino by remember { mutableStateOf<UbicacionDto?>(null) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var pasajeros by remember { mutableStateOf(1) }
    var vuelo by remember { mutableStateOf("") }
    var nombrePasajero by remember { mutableStateOf(shell.nombreUsuario) }
    var telefono by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var errores by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var creado by remember { mutableStateOf<ViajeDto?>(null) }

    fun enviar() {
        val o = origen
        val d = destino
        errores = Validaciones.validarSolicitudViaje(
            origenSeleccionado = o != null, destinoSeleccionado = d != null,
            mismoLugar = o != null && d != null && o.id == d.id,
            fecha = fecha, hora = hora,
            fechaHoraPasada = fecha.isNotBlank() && hora.isNotBlank() && Formato.esPasado(fecha, hora)
        )
        if (errores.isNotEmpty() || o == null || d == null) return
        vm.crearViaje(
            CrearViajeRequest(
                nombrePasajero = nombrePasajero.trim().ifBlank { null },
                telefonoPasajero = telefono.trim().ifBlank { null },
                fechaViaje = fecha, horaPartida = hora,
                origenDireccion = o.nombre, origenLat = o.latitud, origenLng = o.longitud,
                destinoDireccion = d.nombre, destinoLat = d.latitud, destinoLng = d.longitud,
                numeroVuelo = vuelo.trim().ifBlank { null },
                cantidadPasajeros = pasajeros,
                observaciones = observaciones.trim().ifBlank { null }
            )
        ) { creado = it }
    }

    BelmonteScaffold(
        titulo = "Solicitar viaje", shell = shell, snackbarHostState = snack,
        bottomItems = solicitanteItems(Screen.SolicitanteSolicitar.route, onNavigate, escanear)
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SeccionCard("Ruta del traslado") {
                if (!ubicaciones.cargado && ubicaciones.error == null) {
                    SkeletonBlock(Modifier.fillMaxWidth(), 56)
                    Spacer(Modifier.height(8.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(), 56)
                } else {
                    ErrorBanner(ubicaciones.error)
                    if (ubicaciones.error != null) TextButton(onClick = { vm.cargarUbicaciones() }) { Text("Reintentar") }
                    CampoSeleccion(
                        label = "Punto de origen", seleccionado = origen, opciones = ubicaciones.items,
                        textoDe = { it.nombre }, onSeleccion = { origen = it; errores = errores - "origen" },
                        icono = Icons.Default.TripOrigin, error = errores["origen"], testTag = "campo_origen"
                    )
                    CampoSeleccion(
                        label = "Punto de destino", seleccionado = destino, opciones = ubicaciones.items,
                        textoDe = { it.nombre }, onSeleccion = { destino = it; errores = errores - "destino" },
                        icono = Icons.Default.Place, error = errores["destino"], testTag = "campo_destino"
                    )
                }
            }
            SeccionCard("¿Cuándo?") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoFecha("Fecha", fecha, { fecha = it; errores = errores - "fecha" }, Modifier.weight(1f), errores["fecha"], testTag = "campo_fecha")
                    CampoHora("Hora", hora, { hora = it; errores = errores - "hora" }, Modifier.weight(1f), errores["hora"], testTag = "campo_hora")
                }
            }
            SeccionCard("Detalles") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Pasajeros", style = MaterialTheme.typography.bodyLarge)
                        Text("Máximo 20", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (pasajeros > 1) pasajeros-- }, modifier = Modifier.testTag("btn_menos_pasajeros")) { Icon(Icons.Default.Remove, "Quitar pasajero") }
                        Text(pasajeros.toString(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("cantidad_pasajeros"))
                        IconButton(onClick = { if (pasajeros < 20) pasajeros++ }, modifier = Modifier.testTag("btn_mas_pasajeros")) { Icon(Icons.Default.Add, "Agregar pasajero") }
                    }
                }
                CampoTexto(vuelo, { vuelo = it }, "N° de vuelo (opcional)", icono = Icons.Default.Flight, testTag = "campo_vuelo")
                CampoTexto(nombrePasajero, { nombrePasajero = it }, "Nombre del pasajero", icono = Icons.Default.Person, testTag = "campo_nombre_pasajero")
                CampoTexto(telefono, { telefono = it }, "Teléfono del pasajero (opcional)", icono = Icons.Default.Phone, teclado = KeyboardType.Phone, testTag = "campo_telefono_pasajero")
                CampoTexto(observaciones, { observaciones = it }, "Observaciones (opcional)", icono = Icons.Default.Info, singleLine = false, minLines = 2, ime = ImeAction.Default, testTag = "campo_observaciones")
            }
            PrimaryButton(
                "Enviar solicitud", onClick = ::enviar, loading = procesando,
                icon = Icons.AutoMirrored.Filled.Send, modifier = Modifier.testTag("btn_enviar_solicitud")
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    creado?.let { v ->
        AlertDialog(
            onDismissRequest = {},
            icon = { Icon(Icons.AutoMirrored.Filled.Send, null, tint = MaterialTheme.colorScheme.tertiary) },
            title = { Text("¡Solicitud registrada!") },
            text = { Text("Tu viaje ${v.codigo} fue enviado al administrador para la asignación de conductor. Te avisaremos cuando sea aprobado.") },
            confirmButton = {
                TextButton(onClick = { creado = null; onNavigate(Screen.SolicitanteViajes.route) }, modifier = Modifier.testTag("btn_ver_mis_viajes")) { Text("Ver mis viajes") }
            },
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.testTag("dialogo_solicitud_creada")
        )
    }
    SolicitanteQrHost(vm)
}

// ============================================================ MIS VIAJES

@Composable
fun MisViajesScreen(vm: SolicitanteViewModel, shell: ShellActions, onNavigate: (String) -> Unit) {
    val viajes by vm.viajes.collectAsStateWithLifecycle()
    val snack = remember { SnackbarHostState() }
    val context = LocalContext.current
    val escanear = remember(context) { { QrScanner.escanear(context, vm::iniciarPorQr, vm::errorEscaneo) } }
    var filtro by remember { mutableStateOf<EstadoViaje?>(null) }
    var modificar by remember { mutableStateOf<ViajeDto?>(null) }
    RecolectarMensajes(vm.mensajes, snack)
    LaunchedEffect(Unit) { vm.refresh() }

    val filtrados = viajes.copy(items = if (filtro == null) viajes.items else viajes.items.filter { it.estado == filtro })

    BelmonteScaffold(
        titulo = "Mis viajes", shell = shell, snackbarHostState = snack,
        bottomItems = solicitanteItems(Screen.SolicitanteViajes.route, onNavigate, escanear)
    ) { padding ->
        ListaRefrescable(
            estado = filtrados, onRefresh = vm::refresh, modifier = Modifier.padding(padding),
            vacioIcono = Icons.Default.History,
            vacioTitulo = if (filtro == null) "Aún no tienes viajes" else "Sin viajes ${filtro?.label?.lowercase()}s",
            vacioSubtitulo = "Cuando solicites un traslado aparecerá aquí con su estado.",
            cabecera = {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filtro == null, onClick = { filtro = null },
                                label = { Text("Todos (${viajes.items.size})") }, modifier = Modifier.testTag("chip_todos")
                            )
                        }
                        items(EstadoViaje.entries) { estado ->
                            FilterChip(
                                selected = filtro == estado,
                                onClick = { filtro = if (filtro == estado) null else estado },
                                label = { Text("${estado.label} (${viajes.items.count { it.estado == estado }})") },
                                modifier = Modifier.testTag("chip_${estado.name}")
                            )
                        }
                    }
                }
            }
        ) { lista ->
            items(lista, key = { it.id }) { viaje ->
                ViajeCard(viaje) {
                    if (viaje.estado == EstadoViaje.ASIGNADO) {
                        PrimaryButton("Escanear QR para iniciar", escanear, icon = Icons.Default.QrCodeScanner, modifier = Modifier.testTag("btn_qr_${viaje.id}"))
                    }
                    if ((viaje.estado == EstadoViaje.PENDIENTE || viaje.estado == EstadoViaje.ASIGNADO) && !viaje.tieneModificacionPendiente) {
                        SecondaryButton("Solicitar modificación", { modificar = viaje }, Modifier.fillMaxWidth().testTag("btn_modificar_${viaje.id}"), icon = Icons.Default.Edit)
                    }
                }
            }
        }
    }
    modificar?.let { viaje -> ModificarViajeSheet(viaje, vm, onDismiss = { modificar = null }) }
    SolicitanteQrHost(vm)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModificarViajeSheet(viaje: ViajeDto, vm: SolicitanteViewModel, onDismiss: () -> Unit) {
    val ubicaciones by vm.ubicaciones.collectAsStateWithLifecycle()
    val procesando by vm.procesando.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.cargarUbicaciones() }

    var destino by remember { mutableStateOf<UbicacionDto?>(null) }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var vuelo by remember { mutableStateOf("") }
    var motivo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, modifier = Modifier.testTag("sheet_modificar")) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Modificar ${viaje.codigo}", style = MaterialTheme.typography.titleLarge)
            Text("Completa solo lo que quieras cambiar. El administrador revisará tu solicitud.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            CampoSeleccion("Nuevo destino (opcional)", destino, ubicaciones.items.filter { it.nombre != viaje.origen.direccion }, { it.nombre }, { destino = it }, icono = Icons.Default.Place, testTag = "mod_destino")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CampoFecha("Nueva fecha", fecha, { fecha = it }, Modifier.weight(1f), testTag = "mod_fecha")
                CampoHora("Nueva hora", hora, { hora = it }, Modifier.weight(1f), testTag = "mod_hora")
            }
            CampoTexto(vuelo, { vuelo = it }, "Nuevo N° de vuelo", icono = Icons.Default.Flight, testTag = "mod_vuelo")
            CampoTexto(motivo, { motivo = it }, "Motivo (opcional)", icono = Icons.Default.Info, ime = ImeAction.Done, testTag = "mod_motivo")
            ErrorBanner(error)
            Spacer(Modifier.height(6.dp))
            PrimaryButton("Enviar al administrador", loading = procesando, modifier = Modifier.testTag("btn_enviar_modificacion"), onClick = {
                if (destino == null && fecha.isBlank() && hora.isBlank() && vuelo.isBlank()) {
                    error = "Indica al menos un cambio (destino, fecha, hora o vuelo)."
                    return@PrimaryButton
                }
                error = null
                vm.solicitarModificacion(
                    viaje.id,
                    SolicitarModificacionRequest(
                        nuevoDestinoDireccion = destino?.nombre, nuevoDestinoLat = destino?.latitud, nuevoDestinoLng = destino?.longitud,
                        nuevaFechaViaje = fecha.ifBlank { null }, nuevaHoraPartida = hora.ifBlank { null },
                        nuevoNumeroVuelo = vuelo.trim().ifBlank { null }, motivo = motivo.trim().ifBlank { null }
                    ),
                    onOk = onDismiss
                )
            })
        }
    }
}
