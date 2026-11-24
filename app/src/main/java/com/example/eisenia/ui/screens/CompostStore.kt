package com.example.eisenia.ui.screens

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.eisenia.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

// ───────────────────────────────────────────────────────────────
// Compostas de la app = las de ejemplo + las que tú creas.
// Las creadas se guardan en el teléfono y aparecen en el Dashboard.
// ───────────────────────────────────────────────────────────────
data class CompostaInfo(val name: String, val methodId: String, val startMillis: Long, val location: String)
data class CompostaRecord(val id: String, val info: CompostaInfo)

object CompostStore {
    private val created = mutableStateListOf<Composta>()
    private val meta = mutableMapOf<String, CompostaInfo>()      // datos mínimos de cada composta creada

    // Id de la composta recién creada: el Dashboard se desliza a ella y avisa, y luego lo limpia
    var justCreatedId by mutableStateOf<String?>(null)
        private set
    fun consumeCreated() { justCreatedId = null }

    // Las compostas del usuario (un perfil nuevo empieza vacío)
    val all: List<Composta> get() = created.toList()

    fun find(id: String?): Composta? = all.firstOrNull { it.id == id }

    // Ya no se guarda en el teléfono: las compostas viven en Firestore (CloudSync) y Firestore
    // guarda una copia local para que funcione sin internet.
    fun init(context: Context) { }

    // Para el proceso en segundo plano (arma una composta a partir de sus datos guardados)
    fun build(id: String, info: CompostaInfo): Composta = buildComposta(id, info)

    // Lo que llega de la nube reemplaza la lista local
    fun replaceFromCloud(records: List<CompostaRecord>) {
        created.clear()
        meta.clear()
        records.forEach { record ->
            meta[record.id] = record.info
            created.add(buildComposta(record.id, record.info))
        }
    }

    // Crea la composta y la deja lista en el Dashboard con la guía en 0%
    fun create(name: String, method: CompostMethod, startMillis: Long, location: String): Composta {
        val id = "c_" + UUID.randomUUID().toString().take(8)
        val info = CompostaInfo(name, method.id, startMillis, location)
        meta[id] = info
        GuideProgress.set(id, 0)                      // empieza en el paso 1, nada completado
        val composta = buildComposta(id, info)
        created.add(composta)
        justCreatedId = id
        CloudSync.saveComposta(id, info)
        return composta
    }

    // Solo las que tú creas se pueden eliminar (las de ejemplo no)
    fun isCreated(id: String): Boolean = created.any { it.id == id }

    // Elimina la composta y todo lo suyo: avance de la guía, notas de la bitácora y estado del sensor
    fun delete(id: String) {
        if (!isCreated(id)) return
        created.removeAll { it.id == id }
        meta.remove(id)
        CloudSync.deleteComposta(id)
        GuideProgress.remove(id)
        LogStore.deleteForComposta(id)
        SensorStore.setOnline(id)
    }

    // ── Construye una Composta nueva a partir de lo que elegiste en Configuración ──
    private fun buildComposta(id: String, info: CompostaInfo): Composta {
        val method = CompostMethod.fromId(info.methodId)
        val es = Locale("es")
        val start = Instant.ofEpochMilli(info.startMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val totalDays = 60
        val end = start.plusDays(totalDays.toLong())

        fun month(d: LocalDate) = d.month.getDisplayName(TextStyle.FULL, es).replaceFirstChar { it.uppercase() }
        fun short(d: LocalDate) =
            "%02d %s".format(d.dayOfMonth, d.month.getDisplayName(TextStyle.SHORT, es).replace(".", "").uppercase())

        val (image, temp, humidity) = when (method) {
            CompostMethod.TRADICIONAL -> Triple(R.drawable.dashboard_compost, 25f, 60)
            CompostMethod.VERMI -> Triple(R.drawable.dashboard_vermi, 22f, 70)
            CompostMethod.SECA -> Triple(R.drawable.dashboard_seca, 24f, 45)
        }
        val tasks = when (method) {
            CompostMethod.TRADICIONAL -> listOf("Reunir material verde y café", "Armar las capas", "Verificar humedad del núcleo")
            CompostMethod.VERMI -> listOf("Preparar la cama de lombrices", "Soltar las lombrices", "Revisar la humedad")
            CompostMethod.SECA -> listOf("Juntar hojas secas y cartón", "Triturar el material", "Armar las capas")
        }.map { Task(it) }

        return Composta(
            id = id,
            name = info.name,
            method = method,
            image = image,
            startedLabel = "Iniciado el ${start.dayOfMonth} de ${month(start)}",
            initialStep = 0,
            totalDays = totalDays,
            temp = temp, tempOk = true,
            humidity = humidity, humidityOk = true,
            tasks = tasks,
            startShort = short(start),
            endShort = short(end),
            moodTitle = "Tu composta va tomando forma",
            moodMessage = "Sigue los pasos de la guía y márcalos al completarlos.",
            tempSeries = List(7) { temp },
            humiditySeries = List(7) { humidity.toFloat() },
            upcoming = listOf(
                UpcomingTask(
                    "GUÍA", "Sigue el paso 1 de la guía",
                    "Abre la guía paso a paso y marca cada paso cuando lo completes.", "Hoy", false
                )
            ),
            tip = "Marca cada paso de la guía al terminarlo para ver cómo avanza tu composta.",
            alert = null,
            lastLog = "Aún no hay notas. Registra la primera en la bitácora.",
            lastLogAgo = "Sin notas",
            location = info.location,
            startMillis = info.startMillis
        )
    }
}
