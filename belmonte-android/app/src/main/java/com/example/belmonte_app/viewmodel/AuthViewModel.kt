package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.SesionEntity
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.RegisterRequest
import com.example.belmonte_app.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUi(
    val cargando: Boolean = false,
    val error: String? = null,
    val errores: Map<String, String> = emptyMap()
)

class AuthViewModel(private val repo: BelmonteRepository) : ViewModel() {

    val sesion: StateFlow<SesionEntity?> = repo.session.sesion
    val restaurada: StateFlow<Boolean> = repo.session.restaurada
    val esModoOscuro: StateFlow<Boolean> =
        repo.esModoOscuro.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _ui = MutableStateFlow(AuthUi())
    val ui: StateFlow<AuthUi> = _ui.asStateFlow()

    init {
        viewModelScope.launch { repo.session.restaurar() }
    }

    fun login(correo: String, contrasena: String) {
        val errores = Validaciones.validarLogin(correo, contrasena)
        if (errores.isNotEmpty()) {
            _ui.value = AuthUi(errores = errores)
            return
        }
        viewModelScope.launch {
            _ui.value = AuthUi(cargando = true)
            _ui.value = when (val r = repo.login(correo.trim().lowercase(), contrasena)) {
                is ApiResult.Ok -> AuthUi()
                is ApiResult.Fail -> AuthUi(error = r.message)
            }
        }
    }

    fun registrar(
        nombre: String, apellido: String, correo: String, telefono: String,
        fechaNacimiento: String, contrasena: String, confirmacion: String
    ) {
        val errores = Validaciones.validarRegistro(nombre, apellido, correo, contrasena, confirmacion)
        if (errores.isNotEmpty()) {
            _ui.value = AuthUi(errores = errores)
            return
        }
        viewModelScope.launch {
            _ui.value = AuthUi(cargando = true)
            val request = RegisterRequest(
                nombre = nombre.trim(),
                apellido = apellido.trim(),
                correo = correo.trim().lowercase(),
                telefono = telefono.trim().ifBlank { null },
                fechaNacimiento = fechaNacimiento.ifBlank { null },
                contrasena = contrasena
            )
            _ui.value = when (val r = repo.registrar(request)) {
                is ApiResult.Ok -> AuthUi()
                is ApiResult.Fail -> AuthUi(error = r.message, errores = r.fieldErrors)
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repo.cerrarSesion() }
    }

    fun limpiarError() {
        _ui.update { it.copy(error = null, errores = emptyMap()) }
    }

    fun toggleModoOscuro(oscuro: Boolean) {
        viewModelScope.launch { repo.setModoOscuro(oscuro) }
    }
}
