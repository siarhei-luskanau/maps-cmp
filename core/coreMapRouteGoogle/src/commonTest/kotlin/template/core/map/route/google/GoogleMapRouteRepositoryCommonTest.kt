package template.core.map.route.google

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import template.core.common.CoreResult
import template.core.common.Location
import template.core.googlesdk.GoogleApiClient
import template.core.map.route.api.Route
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class GoogleMapRouteRepositoryCommonTest {
    @Test
    fun decodesRoute() =
        runTest {
            val result =
                getCarRoute(
                    """
                    {"routes":[{"distanceMeters":772,"duration":"165s",
                    "polyline":{"encodedPolyline":"_p~iF~ps|U_ulLnnqC_mqNvxq`@"}}]}
                    """.trimIndent(),
                )
            assertEquals(
                Route(
                    polyline = listOf(Location(38.5, -120.2), Location(40.7, -120.95), Location(43.252, -126.453)),
                    durationSeconds = 165,
                    distanceMeters = 772,
                ),
                assertIs<CoreResult.Success<Route>>(result).result,
            )
        }

    @Test
    fun failsWhenNoRouteFound() =
        runTest {
            val result = getCarRoute("{}")
            assertEquals("No route found", assertIs<CoreResult.Failure<Route>>(result).error.message)
        }

    private suspend fun getCarRoute(response: String): CoreResult<Route> {
        val engine = MockEngine { respond(content = response, status = HttpStatusCode.OK) }
        return GoogleMapRouteRepository(GoogleApiClient(HttpClient(engine), apiKey = "key"))
            .getCarRoute(from = Location(1.0, 2.0), to = Location(3.0, 4.0))
    }
}
