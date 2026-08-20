package br.com.valmir.eventshow.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

private data class EventLocation(val title: String, val position: LatLng)

private val eventLocations = listOf(
    EventLocation("IX Seminário Nacional do Centro de Memória", LatLng(-22.9504903, -47.05474)),
    EventLocation("Liderança Avançada", LatLng(-22.95096412, -47.05161095)),
    EventLocation("am_be_do — Instituto de Artes", LatLng(-22.84731292, -47.08768398)),
    EventLocation("Kotlin Everywhere", LatLng(-22.84717945, -47.08618194)),
)

private val campinas = LatLng(-22.9506, -47.0550)

@Composable
fun MapScreen(modifier: Modifier = Modifier) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(campinas, 11f)
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
    ) {
        eventLocations.forEach { location ->
            Marker(
                state = rememberMarkerState(key = location.title, position = location.position),
                title = location.title,
            )
        }
    }
}
