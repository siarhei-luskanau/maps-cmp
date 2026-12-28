package template.core.googlesdk

import platform.UIKit.UIView

interface GoogleMapsViewBridge {
    fun createGoogleMapView(
        lat: Double,
        lon: Double,
        zoom: Float,
        polyline: List<GoogleMapsPoint>,
        hasLocation: Boolean,
        locationLat: Double,
        locationLon: Double,
    ): UIView
}

data class GoogleMapsPoint(
    val lat: Double,
    val lon: Double,
)

object GoogleSdkBridgeHolder {
    var mapsViewBridge: GoogleMapsViewBridge? = null
}
