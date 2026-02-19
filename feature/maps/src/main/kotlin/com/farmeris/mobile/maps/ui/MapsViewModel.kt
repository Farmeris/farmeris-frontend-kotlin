package com.farmeris.mobile.maps.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.maps.data.MapsGateway
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MapsViewModel @Inject constructor(
    private val repository: MapsGateway,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(MapsUiState())
    val uiState: StateFlow<MapsUiState> = mutableUiState.asStateFlow()

    fun onAction(action: MapsUiAction) {
        when (action) {
            MapsUiAction.LoadMapData -> loadMapData(uiState.value.queryInput)
            MapsUiAction.SubmitSearch -> loadMapData(uiState.value.queryInput)
            is MapsUiAction.QueryInputChanged -> {
                mutableUiState.update { it.copy(queryInput = action.value) }
            }
            is MapsUiAction.SelectLocation -> {
                mutableUiState.update {
                    it.copy(
                        selectedLocationUserId = action.userId,
                        selectedRegionStateProvince = null,
                    )
                }
            }
            is MapsUiAction.SelectRegion -> {
                mutableUiState.update {
                    it.copy(
                        selectedRegionStateProvince = action.stateProvince,
                        selectedLocationUserId = null,
                    )
                }
            }
            MapsUiAction.ClearSelections -> {
                mutableUiState.update {
                    it.copy(
                        selectedLocationUserId = null,
                        selectedRegionStateProvince = null,
                    )
                }
            }
        }
    }

    private fun loadMapData(queryRaw: String) {
        val normalizedQuery = queryRaw.trim().takeIf { it.isNotEmpty() }

        viewModelScope.launch {
            mutableUiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    activeQuery = normalizedQuery,
                    selectedLocationUserId = null,
                    selectedRegionStateProvince = null,
                )
            }

            val result = repository.loadMapData(normalizedQuery)
            result.fold(
                onSuccess = { mapContent ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (
                                mapContent.locations.isEmpty() && mapContent.regions.isEmpty()
                            ) {
                                "No map data found"
                            } else {
                                null
                            },
                            locations = mapContent.locations,
                            regions = mapContent.regions,
                            dataVersion = it.dataVersion + 1,
                        )
                    }
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(
                            isLoading = false,
                            locations = emptyList(),
                            regions = emptyList(),
                            errorMessage = error.message ?: "Failed to load map data",
                        )
                    }
                },
            )
        }
    }
}
