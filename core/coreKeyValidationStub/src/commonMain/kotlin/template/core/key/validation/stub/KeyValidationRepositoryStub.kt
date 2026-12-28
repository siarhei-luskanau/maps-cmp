package template.core.key.validation.stub

import org.koin.core.annotation.Factory
import template.core.common.CoreResult
import template.core.key.validation.api.KeyValidationRepository

@Factory
class KeyValidationRepositoryStub : KeyValidationRepository {
    override suspend fun validateCredentials(): CoreResult<Unit> = CoreResult.Success(Unit)
}
