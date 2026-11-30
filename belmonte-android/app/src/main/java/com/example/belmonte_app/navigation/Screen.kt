package com.example.belmonte_app.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Registro : Screen("registro")

    data object SolicitanteHome : Screen("solicitante_home")
    data object SolicitanteSolicitar : Screen("solicitante_solicitar")
    data object SolicitanteViajes : Screen("solicitante_viajes")

    data object ConductorCarreras : Screen("conductor_carreras")

    data object AdminHome : Screen("admin_home")
    data object AdminSolicitudes : Screen("admin_solicitudes")
    data object AdminModificaciones : Screen("admin_modificaciones")
    data object AdminFlota : Screen("admin_flota")
}
