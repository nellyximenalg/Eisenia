package com.example.eisenia.ui.screens

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.example.eisenia.ui.theme.AppSettings
import com.example.eisenia.ui.theme.localizedContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.eisenia.R

enum class AlertType { URGENT, PENDING, DONE }

enum class AlertKind { TEMP, HUMIDITY, STRUCTURE, FEED, MAINTENANCE }

data class AlertItem(
    val id: String,
    val compostaId: String,
    val kind: AlertKind,
    val type: AlertType,
    val title: String,
    val message: String,
    val whenLabel: String,
    val hint: String = ""      // texto del banner cuando la alerta es urgente
)

data class TaskItem(
    val id: String,
    val compostaId: String,
    val title: String,
    val whenLabel: String,
    val today: Boolean,
    val done: Boolean = false,
    @StringRes val titleRes: Int = 0,   // si es distinto de 0 se muestra este texto traducido en lugar de title
    @StringRes val whenRes: Int = 0     // igual para whenLabel
)

// ───────────────────────────────────────────────────────────────
// Alertas y tareas de la app, calculadas con TUS datos
// (compostas, notas de la bitácora, avance de guías y umbrales del Perfil).
// ───────────────────────────────────────────────────────────────
object AlertStore {
    // Alertas vigentes (se recalculan solas cuando cambian tus datos)
    val notifications = mutableStateListOf<AlertItem>()

    // Recordatorios que se agregan desde la guía de uso (ej. "Aplicar composta a tus plantas")
    val extraTasks = mutableStateListOf<TaskItem>()

    private val taskDone = mutableStateMapOf<String, Boolean>()
    private var version by mutableIntStateOf(0)
    private var appContext: Context? = null
    private var started = false
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private const val TASK_PREFS = "eisenia_tasks"

    // Llamar una vez en MainActivity.onCreate
    fun init(context: Context) {
        if (started) return
        started = true
        appContext = context.applicationContext
        context.getSharedPreferences(TASK_PREFS, Context.MODE_PRIVATE).all.forEach { (key, value) ->
            if (value is Boolean) taskDone[key] = value
        }
        scope.launch {
            snapshotFlow {
                // Todo lo que, si cambia, obliga a recalcular las alertas
                listOf<Any>(
                    CompostStore.all,
                    LogStore.notes.toList(),
                    CompostStore.all.map { it.guideStep },
                    ProfileStore.maxTemp,
                    ProfileStore.minHumidity,
                    AppSettings.language,
                    version
                )
            }.collect { rebuild() }
        }
    }

    private fun rebuild() {
        val ctx = appContext ?: return
        val generated = AlertEngine.build(
            localizedContext(ctx),
            AlertEngine.Input(
                compostas = CompostStore.all,
                notes = LogStore.notes.toList(),
                guide = CompostStore.all.associate { it.id to it.guideStep },
                maxTemp = ProfileStore.maxTemp,
                minHumidity = ProfileStore.minHumidity
            )
        )
        val items = generated
            .filter { !AlertState.isDismissed(ctx, it.id) }
            .map { if (AlertState.isCompleted(ctx, it.id)) it.copy(type = AlertType.DONE) else it }
        notifications.clear()
        notifications.addAll(items)

        // Notificación del sistema para lo nuevo (respeta tus preferencias del Perfil)
        AppNotifications.notifyAlerts(
            ctx, items,
            push = ProfileStore.pushEnabled,
            critical = ProfileStore.criticalAlerts,
            maintenance = ProfileStore.maintenanceReminders
        )
    }

    // "Limpiar": las oculta por hoy
    fun clearAll() {
        val ctx = appContext ?: return
        notifications.forEach { AlertState.dismiss(ctx, it.id) }
        notifications.clear()
    }

    // "Marcar como completada"
    fun markDone(id: String) {
        val ctx = appContext ?: return
        AlertState.complete(ctx, id)
        version++
    }

    // ── Tareas: salen de las tareas de cada composta que creaste ──
    private fun taskId(compostaId: String, title: String) = "$compostaId:$title"

    val tasks: List<TaskItem>
        get() {
            val fromCompostas = CompostStore.all.flatMap { c ->
                c.tasks.map { t ->
                    val id = taskId(c.id, t.key)
                    TaskItem(id, c.id, "", "", today = true, done = taskDone[id] ?: t.done, titleRes = t.titleRes, whenRes = R.string.cd_when_today)
                }
            }
            val extras = extraTasks
                .filter { CompostStore.find(it.compostaId) != null }
                .map { it.copy(done = taskDone[it.id] ?: it.done) }
            return fromCompostas + extras
        }

    fun isTaskDone(compostaId: String, title: String, default: Boolean): Boolean =
        taskDone[taskId(compostaId, title)] ?: default

    fun setTaskDone(compostaId: String, title: String, done: Boolean) = setDone(taskId(compostaId, title), done)

    fun toggleTask(id: String) {
        val current = tasks.firstOrNull { it.id == id }?.done ?: false
        setDone(id, !current)
    }

    private fun setDone(id: String, done: Boolean) {
        taskDone[id] = done
        appContext?.getSharedPreferences(TASK_PREFS, Context.MODE_PRIVATE)?.edit()?.putBoolean(id, done)?.apply()
    }
}
