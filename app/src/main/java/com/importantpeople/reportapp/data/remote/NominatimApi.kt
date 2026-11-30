package com.importantpeople.reportapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Servicio REST público de OpenStreetMap (Nominatim) que convierte
 * coordenadas GPS en una dirección legible (geocodificación inversa).
 */
interface NominatimApi {

    @GET("reverse")
    suspend fun reverse(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("accept-language") language: String = "es",
        @Query("zoom") zoom: Int = 18
    ): NominatimResponse
}

data class NominatimResponse(
    @SerializedName("display_name") val displayName: String?,
    @SerializedName("address") val address: NominatimAddress?
)

data class NominatimAddress(
    @SerializedName("road") val road: String?,
    @SerializedName("house_number") val houseNumber: String?,
    @SerializedName("suburb") val suburb: String?,
    @SerializedName("city") val city: String?
)
