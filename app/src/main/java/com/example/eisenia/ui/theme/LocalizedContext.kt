package com.example.eisenia.ui.theme

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

// Contexto con el idioma elegido en la app (para textos fuera de pantalla: notificaciones, alertas…)
fun localizedContext(base: Context): Context {
    val config = Configuration(base.resources.configuration)
    config.setLocale(Locale.forLanguageTag(AppSettings.language.tag))
    return base.createConfigurationContext(config)
}
