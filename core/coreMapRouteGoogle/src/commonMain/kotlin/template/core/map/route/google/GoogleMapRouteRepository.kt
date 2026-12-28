package template.core.map.route.google

import kotlinx.serialization.Serializable
import org.koin.core.annotation.Factory
import template.core.common.CoreResult
import template.core.common.CoreResult.Companion.flatMapCoreResult
import template.core.common.Location
import template.core.googlesdk.GoogleApiClient
import template.core.map.route.api.MapRouteRepository
import template.core.map.route.api.Route

@Factory
internal class GoogleMapRouteRepository(
    private val googleApiClient: GoogleApiClient,
) : MapRouteRepository {
    override suspend fun getCarRoute(
        from: Location,
        to: Location,
    ): CoreResult<Route> =
        googleApiClient
            .post(
                url = "https://routes.googleapis.com/directions/v2:computeRoutes",
                fieldMask = "routes.duration,routes.distanceMeters,routes.polyline.encodedPolyline",
                requestSerializer = ComputeRoutesRequest.serializer(),
                request =
                    ComputeRoutesRequest(
                        origin = from.toWaypoint(),
                        destination = to.toWaypoint(),
                        travelMode = "DRIVE",
                    ),
                responseSerializer = ComputeRoutesResponse.serializer(),
            ).flatMapCoreResult { response ->
                response.routes.firstOrNull()?.let { CoreResult.Success(it.toRoute()) }
                    ?: CoreResult.Failure(Exception("No route found"))
            }

    private fun Location.toWaypoint() = Waypoint(WaypointLocation(LatLng(latitude = lat, longitude = lon)))

    private fun GoogleRoute.toRoute() =
        Route(
            polyline = decodePolyline(polyline.encodedPolyline),
            durationSeconds = duration.removeSuffix("s").toDoubleOrNull()?.toLong() ?: 0L,
            distanceMeters = distanceMeters,
        )
}

@Serializable
internal data class ComputeRoutesRequest(
    val origin: Waypoint,
    val destination: Waypoint,
    val travelMode: String,
)

@Serializable
internal data class Waypoint(
    val location: WaypointLocation,
)

@Serializable
internal data class WaypointLocation(
    val latLng: LatLng,
)

@Serializable
internal data class LatLng(
    val latitude: Double,
    val longitude: Double,
)

@Serializable
internal data class ComputeRoutesResponse(
    val routes: List<GoogleRoute> = emptyList(),
)

@Serializable
internal data class GoogleRoute(
    val duration: String = "",
    val distanceMeters: Long = 0L,
    val polyline: GooglePolyline = GooglePolyline(),
)

@Serializable
internal data class GooglePolyline(
    val encodedPolyline: String = "",
)
