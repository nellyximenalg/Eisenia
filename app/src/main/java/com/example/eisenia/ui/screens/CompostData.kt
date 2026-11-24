package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import com.example.eisenia.R
import kotlin.math.roundToInt

data class Task(val title: String, val done: Boolean = false)

data class UpcomingTask(
    val category: String,
    val title: String,
    val description: String,
    val whenLabel: String,
    val urgent: Boolean
)

data class Composta(
    val id: String,
    val name: String,
    val method: CompostMethod,
    @DrawableRes val image: Int,
    val startedLabel: String,
    val initialStep: Int,               // paso de la guía (0 = paso 1) en el que arranca el ejemplo
    val totalDays: Int,
    val temp: Float,
    val tempOk: Boolean,
    val humidity: Int,
    val humidityOk: Boolean,
    val tasks: List<Task>,
    val startShort: String,
    val endShort: String,
    val moodTitle: String,              // mensaje de Estado mientras la guía va a la mitad
    val moodMessage: String,
    val tempSeries: List<Float>,        // 7 valores: 08:00, 10:00 ... 20:00
    val humiditySeries: List<Float>,    // 7 valores
    val upcoming: List<UpcomingTask>,
    val tip: String,
    val alert: String?,                 // null = no mostrar alerta
    val lastLog: String,
    val lastLogAgo: String,
    val location: String = "",            // dónde está (solo las que tú creas)
    val startMillis: Long = 0L            // cuándo la creaste (para recordatorios)
)

// ─────────────────────────────────────────────────────────────
//  Datos que dependen del avance en la guía paso a paso
//  (se actualizan solos cuando cambias de paso)
// ─────────────────────────────────────────────────────────────

// Pasos COMPLETADOS de la guía (0 = ninguno). Si es igual al total de pasos, la guía está terminada
val Composta.guideStep: Int
    get() = GuideProgress.get(id, initialStep)

val Composta.isCompleted: Boolean
    get() = guideStep >= guideStepsFor(method).size

// Misma fórmula que muestra la guía: 4 pasos completados de 8 = 50%
val Composta.completedPercent: Int
    get() {
        val total = guideStepsFor(method).size
        return (guideStep.coerceIn(0, total) * 100f / total).roundToInt()
    }

val Composta.progress: Float
    get() = completedPercent / 100f

val Composta.dayLabel: String
    get() {
        val day = (completedPercent * totalDays / 100f).roundToInt().coerceIn(1, totalDays)
        return "Día $day/$totalDays"
    }

val Composta.phase: String
    get() {
        val s = guideStep
        if (s >= guideStepsFor(method).size) return "Completada"
        return when (method) {
            CompostMethod.TRADICIONAL -> when {
                s <= 3 -> "Inicial"
                s == 4 -> "Mesófila"
                s == 5 -> "Termófila"
                s == 6 -> "Maduración"
                else -> "Cosecha"
            }
            CompostMethod.VERMI -> when {
                s <= 2 -> "Preparación"
                s <= 6 -> "Activa"
                else -> "Cosecha"
            }
            CompostMethod.SECA -> when {
                s <= 3 -> "Inicial"
                s <= 6 -> "Descomposición"
                else -> "Cosecha"
            }
        }
    }

val Composta.happyTitle: String
    get() = when {
        isCompleted -> "¡Tu composta está lista!"
        guideStep <= 1 -> "Tu composta va empezando"
        else -> moodTitle
    }

val Composta.happyMessage: String
    get() = when {
        isCompleted -> "Completaste todos los pasos. Revisa las recomendaciones de uso para aprovechar tu abono."
        guideStep <= 1 -> "Sigue la guía paso a paso para preparar tu composta."
        else -> moodMessage
    }

// ─────────────────────────────────────────────────────────────
//  Compostas de ejemplo
// ─────────────────────────────────────────────────────────────
val sampleCompostas = listOf(
    Composta(
        id = "jardin",
        name = "Mi Composta Jardín",
        method = CompostMethod.TRADICIONAL,
        image = R.drawable.dashboard_compost,
        startedLabel = "Iniciado el 12 de Mayo",
        initialStep = 5,
        totalDays = 60,
        temp = 55.4f, tempOk = true,
        humidity = 62, humidityOk = false,
        tasks = listOf(
            Task("Voltear la pila de composta"),
            Task("Añadir material seco (cartón/hojas)", done = true),
            Task("Verificar humedad del núcleo")
        ),
        startShort = "12 MAY",
        endShort = "11 JUL",
        moodTitle = "¡Tu composta está feliz!",
        moodMessage = "La actividad microbiana es alta. No olvides voltearla mañana.",
        tempSeries = listOf(45f, 48f, 52f, 56f, 55f, 51f, 47f),
        humiditySeries = listOf(66f, 65f, 64f, 63f, 62f, 60f, 58f),
        upcoming = listOf(
            UpcomingTask(
                "HUMEDAD BAJA", "Rociar agua con aspersor",
                "Mantén la mezcla húmeda como una esponja escurrida.", "Hoy", true
            ),
            UpcomingTask(
                "MANTENIMIENTO", "Voltear la composta",
                "Asegura la oxigenación para evitar malos olores.", "Mañana", false
            )
        ),
        tip = "Si notas un olor fuerte, añade más material 'café' como hojas secas o cartón para balancear el nitrógeno.",
        alert = "Sensor de CO2 reporta niveles inusuales. Revisa la ventilación.",
        lastLog = "Agregué restos de poda verde y cáscaras de cítricos. Mezclé la capa superior.",
        lastLogAgo = "Hace 2 días"
    ),
    Composta(
        id = "vermi",
        name = "Vermicomposta Balcón",
        method = CompostMethod.VERMI,
        image = R.drawable.dashboard_vermi,
        startedLabel = "Iniciado el 3 de Septiembre",
        initialStep = 4,
        totalDays = 60,
        temp = 22.5f, tempOk = true,
        humidity = 75, humidityOk = true,
        tasks = listOf(
            Task("Alimentar a las lombrices"),
            Task("Revisar el lixiviado"),
            Task("Remover la capa superior", done = true)
        ),
        startShort = "03 SEP",
        endShort = "02 NOV",
        moodTitle = "¡Tus lombrices están felices!",
        moodMessage = "Están comiendo bien. Recuerda picar los restos en trozos pequeños.",
        tempSeries = listOf(20f, 21f, 22f, 23f, 24f, 23f, 22f),
        humiditySeries = listOf(76f, 75f, 75f, 74f, 75f, 76f, 75f),
        upcoming = listOf(
            UpcomingTask(
                "ALIMENTACIÓN", "Agregar restos de cocina",
                "Entierra restos picados en un rincón del contenedor.", "Hoy", false
            ),
            UpcomingTask(
                "MANTENIMIENTO", "Remover la capa superior",
                "Airea suavemente para evitar malos olores.", "Mañana", false
            )
        ),
        tip = "Si ves moscas pequeñas, cubre los restos con cartón húmedo y evita los cítricos.",
        alert = null,
        lastLog = "Agregué cáscaras de plátano y café molido. Las lombrices están activas.",
        lastLogAgo = "Hace 1 día"
    ),
    Composta(
        id = "seca",
        name = "Composta Seca Huerto",
        method = CompostMethod.SECA,
        image = R.drawable.dashboard_seca,
        startedLabel = "Iniciado el 20 de Octubre",
        initialStep = 2,
        totalDays = 60,
        temp = 28f, tempOk = true,
        humidity = 35, humidityOk = false,
        tasks = listOf(
            Task("Rociar con agua"),
            Task("Voltear la pila"),
            Task("Cubrir con malla", done = true)
        ),
        startShort = "20 OCT",
        endShort = "19 DIC",
        moodTitle = "Tu composta va tomando forma",
        moodMessage = "Mantén el material apenas húmedo y sigue los pasos de la guía.",
        tempSeries = listOf(26f, 27f, 28f, 29f, 30f, 29f, 28f),
        humiditySeries = listOf(40f, 38f, 37f, 36f, 35f, 35f, 34f),
        upcoming = listOf(
            UpcomingTask(
                "HUMEDAD BAJA", "Rociar agua con aspersor",
                "El material debe estar apenas húmedo, sin que escurra.", "Hoy", true
            ),
            UpcomingTask(
                "MANTENIMIENTO", "Voltear la pila",
                "Hazlo cada 2 o 3 semanas para airearla.", "En 10 días", false
            )
        ),
        tip = "Si la pila se ve muy seca, agrega un poco de restos verdes y rocía agua.",
        alert = null,
        lastLog = "Armé las capas con hojas secas y cartón triturado.",
        lastLogAgo = "Hace 3 días"
    )
)

fun findComposta(id: String?): Composta =
    CompostStore.find(id) ?: sampleCompostas.first()