package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.remote.ApiResult
import com.example.belmonte_app.data.remote.NotificacionDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Bandeja compartida: sondea el backend, expone no leídas y emite las notificaciones nuevas. */
class NotificacionesViewModel(
    private val repo: BelmonteRepository,
    private val intervaloMs: Long = 15_000L
) : ViewModel() {

    private val _items = MutableStateFlow<List<NotificacionDto>>(emptyList())
    val notificaciones: StateFlow<List<NotificacionDto>> = _items.asStateFlow()

    val noLeidas: StateFlow<Int> = _items.map { lista -> lista.count { !it.leida } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _nuevas = MutableSharedFlow<NotificacionDto>(extraBufferCapacity = 32)
    val nuevas: SharedFlow<NotificacionDto> = _nuevas.asSharedFlow()

    private var job: Job? = null
    private val vistos = mutableSetOf<Long>()
    private var primeraCarga = true

    fun iniciarPolling() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            while (isActive) {
                cargar()
                delay(intervaloMs)
            }
        }
    }

    fun detener() {
        job?.cancel()
        job = null
        vistos.clear()
        primeraCarga = true
        _items.value = emptyList()
    }

    fun refresh() {
        viewModelScope.launch { cargar() }
    }

    suspend fun cargar() {
        val r = repo.bandeja()
        if (r is ApiResult.Ok) procesar(r.data.notificaciones)
    }

    internal fun procesar(lista: List<NotificacionDto>) {
        if (!primeraCarga) {
            lista.filter { !it.leida && it.id !in vistos }.forEach { _nuevas.tryEmit(it) }
        }
        vistos.addAll(lista.map { it.id })
        primeraCarga = false
        _items.value = lista
    }

    fun marcarLeida(id: Long) {
        _items.value = _items.value.map { if (it.id == id) it.copy(leida = true) else it }
        viewModelScope.launch { repo.marcarLeida(id) }
    }

    fun marcarTodasLeidas() {
        _items.value = _items.value.map { it.copy(leida = true) }
        viewModelScope.launch { repo.marcarTodasLeidas() }
    }
}
