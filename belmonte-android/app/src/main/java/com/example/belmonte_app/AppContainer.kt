package com.example.belmonte_app

import android.content.Context
import com.example.belmonte_app.data.BelmonteRepository
import com.example.belmonte_app.data.local.AppDatabase
import com.example.belmonte_app.data.local.PreferenciasLocalStore
import com.example.belmonte_app.data.local.SessionManager
import com.example.belmonte_app.data.remote.ApiClient
import com.example.belmonte_app.viewmodel.BelmonteViewModelFactory

/** Contenedor manual de dependencias (sin framework DI). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database by lazy { AppDatabase.build(appContext) }
    val sessionManager by lazy { SessionManager(database.sesionDao()) }
    private val prefs by lazy { PreferenciasLocalStore(appContext) }
    val api by lazy { ApiClient.create(sessionManager, BuildConfig.BASE_URL, BuildConfig.DEBUG) }
    val repository by lazy { BelmonteRepository(api, sessionManager, prefs) }
    val viewModelFactory by lazy { BelmonteViewModelFactory(repository) }
}
