package com.importantpeople.reportapp.di

import com.importantpeople.reportapp.data.repository.AuthRepository
import com.importantpeople.reportapp.data.repository.FirebaseAuthRepository
import com.importantpeople.reportapp.data.repository.FirebaseReportRepository
import com.importantpeople.reportapp.data.repository.FirebaseUserRepository
import com.importantpeople.reportapp.data.repository.GeocodingRepository
import com.importantpeople.reportapp.data.repository.ReportRepository
import com.importantpeople.reportapp.data.repository.UserRepository

/**
 * Punto único donde se crean los repositorios (inyección de dependencias manual).
 * Gracias a MVVM, pasar de datos de ejemplo a Firebase solo cambia este archivo.
 * Los repositorios Fake* se siguen usando en las pruebas unitarias.
 */
object ServiceLocator {
    val authRepository: AuthRepository by lazy { FirebaseAuthRepository() }
    val reportRepository: ReportRepository by lazy { FirebaseReportRepository() }
    val userRepository: UserRepository by lazy { FirebaseUserRepository() }
    val geocodingRepository: GeocodingRepository by lazy { GeocodingRepository() }
}
