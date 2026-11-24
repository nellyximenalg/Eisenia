package com.example.eisenia.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

enum class AppLanguage(val tag: String, val label: String) {
    ES("es", "Español"),
    EN("en", "English"),
    PT("pt", "Português")
}

/**
 * Ajustes globales de la app (modo oscuro e idioma).
 * Son estados de Compose: al cambiarlos, toda la UI se redibuja sola.
 * Se guardan en SharedPreferences para que sobrevivan al cerrar la app.
 */
object AppSettings {
    private const val PREFS = "eisenia_settings"
    private const val KEY_DARK = "dark_mode"
    private const val KEY_LANG = "language"

    var darkMode by mutableStateOf(false)
        private set
    var language by mutableStateOf(AppLanguage.ES)
        private set

    private var prefs: SharedPreferences? = null

    // Llamar una vez en MainActivity.onCreate
    fun init(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        darkMode = p.getBoolean(KEY_DARK, false)
        val saved = p.getString(KEY_LANG, null)
        language = AppLanguage.entries.firstOrNull { it.tag == saved }
            ?: AppLanguage.entries.firstOrNull { it.tag == Locale.getDefault().language }
                    ?: AppLanguage.ES
    }

    fun changeDarkMode(value: Boolean) {
        darkMode = value
        prefs?.edit()?.putBoolean(KEY_DARK, value)?.apply()
    }

    fun changeLanguage(value: AppLanguage) {
        language = value
        prefs?.edit()?.putString(KEY_LANG, value.tag)?.apply()
    }
}