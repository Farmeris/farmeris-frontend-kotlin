package com.farmeris.mobile.maps.ui

import com.farmeris.mobile.maps.model.MapLocationPoint
import com.farmeris.mobile.maps.model.MapRegionItem

data class MapsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val queryInput: String = "",
    val activeQuery: String? = null,
    val locations: List<MapLocationPoint> = emptyList(),
    val regions: List<MapRegionItem> = emptyList(),
    val selectedLocationUserId: String? = null,
    val selectedRegionStateProvince: String? = null,
    val dataVersion: Int = 0,
)

sealed interface MapsUiAction {
    data object LoadMapData : MapsUiAction
    data class QueryInputChanged(val value: String) : MapsUiAction
    data object SubmitSearch : MapsUiAction
    data class SelectLocation(val userId: String?) : MapsUiAction
    data class SelectRegion(val stateProvince: String?) : MapsUiAction
    data object ClearSelections : MapsUiAction
}
