package com.grupo3.reportapp

import android.app.Application
import com.grupo3.reportapp.di.ServiceLocator
import com.grupo3.reportapp.notifications.NotificationHelper

class ReportApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)

        // Cuando la alcaldía cambia el estado de un reporte del usuario, se le notifica
        ServiceLocator.onReportStatusChanged = { report ->
            NotificationHelper.showStatusChanged(this, report)
        }
    }
}
