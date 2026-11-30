package com.example.belmonte_app.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.belmonte_app.data.AppDatabase
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.PreferenciasLocalStore
import com.example.belmonte_app.model.RolUsuario
import com.example.belmonte_app.ui.theme.Belmonte_appTheme
import com.example.belmonte_app.view.*
import com.example.belmonte_app.viewmodel.LoginUiState
import com.example.belmonte_app.viewmodel.LoginViewModel

fun abrirMapa(context: Context, destino: String) {
    val encodedDestino = Uri.encode(destino)
    val gmmIntentUri = Uri.parse("geo:0,0?q=$encodedDestino")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
    mapIntent.setPackage("com.google.android.apps.maps")

    try {
        if (mapIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapIntent)
        } else {
            val genericMapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            context.startActivity(genericMapIntent)
        }
    } catch (_: Exception) {
        val genericMapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        context.startActivity(genericMapIntent)
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Login.route
) {
    val context = LocalContext.current.applicationContext

    val database = remember { AppDatabase.getDatabase(context) }
    val store = remember { PreferenciasLocalStore(context) }
    val repository = remember {
        BelmonteRepository(
            database.usuarioDao(),
            database.viajeDao(),
            database.notificacionDao(),
            store
        )
    }

    val loginViewModel = remember { LoginViewModel(repository) }
    val esModoOscuro by loginViewModel.esModoOscuro.collectAsState()
    val uiState by loginViewModel.uiState.collectAsState()

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val onLogout: () -> Unit = {
        loginViewModel.cerrarSesion()
        navController.navigate(Screen.Login.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    val onHome: () -> Unit = {
        val usuario = uiState as? LoginUiState.Success
        val currentUsuario = loginViewModel.usuarioActual.value
        val rol = usuario?.usuario?.rol ?: currentUsuario?.rol
        
        when (rol) {
            RolUsuario.ADMINISTRADOR -> {
                navController.navigate(Screen.AdministradorMenu.route) {
                    popUpTo(Screen.AdministradorMenu.route) { inclusive = true }
                }
            }
            RolUsuario.CONDUCTOR -> {
                navController.navigate(Screen.ConductorListaCarreras.route) {
                    popUpTo(Screen.ConductorListaCarreras.route) { inclusive = true }
                }
            }
            RolUsuario.USUARIO -> {
                navController.navigate(Screen.UsuarioMenu.route) {
                    popUpTo(Screen.UsuarioMenu.route) { inclusive = true }
                }
            }
            else -> {}
        }
    }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is LoginUiState.Success -> {
                val usuario = state.usuario
                loginViewModel.resetState()
                when (usuario.rol) {
                    RolUsuario.ADMINISTRADOR -> {
                        navController.navigate(Screen.AdministradorMenu.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                    RolUsuario.CONDUCTOR -> {
                        navController.navigate(Screen.ConductorListaCarreras.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                    RolUsuario.USUARIO -> {
                        navController.navigate(Screen.UsuarioMenu.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
            }
            is LoginUiState.RegistroExitoso -> {
                loginViewModel.resetState()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
            is LoginUiState.Error -> {
                errorMessage = state.mensaje
            }
            else -> {}
        }
    }

    Belmonte_appTheme(darkTheme = esModoOscuro) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            // --- PANTALLA LOGIN ---
            composable(Screen.Login.route) {
                compartido_login(
                    onLoginClick = { usuario, contrasena ->
                        loginViewModel.login(usuario, contrasena)
                    },
                    onCrearCuentaClick = {
                        loginViewModel.resetState()
                        navController.navigate(Screen.UsuarioRegistro.route)
                    },
                    esModoOscuro = esModoOscuro,
                    onModoOscuroToggle = { nuevoEstado ->
                        loginViewModel.toggleModoOscuro(nuevoEstado)
                    },
                    errorMessage = errorMessage,
                    onClearError = {
                        errorMessage = null
                        loginViewModel.resetState()
                    }
                )
            }

            // --- REGISTRO DE USUARIO ---
            composable(Screen.UsuarioRegistro.route) {
                usuario_registro(
                    onConfirmarClick = { correo, nombre, apellido, fechaNacimiento, contrasena ->
                        loginViewModel.registrarUsuario(correo, nombre, apellido, fechaNacimiento, contrasena)
                    },
                    onVolverClick = {
                        loginViewModel.resetState()
                        navController.popBackStack()
                    },
                    errorMessage = errorMessage,
                    onClearError = {
                        errorMessage = null
                        loginViewModel.resetState()
                    }
                )
            }

            // --- FLUJO USUARIO ---
            composable(Screen.UsuarioMenu.route) {
                usuario_menuprincipal(
                    onSolicitarViajeClick = {
                        navController.navigate(Screen.UsuarioFormularioViaje.route)
                    },
                    onVerMisViajesClick = {
                        navController.navigate(Screen.UsuarioListaViajes.route)
                    },
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            composable(Screen.UsuarioFormularioViaje.route) {
                usuario_formularioviaje(
                    onEnviarSolicitud = {
                        navController.navigate(Screen.UsuarioListaViajes.route)
                    },
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            composable(Screen.UsuarioListaViajes.route) {
                usuario_listaviajes(
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            // --- FLUJO CONDUCTOR ---
            composable(Screen.ConductorListaCarreras.route) {
                conductor_listacarreras(
                    onVerRutaClick = { destino ->
                        abrirMapa(context, destino)
                    },
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            // --- FLUJO ADMINISTRADOR ---
            composable(Screen.AdministradorMenu.route) {
                administrador_menuprincipal(
                    onSolicitudesClick = { navController.navigate(Screen.AdministradorSolicitudes.route) },
                    onModificacionesClick = { navController.navigate(Screen.AdministradorModificaciones.route) },
                    onEstadoViajesClick = { navController.navigate(Screen.AdministradorEstadoViajes.route) },
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            composable(Screen.AdministradorSolicitudes.route) {
                administrador_solicitudes(
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            composable(Screen.AdministradorModificaciones.route) {
                administrador_modificaciones(
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }

            composable(Screen.AdministradorEstadoViajes.route) {
                administrador_estadoviajes(
                    esModoOscuro = esModoOscuro,
                    onDarkModeToggle = { loginViewModel.toggleModoOscuro(it) },
                    onSalirClick = onLogout,
                    viewModel = loginViewModel,
                    onHomeClick = onHome
                )
            }
        }
    }
}
