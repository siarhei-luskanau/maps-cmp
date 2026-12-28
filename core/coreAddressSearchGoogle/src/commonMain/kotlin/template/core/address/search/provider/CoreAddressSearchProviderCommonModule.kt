package template.core.address.search.provider

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import template.core.googlesdk.CoreGoogleSdkCommonModule

@Module(includes = [CoreGoogleSdkCommonModule::class])
@ComponentScan(value = ["template.core.address.search.google"])
class CoreAddressSearchProviderCommonModule
