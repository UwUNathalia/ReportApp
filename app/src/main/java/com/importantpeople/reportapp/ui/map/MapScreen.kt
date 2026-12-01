package com.importantpeople.reportapp.ui.map

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.importantpeople.reportapp.R
import com.importantpeople.reportapp.util.LocationHelper
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

/**
 * Pantalla 1 del flujo de reporte: mapa con los reportes de la ciudad en tiempo real.
 * El pin del centro indica dónde se va a crear el nuevo reporte.
 */
@Composable
fun MapScreen(
    onNewReport: (latitude: Double, longitude: Double) -> Unit,
    onReportClick: (reportId: String) -> Unit,
    viewModel: MapViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val mapView = rememberMapViewWithLifecycle(
        initialLat = viewModel.lastLatitude,
        initialLng = viewModel.lastLongitude,
        initialZoom = viewModel.lastZoom,
        onDispose = { map ->
            // Se guarda la posición para volver al mismo lugar
            viewModel.saveCamera(map.mapCenter.latitude, map.mapCenter.longitude, map.zoomLevelDouble)
        }
    )

    var hasPermission by remember { mutableStateOf(LocationHelper.hasPermission(context)) }

    // Centra el mapa en la ubicación GPS del usuario
    val centerOnUser: () -> Unit = {
        scope.launch {
            val location = LocationHelper.currentLocation(context)
            if (location == null) {
                Toast.makeText(context, R.string.location_unavailable, Toast.LENGTH_SHORT).show()
            } else {
                viewModel.hasCenteredOnUser = true
                mapView.controller.animateTo(
                    GeoPoint(location.latitude, location.longitude),
                    MapDefaults.USER_ZOOM,
                    600L
                )
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result.values.any { it }
        if (hasPermission) {
            centerOnUser()
        } else {
            Toast.makeText(context, R.string.location_denied, Toast.LENGTH_LONG).show()
        }
    }

    // Punto azul con la ubicación del usuario
    LaunchedEffect(hasPermission) {
        if (hasPermission) mapView.enableMyLocationOverlay()
    }

    // La primera vez: pedir permiso o centrar en el usuario
    LaunchedEffect(Unit) {
        if (hasPermission) {
            if (!viewModel.hasCenteredOnUser) centerOnUser()
        } else if (!viewModel.askedForPermission) {
            viewModel.askedForPermission = true
            permissionLauncher.launch(LocationHelper.PERMISSIONS)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { map -> map.showReportMarkers(reports) { report -> onReportClick(report.id) } }
        )

        CenterPin(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-38).dp)
        )

        SmallFloatingActionButton(
            onClick = {
                if (hasPermission) centerOnUser() else permissionLauncher.launch(LocationHelper.PERMISSIONS)
            },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 88.dp)
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = stringResource(R.string.map_my_location))
        }

        // Pantalla 2 del flujo: opciones para agregar el reporte en el centro del mapa
        ExtendedFloatingActionButton(
            onClick = {
                val center = mapView.mapCenter
                onNewReport(center.latitude, center.longitude)
            },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text(stringResource(R.string.map_new_report)) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        )

        Text(
            text = stringResource(R.string.map_osm_credit),
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
        )
    }
}
