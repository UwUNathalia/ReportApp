package com.importantpeople.reportapp

import android.app.Application
import com.importantpeople.reportapp.di.ServiceLocator
import com.importantpeople.reportapp.notifications.NotificationHelper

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
