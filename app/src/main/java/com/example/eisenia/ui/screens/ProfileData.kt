package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.eisenia.R

// ───────────────────────────────────────────────────────────────
// Una sola fuente de verdad para el perfil.
// (Modo oscuro e idioma viven en AppSettings, en ui/theme.)
// ───────────────────────────────────────────────────────────────
object ProfileStore {
    // Datos personales (Mi información)
    var name by mutableStateOf("Valentina Rivera")
    var email by mutableStateOf("valentina.eco@eisenia.com")
    var phone by mutableStateOf("")
    var location by mutableStateOf("")
    var photo by mutableStateOf<String?>(null)      // foto de perfil (Base64), null = la de Eisenia
    const val appVersion = "1.4.2 (2024)"

    // Seguridad
    var biometric by mutableStateOf(true)

    // Notificaciones
    var pushEnabled by mutableStateOf(true)
    var emailEnabled by mutableStateOf(false)
    var criticalAlerts by mutableStateOf(true)
    var maintenanceReminders by mutableStateOf(true)
    var maxTemp by mutableFloatStateOf(35f)
    var minHumidity by mutableFloatStateOf(48f)

    // Preferencias de la app
    var suggestions by mutableStateOf(true)

    // Al cambiar de usuario: datos personales y preferencias vuelven a su valor inicial
    // (nombre y correo vienen de la cuenta de Firebase, no se tocan aquí)
    fun reset() {
        phone = ""
        location = ""
        photo = null
        pushEnabled = true
        emailEnabled = false
        criticalAlerts = true
        maintenanceReminders = true
        maxTemp = 35f
        minHumidity = 48f
        suggestions = true
    }
}

// ───────────────────────────────────────────────────────────────
// Logros (los textos son recursos, así se traducen solos)
// ───────────────────────────────────────────────────────────────
data class Achievement(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val icon: ImageVector,
    val points: Int,
    val goal: Int,       // cuánto hay que lograr (1 = logro de una sola vez)
    val progress: Int    // cuánto lleva
) {
    val unlocked: Boolean get() = progress >= goal
    val fraction: Float get() = (progress.toFloat() / goal).coerceIn(0f, 1f)
}

object AchievementStore {
    // Cada logro se calcula con TUS datos: un perfil nuevo empieza sin logros.
    val all: List<Achievement>
        get() {
            val compostas = CompostStore.all
            val completedGuides = compostas.count { it.guideStep >= guideStepsFor(it.method).size }
            val notes = LogStore.notes
            val applications = notes.count { it.type == NoteType.APPLICATION }

            val base = listOf(
                Achievement("primera_composta", R.string.ach_primera_composta, R.string.ach_primera_composta_d, Icons.Filled.Eco, 100, 1, compostas.size),
                Achievement("compostero_activo", R.string.ach_compostero_activo, R.string.ach_compostero_activo_d, Icons.Filled.Recycling, 150, 3, compostas.size),
                Achievement("primera_cosecha", R.string.ach_primera_cosecha, R.string.ach_primera_cosecha_d, Icons.Filled.Agriculture, 300, 1, completedGuides),
                Achievement("voz_comunidad", R.string.ach_voz_comunidad, R.string.ach_voz_comunidad_d, Icons.Filled.Forum, 200, 1, 0),            // TODO: contar publicaciones reales
                Achievement("clima_perfecto", R.string.ach_clima_perfecto, R.string.ach_clima_perfecto_d, Icons.Filled.Thermostat, 500, 7, 0),   // TODO: requiere historial del sensor
                Achievement("racha_30", R.string.ach_racha_30, R.string.ach_racha_30_d, Icons.Filled.LocalFireDepartment, 400, 30, 0),           // TODO: días seguidos de actividad
                Achievement("humedad_experta", R.string.ach_humedad_experta, R.string.ach_humedad_experta_d, Icons.Filled.WaterDrop, 200, 5, 0), // TODO: requiere historial del sensor
                Achievement("bitacora_dia", R.string.ach_bitacora_dia, R.string.ach_bitacora_dia_d, Icons.Filled.EditNote, 150, 10, notes.size),
                Achievement("aprendiz", R.string.ach_aprendiz, R.string.ach_aprendiz_d, Icons.Filled.School, 150, 3, completedGuides),
                Achievement("mentor_eco", R.string.ach_mentor_eco, R.string.ach_mentor_eco_d, Icons.Filled.Groups, 200, 10, 0),                  // TODO: contar respuestas reales
                Achievement("huerto_feliz", R.string.ach_huerto_feliz, R.string.ach_huerto_feliz_d, Icons.Filled.Yard, 250, 1, applications)
            )
            val pointsSoFar = base.filter { it.unlocked }.sumOf { it.points }
            return base + Achievement(
                "leyenda", R.string.ach_leyenda, R.string.ach_leyenda_d, Icons.Filled.EmojiEvents, 500, 2000, pointsSoFar
            )
        }

    val unlocked: List<Achievement> get() = all.filter { it.unlocked }
    val pending: List<Achievement> get() = all.filter { !it.unlocked }.sortedByDescending { it.fraction }
    val ecoPoints: Int get() = unlocked.sumOf { it.points }
}
