package com.example.belmonte_app.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.belmonte_app.BelmonteApp
import com.example.belmonte_app.data.remote.RolUsuario
import com.example.belmonte_app.ui.components.ShellActions
import com.example.belmonte_app.ui.theme.Belmonte_appTheme
import com.example.belmonte_app.util.NotificationHelper
import com.example.belmonte_app.view.AdminFlotaScreen
import com.example.belmonte_app.view.AdminHomeScreen
import com.example.belmonte_app.view.AdminModificacionesScreen
import com.example.belmonte_app.view.AdminSolicitudesScreen
import com.example.belmonte_app.view.ConductorScreen
import com.example.belmonte_app.view.LoginScreen
import com.example.belmonte_app.view.MisViajesScreen
import com.example.belmonte_app.view.RegistroScreen
import com.example.belmonte_app.view.SolicitanteHomeScreen
import com.example.belmonte_app.view.SolicitudViajeScreen
import com.example.belmonte_app.view.SplashScreen
import com.example.belmonte_app.viewmodel.AdministradorViewModel
import com.example.belmonte_app.viewmodel.AuthViewModel
import com.example.belmonte_app.viewmodel.ConductorViewModel
import com.example.belmonte_app.viewmodel.NotificacionesViewModel
import com.example.belmonte_app.viewmodel.SolicitanteViewModel

private fun rutaInicialPorRol(rol: RolUsuario): String = when (rol) {
    RolUsuario.SOLICITANTE -> Screen.SolicitanteHome.route
    RolUsuario.CONDUCTOR -> Screen.ConductorCarreras.route
    RolUsuario.ADMINISTRADOR -> Screen.AdminHome.route
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    factory: ViewModelProvider.Factory = (LocalContext.current.applicationContext as BelmonteApp).container.viewModelFactory
) {
    val context = LocalContext.current
    val authVm: AuthViewModel = viewModel(factory = factory)
    val solicitanteVm: SolicitanteViewModel = viewModel(factory = factory)
    val conductorVm: ConductorViewModel = viewModel(factory = factory)
    val adminVm: AdministradorViewModel = viewModel(factory = factory)
    val notifVm: NotificacionesViewModel = viewModel(factory = factory)

    val sesion by authVm.sesion.collectAsStateWithLifecycle()
    val restaurada by authVm.restaurada.collectAsStateWithLifecycle()
    val esModoOscuro by authVm.esModoOscuro.collectAsStateWithLifecycle()

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* el usuario aceptó o rechazó el permiso */ }

    // Gestión reactiva de sesión, polling de notificaciones y permiso runtime POST_NOTIFICATIONS
    LaunchedEffect(restaurada, sesion?.userId, sesion?.rol) {
        if (!restaurada) return@LaunchedEffect
        val actual = sesion
        val rutaActual = navController.currentDestination?.route
        if (actual == null) {
            notifVm.detener()
            solicitanteVm.reset()
            conductorVm.reset()
            adminVm.reset()
            if (rutaActual != Screen.Login.route && rutaActual != Screen.Registro.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            if (!NotificationHelper.tienePermiso(context)) {
                runCatching { permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
            }
            notifVm.iniciarPolling()
            val destinoRol = rutaInicialPorRol(actual.rolUsuario())
            if (rutaActual == null || rutaActual == Screen.Splash.route || rutaActual == Screen.Login.route || rutaActual == Screen.Registro.route) {
                navController.navigate(destinoRol) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    // Despacho de notificaciones locales del sistema cuando llegan avisos nuevos no leídos
    LaunchedEffect(notifVm) {
        notifVm.nuevas.collect { n ->
            NotificationHelper.mostrar(context, n.id.toInt(), n.titulo, n.mensaje)
        }
    }

    val navegarSeccion: (String) -> Unit = remember(navController) {
        { destino ->
            if (navController.currentDestination?.route != destino) {
                navController.navigate(destino) {
                    launchSingleTop = true
                }
            }
        }
    }

    val shell = remember(esModoOscuro, sesion?.nombreCompleto, sesion?.rol) {
        ShellActions(
            esModoOscuro = esModoOscuro,
            onToggleDark = authVm::toggleModoOscuro,
            onLogout = authVm::cerrarSesion,
            onHome = {
                sesion?.rolUsuario()?.let { rol ->
                    val home = rutaInicialPorRol(rol)
                    navController.navigate(home) {
                        popUpTo(home) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            },
            notifVm = notifVm,
            nombreUsuario = sesion?.nombreCompleto ?: "Usuario"
        )
    }

    Belmonte_appTheme(darkTheme = esModoOscuro) {
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 } },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(180)) }
        ) {
            composable(Screen.Splash.route) {
                SplashScreen()
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    vm = authVm,
                    esModoOscuro = esModoOscuro,
                    onToggleDark = authVm::toggleModoOscuro,
                    onCrearCuenta = {
                        authVm.limpiarError()
                        navController.navigate(Screen.Registro.route)
                    }
                )
            }

            composable(Screen.Registro.route) {
                RegistroScreen(
                    vm = authVm,
                    onVolver = {
                        authVm.limpiarError()
                        navController.popBackStack()
                    }
                )
            }

            // ---- Rol Solicitante ----
            composable(Screen.SolicitanteHome.route) {
                SolicitanteHomeScreen(vm = solicitanteVm, shell = shell, onNavigate = navegarSeccion)
            }
            composable(Screen.SolicitanteSolicitar.route) {
                SolicitudViajeScreen(vm = solicitanteVm, shell = shell, onNavigate = navegarSeccion)
            }
            composable(Screen.SolicitanteViajes.route) {
                MisViajesScreen(vm = solicitanteVm, shell = shell, onNavigate = navegarSeccion)
            }

            // ---- Rol Conductor ----
            composable(Screen.ConductorCarreras.route) {
                ConductorScreen(vm = conductorVm, shell = shell)
            }

            // ---- Rol Administrador ----
            composable(Screen.AdminHome.route) {
                AdminHomeScreen(vm = adminVm, shell = shell, onNavigate = navegarSeccion)
            }
            composable(Screen.AdminSolicitudes.route) {
                AdminSolicitudesScreen(vm = adminVm, shell = shell, onNavigate = navegarSeccion)
            }
            composable(Screen.AdminModificaciones.route) {
                AdminModificacionesScreen(vm = adminVm, shell = shell, onNavigate = navegarSeccion)
            }
            composable(Screen.AdminFlota.route) {
                AdminFlotaScreen(vm = adminVm, shell = shell, onNavigate = navegarSeccion)
            }
        }
    }
}
