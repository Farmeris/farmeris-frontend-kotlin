package com.farmeris.mobile.maps.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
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
import org.maplibre.android.style.layers.PropertyFactory.fillColor
import org.maplibre.android.style.layers.PropertyFactory.fillOpacity
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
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

private const val MAP_STYLE_URI = "https://demotiles.maplibre.org/style.json"
private const val DEFAULT_CENTER_LATITUDE = 48.7
private const val DEFAULT_CENTER_LONGITUDE = 19.5
private const val DEFAULT_ZOOM = 7.0
private const val REGION_MARKER_ZOOM_THRESHOLD = 8.0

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

private const val LOCATIONS_LAYER_ID = "locations-layer"
private const val SELECTED_LOCATION_LAYER_ID = "selected-locations-layer"

private const val MARKER_RED_ICON_ID = "marker-red"
private const val MARKER_YELLOW_ICON_ID = "marker-yellow"
private const val MARKER_BLUE_ICON_ID = "marker-blue"

@Composable
fun MapScreen(
    state: MapsUiState,
    onAction: (MapsUiAction) -> Unit,
) {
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

    if (zoom < REGION_MARKER_ZOOM_THRESHOLD) {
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
                val targetZoom = (zoom + 2.0).coerceAtMost(12.0)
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

        if (state.selectedRegionStateProvince != null) {
            onAction(MapsUiAction.SelectRegion(null))
        }
        return false
    }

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

    if (state.selectedLocationUserId != null) {
        onAction(MapsUiAction.SelectLocation(null))
    }

    return false
}

private fun ensureMapStyle(style: Style) {
    if (style.getImage(MARKER_RED_ICON_ID) == null) {
        style.addImage(MARKER_RED_ICON_ID, createMarkerBitmap(Color.parseColor("#d32f2f")))
    }
    if (style.getImage(MARKER_YELLOW_ICON_ID) == null) {
        style.addImage(MARKER_YELLOW_ICON_ID, createMarkerBitmap(Color.parseColor("#f9a825")))
    }
    if (style.getImage(MARKER_BLUE_ICON_ID) == null) {
        style.addImage(MARKER_BLUE_ICON_ID, createMarkerBitmap(Color.parseColor("#1976d2")))
    }

    if (style.getSource(REGIONS_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(REGIONS_SOURCE_ID, emptyFeatureCollection()))
    }
    if (style.getSource(SELECTED_REGION_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(SELECTED_REGION_SOURCE_ID, emptyFeatureCollection()))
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
                    fillColor(Color.parseColor("#66ffcc33")),
                    fillOpacity(0.4f),
                ),
        )
    }
    if (style.getLayer(REGIONS_LINE_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(REGIONS_LINE_LAYER_ID, REGIONS_SOURCE_ID)
                .withProperties(
                    lineColor(Color.parseColor("#ffcc33")),
                    lineWidth(2f),
                ),
        )
    }
    if (style.getLayer(REGIONS_LABEL_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(REGIONS_LABEL_LAYER_ID, REGIONS_SOURCE_ID)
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
            SymbolLayer(SELECTED_REGION_LABEL_LAYER_ID, SELECTED_REGION_SOURCE_ID)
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
            SymbolLayer(LOCATIONS_LAYER_ID, LOCATIONS_SOURCE_ID)
                .withProperties(
                    iconImage(MARKER_RED_ICON_ID),
                    iconAllowOverlap(true),
                    iconIgnorePlacement(true),
                ),
        )
    }
    if (style.getLayer(SELECTED_LOCATION_LAYER_ID) == null) {
        style.addLayer(
            SymbolLayer(SELECTED_LOCATION_LAYER_ID, SELECTED_LOCATION_SOURCE_ID)
                .withProperties(
                    iconImage(MARKER_BLUE_ICON_ID),
                    iconAllowOverlap(true),
                    iconIgnorePlacement(true),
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

    val normalRegionFeatures = mutableListOf<Feature>()
    val selectedRegionFeatures = mutableListOf<Feature>()

    state.regions.forEach { region ->
        val feature = region.toFeatureOrNull() ?: return@forEach
        if (region.stateProvince == state.selectedRegionStateProvince) {
            selectedRegionFeatures += feature
        } else {
            normalRegionFeatures += feature
        }
    }

    style.getSourceAs<GeoJsonSource>(LOCATIONS_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(normalLocationFeatures))
    style.getSourceAs<GeoJsonSource>(SELECTED_LOCATION_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(selectedLocationFeatures))
    style.getSourceAs<GeoJsonSource>(REGIONS_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(normalRegionFeatures))
    style.getSourceAs<GeoJsonSource>(SELECTED_REGION_SOURCE_ID)
        ?.setGeoJson(featureCollectionFrom(selectedRegionFeatures))

    style.getLayerAs<SymbolLayer>(LOCATIONS_LAYER_ID)?.setProperties(
        iconImage(
            if (state.activeQuery.isNullOrBlank()) {
                MARKER_RED_ICON_ID
            } else {
                MARKER_YELLOW_ICON_ID
            },
        ),
    )

    syncLayerVisibility(
        style = style,
        zoom = zoom,
        hasRegions = state.regions.isNotEmpty(),
    )
}

private fun syncLayerVisibility(
    style: Style,
    zoom: Double,
    hasRegions: Boolean,
) {
    val showLocations = zoom >= REGION_MARKER_ZOOM_THRESHOLD || !hasRegions
    setLayerVisibility(style, LOCATIONS_LAYER_ID, showLocations)
    setLayerVisibility(style, SELECTED_LOCATION_LAYER_ID, showLocations)

    val showRegions = hasRegions && !showLocations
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

private fun MapRegionItem.toFeatureOrNull(): Feature? {
    val geometry = runCatching {
        GeometryGeoJson.fromJson(geoBoundary)
    }.getOrNull() ?: return null

    return Feature.fromGeometry(geometry).apply {
        addStringProperty("state_province", stateProvince)
        addStringProperty("count_text", count.toString())
        addStringProperty("details_text", "$count\n$stateProvince")
        addNumberProperty("centroid_latitude", centroidLatitude)
        addNumberProperty("centroid_longitude", centroidLongitude)
    }
}

private fun createMarkerBitmap(colorInt: Int): Bitmap {
    val width = 64
    val height = 84
    val radius = 20f
    val centerX = width / 2f
    val centerY = 26f

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    canvas.drawCircle(centerX, centerY, radius, fillPaint)
    canvas.drawCircle(centerX, centerY, radius, strokePaint)

    val pinPath = Path().apply {
        moveTo(centerX - 10f, centerY + 12f)
        lineTo(centerX + 10f, centerY + 12f)
        lineTo(centerX, height - 10f)
        close()
    }
    canvas.drawPath(pinPath, fillPaint)
    canvas.drawPath(pinPath, strokePaint)

    return bitmap
}
