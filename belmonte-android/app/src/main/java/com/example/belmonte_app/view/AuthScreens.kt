package com.example.belmonte_app.view

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.belmonte_app.R
import com.example.belmonte_app.ui.components.CampoFecha
import com.example.belmonte_app.ui.components.CampoTexto
import com.example.belmonte_app.ui.components.ErrorBanner
import com.example.belmonte_app.ui.components.PrimaryButton
import com.example.belmonte_app.ui.theme.BelmonteNavy
import com.example.belmonte_app.ui.theme.BelmonteRoyal
import com.example.belmonte_app.viewmodel.AuthViewModel

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BelmonteNavy, BelmonteRoyal))).testTag("splash"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(112.dp)) {
                Image(painterResource(R.drawable.logo_belmonte), "Logo Belmonte", Modifier.padding(16.dp))
            }
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun HeroBelmonte(alto: Int, modifier: Modifier = Modifier, contenido: @Composable () -> Unit = {}) {
    Box(
        modifier = modifier.fillMaxWidth().height(alto.dp)
            .background(
                Brush.verticalGradient(listOf(BelmonteNavy, BelmonteRoyal)),
                RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
            ),
        contentAlignment = Alignment.Center
    ) { contenido() }
}

@Composable
fun LoginScreen(
    vm: AuthViewModel,
    esModoOscuro: Boolean,
    onToggleDark: (Boolean) -> Unit,
    onCrearCuenta: () -> Unit
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()) {
            HeroBelmonte(alto = 250) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.statusBarsPadding()) {
                    Surface(shape = CircleShape, color = Color.White, shadowElevation = 6.dp, modifier = Modifier.size(104.dp)) {
                        Image(painterResource(R.drawable.logo_belmonte), "Logo Belmonte", Modifier.padding(14.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Belmonte", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Traslados corporativos", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
            }
            Column(Modifier.padding(horizontal = 24.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bienvenido", style = MaterialTheme.typography.headlineSmall)
                Text("Ingresa con tu cuenta para continuar", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                CampoTexto(
                    valor = correo, onChange = { correo = it; vm.limpiarError() }, label = "Correo electrónico",
                    icono = Icons.Default.Email, error = ui.errores["correo"], teclado = KeyboardType.Email, testTag = "campo_correo"
                )
                CampoTexto(
                    valor = contrasena, onChange = { contrasena = it; vm.limpiarError() }, label = "Contraseña",
                    icono = Icons.Default.Lock, error = ui.errores["contrasena"], esPassword = true,
                    teclado = KeyboardType.Password, ime = ImeAction.Done, testTag = "campo_contrasena",
                    onDone = { vm.login(correo, contrasena) }
                )
                ErrorBanner(ui.error)
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Ingresar", onClick = { vm.login(correo, contrasena) }, loading = ui.cargando, modifier = Modifier.testTag("btn_login"))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("¿No tienes cuenta?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = onCrearCuenta, modifier = Modifier.testTag("btn_crear_cuenta")) { Text("Crear cuenta") }
                }
            }
        }
        IconButton(
            onClick = { onToggleDark(!esModoOscuro) },
            modifier = Modifier.align(Alignment.TopEnd).statusBarsPadding().testTag("btn_tema")
        ) {
            Icon(if (esModoOscuro) Icons.Default.LightMode else Icons.Default.DarkMode, "Alternar modo oscuro/claro", tint = Color.White)
        }
    }
}

@Composable
fun RegistroScreen(vm: AuthViewModel, onVolver: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()) {
            HeroBelmonte(alto = 150) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.statusBarsPadding()) {
                    Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Solicita tus traslados en minutos", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                }
            }
            Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CampoTexto(nombre, { nombre = it; vm.limpiarError() }, "Nombre", icono = Icons.Default.Person, error = ui.errores["nombre"], testTag = "campo_nombre")
                CampoTexto(apellido, { apellido = it; vm.limpiarError() }, "Apellido", icono = Icons.Default.Person, error = ui.errores["apellido"], testTag = "campo_apellido")
                CampoTexto(correo, { correo = it; vm.limpiarError() }, "Correo electrónico", icono = Icons.Default.Email, error = ui.errores["correo"], teclado = KeyboardType.Email, testTag = "campo_correo")
                CampoTexto(telefono, { telefono = it }, "Teléfono (opcional)", icono = Icons.Default.Phone, teclado = KeyboardType.Phone, testTag = "campo_telefono")
                CampoFecha(
                    label = "Fecha de nacimiento (opcional)", valorIso = fechaNacimiento, onChange = { fechaNacimiento = it },
                    permitirPasado = true, permitirFuturo = false, testTag = "campo_fecha_nacimiento"
                )
                CampoTexto(contrasena, { contrasena = it; vm.limpiarError() }, "Contraseña", icono = Icons.Default.Lock, error = ui.errores["contrasena"], esPassword = true, teclado = KeyboardType.Password, testTag = "campo_contrasena")
                CampoTexto(
                    confirmacion, { confirmacion = it; vm.limpiarError() }, "Confirmar contraseña", icono = Icons.Default.Lock,
                    error = ui.errores["confirmacion"], esPassword = true, teclado = KeyboardType.Password, ime = ImeAction.Done, testTag = "campo_confirmacion"
                )
                ErrorBanner(ui.error)
                Spacer(Modifier.height(8.dp))
                PrimaryButton(
                    "Crear cuenta",
                    onClick = { vm.registrar(nombre, apellido, correo, telefono, fechaNacimiento, contrasena, confirmacion) },
                    loading = ui.cargando, modifier = Modifier.testTag("btn_registrar")
                )
                TextButton(onClick = onVolver, modifier = Modifier.fillMaxWidth().testTag("btn_volver_login")) {
                    Text("Volver al inicio de sesión")
                }
            }
        }
        IconButton(
            onClick = onVolver,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().testTag("btn_atras")
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White) }
    }
}
