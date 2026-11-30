package com.example.belmonte_app.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.belmonte_app.MainActivity
import com.example.belmonte_app.R

/** Canal, permiso en runtime y despacho de notificaciones locales del sistema. */
object NotificationHelper {
    const val CANAL_ID = "belmonte_traslados"

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_ID, "Traslados Belmonte", NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Avisos de asignación, inicio y cambios de tus traslados" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun tienePermiso(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /** @return true si la notificación fue publicada (requiere permiso concedido). */
    @SuppressLint("MissingPermission")
    fun mostrar(context: Context, id: Int, titulo: String, mensaje: String): Boolean {
        if (!tienePermiso(context)) return false
        val abrirApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_stat_notificacion)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(abrirApp)
            .build()
        NotificationManagerCompat.from(context).notify(id, notificacion)
        return true
    }
}
