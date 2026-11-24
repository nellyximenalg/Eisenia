package com.example.eisenia.ui.screens

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.eisenia.MainActivity
import com.example.eisenia.R
import com.example.eisenia.ui.theme.AppSettings
import com.example.eisenia.ui.theme.localizedContext
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

private const val DAY_MS = 24L * 60 * 60 * 1000

// ───────────────────────────────────────────────────────────────
// 1) QUÉ ALERTAS HAY: se calculan con TUS datos (compostas, notas, guía y umbrales)
// ───────────────────────────────────────────────────────────────
object AlertEngine {

    class Input(
        val compostas: List<Composta>,
        val notes: List<LogNote>,
        val guide: Map<String, Int>,          // pasos completados por composta
        val maxTemp: Float,
        val minHumidity: Float,
        val now: Long = System.currentTimeMillis()
    )

    fun build(ctx: Context, input: Input): List<AlertItem> {
        val out = mutableListOf<AlertItem>()
        val today = ctx.getString(R.string.lg_today)

        input.compostas.forEach { c ->
            val ageDays = if (c.startMillis > 0) ((input.now - c.startMillis) / DAY_MS).toInt() else 0

            // 1) Valores fuera de rango (URGENTE) — con los umbrales que configuraste en el Perfil
            rangeIssuesFor(c, input.maxTemp, input.minHumidity).forEach { issue ->
                val isTemp = issue.kind == RangeKind.TEMP
                val titleRes = when {
                    isTemp && issue.high -> R.string.nt_title_temp_high
                    isTemp -> R.string.nt_title_temp_low
                    issue.high -> R.string.nt_title_hum_high
                    else -> R.string.nt_title_hum_low
                }
                val messageRes = when {
                    isTemp && issue.high -> R.string.nt_msg_temp_high
                    isTemp -> R.string.nt_msg_temp_low
                    issue.high -> R.string.nt_msg_hum_high
                    else -> R.string.nt_msg_hum_low
                }
                out += AlertItem(
                    id = "range-${issue.kind.name.lowercase()}:${c.id}",
                    compostaId = c.id,
                    kind = if (isTemp) AlertKind.TEMP else AlertKind.HUMIDITY,
                    type = AlertType.URGENT,
                    title = ctx.getString(titleRes).uppercase(),
                    message = ctx.getString(messageRes, c.name, issue.valueText),
                    whenLabel = today,
                    hint = ctx.getString(R.string.nt_hint_range, c.name)
                )
            }

            // 2) Volteo (la vermicomposta no se voltea)
            if (c.method != CompostMethod.VERMI) {
                val lastTurn = input.notes.filter { it.compostaId == c.id && it.type == NoteType.TURNING }
                    .maxOfOrNull { it.timestamp }
                val daysSinceTurn = lastTurn?.let { ((input.now - it) / DAY_MS).toInt() }
                val message = when {
                    daysSinceTurn != null && daysSinceTurn >= 7 ->
                        ctx.getString(R.string.nt_msg_turn, c.name, daysSinceTurn)
                    daysSinceTurn == null && ageDays >= 7 ->
                        ctx.getString(R.string.nt_msg_turn_never, c.name)
                    else -> null
                }
                if (message != null) {
                    out += AlertItem(
                        "turn:${c.id}", c.id, AlertKind.STRUCTURE, AlertType.PENDING,
                        ctx.getString(R.string.nt_title_turn).uppercase(), message, today
                    )
                }
            }

            // 3) Guía paso a paso sin terminar
            val steps = input.guide[c.id] ?: c.initialStep
            val total = guideStepsFor(c.method).size
            if (steps < total && ageDays >= 1) {
                out += AlertItem(
                    "guide:${c.id}", c.id, AlertKind.MAINTENANCE, AlertType.PENDING,
                    ctx.getString(R.string.nt_title_guide).uppercase(),
                    ctx.getString(R.string.nt_msg_guide, c.name, steps + 1), today
                )
            }

            // 4) Hace días que no anotas nada
            val lastNote = input.notes.filter { it.compostaId == c.id }.maxOfOrNull { it.timestamp }
            val daysSinceNote = lastNote?.let { ((input.now - it) / DAY_MS).toInt() } ?: ageDays
            if (ageDays >= 3 && daysSinceNote >= 7) {
                out += AlertItem(
                    "notes:${c.id}", c.id, AlertKind.FEED, AlertType.PENDING,
                    ctx.getString(R.string.nt_title_notes).uppercase(),
                    ctx.getString(R.string.nt_msg_notes, c.name, daysSinceNote), today
                )
            }
        }
        return out
    }
}

// ───────────────────────────────────────────────────────────────
// 2) Lo que ya "limpiaste" o marcaste como completado HOY (se guarda en el teléfono)
//    También lo lee el proceso en segundo plano para no avisarte de lo que ya atendiste.
// ───────────────────────────────────────────────────────────────
object AlertState {
    private const val PREFS = "eisenia_alert_state"
    private const val DISMISSED = "dismissed"
    private const val COMPLETED = "completed"

    fun today(): Long = System.currentTimeMillis() / DAY_MS

    private fun read(ctx: Context, key: String): Set<String> =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(key, emptySet()) ?: emptySet()

    private fun add(ctx: Context, key: String, id: String) {
        // Solo se guardan los de hoy (los de días anteriores se descartan)
        val keep = read(ctx, key).filter { it.startsWith("${today()}|") }.toMutableSet()
        keep.add("${today()}|$id")
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(key, keep).apply()
    }

    fun dismiss(ctx: Context, id: String) = add(ctx, DISMISSED, id)
    fun complete(ctx: Context, id: String) = add(ctx, COMPLETED, id)
    fun isDismissed(ctx: Context, id: String) = read(ctx, DISMISSED).contains("${today()}|$id")
    fun isCompleted(ctx: Context, id: String) = read(ctx, COMPLETED).contains("${today()}|$id")
    fun isHidden(ctx: Context, id: String) = isDismissed(ctx, id) || isCompleted(ctx, id)
}

// ───────────────────────────────────────────────────────────────
// 3) NOTIFICACIONES DEL SISTEMA
// ───────────────────────────────────────────────────────────────
object AppNotifications {
    const val CHANNEL_CRITICAL = "eisenia_critical"
    const val CHANNEL_REMINDERS = "eisenia_reminders"
    private const val PREFS = "eisenia_notified"
    private const val SENT = "sent"

    // Canales: aparecen en Ajustes del teléfono y el usuario puede silenciarlos por separado
    fun createChannels(context: Context) {
        val ctx = localizedContext(context)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_CRITICAL, ctx.getString(R.string.nt_ch_critical), NotificationManager.IMPORTANCE_HIGH)
                .apply { description = ctx.getString(R.string.nt_ch_critical_d) }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_REMINDERS, ctx.getString(R.string.nt_ch_reminders), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = ctx.getString(R.string.nt_ch_reminders_d) }
        )
    }

    // ¿El teléfono permite mostrar notificaciones de Eisenia? (permiso en Android 13+ y ajustes)
    fun enabled(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

    @SuppressLint("MissingPermission")
    fun show(context: Context, id: Int, title: String, text: String, critical: Boolean) {
        if (!enabled(context)) return
        createChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(
            context, if (critical) CHANNEL_CRITICAL else CHANNEL_REMINDERS
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFF2D5233.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(if (critical) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }

    fun sendTest(context: Context) {
        val ctx = localizedContext(context)
        show(context, 1001, ctx.getString(R.string.nt_test_title), ctx.getString(R.string.nt_test_text), critical = false)
    }

    // Avisa de las alertas nuevas, respetando tus preferencias y sin repetir la misma en el mismo día
    fun notifyAlerts(context: Context, alerts: List<AlertItem>, push: Boolean, critical: Boolean, maintenance: Boolean) {
        if (!push || !enabled(context)) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val day = AlertState.today()
        val sent = (prefs.getStringSet(SENT, emptySet()) ?: emptySet())
            .filter { it.startsWith("$day:") }.toMutableSet()

        alerts.filter { it.type != AlertType.DONE && !AlertState.isHidden(context, it.id) }.forEach { alert ->
            val urgent = alert.type == AlertType.URGENT
            if (urgent && !critical) return@forEach
            if (!urgent && !maintenance) return@forEach
            val key = "$day:${alert.id}"
            if (key in sent) return@forEach
            show(context, key.hashCode(), alert.title, alert.message, critical = urgent)
            sent.add(key)
        }
        prefs.edit().putStringSet(SENT, sent).apply()
    }
}

// ───────────────────────────────────────────────────────────────
// 4) EN SEGUNDO PLANO: revisa tus compostas cada 6 horas aunque la app esté cerrada
// ───────────────────────────────────────────────────────────────
class AlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val user = FirebaseAuth.getInstance().currentUser ?: return Result.success()
        return try {
            AppSettings.init(ctx)
            val doc = FirebaseFirestore.getInstance().collection("users").document(user.uid)
            val profile = doc.get().await()
            val compostas = doc.collection("compostas").get().await().documents
                .mapNotNull { CloudSync.parseComposta(it) }
                .map { CompostStore.build(it.id, it.info) }
            val notes = doc.collection("notes").get().await().documents
                .mapNotNull { CloudSync.parseNote(it) }

            val alerts = AlertEngine.build(
                localizedContext(ctx),
                AlertEngine.Input(
                    compostas = compostas,
                    notes = notes,
                    guide = CloudSync.parseGuide(profile),
                    maxTemp = profile.getDouble("maxTemp")?.toFloat() ?: 35f,
                    minHumidity = profile.getDouble("minHumidity")?.toFloat() ?: 48f
                )
            )
            AppNotifications.notifyAlerts(
                ctx, alerts,
                push = profile.getBoolean("pushEnabled") ?: true,
                critical = profile.getBoolean("criticalAlerts") ?: true,
                maintenance = profile.getBoolean("maintenanceReminders") ?: true
            )
            Result.success()
        } catch (e: Exception) {
            Result.success()      // sin red o sin datos: se vuelve a intentar en el siguiente ciclo
        }
    }
}

object AlertScheduler {
    private const val WORK_NAME = "eisenia_alert_check"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<AlertWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
        )
    }
}
