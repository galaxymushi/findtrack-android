package com.findtrack.app.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.LatLng
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

/** True when the phone can reach the internet right now. */
fun hasNetwork(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

/**
 * Real street map, drawn from OpenStreetMap tiles.
 *
 * OpenStreetMap needs no API key, so every phone shows real streets, parks and
 * water — not the offline illustration. Tiles are cached on disk, so a place
 * you looked at once still shows when the phone is offline.
 *
 * Markers: green = a Bluetooth device with a GPS fix, amber = the selected one.
 * The phone itself is the small blue dot.
 */
@Composable
fun OsmStreetMap(
    pins: List<MapPin>,
    modifier: Modifier = Modifier,
    zoom: Float = 16f,
    showControls: Boolean = true,
    showLegend: Boolean = true,
    userLocation: LatLng? = null,
    focus: LatLng? = null,
    onPinTap: (String) -> Unit = {},
    onZoomIn: (() -> Unit)? = null,
    onZoomOut: (() -> Unit)? = null,
    onRecenter: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val markerMap = remember { mutableMapOf<String, Marker>() }
    val centered = remember { booleanArrayOf(false) }

    val mapView = remember {
        // osmdroid must write to app-private folders on Android 10+.
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid")
            osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setUseDataConnection(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(zoom.toDouble())
        }
    }

    // Center once on the device (or the phone), then leave the user's pan alone.
    LaunchedEffect(focus?.latitude, focus?.longitude) {
        val target = focus ?: return@LaunchedEffect
        mapView.controller.setCenter(GeoPoint(target.latitude, target.longitude))
        if (mapView.zoomLevelDouble < 12.0) mapView.controller.setZoom(zoom.toDouble())
        centered[0] = true
    }
    LaunchedEffect(userLocation) {
        val loc = userLocation
        if (loc != null && focus == null && !centered[0]) {
            centered[0] = true
            mapView.controller.setCenter(GeoPoint(loc.latitude, loc.longitude))
            mapView.controller.setZoom(zoom.toDouble())
        }
    }

    // Blue dot for this phone.
    val phoneMarker = remember {
        val dot = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(0xFF2F6FED.toInt())
            setStroke(6, 0xFFFFFFFF.toInt())
            val size = (14 * context.resources.displayMetrics.density).toInt()
            setSize(size, size)
        }
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = dot
            setOnMarkerClickListener { _, _ -> false }
        }
    }
    LaunchedEffect(userLocation) {
        val loc = userLocation
        if (loc == null) {
            mapView.overlays.remove(phoneMarker)
        } else {
            phoneMarker.position = GeoPoint(loc.latitude, loc.longitude)
            if (!mapView.overlays.contains(phoneMarker)) {
                mapView.overlays.add(0, phoneMarker)
            }
        }
        mapView.invalidate()
    }

    // Keep markers in step with the pins.
    LaunchedEffect(pins) {
        markerMap.values.forEach { mapView.overlays.remove(it) }
        markerMap.clear()
        pins.forEach { pin ->
            val note = pin.realLatLng ?: return@forEach
            val marker = Marker(mapView).apply {
                position = GeoPoint(note.latitude, note.longitude)
                title = pin.calloutTitle ?: "Device"
                snippet = pin.calloutSubtitle
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.marker_default)
                    ?.constantState?.newDrawable()?.mutate()?.apply {
                        colorFilter = android.graphics.PorterDuffColorFilter(
                            if (pin.selected) 0xFFE69422.toInt() else 0xFF1E8E4E.toInt(),
                            android.graphics.PorterDuff.Mode.SRC_IN
                        )
                    }
                setOnMarkerClickListener { _, _ ->
                    onPinTap(pin.address)
                    true
                }
            }
            markerMap[pin.address] = marker
            mapView.overlays.add(marker)
        }
        mapView.invalidate()
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { mapView },
            onRelease = { it.onDetach() }
        )

        if (showLegend) {
            MapLegend(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }

        MapOverlayControls(
            showControls = showControls,
            onRecenter = {
                val target = focus ?: userLocation
                if (target != null) {
                    mapView.controller.animateTo(GeoPoint(target.latitude, target.longitude))
                }
                onRecenter?.invoke()
            },
            onZoomIn = {
                mapView.controller.zoomIn()
                onZoomIn?.invoke()
            },
            onZoomOut = {
                mapView.controller.zoomOut()
                onZoomOut?.invoke()
            }
        )

        // OpenStreetMap licence requires this credit.
        Text(
            text = "© OpenStreetMap contributors",
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.75f))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose { mapView.onPause() }
    }
}
