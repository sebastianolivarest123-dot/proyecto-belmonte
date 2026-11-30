package com.example.belmonte_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.belmonte_app.data.BelmonteRepository

class BelmonteViewModelFactory(private val repo: BelmonteRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repo)
        modelClass.isAssignableFrom(SolicitanteViewModel::class.java) -> SolicitanteViewModel(repo)
        modelClass.isAssignableFrom(ConductorViewModel::class.java) -> ConductorViewModel(repo)
        modelClass.isAssignableFrom(AdministradorViewModel::class.java) -> AdministradorViewModel(repo)
        modelClass.isAssignableFrom(NotificacionesViewModel::class.java) -> NotificacionesViewModel(repo)
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    } as T
}
