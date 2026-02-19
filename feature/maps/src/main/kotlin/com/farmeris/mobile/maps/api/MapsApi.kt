package com.farmeris.mobile.maps.api

import com.farmeris.mobile.maps.data.remote.MapLocationPointDto
import com.farmeris.mobile.maps.data.remote.MapRegionItemDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MapsApi {
    @GET("locations")
    suspend fun listLocations(@Query("query") query: String? = null): List<MapLocationPointDto>

    @GET("map/data/regions")
    suspend fun listRegions(@Query("query") query: String? = null): List<MapRegionItemDto>
}
