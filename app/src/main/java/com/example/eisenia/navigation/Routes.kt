package com.example.eisenia.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LANDING = "landing"
    const val TERMS = "terms"
    const val REGISTER = "register"
    const val REGISTER_SUCCESS = "register_success"
    const val LOGIN = "login"
    const val FINGERPRINT = "fingerprint"
    const val PIN = "pin"
    const val FORGOT = "forgot"
    const val NEW_PASSWORD = "new_password"
    const val PERMISSIONS = "permissions"
    const val DASHBOARD = "dashboard"
    const val NEW_BATCH = "new_batch"
    const val CONFIG = "config/{method}"
    fun config(method: String) = "config/$method"
    const val GUIDE = "guide/{method}/{key}"
    fun guide(method: String, key: String) = "guide/$method/$key"
    const val READY = "ready/{method}"
    fun ready(method: String) = "ready/$method"
    const val RECOMMEND = "recommend/{method}"
    fun recommend(method: String) = "recommend/$method"
    const val APPLY = "apply/{method}"
    fun applyDirect(method: String) = "apply/$method"
    const val BENEFITS = "benefits/{method}"
    fun benefits(method: String) = "benefits/$method"
    const val FREQUENCY = "frequency/{method}"
    fun frequency(method: String) = "frequency/$method"
    const val STATUS = "status/{id}"
    fun status(id: String) = "status/$id"
    const val MONITOR = "monitor/{id}"
    fun monitor(id: String) = "monitor/$id"
    const val ALERTS = "alerts"
    const val COMMUNITY = "community"
    const val THREAD = "thread/{id}"
    fun thread(id: String) = "thread/$id"// <-- NUEVA
    const val ALERT_DETAIL = "alert/{id}"
    fun alertDetail(id: String) = "alert/$id"

    // ───────── Alertas de rango · Sensor · Sin conexión ─────────
    const val RANGE_ALERT = "range/{id}"
    fun rangeAlert(id: String) = "range/$id"
    const val SENSOR = "sensor/{id}"
    fun sensor(id: String) = "sensor/$id"
    const val OFFLINE = "offline"

    // ───────── Bitácora ─────────
    const val LOG = "log"
    const val NOTE_FORM = "log/note?noteId={noteId}&compostaId={compostaId}&type={type}"
    // Abre el formulario: sin datos = nota nueva; con noteId = editar; compostaId/type = valores iniciales
    fun noteForm(noteId: String? = null, compostaId: String? = null, type: String? = null): String {
        val query = listOfNotNull(
            noteId?.let { "noteId=$it" },
            compostaId?.let { "compostaId=$it" },
            type?.let { "type=$it" }
        )
        return if (query.isEmpty()) "log/note" else "log/note?" + query.joinToString("&")
    }

    const val PIN_SETUP = "pin_setup"

    // ───────── Perfil ─────────
    const val PROFILE = "profile"
    const val PROFILE_INFO = "profile/info"
    const val SECURITY = "profile/security"
    const val CHANGE_PASSWORD = "profile/security/password"
    const val NOTIF_PREFS = "profile/notifications"
    const val ACHIEVEMENTS = "profile/achievements"
    const val PREFERENCES = "profile/preferences"
    const val HELP = "profile/help"

    const val RATE_APP = "rate_app"
}
