package template.core.address.search.google

import kotlinx.serialization.Serializable
import org.koin.core.annotation.Factory
import template.core.address.search.api.AddressItem
import template.core.address.search.api.AddressSearchRepository
import template.core.common.CoreResult
import template.core.common.CoreResult.Companion.mapCoreResult
import template.core.googlesdk.GoogleApiClient

@Factory
internal class GoogleAddressSearchRepository(
    private val googleApiClient: GoogleApiClient,
) : AddressSearchRepository {
    override suspend fun search(query: String): CoreResult<List<AddressItem>> =
        googleApiClient
            .post(
                url = "https://places.googleapis.com/v1/places:searchText",
                fieldMask = "places.id,places.displayName,places.formattedAddress,places.location",
                requestSerializer = SearchTextRequest.serializer(),
                request = SearchTextRequest(textQuery = query, pageSize = 20),
                responseSerializer = SearchTextResponse.serializer(),
            ).mapCoreResult { response -> response.places.mapNotNull { it.toAddressItem() } }

    private fun Place.toAddressItem(): AddressItem? =
        location?.let {
            AddressItem(
                id = id,
                label = formattedAddress.ifBlank { displayName?.text.orEmpty() },
                lat = it.latitude,
                lon = it.longitude,
            )
        }
}

@Serializable
internal data class SearchTextRequest(
    val textQuery: String,
    val pageSize: Int,
)

@Serializable
internal data class SearchTextResponse(
    val places: List<Place> = emptyList(),
)

@Serializable
internal data class Place(
    val id: String,
    val displayName: PlaceDisplayName? = null,
    val formattedAddress: String = "",
    val location: PlaceLocation? = null,
)

@Serializable
internal data class PlaceDisplayName(
    val text: String = "",
)

@Serializable
internal data class PlaceLocation(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
)
