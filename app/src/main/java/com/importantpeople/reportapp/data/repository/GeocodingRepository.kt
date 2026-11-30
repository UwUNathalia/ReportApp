package com.importantpeople.reportapp.data.repository

import com.importantpeople.reportapp.data.remote.NominatimApi
import com.importantpeople.reportapp.data.remote.RetrofitClient
import java.util.Locale

/** Obtiene la dirección de un punto GPS consumiendo el servicio REST de Nominatim. */
class GeocodingRepository(
    private val api: NominatimApi = RetrofitClient.nominatimApi
) {

    /** Devuelve algo como "Calle 72 10-34, Chapinero, Bogotá", o null si falla. */
    suspend fun getAddress(latitude: Double, longitude: Double): String? = runCatching {
        val response = api.reverse(
            latitude = latitude,
            longitude = longitude,
            language = Locale.getDefault().language
        )
        val address = response.address
        val street = listOfNotNull(address?.road, address?.houseNumber).joinToString(" ")
        val parts = listOf(street, address?.suburb.orEmpty(), address?.city.orEmpty())
            .filter { it.isNotBlank() }
        parts.joinToString(", ").ifBlank {
            response.displayName?.split(",")?.take(3)?.joinToString(",")?.trim().orEmpty()
        }.ifBlank { null }
    }.getOrNull()
}
