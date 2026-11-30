package com.example.belmonte_app.viewmodel

import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.remote.ViajeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ConductorViewModel(private val repo: BelmonteRepository) : BaseViewModel() {

    private val _viajes = MutableStateFlow(ListaUi<ViajeDto>())
    val viajes: StateFlow<ListaUi<ViajeDto>> = _viajes.asStateFlow()

    /** true = solo viajes de hoy ("Hoy"), false = todos los asignados ("Todos"). */
    private val _soloHoy = MutableStateFlow(true)
    val soloHoy: StateFlow<Boolean> = _soloHoy.asStateFlow()

    fun refresh() = _viajes.cargar { repo.viajesConductor(_soloHoy.value) }

    fun setSoloHoy(valor: Boolean) {
        if (_soloHoy.value == valor) return
        _soloHoy.value = valor
        refresh()
    }

    fun iniciar(viaje: ViajeDto) = accion<ViajeDto>(onOk = {
        mensaje("Viaje ${it.codigo} iniciado. ¡Buen viaje!")
        refresh()
    }) { repo.iniciarViaje(viaje.id) }

    fun finalizar(viaje: ViajeDto) = accion<ViajeDto>(onOk = {
        mensaje("Viaje ${it.codigo} finalizado con éxito")
        refresh()
    }) { repo.finalizarViaje(viaje.id) }

    fun avisar(texto: String, esError: Boolean = false) = mensaje(texto, esError)

    override fun reset() {
        _viajes.value = ListaUi()
        _soloHoy.value = true
    }
}
