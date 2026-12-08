package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import kotlin.math.roundToInt

// Los textos viven en strings.xml (ES/EN/PT); aquí solo se guardan sus ids.
// "key" es el texto original en español: se usa para guardar si la tarea está hecha,
// así que NO lo cambies (si lo cambias, las tareas ya marcadas se pierden).
data class Task(val key: String, @StringRes val titleRes: Int, val done: Boolean = false)

data class UpcomingTask(
    @StringRes val categoryRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val whenRes: Int,
    val urgent: Boolean
)

data class Composta(
    val id: String,
    val name: String,
    val method: CompostMethod,
    @DrawableRes val image: Int,
    val startDay: Int, val startMonth: Int,   // fecha de inicio (mes 1-12)
    val endDay: Int, val endMonth: Int,       // fecha estimada de término
    val initialStep: Int,               // paso de la guía (0 = paso 1) en el que arranca el ejemplo
    val totalDays: Int,
    val temp: Float,
    val tempOk: Boolean,
    val humidity: Int,
    val humidityOk: Boolean,
    val tasks: List<Task>,
    @StringRes val moodTitleRes: Int,   // mensaje de Estado mientras la guía va a la mitad
    @StringRes val moodMessageRes: Int,
    val tempSeries: List<Float>,        // 7 valores: 08:00, 10:00 ... 20:00
    val humiditySeries: List<Float>,    // 7 valores
    val upcoming: List<UpcomingTask>,
    @StringRes val tipRes: Int,
    @StringRes val alertRes: Int?,      // null = no mostrar alerta
    @StringRes val lastLogRes: Int,
    val lastLogAgoDays: Int?,           // hace cuántos días (null = sin notas)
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


// Día actual del ciclo (se muestra como "Día 3/60")
val Composta.dayNumber: Int
    get() = (completedPercent * totalDays / 100f).roundToInt().coerceIn(1, totalDays)

val Composta.phaseRes: Int
    get() {
        val s = guideStep
        if (s >= guideStepsFor(method).size) return R.string.cd_phase_done
        return when (method) {
            CompostMethod.TRADICIONAL -> when {
                s <= 3 -> R.string.cd_phase_initial
                s == 4 -> R.string.cd_phase_meso
                s == 5 -> R.string.cd_phase_thermo
                s == 6 -> R.string.cd_phase_mature
                else -> R.string.cd_phase_harvest
            }
            CompostMethod.VERMI -> when {
                s <= 2 -> R.string.cd_phase_prep
                s <= 6 -> R.string.cd_phase_active
                else -> R.string.cd_phase_harvest
            }
            CompostMethod.SECA -> when {
                s <= 3 -> R.string.cd_phase_initial
                s <= 6 -> R.string.cd_phase_decomp
                else -> R.string.cd_phase_harvest
            }
        }
    }

val Composta.happyTitleRes: Int
    get() = when {
        isCompleted -> R.string.rc_ready
        guideStep <= 1 -> R.string.cd_happy_start_title
        else -> moodTitleRes
    }

val Composta.happyMessageRes: Int
    get() = when {
        isCompleted -> R.string.cd_happy_done_msg
        guideStep <= 1 -> R.string.cd_happy_start_msg
        else -> moodMessageRes
    }

// Fechas: se arman con el idioma de la app (mes completo y abreviado desde strings.xml)
private val MONTH_FULL = listOf(R.string.cd_month_1, R.string.cd_month_2, R.string.cd_month_3, R.string.cd_month_4, R.string.cd_month_5, R.string.cd_month_6,
    R.string.cd_month_7, R.string.cd_month_8, R.string.cd_month_9, R.string.cd_month_10, R.string.cd_month_11, R.string.cd_month_12)
private val MONTH_SHORT = listOf(R.string.cd_mshort_1, R.string.cd_mshort_2, R.string.cd_mshort_3, R.string.cd_mshort_4, R.string.cd_mshort_5, R.string.cd_mshort_6,
    R.string.cd_mshort_7, R.string.cd_mshort_8, R.string.cd_mshort_9, R.string.cd_mshort_10, R.string.cd_mshort_11, R.string.cd_mshort_12)

@Composable
fun Composta.startedLabel(): String = stringResource(R.string.cd_started_on, startDay, stringResource(MONTH_FULL[startMonth - 1]))

@Composable
fun Composta.startShort(): String = stringResource(R.string.cd_short_date, startDay, stringResource(MONTH_SHORT[startMonth - 1]))

@Composable
fun Composta.endShort(): String = stringResource(R.string.cd_short_date, endDay, stringResource(MONTH_SHORT[endMonth - 1]))

// ─────────────────────────────────────────────────────────────
//  Compostas de ejemplo
// ─────────────────────────────────────────────────────────────
val sampleCompostas = listOf(
    Composta(
        id = "jardin",
        name = "Mi Composta Jardín",
        method = CompostMethod.TRADICIONAL,
        image = R.drawable.dashboard_compost,
        initialStep = 5,
        totalDays = 60,
        temp = 55.4f, tempOk = true,
        humidity = 62, humidityOk = false,
        tasks = listOf(
            Task("Voltear la pila de composta", R.string.cd_task_turn_compost_pile),
            Task("Añadir material seco (cartón/hojas)", R.string.cd_task_add_dry, done = true),
            Task("Verificar humedad del núcleo", R.string.cd_task_check_core)
        ),
        startDay = 12, startMonth = 5, endDay = 11, endMonth = 7,
        moodTitleRes = R.string.cd_mood_garden_t,
        moodMessageRes = R.string.cd_mood_garden_m,
        tempSeries = listOf(45f, 48f, 52f, 56f, 55f, 51f, 47f),
        humiditySeries = listOf(66f, 65f, 64f, 63f, 62f, 60f, 58f),
        upcoming = listOf(
            UpcomingTask(
                R.string.cd_cat_low_moisture, R.string.cd_up_sprinkle,
                R.string.cd_updesc_moist, R.string.cd_when_today, true
            ),
            UpcomingTask(
                R.string.cd_cat_maintenance, R.string.cd_up_turn_compost,
                R.string.cd_updesc_oxygen, R.string.cd_when_tomorrow, false
            )
        ),
        tipRes = R.string.cd_tip_garden,
        alertRes = R.string.cd_alert_co2,
        lastLogRes = R.string.cd_log_garden,
        lastLogAgoDays = 2
    ),
    Composta(
        id = "vermi",
        name = "Vermicomposta Balcón",
        method = CompostMethod.VERMI,
        image = R.drawable.dashboard_vermi,
        initialStep = 4,
        totalDays = 60,
        temp = 22.5f, tempOk = true,
        humidity = 75, humidityOk = true,
        tasks = listOf(
            Task("Alimentar a las lombrices", R.string.cd_task_feed_worms),
            Task("Revisar el lixiviado", R.string.cd_task_check_leachate),
            Task("Remover la capa superior", R.string.cd_task_stir_top, done = true)
        ),
        startDay = 3, startMonth = 9, endDay = 2, endMonth = 11,
        moodTitleRes = R.string.cd_mood_vermi_t,
        moodMessageRes = R.string.cd_mood_vermi_m,
        tempSeries = listOf(20f, 21f, 22f, 23f, 24f, 23f, 22f),
        humiditySeries = listOf(76f, 75f, 75f, 74f, 75f, 76f, 75f),
        upcoming = listOf(
            UpcomingTask(
                R.string.cd_cat_feeding, R.string.cd_up_add_scraps,
                R.string.cd_updesc_bury, R.string.cd_when_today, false
            ),
            UpcomingTask(
                R.string.cd_cat_maintenance, R.string.cd_task_stir_top,
                R.string.cd_updesc_aerate, R.string.cd_when_tomorrow, false
            )
        ),
        tipRes = R.string.cd_tip_vermi,
        alertRes = null,
        lastLogRes = R.string.cd_log_vermi,
        lastLogAgoDays = 1
    ),
    Composta(
        id = "seca",
        name = "Composta Seca Huerto",
        method = CompostMethod.SECA,
        image = R.drawable.dashboard_seca,
        initialStep = 2,
        totalDays = 60,
        temp = 28f, tempOk = true,
        humidity = 35, humidityOk = false,
        tasks = listOf(
            Task("Rociar con agua", R.string.cd_task_sprinkle),
            Task("Voltear la pila", R.string.cd_task_turn_pile),
            Task("Cubrir con malla", R.string.cd_task_cover_mesh, done = true)
        ),
        startDay = 20, startMonth = 10, endDay = 19, endMonth = 12,
        moodTitleRes = R.string.cd_mood_shape_t,
        moodMessageRes = R.string.cd_mood_dry_m,
        tempSeries = listOf(26f, 27f, 28f, 29f, 30f, 29f, 28f),
        humiditySeries = listOf(40f, 38f, 37f, 36f, 35f, 35f, 34f),
        upcoming = listOf(
            UpcomingTask(
                R.string.cd_cat_low_moisture, R.string.cd_up_sprinkle,
                R.string.cd_updesc_damp, R.string.cd_when_today, true
            ),
            UpcomingTask(
                R.string.cd_cat_maintenance, R.string.cd_task_turn_pile,
                R.string.cd_updesc_every, R.string.cd_when_10days, false
            )
        ),
        tipRes = R.string.cd_tip_dry,
        alertRes = null,
        lastLogRes = R.string.cd_log_dry,
        lastLogAgoDays = 3
    )
)

fun findComposta(id: String?): Composta =
    CompostStore.find(id) ?: sampleCompostas.first()