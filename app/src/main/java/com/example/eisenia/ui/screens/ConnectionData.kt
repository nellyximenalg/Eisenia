package com.example.eisenia.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// ───────────────────────────────────────────────────────────────
// 1) INTERNET del teléfono (real): avisa cuando te quedas offline
// ───────────────────────────────────────────────────────────────
object NetworkMonitor {
    var isOnline by mutableStateOf(true)
        private set

    private var manager: ConnectivityManager? = null

    // Llamar una vez en MainActivity.onCreate
    fun init(context: Context) {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return
        manager = cm
        isOnline = computeOnline()
        runCatching {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) { isOnline = computeOnline() }
                override fun onLost(network: Network) { isOnline = false }
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    isOnline = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                }
            })
        }
    }

    // Botón "Reintentar conexión"
    fun recheck() { isOnline = computeOnline() }

    private fun computeOnline(): Boolean {
        val cm = manager ?: return true
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}

// ───────────────────────────────────────────────────────────────
// 2) SENSOR de cada composta (simulado hasta conectar el sensor real)
// ───────────────────────────────────────────────────────────────
object SensorStore {
    // Demo: el sensor de la composta seca está desconectado para que puedas ver el flujo.
    // Quita esa línea para que todos aparezcan conectados.
    private val offline = mutableStateMapOf("seca" to true)

    fun isOnline(compostaId: String): Boolean = offline[compostaId] != true
    fun setOnline(compostaId: String) { offline.remove(compostaId) }
    fun setOffline(compostaId: String) { offline[compostaId] = true }
}

// ───────────────────────────────────────────────────────────────
// 3) VALORES FUERA DE RANGO (usa tus umbrales de Perfil → Notificaciones)
// ───────────────────────────────────────────────────────────────
enum class RangeKind { TEMP, HUMIDITY }

data class RangeIssue(
    val kind: RangeKind,
    val high: Boolean,          // true = demasiado alto, false = demasiado bajo
    val valueText: String       // "45°C", "82%"
)

fun rangeIssuesFor(
    c: Composta,
    maxTemp: Float = ProfileStore.maxTemp,
    minHumidity: Float = ProfileStore.minHumidity
): List<RangeIssue> {
    val issues = mutableListOf<RangeIssue>()
    val hotMethod = c.method != CompostMethod.VERMI   // la composta caliente trabaja a 55 °C; la vermicomposta no

    // Temperatura
    val tempHigh = if (hotMethod) c.temp > 65f else c.temp > maxTemp
    if (tempHigh || !c.tempOk) {
        val high = tempHigh || c.temp >= (if (hotMethod) 55f else 25f)
        issues.add(RangeIssue(RangeKind.TEMP, high, "${"%.0f".format(c.temp)}°C"))
    }

    // Humedad
    val humLow = c.humidity < minHumidity
    val humHigh = c.humidity > 80
    if (humLow || humHigh || !c.humidityOk) {
        val high = if (humLow) false else if (humHigh) true else c.humidity >= 70
        issues.add(RangeIssue(RangeKind.HUMIDITY, high, "${c.humidity}%"))
    }
    return issues
}
