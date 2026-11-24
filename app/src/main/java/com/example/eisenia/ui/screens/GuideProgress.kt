package com.example.eisenia.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf

// Guarda el paso actual de la guía de cada composta (persiste aunque se cierre la app).
// Si el valor guardado es igual al total de pasos, la guía está terminada (100%).
object GuideProgress {
    private const val PREFS = "eisenia_guide_progress"
    private val steps = mutableStateMapOf<String, Int>()
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        p.all.forEach { (key, value) -> if (value is Int) steps[key] = value }
    }

    // Paso guardado (0 = primer paso). Si no hay nada guardado, devuelve `default`
    fun get(key: String, default: Int = 0): Int = steps[key] ?: default

    fun set(key: String, step: Int) {
        steps[key] = step
        prefs?.edit()?.putInt(key, step)?.apply()
        CloudSync.saveGuide(key, step)
    }

    // Lo que llega de la nube reemplaza el avance local
    fun replaceFromCloud(map: Map<String, Int>) {
        steps.clear()
        steps.putAll(map)
        prefs?.edit()?.clear()?.apply()
        map.forEach { (key, value) -> prefs?.edit()?.putInt(key, value)?.apply() }
    }

    fun reset(key: String) = set(key, 0)

    // Borra el avance de una composta eliminada
    fun remove(key: String) {
        steps.remove(key)
        prefs?.edit()?.remove(key)?.apply()
        CloudSync.removeGuide(key)
    }
}