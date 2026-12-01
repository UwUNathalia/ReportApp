package com.grupo3.reportapp.di

import com.grupo3.reportapp.data.model.Report
import com.grupo3.reportapp.data.repository.AuthRepository
import com.grupo3.reportapp.data.repository.FirebaseAuthRepository
import com.grupo3.reportapp.data.repository.FirebaseReportRepository
import com.grupo3.reportapp.data.repository.FirebaseUserRepository
import com.grupo3.reportapp.data.repository.GeocodingRepository
import com.grupo3.reportapp.data.repository.ReportRepository
import com.grupo3.reportapp.data.repository.UserRepository

/**
 * Punto único donde se crean los repositorios (inyección de dependencias manual).
 * Gracias a MVVM, pasar de datos de ejemplo a Firebase solo cambia este archivo.
 * Los repositorios Fake* se siguen usando en las pruebas unitarias.
 */
object ServiceLocator {

    /** Se asigna en ReportApplication para mostrar la notificación. */
    var onReportStatusChanged: ((Report) -> Unit)? = null

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }

    val reportRepository: ReportRepository by lazy {
        FirebaseReportRepository(
            currentUserId = { authRepository.currentUserId() },
            onStatusChanged = { report -> onReportStatusChanged?.invoke(report) }
        )
    }

    val userRepository: UserRepository by lazy { FirebaseUserRepository() }

    val geocodingRepository: GeocodingRepository by lazy { GeocodingRepository() }
}
