package template.core.googlesdk

import io.ktor.client.HttpClient
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class CoreGoogleSdkCommonModule {
    @Single
    fun googleApiClient(): GoogleApiClient =
        GoogleApiClient(
            httpClient = HttpClient(),
            apiKey = GoogleBuildConfig.GOOGLE_MAPS_API_KEY,
        )
}
