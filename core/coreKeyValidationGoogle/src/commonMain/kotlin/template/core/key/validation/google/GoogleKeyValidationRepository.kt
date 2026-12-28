package template.core.key.validation.google

import org.koin.core.annotation.Factory
import template.core.common.CoreResult
import template.core.googlesdk.GoogleBuildConfig
import template.core.key.validation.api.KeyValidationRepository

@Factory
internal class GoogleKeyValidationRepository : KeyValidationRepository {
    override suspend fun validateCredentials(): CoreResult<Unit> =
        if (GoogleBuildConfig.GOOGLE_MAPS_API_KEY.isBlank()) {
            CoreResult.Failure(Exception("Google Maps API key is missing"))
        } else {
            CoreResult.Success(Unit)
        }
}
