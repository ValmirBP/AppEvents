package br.com.valmir.eventshow.ui.map

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import br.com.valmir.eventshow.data.Event
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val campinas = GeoPoint(-22.8850, -47.0650)
private const val DEFAULT_ZOOM = 12.0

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
fun MapScreen(
    events: List<Event>,
    onEventClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialLat: Double? = null,
    initialLng: Double? = null,
    initialZoom: Double? = null,
    onCameraChange: (lat: Double, lng: Double, zoom: Double) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val darkTheme = isSystemInDarkTheme()
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
            controller.setZoom(initialZoom ?: DEFAULT_ZOOM)
            controller.setCenter(
                if (initialLat != null && initialLng != null) GeoPoint(initialLat, initialLng) else campinas
            )
            addMapListener(object : MapListener {
                override fun onScroll(event: ScrollEvent?): Boolean {
                    onCameraChange(mapCenter.latitude, mapCenter.longitude, zoomLevelDouble)
                    return false
                }

                override fun onZoom(event: ZoomEvent?): Boolean {
                    onCameraChange(mapCenter.latitude, mapCenter.longitude, zoomLevelDouble)
                    return false
                }
            })
        }
    }

    LaunchedEffect(events, darkTheme) {
        mapView.overlayManager.tilesOverlay.setColorFilter(if (darkTheme) darkTileFilter else null)
        mapView.overlays.clear()
        events.filter { it.hasLocation }.forEach { event ->
            mapView.overlays.add(
                Marker(mapView).apply {
                    position = GeoPoint(event.lat, event.lng)
                    title = event.nome
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { _, _ ->
                        onEventClick(event.id)
                        true
                    }
                }
            )
        }
        mapView.invalidate()
    }

    // onResume/onPause seguem o ciclo de vida real da Activity (não só a
    // composição), para o mapa não continuar ativo em segundo plano quando
    // o app é minimizado com a aba Mapa selecionada.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    AndroidView(modifier = modifier, factory = { mapView })
}
