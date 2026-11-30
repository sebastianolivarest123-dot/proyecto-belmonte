package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.remote.ApiResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de una lista cargada desde el backend (skeleton / contenido / error). */
data class ListaUi<T>(
    val cargando: Boolean = false,
    val items: List<T> = emptyList(),
    val error: String? = null,
    val cargado: Boolean = false
)

data class UiMensaje(val texto: String, val esError: Boolean = false)

abstract class BaseViewModel : ViewModel() {

    protected val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    private val _mensajes = MutableSharedFlow<UiMensaje>(extraBufferCapacity = 16)
    val mensajes: SharedFlow<UiMensaje> = _mensajes.asSharedFlow()

    protected fun mensaje(texto: String, esError: Boolean = false) {
        _mensajes.tryEmit(UiMensaje(texto, esError))
    }

    /** Ejecuta una acción de escritura mostrando progreso y reportando errores como mensaje. */
    protected fun <T> accion(onOk: (T) -> Unit = {}, call: suspend () -> ApiResult<T>) {
        viewModelScope.launch {
            _procesando.value = true
            when (val r = call()) {
                is ApiResult.Ok -> onOk(r.data)
                is ApiResult.Fail -> mensaje(r.message, esError = true)
            }
            _procesando.value = false
        }
    }

    /** Carga una lista con estados de skeleton, refresco y error. */
    protected fun <T> MutableStateFlow<ListaUi<T>>.cargar(call: suspend () -> ApiResult<List<T>>) {
        viewModelScope.launch {
            update { it.copy(cargando = true, error = null) }
            when (val r = call()) {
                is ApiResult.Ok -> value = ListaUi(cargando = false, items = r.data, error = null, cargado = true)
                is ApiResult.Fail -> update { it.copy(cargando = false, error = r.message, cargado = true) }
            }
        }
    }

    open fun reset() {}
}
