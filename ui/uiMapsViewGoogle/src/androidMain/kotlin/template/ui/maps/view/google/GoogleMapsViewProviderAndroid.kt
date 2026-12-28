package template.ui.maps.view.google

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import org.koin.core.annotation.Factory
import template.core.common.Location
import template.ui.maps.view.api.MapsConfig
import template.ui.maps.view.api.MapsViewProvider

@Factory
internal class GoogleMapsViewProviderAndroid : MapsViewProvider {
    @Composable
    override fun MapsView(
        config: MapsConfig,
        modifier: Modifier,
    ) {
        val cameraPositionState =
            rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(config.center.toLatLng(), config.zoom)
            }
        GoogleMap(
            modifier = modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
        ) {
            config.route?.polyline?.takeIf { it.size >= 2 }?.let { polyline ->
                Polyline(
                    points = polyline.map { it.toLatLng() },
                    color = Color(0f, 0.4f, 1f, 1f),
                    width = 12f,
                )
            }
            config.currentLocation?.let { location ->
                Marker(state = rememberUpdatedMarkerState(position = location.toLatLng()))
            }
        }
    }

    private fun Location.toLatLng() = LatLng(lat, lon)
}
