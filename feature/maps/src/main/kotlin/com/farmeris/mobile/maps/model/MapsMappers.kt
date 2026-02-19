package com.farmeris.mobile.maps.model

import com.farmeris.mobile.maps.data.remote.MapLocationPointDto
import com.farmeris.mobile.maps.data.remote.MapRegionItemDto

private const val DEFAULT_CENTER_LATITUDE = 48.7
private const val DEFAULT_CENTER_LONGITUDE = 19.5

fun MapLocationPointDto.toMapLocationPoint(): MapLocationPoint {
    return MapLocationPoint(
        userId = userId,
        latitude = latitude,
        longitude = longitude,
    )
}

fun MapRegionItemDto.toMapRegionItem(): MapRegionItem {
    return MapRegionItem(
        stateProvince = stateProvince,
        count = count,
        centroidLatitude = centroid?.latitude ?: DEFAULT_CENTER_LATITUDE,
        centroidLongitude = centroid?.longitude ?: DEFAULT_CENTER_LONGITUDE,
        geoBoundary = geoBoundary,
    )
}
