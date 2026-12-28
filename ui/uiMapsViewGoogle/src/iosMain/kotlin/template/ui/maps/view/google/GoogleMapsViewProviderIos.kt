package template.ui.maps.view.google

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import org.koin.core.annotation.Factory
import platform.UIKit.UIView
import template.core.googlesdk.GoogleMapsPoint
import template.core.googlesdk.GoogleSdkBridgeHolder
import template.ui.maps.view.api.MapsConfig
import template.ui.maps.view.api.MapsViewProvider

@Factory
internal class GoogleMapsViewProviderIos : MapsViewProvider {
    @Composable
    override fun MapsView(
        config: MapsConfig,
        modifier: Modifier,
    ) {
        val bridge = GoogleSdkBridgeHolder.mapsViewBridge
        if (bridge == null) {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Map view not available")
            }
            return
        }
        UIKitView<UIView>(
            factory = {
                bridge.createGoogleMapView(
                    lat = config.center.lat,
                    lon = config.center.lon,
                    zoom = config.zoom,
                    polyline =
                        config.route?.polyline?.map { GoogleMapsPoint(it.lat, it.lon) }
                            ?: emptyList(),
                    hasLocation = config.currentLocation != null,
                    locationLat = config.currentLocation?.lat ?: 0.0,
                    locationLon = config.currentLocation?.lon ?: 0.0,
                )
            },
            modifier = modifier.fillMaxSize(),
        )
    }
}
