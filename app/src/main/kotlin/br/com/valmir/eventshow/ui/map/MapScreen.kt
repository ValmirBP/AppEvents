package br.com.valmir.eventshow.ui.map

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private data class EventLocation(val title: String, val position: GeoPoint)

private val eventLocations = listOf(
    EventLocation("IX Seminário Nacional do Centro de Memória", GeoPoint(-22.9504903, -47.05474)),
    EventLocation("Liderança Avançada", GeoPoint(-22.95096412, -47.05161095)),
    EventLocation("am_be_do — Instituto de Artes", GeoPoint(-22.84731292, -47.08768398)),
    EventLocation("Kotlin Everywhere", GeoPoint(-22.84717945, -47.08618194)),
)

private val campinas = GeoPoint(-22.9506, -47.0550)

// Inverte as cores dos tiles para um tema escuro aproximado.
private val darkTileFilter = ColorMatrixColorFilter(
    ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f,
        )
    )
)

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
            controller.setZoom(12.5)
            controller.setCenter(campinas)
            if (darkTheme) {
                overlayManager.tilesOverlay.setColorFilter(darkTileFilter)
            }
            eventLocations.forEach { location ->
                overlays.add(
                    Marker(this).apply {
                        position = location.position
                        title = location.title
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                )
            }
        }
    }

    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(modifier = modifier, factory = { mapView })
}
