import ComposeApp
import GoogleMaps
import UIKit

final class GoogleMapsViewBridgeImpl: NSObject, GoogleMapsViewBridge {
    func createGoogleMapView(
        lat: Double,
        lon: Double,
        zoom: Float,
        polyline: [GoogleMapsPoint],
        hasLocation: Bool,
        locationLat: Double,
        locationLon: Double
    ) -> UIView {
        let options = GMSMapViewOptions()
        options.camera = GMSCameraPosition(latitude: lat, longitude: lon, zoom: zoom)
        let mapView = GMSMapView(options: options)
        if polyline.count >= 2 {
            let path = GMSMutablePath()
            polyline.forEach { path.addLatitude($0.lat, longitude: $0.lon) }
            let mapPolyline = GMSPolyline(path: path)
            mapPolyline.strokeWidth = 4
            mapPolyline.strokeColor = UIColor(red: 0, green: 0.4, blue: 1.0, alpha: 1.0)
            mapPolyline.map = mapView
        }
        if hasLocation {
            let marker = GMSMarker(position: CLLocationCoordinate2D(latitude: locationLat, longitude: locationLon))
            marker.map = mapView
        }
        return mapView
    }
}
