package com.importantpeople.reportapp.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.importantpeople.reportapp.MainActivity
import com.importantpeople.reportapp.R
import com.importantpeople.reportapp.data.model.Report

/** Notificaciones internas de la app: reporte recibido y cambios de estado. */
object NotificationHelper {

    private const val CHANNEL_ID = "reports"
    private const val ID_REPORT_SENT = 1000

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.notif_channel_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun showReportSent(context: Context, points: Int) {
        show(
            context,
            ID_REPORT_SENT,
            context.getString(R.string.notif_sent_title),
            context.getString(R.string.notif_sent_text, points)
        )
    }

    fun showStatusChanged(context: Context, report: Report) {
        show(
            context,
            report.id.hashCode(),
            context.getString(R.string.notif_status_title),
            context.getString(
                R.string.notif_status_text,
                context.getString(report.category.labelRes),
                context.getString(report.status.labelRes)
            )
        )
    }

    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private fun show(context: Context, id: Int, title: String, text: String) {
        if (!hasPermission(context)) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_place)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (e: SecurityException) {
            // El usuario quitó el permiso: no se muestra nada
        }
    }
}
