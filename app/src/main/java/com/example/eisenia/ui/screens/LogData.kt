package com.example.eisenia.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

// ───────────────────────────────────────────────────────────────
// BITÁCORA = tus propias notas sobre tus compostas.
// Cada nota tiene un tipo, una composta y (opcional) mediciones.
// ───────────────────────────────────────────────────────────────

enum class NoteType(@StringRes val labelRes: Int, val icon: ImageVector) {
    FEEDING(R.string.lg_type_feeding, Icons.Filled.Restaurant),        // Alimentación (residuos que agregas)
    WATERING(R.string.lg_type_watering, Icons.Filled.WaterDrop),       // Riego / humedad
    TURNING(R.string.lg_type_turning, Icons.Filled.Autorenew),         // Volteo / mezcla
    MEASUREMENT(R.string.lg_type_measurement, Icons.Filled.Thermostat),// Medición
    OBSERVATION(R.string.lg_type_observation, Icons.Filled.Visibility),// Observación
    APPLICATION(R.string.lg_type_application, Icons.Filled.Yard),      // Aplicación en el huerto
    HARVEST(R.string.lg_type_harvest, Icons.Filled.Agriculture),       // Cosecha de humus
    PROBLEM(R.string.lg_type_problem, Icons.Filled.Warning);           // Problema (olor, plagas...)

    // ¿Este tipo pide temperatura y humedad? ¿Pide cantidad en kg?
    val usesMeasurements: Boolean get() = this == MEASUREMENT
    val usesAmount: Boolean get() = this == FEEDING || this == HARVEST
}

// Colores por tipo (respetan modo claro/oscuro)
val NoteType.accent: Color
    get() = when (this) {
        NoteType.FEEDING, NoteType.APPLICATION -> EiseniaGreen
        NoteType.WATERING -> if (AppSettings.darkMode) Color(0xFF8DB4F7) else Color(0xFF2F6BD7)
        NoteType.TURNING, NoteType.HARVEST -> EiseniaAmberText
        NoteType.MEASUREMENT -> if (AppSettings.darkMode) Color(0xFFC3A8F0) else Color(0xFF6B4BA8)
        NoteType.OBSERVATION -> EiseniaGray
        NoteType.PROBLEM -> EiseniaDangerText
    }

val NoteType.softBg: Color
    get() = when (this) {
        NoteType.FEEDING, NoteType.APPLICATION -> EiseniaGreenLight
        NoteType.WATERING -> EiseniaSoftBlue
        NoteType.TURNING, NoteType.HARVEST -> EiseniaSoftAmber
        NoteType.MEASUREMENT -> EiseniaSoftPurple
        NoteType.OBSERVATION -> EiseniaField
        NoteType.PROBLEM -> EiseniaSoftRed
    }

data class LogNote(
    val id: String,
    val compostaId: String,
    val type: NoteType,
    val title: String,
    val text: String,
    val timestamp: Long,
    val temp: Float? = null,       // °C (solo Medición)
    val humidity: Int? = null,     // %  (solo Medición)
    val amountKg: Float? = null    // kg (Alimentación / Cosecha)
)

object LogStore {
    // Lista observable: cualquier pantalla que la lea se actualiza sola
    val notes = mutableStateListOf<LogNote>()

    // Ya no se guarda en el teléfono: las notas viven en Firestore (CloudSync) y Firestore
    // guarda una copia local para que funcione sin internet.
    fun init(context: Context) { }

    // Lo que llega de la nube reemplaza la lista local
    fun replaceFromCloud(list: List<LogNote>) {
        notes.clear()
        notes.addAll(list)
    }

    val sorted: List<LogNote> get() = notes.sortedByDescending { it.timestamp }

    fun byId(id: String?): LogNote? = notes.firstOrNull { it.id == id }
    fun latestFor(compostaId: String): LogNote? =
        notes.filter { it.compostaId == compostaId }.maxByOrNull { it.timestamp }

    fun add(note: LogNote) { notes.add(note); CloudSync.saveNote(note) }
    fun update(note: LogNote) {
        val i = notes.indexOfFirst { it.id == note.id }
        if (i >= 0) notes[i] = note else notes.add(note)
        CloudSync.saveNote(note)
    }
    fun delete(id: String) { notes.removeAll { it.id == id }; CloudSync.deleteNote(id) }
    // Al eliminar una composta se borran también sus notas
    fun deleteForComposta(compostaId: String) {
        val ids = notes.filter { it.compostaId == compostaId }.map { it.id }
        notes.removeAll { it.compostaId == compostaId }
        ids.forEach { CloudSync.deleteNote(it) }
    }

    // ── Estadísticas para el resumen ──
    val thisWeekCount: Int
        get() {
            val weekAgo = System.currentTimeMillis() - 7L * DAY_MS
            return notes.count { it.timestamp >= weekAgo }
        }
    val compostasWithNotes: Int get() = notes.map { it.compostaId }.distinct().size
    // Días desde el último volteo (null si nunca has anotado uno)
    val daysSinceLastTurn: Int?
        get() = notes.filter { it.type == NoteType.TURNING }.maxByOrNull { it.timestamp }
            ?.let { ((System.currentTimeMillis() - it.timestamp) / DAY_MS).toInt() }

    // Notas de ejemplo, coherentes con las 3 compostas de la app
    fun seedNotes(): List<LogNote> {
        val now = System.currentTimeMillis()
        fun ago(days: Int, hours: Int = 0) = now - days * DAY_MS - hours * 3_600_000L
        return listOf(
            LogNote("seed1", "vermi", NoteType.FEEDING, "Cáscaras de plátano y café",
                "Agregué cáscaras de plátano y café molido. Las lombrices están activas.", ago(1), amountKg = 0.4f),
            LogNote("seed2", "jardin", NoteType.TURNING, "Volteé la pila",
                "Mezclé la capa superior con restos de poda verde y cáscaras de cítricos.", ago(2)),
            LogNote("seed3", "jardin", NoteType.MEASUREMENT, "Revisión de parámetros",
                "La temperatura está bien, pero la humedad quedó un poco baja. Toca regar.", ago(3, 2), temp = 55.4f, humidity = 62),
            LogNote("seed4", "seca", NoteType.OBSERVATION, "Armé las capas",
                "Armé las capas con hojas secas y cartón triturado.", ago(3)),
            LogNote("seed5", "vermi", NoteType.OBSERVATION, "Lombrices en la capa media",
                "Vi varias lombrices Eisenia cerca del material nuevo. Sin olores raros.", ago(4)),
            LogNote("seed6", "seca", NoteType.WATERING, "Rocié con agua",
                "La humedad estaba en 35%. Rocié ligeramente y cubrí con malla transpirable.", ago(5), humidity = 35)
        )
    }

    private const val DAY_MS = 24L * 60 * 60 * 1000
}

// ───────────────────────────────────────────────────────────────
// Fechas legibles (respetan el idioma elegido)
// ───────────────────────────────────────────────────────────────

// "Hace 2 días", "Hace 3 h"…
@Composable
fun relativeAgo(timestamp: Long): String {
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0L)
    val minutes = diff / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> stringResource(R.string.lg_ago_now)
        minutes < 60L -> stringResource(R.string.lg_ago_minutes, minutes.toInt())
        hours < 24L -> stringResource(R.string.lg_ago_hours, hours.toInt())
        days == 1L -> stringResource(R.string.lg_ago_day)
        else -> stringResource(R.string.lg_ago_days, days.toInt())
    }
}

// "Hoy, 10:30 AM", "Ayer, 08:15 AM", "24 ago, 09:00 AM"
@Composable
fun noteDateLabel(timestamp: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    val time = SimpleDateFormat("h:mm a", locale).format(Date(timestamp))
    val daysAgo = Math.round((startOfDay(System.currentTimeMillis()) - startOfDay(timestamp)) / 86_400_000.0).toInt()
    return when (daysAgo) {
        0 -> stringResource(R.string.lg_today) + ", " + time
        1 -> stringResource(R.string.lg_yesterday) + ", " + time
        else -> SimpleDateFormat("d MMM, h:mm a", locale).format(Date(timestamp))
    }
}

private fun startOfDay(time: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = time
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}
