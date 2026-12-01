package com.importantpeople.reportapp.ui.report

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.importantpeople.reportapp.R
import com.importantpeople.reportapp.data.model.ReportCategory
import com.importantpeople.reportapp.notifications.NotificationHelper
import com.importantpeople.reportapp.util.Formatters
import com.importantpeople.reportapp.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Formulario 3: crear reporte (foto, tipo, comentario y ubicación). */
@Composable
fun CreateReportScreen(
    category: ReportCategory,
    latitude: Double,
    longitude: Double,
    onSent: () -> Unit,
    viewModel: CreateReportViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.init(category, latitude, longitude) }

    // Foto con la cámara (vista previa, no necesita permisos extra)
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let { viewModel.onPhotoSelected(ImageUtils.scaleDown(it)) }
    }

    // Foto de la galería (selector del sistema, no necesita permisos)
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    runCatching { ImageUtils.loadScaledBitmap(context.contentResolver, uri) }.getOrNull()
                }
                if (bitmap != null) {
                    viewModel.onPhotoSelected(bitmap)
                } else {
                    Toast.makeText(context, R.string.error_photo_load, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Cuando el reporte se envía, se avisa al usuario y se vuelve al mapa
    LaunchedEffect(state.sentPoints) {
        val points = state.sentPoints ?: return@LaunchedEffect
        Toast.makeText(context, context.getString(R.string.form_sent, points), Toast.LENGTH_LONG).show()
        NotificationHelper.showReportSent(context, points)
        viewModel.onSentHandled()
        onSent()
    }

    val photo = remember(state.photo) { state.photo?.asImageBitmap() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        PhotoPicker(
            photo = photo,
            onCamera = { takePicture.launch(null) },
            onGallery = {
                pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            error = state.photoError
        )
        Spacer(Modifier.height(16.dp))

        CategoryDropdown(
            selected = state.category ?: category,
            onSelected = viewModel::onCategoryChange
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.comment,
            onValueChange = viewModel::onCommentChange,
            label = { Text(stringResource(R.string.form_comment)) },
            minLines = 3,
            isError = state.commentError != null,
            supportingText = {
                Text(
                    state.commentError?.let { stringResource(it) }
                        ?: "${state.comment.length}/${CreateReportViewModel.MAX_COMMENT}"
                )
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        LocationCard(
            title = state.address ?: stringResource(R.string.form_gps_auto),
            subtitle = Formatters.coordinates(latitude, longitude)
        )

        state.errorMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(stringResource(message), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = viewModel::submit,
            enabled = !state.isSending,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            if (state.isSending) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.form_send))
            }
        }
    }
}
