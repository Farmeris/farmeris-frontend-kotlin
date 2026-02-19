package com.farmeris.mobile.maps.data

import com.farmeris.mobile.maps.model.MapContent

interface MapsGateway {
    suspend fun loadMapData(query: String?): Result<MapContent>
}
