package template.di

import org.koin.dsl.koinApplication
import org.koin.plugin.module.dsl.koinConfiguration
import template.core.address.search.api.AddressSearchRepository
import template.core.key.validation.api.KeyValidationRepository
import template.core.map.route.api.MapRouteRepository
import template.ui.maps.view.api.MapsViewProvider
import kotlin.test.Test
import kotlin.test.assertTrue

internal class MapsProviderJvmTest {
    @Test
    fun resolvesSelectedProvider() {
        val koin = koinApplication(koinConfiguration<DiKoinApplication>()).koin
        val expectedPrefix = if (MapsProviderConfig.IS_GOOGLE_MAPS) "Google" else "Here"
        listOf(
            koin.get<AddressSearchRepository>(),
            koin.get<MapRouteRepository>(),
            koin.get<MapsViewProvider>(),
        ).forEach { assertTrue(it::class.simpleName.orEmpty().startsWith(expectedPrefix)) }
        koin.get<KeyValidationRepository>()
    }
}
