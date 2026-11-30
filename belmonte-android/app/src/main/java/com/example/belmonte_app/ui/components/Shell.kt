package com.example.belmonte_app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.R
import com.example.belmonte_app.data.remote.NotificacionDto
import com.example.belmonte_app.ui.theme.LocalExtraColors
import com.example.belmonte_app.util.Formato
import com.example.belmonte_app.viewmodel.NotificacionesViewModel
import com.example.belmonte_app.viewmodel.UiMensaje
import kotlinx.coroutines.flow.Flow
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip

/** Acciones y estado compartidos por todas las pantallas autenticadas. */
class ShellActions(
    val esModoOscuro: Boolean,
    val onToggleDark: (Boolean) -> Unit,
    val onLogout: () -> Unit,
    val onHome: () -> Unit,
    val notifVm: NotificacionesViewModel,
    val nombreUsuario: String
)

data class BottomItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
    val badge: Int = 0,
    val testTag: String = label
)

/** Muestra en un Snackbar los mensajes (éxito/error) emitidos por un ViewModel. */
@Composable
fun RecolectarMensajes(mensajes: Flow<UiMensaje>, snackbarHostState: SnackbarHostState) {
    LaunchedEffect(mensajes) {
        mensajes.collect { m ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = (if (m.esError) "⚠ " else "✓ ") + m.texto,
                duration = SnackbarDuration.Short
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BelmonteScaffold(
    titulo: String,
    shell: ShellActions,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomItems: List<BottomItem> = emptyList(),
    content: @Composable (PaddingValues) -> Unit
) {
    val noLeidas by shell.notifVm.noLeidas.collectAsStateWithLifecycle()
    val notificaciones by shell.notifVm.notificaciones.collectAsStateWithLifecycle()
    var mostrarBandeja by remember { mutableStateOf(false) }
    var confirmarSalir by remember { mutableStateOf(false) }
    val extra = LocalExtraColors.current

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(R.drawable.logo_topbar),
                            contentDescription = "Belmonte - ir al inicio",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(26.dp).clickable { shell.onHome() }.testTag("logo_home")
                        )
                        Text(titulo, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { shell.onToggleDark(!shell.esModoOscuro) }, modifier = Modifier.testTag("btn_tema")) {
                        Icon(
                            if (shell.esModoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Alternar modo oscuro/claro", tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarBandeja = true }, modifier = Modifier.testTag("btn_notificaciones")) {
                        BadgedBox(badge = {
                            if (noLeidas > 0) Badge(modifier = Modifier.testTag("badge_notificaciones")) {
                                Text(if (noLeidas > 99) "99+" else noLeidas.toString())
                            }
                        }) {
                            Icon(
                                if (noLeidas > 0) Icons.Default.Notifications else Icons.Default.NotificationsNone,
                                contentDescription = "Notificaciones", tint = Color.White
                            )
                        }
                    }
                    IconButton(onClick = { confirmarSalir = true }, modifier = Modifier.testTag("btn_salir")) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = extra.topBar)
            )
        },
        bottomBar = {
            if (bottomItems.isNotEmpty()) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = item.selected,
                            onClick = item.onClick,
                            icon = {
                                if (item.badge > 0) {
                                    BadgedBox(badge = { Badge { Text(item.badge.toString()) } }) { Icon(item.icon, item.label) }
                                } else Icon(item.icon, item.label)
                            },
                            label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("nav_${item.testTag}")
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        content = content
    )

    if (mostrarBandeja) {
        NotificacionesSheet(
            notificaciones = notificaciones,
            onDismiss = { mostrarBandeja = false },
            onLeida = shell.notifVm::marcarLeida,
            onLeerTodas = shell.notifVm::marcarTodasLeidas
        )
    }
    if (confirmarSalir) {
        ConfirmDialog(
            titulo = "Cerrar sesión",
            mensaje = "¿Seguro que deseas salir de tu cuenta, ${shell.nombreUsuario}?",
            textoConfirmar = "Salir",
            onConfirm = { confirmarSalir = false; shell.onLogout() },
            onDismiss = { confirmarSalir = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificacionesSheet(
    notificaciones: List<NotificacionDto>,
    onDismiss: () -> Unit,
    onLeida: (Long) -> Unit,
    onLeerTodas: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
        modifier = Modifier.testTag("bandeja_notificaciones")
    ) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notificaciones", style = MaterialTheme.typography.titleLarge)
                if (notificaciones.any { !it.leida }) {
                    TextButton(onClick = onLeerTodas, modifier = Modifier.testTag("btn_leer_todas")) {
                        Icon(Icons.Default.DoneAll, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Marcar todas")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (notificaciones.isEmpty()) {
                EmptyState(Icons.Default.NotificationsNone, "Sin notificaciones", "Aquí verás los avisos de tus traslados.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notificaciones, key = { it.id }) { n -> NotificacionItem(n, onClick = { onLeida(n.id) }) }
                }
            }
        }
    }
}

@Composable
private fun NotificacionItem(n: NotificacionDto, onClick: () -> Unit) {
    val fondo by animateColorAsState(
        if (n.leida) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.primaryContainer,
        label = "notif-fondo"
    )
    Surface(
        onClick = onClick, color = fondo, shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("notif_${n.id}")
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier.padding(top = 6.dp).size(10.dp).clip(CircleShape)
                    .background(if (n.leida) Color.Transparent else MaterialTheme.colorScheme.secondary)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(n.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = if (n.leida) FontWeight.Medium else FontWeight.Bold)
                Text(n.mensaje, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Formato.tiempoRelativo(n.creadaEn), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}
