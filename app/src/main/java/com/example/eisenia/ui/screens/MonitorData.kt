package com.example.eisenia.ui.screens

data class MonitorInfo(
    val signal: Int,            // % de señal del sensor
    val battery: Int,           // % de batería del sensor
    val lastReading: String,    // "hace 2 min"
    val recommendation: String  // texto de "Recomendación Actual"
)

fun monitorInfoFor(compostaId: String): MonitorInfo = when (compostaId) {
    "jardin" -> MonitorInfo(
        signal = 85, battery = 78, lastReading = "hace 2 min",
        recommendation = "La temperatura está en fase termofílica. Es un excelente momento para airear la mezcla y asegurar la descomposición uniforme. La humedad va bajando: rocía un poco de agua al voltear."
    )
    "vermi" -> MonitorInfo(
        signal = 92, battery = 91, lastReading = "hace 1 min",
        recommendation = "Las condiciones son ideales para tus lombrices: temperatura estable y humedad adecuada. Mantén la alimentación en porciones pequeñas."
    )
    "seca" -> MonitorInfo(
        signal = 72, battery = 45, lastReading = "hace 5 min",
        recommendation = "La humedad está baja para el proceso. Rocía agua hasta que el material quede apenas húmedo y vuelve a revisar en unas horas."
    )
    else -> MonitorInfo(
        signal = 80, battery = 80, lastReading = "hace 2 min",
        recommendation = "Tu composta funciona con normalidad."
    )
}