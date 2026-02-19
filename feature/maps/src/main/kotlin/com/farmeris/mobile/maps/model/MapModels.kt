package com.farmeris.mobile.maps.model

data class MapLocationPoint(
    val userId: String,
    val latitude: Double,
    val longitude: Double,
)

data class MapRegionItem(
    val stateProvince: String,
    val count: Int,
    val centroidLatitude: Double,
    val centroidLongitude: Double,
    val geoBoundary: String,
)

data class MapContent(
    val locations: List<MapLocationPoint>,
    val regions: List<MapRegionItem>,
)
