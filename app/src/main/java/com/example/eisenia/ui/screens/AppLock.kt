package com.example.eisenia.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.MessageDigest
import java.security.SecureRandom

// ───────────────────────────────────────────────────────────────
// Bloqueo de la app: PIN de 4 dígitos y/o huella
// El PIN nunca se guarda tal cual: solo un hash con sal aleatoria.
// ───────────────────────────────────────────────────────────────
object AppLock {
    private const val PREFS = "eisenia_lock"
    private const val KEY_HASH = "pin_hash"
    private const val KEY_SALT = "pin_salt"
    private const val KEY_BIO = "biometric"

    var hasPin by mutableStateOf(false)
        private set
    var biometricEnabled by mutableStateOf(false)
        private set

    val anyEnabled: Boolean get() = hasPin || biometricEnabled

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p
        hasPin = p.getString(KEY_HASH, null) != null
        biometricEnabled = p.getBoolean(KEY_BIO, false)
    }

    fun createPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs?.edit()
            ?.putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            ?.putString(KEY_HASH, hash(salt, pin))
            ?.apply()
        hasPin = true
    }

    fun verifyPin(pin: String): Boolean {
        val p = prefs ?: return false
        val salt = p.getString(KEY_SALT, null)?.let { Base64.decode(it, Base64.NO_WRAP) } ?: return false
        return p.getString(KEY_HASH, null) == hash(salt, pin)
    }

    fun removePin() {
        prefs?.edit()?.remove(KEY_HASH)?.remove(KEY_SALT)?.apply()
        hasPin = false
    }

    fun enableBiometric(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_BIO, enabled)?.apply()
        biometricEnabled = enabled
    }

    // Al cerrar sesión o borrar la cuenta
    fun reset() {
        removePin()
        enableBiometric(false)
    }

    private fun hash(salt: ByteArray, pin: String): String =
        Base64.encodeToString(MessageDigest.getInstance("SHA-256").digest(salt + pin.toByteArray()), Base64.NO_WRAP)
}

// ───────────────────────────────────────────────────────────────
// Huella (BiometricPrompt). Necesita una FragmentActivity (MainActivity ya lo es)
// ───────────────────────────────────────────────────────────────
fun biometricAvailable(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS

fun Context.requireFragmentActivity(): FragmentActivity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

fun showBiometricPrompt(
    activity: FragmentActivity,
    title: String,
    subtitle: String,
    cancelText: String,
    onSuccess: () -> Unit,
    onFailure: (cancelled: Boolean) -> Unit
) {
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                val cancelled = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_CANCELED
                onFailure(cancelled)
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(cancelText)
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()
    prompt.authenticate(info)
}
