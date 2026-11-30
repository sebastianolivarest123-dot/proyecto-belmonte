package com.example.belmonte_app.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object UsuarioRegistro : Screen("usuario_registro")
    object UsuarioMenu : Screen("usuario_menu")
    object UsuarioFormularioViaje : Screen("usuario_formulario_viaje")
    object UsuarioListaViajes : Screen("usuario_lista_viajes")
    object ConductorListaCarreras : Screen("conductor_lista_carreras")
    object AdministradorMenu : Screen("administrador_menu")
    object AdministradorSolicitudes : Screen("administrador_solicitudes")
    object AdministradorModificaciones : Screen("administrador_modificaciones")
    object AdministradorEstadoViajes : Screen("administrador_estado_viajes")
}
