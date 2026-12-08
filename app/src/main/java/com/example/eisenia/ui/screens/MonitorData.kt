package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import com.example.eisenia.R

data class MonitorInfo(
    val signal: Int,                       // % de señal del sensor
    val battery: Int,                      // % de batería del sensor
    val lastReadingMin: Int,               // minutos desde la última lectura ("hace 2 min")
    @StringRes val recommendation: Int     // id del texto de "Recomendación Actual"
)

fun monitorInfoFor(compostaId: String): MonitorInfo = when (compostaId) {
    "jardin" -> MonitorInfo(
        signal = 85, battery = 78, lastReadingMin = 2,
        recommendation = R.string.mon_rec_jardin
    )
    "vermi" -> MonitorInfo(
        signal = 92, battery = 91, lastReadingMin = 1,
        recommendation = R.string.mon_rec_vermi
    )
    "seca" -> MonitorInfo(
        signal = 72, battery = 45, lastReadingMin = 5,
        recommendation = R.string.mon_rec_seca
    )
    else -> MonitorInfo(
        signal = 80, battery = 80, lastReadingMin = 2,
        recommendation = R.string.mon_rec_default
    )
}
