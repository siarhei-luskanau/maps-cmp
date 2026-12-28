package template.core.googlesdk

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import template.core.common.CoreResult

class GoogleApiClient(
    private val httpClient: HttpClient,
    private val apiKey: String,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun <Request, Response> post(
        url: String,
        fieldMask: String,
        requestSerializer: SerializationStrategy<Request>,
        request: Request,
        responseSerializer: DeserializationStrategy<Response>,
    ): CoreResult<Response> =
        try {
            val response =
                httpClient.post(url) {
                    header("X-Goog-Api-Key", apiKey)
                    header("X-Goog-FieldMask", fieldMask)
                    contentType(ContentType.Application.Json)
                    setBody(json.encodeToString(requestSerializer, request))
                }
            val body = response.bodyAsText()
            if (response.status.isSuccess()) {
                CoreResult.Success(json.decodeFromString(responseSerializer, body))
            } else {
                CoreResult.Failure(Exception(errorMessage(body) ?: "HTTP ${response.status.value}"))
            }
        } catch (e: IOException) {
            CoreResult.Failure(e)
        } catch (e: SerializationException) {
            CoreResult.Failure(e)
        }

    private fun errorMessage(body: String): String? =
        try {
            json.decodeFromString(GoogleErrorResponse.serializer(), body).error.message
        } catch (_: SerializationException) {
            null
        }
}

@Serializable
internal data class GoogleErrorResponse(
    val error: GoogleError,
)

@Serializable
internal data class GoogleError(
    val message: String,
)
