package com.importantpeople.reportapp.ui.map

import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Muestra el punto azul con la ubicación del usuario.
 * osmdroid lo pausa y reanuda solo junto con el MapView.
 */
fun MapView.enableMyLocationOverlay() {
    if (overlays.any { it is MyLocationNewOverlay }) return
    val overlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
    overlay.enableMyLocation()
    overlays.add(overlay)
    invalidate()
}
