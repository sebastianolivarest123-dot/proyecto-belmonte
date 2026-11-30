package com.example.belmonte_app.view

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Today
import com.example.belmonte_app.navigation.Screen
import com.example.belmonte_app.ui.components.BottomItem

fun solicitanteItems(actual: String, onNavigate: (String) -> Unit, onScan: () -> Unit) = listOf(
    BottomItem("Inicio", Icons.Default.Home, actual == Screen.SolicitanteHome.route, { onNavigate(Screen.SolicitanteHome.route) }, testTag = "inicio"),
    BottomItem("Solicitar", Icons.Default.Add, actual == Screen.SolicitanteSolicitar.route, { onNavigate(Screen.SolicitanteSolicitar.route) }, testTag = "solicitar"),
    BottomItem("Mis viajes", Icons.Default.History, actual == Screen.SolicitanteViajes.route, { onNavigate(Screen.SolicitanteViajes.route) }, testTag = "viajes"),
    BottomItem("Escanear QR", Icons.Default.QrCodeScanner, false, onScan, testTag = "qr")
)

fun conductorItems(soloHoy: Boolean, onHoy: () -> Unit, onTodos: () -> Unit) = listOf(
    BottomItem("Hoy", Icons.Default.Today, soloHoy, onHoy, testTag = "hoy"),
    BottomItem("Todos", Icons.AutoMirrored.Filled.ViewList, !soloHoy, onTodos, testTag = "todos")
)

fun adminItems(actual: String, onNavigate: (String) -> Unit, pendientes: Int, modificaciones: Int) = listOf(
    BottomItem("Inicio", Icons.Default.Home, actual == Screen.AdminHome.route, { onNavigate(Screen.AdminHome.route) }, testTag = "inicio"),
    BottomItem("Solicitudes", Icons.AutoMirrored.Filled.Assignment, actual == Screen.AdminSolicitudes.route, { onNavigate(Screen.AdminSolicitudes.route) }, badge = pendientes, testTag = "solicitudes"),
    BottomItem("Cambios", Icons.Default.EditCalendar, actual == Screen.AdminModificaciones.route, { onNavigate(Screen.AdminModificaciones.route) }, badge = modificaciones, testTag = "cambios"),
    BottomItem("Flota", Icons.Default.Timeline, actual == Screen.AdminFlota.route, { onNavigate(Screen.AdminFlota.route) }, testTag = "flota")
)
