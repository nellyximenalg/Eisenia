package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import androidx.compose.runtime.snapshotFlow
import com.example.eisenia.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

// ───────────────────────────────────────────────────────────────
// Sincronización con Firestore. Cada usuario tiene SU espacio:
//
//   users/{uid}                      → perfil, umbrales, preferencias y avance de las guías
//   users/{uid}/compostas/{id}       → compostas que creaste
//   users/{uid}/notes/{id}           → notas de la bitácora
//
// Funciona sin internet (Firestore guarda una copia local y sube los cambios cuando vuelve la red).
// Las pantallas siguen usando CompostStore / LogStore / GuideProgress / ProfileStore como siempre.
// ───────────────────────────────────────────────────────────────
object CloudSync {
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var uid: String? = null
    private val registrations = mutableListOf<ListenerRegistration>()
    private var watcher: Job? = null

    // Evita subir los valores iniciales (vacíos) antes de haber descargado los tuyos
    private var profileLoaded = false
    private var lastProfile: Map<String, Any> = emptyMap()

    private fun userDoc(id: String) = db.collection("users").document(id)

    // ── Cambio de usuario (lo llama AuthManager) ──
    fun onUserChanged(newUid: String?) {
        if (newUid == uid) return
        detach()
        clearLocal()
        uid = newUid
        if (newUid != null) attach(newUid)
    }

    // Para borrar la cuenta: se deja de escuchar sin perder el uid
    fun pause() = detach()
    fun resume() { uid?.let { if (registrations.isEmpty()) attach(it) } }

    private fun detach() {
        registrations.forEach { it.remove() }
        registrations.clear()
        watcher?.cancel()
        watcher = null
        profileLoaded = false
        lastProfile = emptyMap()
    }

    // Los datos de un usuario no deben verse con otro
    private fun clearLocal() {
        CompostStore.replaceFromCloud(emptyList())
        LogStore.replaceFromCloud(emptyList())
        GuideProgress.replaceFromCloud(emptyMap())
        ProfileStore.reset()
    }

    // ── Escuchar la nube ──
    private fun attach(id: String) {
        val doc = userDoc(id)

        // 1) Perfil, umbrales, preferencias y avance de guías
        registrations += doc.addSnapshotListener { snap, error ->
            if (error != null || snap == null) return@addSnapshotListener
            if (!snap.exists()) {
                // Usuario nuevo (solo cuando el servidor confirma que no existe)
                if (!snap.metadata.isFromCache) createInitialProfile(id)
                return@addSnapshotListener
            }
            applyProfile(snap)
        }

        // 2) Compostas creadas
        registrations += doc.collection("compostas").addSnapshotListener { snap, error ->
            if (error != null || snap == null) return@addSnapshotListener
            CompostStore.replaceFromCloud(snap.documents.mapNotNull { parseComposta(it) })
        }

        // 3) Notas de la bitácora
        registrations += doc.collection("notes").addSnapshotListener { snap, error ->
            if (error != null || snap == null) return@addSnapshotListener
            // Limpieza: las notas de ejemplo de versiones anteriores ("seed1"…) se borran
            snap.documents.filter { it.id.startsWith("seed") }.forEach { it.reference.delete() }
            LogStore.replaceFromCloud(
                snap.documents.filter { !it.id.startsWith("seed") }.mapNotNull { parseNote(it) }
            )
        }

        startProfileWatcher()
    }

    // Usuario nuevo: se crea su perfil VACÍO (sin compostas ni notas)
    private fun createInitialProfile(id: String) {
        userDoc(id).set(profileMap(), SetOptions.merge())
        lastProfile = profileMap()
        profileLoaded = true
    }

    private fun applyProfile(snap: DocumentSnapshot) {
        snap.getString("name")?.takeIf { it.isNotBlank() }?.let { ProfileStore.name = it }
        ProfileStore.phone = snap.getString("phone") ?: ""
        ProfileStore.location = snap.getString("location") ?: ""
        snap.getDouble("maxTemp")?.let { ProfileStore.maxTemp = it.toFloat() }
        snap.getDouble("minHumidity")?.let { ProfileStore.minHumidity = it.toFloat() }
        snap.getBoolean("pushEnabled")?.let { ProfileStore.pushEnabled = it }
        snap.getBoolean("emailEnabled")?.let { ProfileStore.emailEnabled = it }
        snap.getBoolean("criticalAlerts")?.let { ProfileStore.criticalAlerts = it }
        snap.getBoolean("maintenanceReminders")?.let { ProfileStore.maintenanceReminders = it }
        snap.getBoolean("suggestions")?.let { ProfileStore.suggestions = it }
        ProfileStore.photo = snap.getString("photo")?.takeIf { it.isNotBlank() }

        // Avance de las guías
        val guide = parseGuide(snap)
        GuideProgress.replaceFromCloud(guide)

        lastProfile = profileMap()
        profileLoaded = true
    }

    // ── Subir cambios del perfil (nombre, teléfono, umbrales, preferencias) automáticamente ──
    @OptIn(FlowPreview::class)
    private fun startProfileWatcher() {
        watcher?.cancel()
        watcher = scope.launch {
            snapshotFlow { profileMap() }
                .debounce(800)
                .collect { map ->
                    val id = uid ?: return@collect
                    if (profileLoaded && map != lastProfile) {
                        lastProfile = map
                        userDoc(id).set(map, SetOptions.merge())
                    }
                }
        }
    }

    private fun profileMap(): Map<String, Any> = mapOf(
        "name" to ProfileStore.name,
        "email" to ProfileStore.email,
        "phone" to ProfileStore.phone,
        "location" to ProfileStore.location,
        "maxTemp" to ProfileStore.maxTemp.toDouble(),
        "minHumidity" to ProfileStore.minHumidity.toDouble(),
        "pushEnabled" to ProfileStore.pushEnabled,
        "emailEnabled" to ProfileStore.emailEnabled,
        "criticalAlerts" to ProfileStore.criticalAlerts,
        "maintenanceReminders" to ProfileStore.maintenanceReminders,
        "suggestions" to ProfileStore.suggestions,
        "photo" to (ProfileStore.photo ?: "")
    )

    private fun noteMap(n: LogNote): Map<String, Any> = buildMap {
        put("compostaId", n.compostaId)
        put("type", n.type.name)
        put("title", n.title)
        put("text", n.text)
        put("ts", n.timestamp)
        n.temp?.let { put("temp", it.toDouble()) }
        n.humidity?.let { put("hum", it.toLong()) }
        n.amountKg?.let { put("kg", it.toDouble()) }
    }

    // ── Lectores (también los usa el proceso en segundo plano de las notificaciones) ──
    internal fun parseComposta(d: DocumentSnapshot): CompostaRecord? {
        val name = d.getString("name") ?: return null
        val method = d.getString("method") ?: return null
        return CompostaRecord(
            d.id,
            CompostaInfo(name, method, d.getLong("start") ?: System.currentTimeMillis(), d.getString("location") ?: "")
        )
    }

    internal fun parseNote(d: DocumentSnapshot): LogNote? {
        val compostaId = d.getString("compostaId") ?: return null
        return LogNote(
            id = d.id,
            compostaId = compostaId,
            type = runCatching { NoteType.valueOf(d.getString("type") ?: "") }.getOrDefault(NoteType.OBSERVATION),
            title = d.getString("title") ?: "",
            text = d.getString("text") ?: "",
            timestamp = d.getLong("ts") ?: 0L,
            temp = d.getDouble("temp")?.toFloat(),
            humidity = d.getLong("hum")?.toInt(),
            amountKg = d.getDouble("kg")?.toFloat()
        )
    }

    internal fun parseGuide(snap: DocumentSnapshot): Map<String, Int> =
        (snap.get("guide") as? Map<*, *>)
            ?.mapNotNull { (key, value) ->
                val name = key as? String ?: return@mapNotNull null
                val step = (value as? Number)?.toInt() ?: return@mapNotNull null
                name to step
            }
            ?.toMap() ?: emptyMap()

    // ── Escribir (lo llaman los almacenes locales) ──
    fun saveComposta(id: String, info: CompostaInfo) {
        val u = uid ?: return
        userDoc(u).collection("compostas").document(id).set(
            mapOf(
                "name" to info.name,
                "method" to info.methodId,
                "start" to info.startMillis,
                "location" to info.location
            )
        )
    }

    fun deleteComposta(id: String) {
        val u = uid ?: return
        userDoc(u).collection("compostas").document(id).delete()
    }

    fun saveNote(note: LogNote) {
        val u = uid ?: return
        userDoc(u).collection("notes").document(note.id).set(noteMap(note))
    }

    fun deleteNote(id: String) {
        val u = uid ?: return
        userDoc(u).collection("notes").document(id).delete()
    }

    fun saveGuide(compostaId: String, steps: Int) {
        val u = uid ?: return
        userDoc(u).set(mapOf("guide" to mapOf(compostaId to steps.toLong())), SetOptions.merge())
    }

    fun removeGuide(compostaId: String) {
        val u = uid ?: return
        userDoc(u).update(FieldPath.of("guide", compostaId), FieldValue.delete())
    }

    // ── Valoración de la app (colección global ratings/{uid}) ──
    data class AppRating(val rating: Int, val comment: String)

    data class CommunityRatings(
        val average: Double,
        val total: Int,
        val counts: Map<Int, Int> // star (1..5) -> count
    )

    class RatingErrorException(@StringRes val messageRes: Int) : Exception()

    suspend fun loadAppRating(): AppRating? {
        val u = uid ?: AuthManager.uid ?: return null
        return runCatching {
            val snap = db.collection("ratings").document(u).get().await()
            if (!snap.exists()) return@runCatching null
            val stars = snap.getLong("rating")?.toInt()?.coerceIn(1, 5) ?: return@runCatching null
            val comment = snap.getString("comment") ?: ""
            AppRating(stars, comment)
        }.getOrNull()
    }

    suspend fun loadCommunityRatings(): CommunityRatings? {
        return runCatching {
            val snapshot = db.collection("ratings").get().await()
            val docs = snapshot.documents
            if (docs.isEmpty()) {
                return@runCatching CommunityRatings(0.0, 0, mapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0))
            }
            var sum = 0.0
            var count = 0
            val counts = mutableMapOf(1 to 0, 2 to 0, 3 to 0, 4 to 0, 5 to 0)
            for (d in docs) {
                val r = d.getLong("rating")?.toInt()?.coerceIn(1, 5) ?: continue
                sum += r
                count++
                counts[r] = (counts[r] ?: 0) + 1
            }
            val avg = if (count > 0) sum / count else 0.0
            CommunityRatings(avg, count, counts)
        }.getOrNull()
    }

    suspend fun saveAppRating(rating: Int, comment: String): Result<Unit> {
        val u = uid ?: AuthManager.uid
        ?: return Result.failure(RatingErrorException(R.string.rt_err_auth))
        if (!NetworkMonitor.isOnline) {
            return Result.failure(RatingErrorException(R.string.rt_err_network))
        }
        return runCatching {
            val data = mapOf(
                "uid" to u,
                "userName" to ProfileStore.name,
                "rating" to rating.coerceIn(1, 5),
                "comment" to comment.trim().take(1000),
                "appVersion" to ProfileStore.appVersion,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("ratings").document(u).set(data, SetOptions.merge()).await()
        }.map { }
    }

    // ── Borrar TODO lo del usuario (al eliminar su cuenta) ──
    suspend fun deleteAllUserData() {
        val u = uid ?: return
        val doc = userDoc(u)
        for (collection in listOf("notes", "compostas")) {
            val snapshot = doc.collection(collection).get().await()
            val batch = db.batch()
            snapshot.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
        runCatching { db.collection("ratings").document(u).delete().await() }
        doc.delete().await()
    }
}