package com.example.belmonte_app.util

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

enum class AppMapa(val etiqueta: String, val paquete: String) {
    GOOGLE_MAPS("Google Maps", "com.google.android.apps.maps"),
    WAZE("Waze", "com.waze")
}

/** Apertura de navegación externa (Google Maps / Waze) usando coordenadas lat/lng. */
object NavigationIntentHelper {

    fun uriNavegacion(app: AppMapa, lat: Double, lng: Double): String = when (app) {
        AppMapa.GOOGLE_MAPS -> "google.navigation:q=$lat,$lng"
        AppMapa.WAZE -> "https://waze.com/ul?ll=$lat,$lng&navigate=yes"
    }

    fun uriGeoGenerica(lat: Double, lng: Double, etiqueta: String): String =
        "geo:$lat,$lng?q=$lat,$lng(${Uri.encode(etiqueta)})"

    fun estaInstalada(context: Context, app: AppMapa): Boolean = try {
        context.packageManager.getPackageInfo(app.paquete, PackageManager.PackageInfoFlags.of(0))
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    fun crearIntent(context: Context, app: AppMapa, lat: Double, lng: Double, etiqueta: String): Intent {
        val intent = if (estaInstalada(context, app)) {
            Intent(Intent.ACTION_VIEW, Uri.parse(uriNavegacion(app, lat, lng))).setPackage(app.paquete)
        } else when (app) {
            // Sin Google Maps: cualquier app de mapas puede resolver un URI geo:
            AppMapa.GOOGLE_MAPS -> Intent(Intent.ACTION_VIEW, Uri.parse(uriGeoGenerica(lat, lng, etiqueta)))
            // Sin Waze: el enlace https abre el navegador / Play Store
            AppMapa.WAZE -> Intent(Intent.ACTION_VIEW, Uri.parse(uriNavegacion(app, lat, lng)))
        }
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return intent
    }

    /** @return true si se pudo lanzar la navegación. */
    fun abrir(context: Context, app: AppMapa, lat: Double, lng: Double, etiqueta: String): Boolean =
        try {
            context.startActivity(crearIntent(context, app, lat, lng, etiqueta))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
}
