package template.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.plugin.module.dsl.koinConfiguration
import template.navigation.NavApp

@Composable
fun KoinApp() =
    KoinApplication(
        configuration = koinConfiguration<DiKoinApplication>(),
    ) {
        NavApp()
    }

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_NO)
@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
internal fun KoinAppPreview() = KoinApp()
