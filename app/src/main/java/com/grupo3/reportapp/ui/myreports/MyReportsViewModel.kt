package com.grupo3.reportapp.ui.myreports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo3.reportapp.data.model.Report
import com.grupo3.reportapp.data.repository.AuthRepository
import com.grupo3.reportapp.data.repository.ReportRepository
import com.grupo3.reportapp.di.ServiceLocator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyReportsViewModel(
    authRepository: AuthRepository = ServiceLocator.authRepository,
    reportRepository: ReportRepository = ServiceLocator.reportRepository
) : ViewModel() {

    /** Reportes del usuario; null mientras se cargan. */
    val reports: StateFlow<List<Report>?> = reportRepository
        .observeUserReports(authRepository.currentUserId().orEmpty())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
