package com.farmeris.mobile.maps.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MapLocationPointDto(
    @SerialName("user_id")
    val userId: String,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class MapRegionItemDto(
    @SerialName("state_province")
    val stateProvince: String,
    val count: Int,
    val centroid: MapRegionCentroidDto? = null,
    @SerialName("geo_boundary")
    val geoBoundary: String,
)

@Serializable
data class MapRegionCentroidDto(
    val latitude: Double? = null,
    val longitude: Double? = null,
)
