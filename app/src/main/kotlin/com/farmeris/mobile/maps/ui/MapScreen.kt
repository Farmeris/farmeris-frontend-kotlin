package com.farmeris.mobile.maps.ui

import android.graphics.Color
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.farmeris.mobile.R
import com.farmeris.mobile.maps.model.MapLocationPoint
import com.farmeris.mobile.maps.model.MapRegionItem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property.NONE
import org.maplibre.android.style.layers.Property.VISIBLE
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleOpacity
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.fillColor
import org.maplibre.android.style.layers.PropertyFactory.fillOpacity
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.PropertyFactory.visibility
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.gson.GeometryGeoJson

private const val MAP_STYLE_URI = "https://tiles.openfreemap.org/styles/bright"
private const val DEFAULT_CENTER_LATITUDE = 48.7
private const val DEFAULT_CENTER_LONGITUDE = 19.5
private const val DEFAULT_ZOOM = 7.0
private const val REGION_MARKER_ZOOM_THRESHOLD = 8.0
private const val REGION_CLICK_DETAIL_ZOOM = 10.0

private const val REGIONS_SOURCE_ID = "regions-source"
private const val SELECTED_REGION_SOURCE_ID = "selected-region-source"
private const val LOCATIONS_SOURCE_ID = "locations-source"
private const val SELECTED_LOCATION_SOURCE_ID = "selected-location-source"

private const val REGIONS_FILL_LAYER_ID = "regions-fill-layer"
private const val REGIONS_LINE_LAYER_ID = "regions-line-layer"
private const val REGIONS_LABEL_LAYER_ID = "regions-label-layer"
private const val SELECTED_REGION_FILL_LAYER_ID = "selected-region-fill-layer"
private const val SELECTED_REGION_LINE_LAYER_ID = "selected-region-line-layer"
private const val SELECTED_REGION_LABEL_LAYER_ID = "selected-region-label-layer"
private const val REGIONS_LABEL_SOURCE_ID = "regions-label-source"
private const val SELECTED_REGION_LABEL_SOURCE_ID = "selected-region-label-source"

private const val LOCATIONS_LAYER_ID = "locations-layer"
private const val SELECTED_LOCATION_LAYER_ID = "selected-locations-layer"
private val boundaryJsonCodec = Json { ignoreUnknownKeys = true }
private const val MAP_LOG_TAG = "FarmerisMap"

@Composable
fun MapScreen(
    state: MapsUiState,
    onAction: (MapsUiAction) -> Unit,
) {
    LaunchedEffect(state.isLoading, state.locations, state.regions, state.errorMessage) {
        if (!state.isLoading && state.locations.isEmpty() && state.regions.isEmpty() && state.errorMessage == null) {
            onAction(MapsUiAction.LoadMapData)
        }
    }

    val selectedLocation = state.locations.firstOrNull { it.userId == state.selectedLocationUserId }
    val selectedRegion = state.regions.firstOrNull { it.stateProvince == state.selectedRegionStateProvince }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.maps_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.queryInput,
                onValueChange = { onAction(MapsUiAction.QueryInputChanged(it)) },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.maps_search_label)) },
                singleLine = true,
                enabled = !state.isLoading,
            )
            Button(
                onClick = { onAction(MapsUiAction.SubmitSearch) },
                enabled = !state.isLoading,
            ) {
                Text(stringResource(R.string.maps_search_button))
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }

        MapsErrorText(state.errorMessage)
        Text(
            text = "Points: ${state.locations.size} | Regions: ${state.regions.size}",
            style = MaterialTheme.typography.bodySmall,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 2.dp,
        ) {
            MapLibreMapView(
                state = state,
                onAction = onAction,
                modifier = Modifier.fillMaxSize(),
            )
        }

        SelectionInfo(
            selectedLocation = selectedLocation,
            selectedRegion = selectedRegion,
        )
    }
}

@Composable
private fun SelectionInfo(
    selectedLocation: MapLocationPoint?,
    selectedRegion: MapRegionItem?,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
    ) {
        Box(modifier = Modifier.padding(12.dp)) {
            when {
                selectedLocation != null -> Text(
                    text = stringResource(
                        R.string.maps_selected_marker_format,
                        selectedLocation.userId,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )

                selectedRegion != null -> Text(
                    text = stringResource(
                        R.string.maps_selected_region_format,
                        selectedRegion.stateProvince,
                        selectedRegion.count,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )

                else -> Text(
                    text = stringResource(R.string.maps_no_selection_label),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun MapsErrorText(message: String?) {
    if (message.isNullOrBlank()) {
        return
    }

    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = ComposeColor.Red,
    )
}

@Composable
private fun MapLibreMapView(
    state: MapsUiState,
    onAction: (MapsUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentState by rememberUpdatedState(state)
    val currentOnAction by rememberUpdatedState(onAction)

    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }
    val mapView = remember {
        MapView(context).apply { onCreate(null) }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreMap = map
            map.setStyle(Style.Builder().fromUri(MAP_STYLE_URI)) { style ->
                styleReady = true
                ensureMapStyle(style)
                map.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(DEFAULT_CENTER_LATITUDE, DEFAULT_CENTER_LONGITUDE),
                        DEFAULT_ZOOM,
                    ),
                )
                updateMapStyleData(
                    style = style,
                    state = currentState,
                    zoom = map.cameraPosition.zoom,
                )
                map.addOnMapClickListener { latLng ->
                    handleMapClick(
                        map = map,
                        state = currentState,
                        onAction = currentOnAction,
                        clickLatLng = latLng,
                    )
                }
                map.addOnCameraIdleListener {
                    map.style?.let { liveStyle ->
                        syncLayerVisibility(
                            style = liveStyle,
                            zoom = map.cameraPosition.zoom,
                            hasRegions = currentState.regions.isNotEmpty(),
                            hasLocations = currentState.locations.isNotEmpty(),
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(styleReady, mapLibreMap, state) {
        if (!styleReady) {
            return@LaunchedEffect
        }

        mapLibreMap?.getStyle { style ->
            updateMapStyleData(
                style = style,
                state = state,
                zoom = mapLibreMap?.cameraPosition?.zoom ?: DEFAULT_ZOOM,
            )
        }
    }

    LaunchedEffect(state.dataVersion, state.activeQuery, state.locations, mapLibreMap) {
        val query = state.activeQuery
        val firstLocation = state.locations.firstOrNull()
        if (query.isNullOrBlank() || firstLocation == null) {
            return@LaunchedEffect
        }

        val map = mapLibreMap ?: return@LaunchedEffect
        val currentZoom = map.cameraPosition.zoom
        val targetZoom = (currentZoom + 3.0).coerceAtMost(18.0)

        map.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(firstLocation.latitude, firstLocation.longitude),
                targetZoom,
            ),
            1500,
        )
    }

    AndroidView(
        modifier = modifier,
        factory = { mapView },
    )
}

private fun handleMapClick(
    map: MapLibreMap,
    state: MapsUiState,
    onAction: (MapsUiAction) -> Unit,
    clickLatLng: LatLng,
): Boolean {
    val point = map.projection.toScreenLocation(clickLatLng)
    val zoom = map.cameraPosition.zoom

    val locationFeatures = map.queryRenderedFeatures(
        point,
        SELECTED_LOCATION_LAYER_ID,
        LOCATIONS_LAYER_ID,
    )

    val selectedUserId = locationFeatures.firstOrNull()
        ?.takeIf { it.hasProperty("user_id") }
        ?.getStringProperty("user_id")
        ?.takeIf { it.isNotBlank() }

    if (selectedUserId != null) {
        val nextSelection = if (state.selectedLocationUserId == selectedUserId) {
            null
        } else {
            selectedUserId
        }
        onAction(MapsUiAction.SelectLocation(nextSelection))
        return true
    }

    val regionFeatures = map.queryRenderedFeatures(
        point,
        REGIONS_FILL_LAYER_ID,
        SELECTED_REGION_FILL_LAYER_ID,
    )

    val stateProvince = regionFeatures.firstOrNull()
        ?.takeIf { it.hasProperty("state_province") }
        ?.getStringProperty("state_province")
        ?.takeIf { it.isNotBlank() }

    if (stateProvince != null) {
        onAction(MapsUiAction.SelectRegion(stateProvince))
        val region = state.regions.firstOrNull { it.stateProvince == stateProvince }
        if (region != null) {
            val targetZoom = (zoom + 2.0)
                .coerceAtLeast(REGION_MARKER_ZOOM_THRESHOLD)
                .coerceAtLeast(REGION_CLICK_DETAIL_ZOOM)
                .coerceAtMost(12.0)
            map.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(region.centroidLatitude, region.centroidLongitude),
                    targetZoom,
                ),
                1000,
            )
        }
        return true
    }

    if (state.selectedLocationUserId != null || state.selectedRegionStateProvince != null) {
        onAction(MapsUiAction.ClearSelections)
    }

    return false
}

private fun ensureMapStyle(style: Style) {
    if (style.getSource(REGIONS_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(REGIONS_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(SELECTED_REGION_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(SELECTED_REGION_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(REGIONS_LABEL_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(REGIONS_LABEL_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(SELECTED_REGION_LABEL_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(SELECTED_REGION_LABEL_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(LOCATIONS_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(LOCATIONS_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(SELECTED_LOCATION_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(SELECTED_LOCATION_SOURCE_ID, emptyFeatureCollection()))
    }

    if (style.getLayer(REGIONS_FILL_LAYER_ID) == null) {
        style.addLayer(
            FillLayer(REGIONS_FILL_LAYER_ID, REGIONS_SOURCE_ID)
                .withProperties(
                    fillColor(Color.parseColor("#6600BCD4")),
                    fillOpacity(0.45f),
                ),
        )
    }
    if (style.getLayer(REGIONS_LINE_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(REGIONS_LINE_LAYER_ID, REGIONS_SOURCE_ID)
                .withProperties(
                    lineColor(Color.parseColor("#005A9C")),
                    lineWidth(3f),
                ),
        )
    }
    if (style.getLayer(REGIONS_LABEL_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(REGIONS_LABEL_LAYER_ID, REGIONS_LABEL_SOURCE_ID)
                .withProperties(
                    textField(get("count_text")),
                    textSize(14f),
                    textColor(Color.BLACK),
                    textHaloColor(Color.WHITE),
                    textHaloWidth(2f),
                    textAllowOverlap(true),
                    textIgnorePlacement(true),
                ),
        )
    }

    if (style.getLayer(SELECTED_REGION_FILL_LAYER_ID) == null) {
        style.addLayer(
            FillLayer(SELECTED_REGION_FILL_LAYER_ID, SELECTED_REGION_SOURCE_ID)
                .withProperties(
                    fillColor(Color.parseColor("#99ffff00")),
                    fillOpacity(0.6f),
                ),
        )
    }
    if (style.getLayer(SELECTED_REGION_LINE_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(SELECTED_REGION_LINE_LAYER_ID, SELECTED_REGION_SOURCE_ID)
                .withProperties(
                    lineColor(Color.parseColor("#ffcc33")),
                    lineWidth(2f),
                ),
        )
    }
    if (style.getLayer(SELECTED_REGION_LABEL_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(SELECTED_REGION_LABEL_LAYER_ID, SELECTED_REGION_LABEL_SOURCE_ID)
                .withProperties(
                    textField(get("details_text")),
                    textSize(14f),
                    textColor(Color.BLACK),
                    textHaloColor(Color.WHITE),
                    textHaloWidth(2f),
                    textAllowOverlap(true),
                    textIgnorePlacement(true),
                ),
        )
    }

    if (style.getLayer(LOCATIONS_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(LOCATIONS_LAYER_ID, LOCATIONS_SOURCE_ID)
                .withProperties(
                    circleRadius(6f),
                    circleColor(Color.parseColor("#d32f2f")),
                    circleOpacity(0.95f),
                    circleStrokeColor(Color.WHITE),
                    circleStrokeWidth(1.8f),
                ),
        )
    }
    if (style.getLayer(SELECTED_LOCATION_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(SELECTED_LOCATION_LAYER_ID, SELECTED_LOCATION_SOURCE_ID)
                .withProperties(
                    circleRadius(8f),
                    circleColor(Color.parseColor("#1976d2")),
                    circleOpacity(1.0f),
                    circleStrokeColor(Color.WHITE),
                    circleStrokeWidth(2.2f),
                ),
        )
    }
}

private fun updateMapStyleData(
    style: Style,
    state: MapsUiState,
    zoom: Double,
) {
    val normalLocationFeatures = mutableListOf<Feature>()
    val selectedLocationFeatures = mutableListOf<Feature>()

    state.locations.forEach { point ->
        if (!point.latitude.isFinite() || !point.longitude.isFinite()) {
            return@forEach
        }

        val feature = Feature.fromGeometry(Point.fromLngLat(point.longitude, point.latitude)).apply {
            addStringProperty("user_id", point.userId)
        }

        if (point.userId == state.selectedLocationUserId) {
            selectedLocationFeatures += feature
        } else {
            normalLocationFeatures += feature
        }
    }

    val normalRegions = state.regions.filter { it.stateProvince != state.selectedRegionStateProvince }
    val selectedRegions = state.regions.filter { it.stateProvince == state.selectedRegionStateProvince }
    val normalRegionPolygonFeatures = buildRegionPolygonFeatures(normalRegions)
    val selectedRegionPolygonFeatures = buildRegionPolygonFeatures(selectedRegions)
    val normalRegionLabelFeatures = buildRegionLabelFeatures(normalRegions)
    val selectedRegionLabelFeatures = buildRegionLabelFeatures(selectedRegions)

    Log.d(
        MAP_LOG_TAG,
        "map data: regions=${state.regions.size} parsedRegions=${normalRegionPolygonFeatures.size + selectedRegionPolygonFeatures.size} " +
            "locations=${state.locations.size} parsedLocations=${normalLocationFeatures.size + selectedLocationFeatures.size} zoom=$zoom",
    )

    style.getSourceAs<GeoJsonSource>(LOCATIONS_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(normalLocationFeatures))
    style.getSourceAs<GeoJsonSource>(SELECTED_LOCATION_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(selectedLocationFeatures))
    style.getSourceAs<GeoJsonSource>(REGIONS_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(normalRegionPolygonFeatures))
    style.getSourceAs<GeoJsonSource>(SELECTED_REGION_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(selectedRegionPolygonFeatures))
    style.getSourceAs<GeoJsonSource>(REGIONS_LABEL_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(normalRegionLabelFeatures))
    style.getSourceAs<GeoJsonSource>(SELECTED_REGION_LABEL_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(selectedRegionLabelFeatures))

    style.getLayerAs<CircleLayer>(LOCATIONS_LAYER_ID)?.setProperties(
        circleColor(
            if (state.activeQuery.isNullOrBlank()) {
                Color.parseColor("#d32f2f")
            } else {
                Color.parseColor("#f9a825")
            },
        ),
    )

    syncLayerVisibility(
        style = style,
        zoom = zoom,
        hasRegions = state.regions.isNotEmpty(),
        hasLocations = state.locations.isNotEmpty(),
    )
}

private fun syncLayerVisibility(
    style: Style,
    zoom: Double,
    hasRegions: Boolean,
    hasLocations: Boolean,
) {
    val showLocations = hasLocations
    setLayerVisibility(style, LOCATIONS_LAYER_ID, showLocations)
    setLayerVisibility(style, SELECTED_LOCATION_LAYER_ID, showLocations)

    val showRegions = hasRegions
    setLayerVisibility(style, REGIONS_FILL_LAYER_ID, showRegions)
    setLayerVisibility(style, REGIONS_LINE_LAYER_ID, showRegions)
    setLayerVisibility(style, REGIONS_LABEL_LAYER_ID, showRegions)
    setLayerVisibility(style, SELECTED_REGION_FILL_LAYER_ID, showRegions)
    setLayerVisibility(style, SELECTED_REGION_LINE_LAYER_ID, showRegions)
    setLayerVisibility(style, SELECTED_REGION_LABEL_LAYER_ID, showRegions)
}

private fun setLayerVisibility(
    style: Style,
    layerId: String,
    visible: Boolean,
) {
    style.getLayer(layerId)?.setProperties(visibility(if (visible) VISIBLE else NONE))
}

private fun featureCollectionFrom(features: List<Feature>): FeatureCollection {
    return FeatureCollection.fromFeatures(features.toTypedArray())
}

private fun emptyFeatureCollection(): FeatureCollection {
    return FeatureCollection.fromFeatures(emptyArray())
}

private fun buildRegionPolygonFeatures(regions: List<MapRegionItem>): List<Feature> {
    return regions.mapNotNull { it.toRegionPolygonFeatureOrNull() }
}

private fun buildRegionLabelFeatures(regions: List<MapRegionItem>): List<Feature> {
    return regions.map { region ->
        Feature.fromGeometry(
            Point.fromLngLat(region.centroidLongitude, region.centroidLatitude),
        ).apply {
            addStringProperty("state_province", region.stateProvince)
            addStringProperty("count_text", region.count.toString())
            addStringProperty("details_text", "${region.count}\n${region.stateProvince}")
        }
    }
}

private fun MapRegionItem.toRegionPolygonFeatureOrNull(): Feature? {
    val geometryObject = normalizeGeoBoundaryObject(geoBoundary) ?: return null
    val geometry = runCatching {
        GeometryGeoJson.fromJson(geometryObject.toString())
    }.getOrElse { error ->
        Log.w(MAP_LOG_TAG, "Failed to parse region geometry: $stateProvince", error)
        return null
    }

    return Feature.fromGeometry(geometry).apply {
        addStringProperty("state_province", stateProvince)
        addStringProperty("count_text", count.toString())
        addStringProperty("details_text", "$count\n$stateProvince")
        addNumberProperty("centroid_latitude", centroidLatitude)
        addNumberProperty("centroid_longitude", centroidLongitude)
    }
}

private fun normalizeGeoBoundaryObject(rawBoundary: String): JsonObject? {
    val geometryElement = runCatching {
        boundaryJsonCodec.parseToJsonElement(rawBoundary)
    }.getOrElse { error ->
        Log.w(MAP_LOG_TAG, "Failed to parse region boundary JSON", error)
        return null
    } as? JsonObject ?: return null

    val coordinates = geometryElement["coordinates"] ?: return null
    val rawType = geometryElement["type"]?.toString()?.trim('"')
    val geometryType = rawType ?: inferGeometryType(coordinates) ?: return null
    val sanitizedCoordinates = sanitizeCoordinatesForType(
        type = geometryType,
        coordinates = coordinates,
    ) ?: return null

    return buildJsonObject {
        put("type", geometryType)
        put("coordinates", sanitizedCoordinates)
    }
}

private fun inferGeometryType(coordinates: JsonElement): String? {
    return when (coordinateDepth(coordinates)) {
        3 -> "Polygon"
        4 -> "MultiPolygon"
        else -> null
    }
}

private fun coordinateDepth(value: JsonElement): Int {
    if (value !is JsonArray || value.isEmpty()) {
        return 0
    }
    return 1 + coordinateDepth(value.first())
}

private fun sanitizeCoordinatesForType(
    type: String,
    coordinates: JsonElement,
): JsonElement? {
    return when (type) {
        "Polygon" -> sanitizePolygonCoordinates(coordinates)
        "MultiPolygon" -> sanitizeMultiPolygonCoordinates(coordinates)
        else -> coordinates
    }
}

private fun sanitizePolygonCoordinates(coordinates: JsonElement): JsonElement? {
    val rings = coordinates as? JsonArray ?: return null
    val sanitizedRings = rings
        .mapNotNull { sanitizeLinearRing(it) }
        .takeIf { it.isNotEmpty() }
        ?: return null
    return JsonArray(sanitizedRings)
}

private fun sanitizeMultiPolygonCoordinates(coordinates: JsonElement): JsonElement? {
    val polygons = coordinates as? JsonArray ?: return null
    val sanitizedPolygons = polygons.mapNotNull { polygon ->
        sanitizePolygonCoordinates(polygon)
    }
    if (sanitizedPolygons.isEmpty()) {
        return null
    }
    return JsonArray(sanitizedPolygons)
}

private fun sanitizeLinearRing(ringElement: JsonElement): JsonArray? {
    val ring = ringElement as? JsonArray ?: return null
    val points = ring.filterIsInstance<JsonArray>()
    if (points.size < 3) {
        return null
    }

    val closedPoints = points.toMutableList()
    if (closedPoints.first() != closedPoints.last()) {
        closedPoints += closedPoints.first()
    }

    if (closedPoints.size < 4) {
        return null
    }

    return JsonArray(closedPoints)
}
