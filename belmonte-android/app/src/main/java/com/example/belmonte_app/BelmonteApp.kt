package com.example.belmonte_app

import android.app.Application
import com.example.belmonte_app.util.NotificationHelper

class BelmonteApp : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.crearCanal(this)
    }
}
