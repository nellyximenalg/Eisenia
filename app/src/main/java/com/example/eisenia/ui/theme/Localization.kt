package com.example.eisenia.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun ProvideAppLocale(content: @Composable () -> Unit) {
    val base: Context = LocalContext.current
    val baseConfig: Configuration = LocalConfiguration.current
    val language = AppSettings.language

    // Misma configuración que la actual, pero con el idioma elegido
    val config: Configuration = remember(baseConfig, language) {
        Configuration(baseConfig).apply {
            setLocale(Locale.forLanguageTag(language.tag))
        }
    }

    val localized: Context = remember(base, config) {
        val localizedResources: Resources = base.createConfigurationContext(config).resources
        object : ContextWrapper(base) {
            override fun getResources(): Resources = localizedResources
        }
    }

    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides config
    ) {
        content()
    }
}