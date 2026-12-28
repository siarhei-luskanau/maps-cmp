package template.core.address.search.google

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import template.core.address.search.api.AddressItem
import template.core.common.CoreResult
import template.core.googlesdk.GoogleApiClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class GoogleAddressSearchRepositoryCommonTest {
    @Test
    fun mapsPlacesAndSendsHeaders() =
        runTest {
            val engine =
                MockEngine { request ->
                    assertEquals("key", request.headers["X-Goog-Api-Key"])
                    assertEquals(
                        "places.id,places.displayName,places.formattedAddress,places.location",
                        request.headers["X-Goog-FieldMask"],
                    )
                    respond(
                        """
                        {"places":[
                        {"id":"1","formattedAddress":"Street 1","location":{"latitude":1.5,"longitude":2.5}},
                        {"id":"2","displayName":{"text":"Name"},"location":{"latitude":3.5,"longitude":4.5}},
                        {"id":"3","formattedAddress":"No location"}]}
                        """.trimIndent(),
                    )
                }
            assertEquals(
                listOf(AddressItem("1", "Street 1", 1.5, 2.5), AddressItem("2", "Name", 3.5, 4.5)),
                assertIs<CoreResult.Success<List<AddressItem>>>(search(engine)).result,
            )
        }

    @Test
    fun returnsEmptyListWhenNothingFound() =
        runTest {
            val result = search(MockEngine { respond("{}") })
            assertEquals(emptyList(), assertIs<CoreResult.Success<List<AddressItem>>>(result).result)
        }

    @Test
    fun exposesGoogleErrorMessage() =
        runTest {
            val engine =
                MockEngine {
                    respond(
                        content = """{"error":{"code":403,"message":"API disabled","status":"PERMISSION_DENIED"}}""",
                        status = HttpStatusCode.Forbidden,
                    )
                }
            val result = search(engine)
            assertEquals("API disabled", assertIs<CoreResult.Failure<List<AddressItem>>>(result).error.message)
        }

    private suspend fun search(engine: MockEngine) =
        GoogleAddressSearchRepository(GoogleApiClient(HttpClient(engine), apiKey = "key")).search("query")
}
