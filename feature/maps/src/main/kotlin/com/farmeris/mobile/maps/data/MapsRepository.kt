package com.farmeris.mobile.maps.data

import android.util.Log
import com.farmeris.mobile.maps.api.MapsApi
import com.farmeris.mobile.maps.model.MapContent
import com.farmeris.mobile.maps.model.toMapLocationPoint
import com.farmeris.mobile.maps.model.toMapRegionItem
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import retrofit2.HttpException

class MapsRepository @Inject constructor(
    private val api: MapsApi,
) : MapsGateway {
    private companion object {
        const val TAG = "MapsRepository"
    }

    override suspend fun loadMapData(query: String?): Result<MapContent> {
        val normalizedQuery = query
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        return supervisorScope {
            val locationsDeferred = async {
                runCatching { api.listLocations(normalizedQuery) }
            }
            val regionsDeferred = async {
                runCatching { api.listRegions(normalizedQuery) }
                    .recoverCatching { error ->
                        // Some API deployments do not expose /map/data/regions yet.
                        if (error is HttpException && error.code() == 404) {
                            emptyList()
                        } else {
                            throw error
                        }
                    }
            }

            val locationsResult = locationsDeferred.await()
            val regionsResult = regionsDeferred.await()

            locationsResult.exceptionOrNull()?.let { error ->
                Log.w(TAG, "Locations request failed", error)
            }
            regionsResult.exceptionOrNull()?.let { error ->
                Log.w(TAG, "Regions request failed", error)
            }

            val locations = locationsResult
                .getOrDefault(emptyList())
                .map { it.toMapLocationPoint() }

            val regions = regionsResult
                .getOrDefault(emptyList())
                .map { it.toMapRegionItem() }
                .sortedBy { it.stateProvince.lowercase() }

            if (locationsResult.isFailure && regionsResult.isFailure) {
                Result.failure(locationsResult.exceptionOrNull() ?: regionsResult.exceptionOrNull()!!)
            } else {
                Result.success(
                    MapContent(
                        locations = locations,
                        regions = regions,
                    ),
                )
            }
        }
    }
}
