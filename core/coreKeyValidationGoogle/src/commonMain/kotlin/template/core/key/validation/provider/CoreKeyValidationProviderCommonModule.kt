package template.core.key.validation.provider

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module
@ComponentScan(value = ["template.core.key.validation.google"])
class CoreKeyValidationProviderCommonModule
