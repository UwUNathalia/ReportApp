package com.importantpeople.reportapp.ui.report

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.importantpeople.reportapp.R
import com.importantpeople.reportapp.data.model.Report
import com.importantpeople.reportapp.data.model.ReportCategory
import com.importantpeople.reportapp.data.model.Rewards
import com.importantpeople.reportapp.data.repository.AuthRepository
import com.importantpeople.reportapp.data.repository.GeocodingRepository
import com.importantpeople.reportapp.data.repository.ReportRepository
import com.importantpeople.reportapp.di.ServiceLocator
import com.importantpeople.reportapp.util.ErrorMessages
import com.importantpeople.reportapp.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado del formulario de reporte. */
data class CreateReportUiState(
    val category: ReportCategory? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String? = null,
    val photo: Bitmap? = null,
    val comment: String = "",
    @StringRes val photoError: Int? = null,
    @StringRes val commentError: Int? = null,
    val isSending: Boolean = false,
    @StringRes val errorMessage: Int? = null,
    /** Puntos ganados; cuando no es null el reporte ya se envió. */
    val sentPoints: Int? = null
)

class CreateReportViewModel(
    private val reportRepository: ReportRepository = ServiceLocator.reportRepository,
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
    private val geocodingRepository: GeocodingRepository = ServiceLocator.geocodingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    private var initialized = false

    /** Recibe los datos de las pantallas anteriores (solo la primera vez). */
    fun init(category: ReportCategory, latitude: Double, longitude: Double) {
        if (initialized) return
        initialized = true
        _uiState.update { it.copy(category = category, latitude = latitude, longitude = longitude) }
        loadAddress(latitude, longitude)
    }

    /** Consumo del servicio REST: dirección a partir de las coordenadas. */
    private fun loadAddress(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val address = geocodingRepository.getAddress(latitude, longitude)
            _uiState.update { it.copy(address = address) }
        }
    }

    fun onCategoryChange(category: ReportCategory) = _uiState.update { it.copy(category = category) }

    fun onCommentChange(value: String) = _uiState.update { it.copy(comment = value, commentError = null) }

    fun onPhotoSelected(bitmap: Bitmap) =
        _uiState.update { it.copy(photo = bitmap, photoError = null) }

    fun submit() {
        val state = _uiState.value
        val photo = state.photo
        val photoError = if (photo == null) R.string.error_photo_required else null
        val commentError = if (state.comment.length > MAX_COMMENT) R.string.error_comment_too_long else null
        if (photo == null || commentError != null) {
            _uiState.update { it.copy(photoError = photoError, commentError = commentError) }
            return
        }

        _uiState.update { it.copy(isSending = true, errorMessage = null) }
        viewModelScope.launch {
            val photoBase64 = withContext(Dispatchers.Default) { ImageUtils.toBase64(photo) }
            val report = Report(
                userId = authRepository.currentUserId().orEmpty(),
                category = state.category ?: ReportCategory.OTHER,
                comment = state.comment.trim(),
                latitude = state.latitude,
                longitude = state.longitude,
                address = state.address.orEmpty(),
                photoBase64 = photoBase64
            )
            val result = reportRepository.addReport(report)
            _uiState.update {
                result.fold(
                    onSuccess = { _ -> it.copy(isSending = false, sentPoints = Rewards.POINTS_PER_REPORT) },
                    onFailure = { e -> it.copy(isSending = false, errorMessage = ErrorMessages.forData(e)) }
                )
            }
        }
    }

    fun onSentHandled() = _uiState.update { it.copy(sentPoints = null) }

    companion object {
        const val MAX_COMMENT = 280
    }
}
