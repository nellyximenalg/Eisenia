package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.eisenia.R
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Resultado de cualquier operación de cuenta: todo bien, o un mensaje (recurso) para mostrar
sealed class AuthOutcome {
    object Ok : AuthOutcome()
    data class Error(@StringRes val message: Int) : AuthOutcome()
}

// ───────────────────────────────────────────────────────────────
// Cuenta del usuario con Firebase Authentication
// ───────────────────────────────────────────────────────────────
object AuthManager {
    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    // Usuario actual (null = sin sesión). Es un estado de Compose: la UI se entera sola
    var user by mutableStateOf<FirebaseUser?>(null)
        private set

    val isSignedIn: Boolean get() = user != null
    val uid: String? get() = user?.uid

    private var started = false

    // Llamar una vez en MainActivity.onCreate. Firebase recuerda la sesión aunque cierres la app
    fun init() {
        if (started) return
        started = true
        user = auth.currentUser
        applyProfile(user)
        CloudSync.onUserChanged(user?.uid)
        auth.addAuthStateListener { firebaseAuth ->
            user = firebaseAuth.currentUser
            applyProfile(firebaseAuth.currentUser)
            CloudSync.onUserChanged(firebaseAuth.currentUser?.uid)     // carga (o limpia) los datos de la nube
        }
    }

    // El perfil de la app toma el nombre y correo de la cuenta
    private fun applyProfile(u: FirebaseUser?) {
        if (u == null) return
        val mail = u.email ?: ""
        ProfileStore.name = u.displayName?.takeIf { it.isNotBlank() } ?: mail.substringBefore('@')
        ProfileStore.email = mail
    }

    // ── Registro e inicio de sesión ──
    suspend fun signUp(name: String, email: String, password: String): AuthOutcome = attempt {
        val created = auth.createUserWithEmailAndPassword(email, password).await()
        created.user?.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(name).build())?.await()
        auth.currentUser?.reload()?.await()
        user = auth.currentUser
        applyProfile(auth.currentUser)
    }

    suspend fun signIn(email: String, password: String): AuthOutcome = attempt {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    // Google → Firebase (idToken viene del selector de cuentas de Google)
    suspend fun signInWithGoogle(idToken: String): AuthOutcome = attempt {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    }

    // ── Contraseña ──
    suspend fun sendPasswordReset(email: String): AuthOutcome = attempt {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun changePassword(current: String, newPassword: String): AuthOutcome {
        val u = auth.currentUser ?: return AuthOutcome.Error(R.string.au_err_generic)
        val mail = u.email
        val hasPassword = u.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
        if (mail == null || !hasPassword) return AuthOutcome.Error(R.string.au_err_no_password)
        return attempt {
            u.reauthenticate(EmailAuthProvider.getCredential(mail, current)).await()   // confirma que eres tú
            u.updatePassword(newPassword).await()
        }
    }

    // ── Sesión ──
    fun signOut() {
        auth.signOut()
        user = null
        CloudSync.onUserChanged(null)
        AppLock.reset()          // el PIN y la huella son de esta sesión
    }

    suspend fun deleteAccount(): AuthOutcome {
        val u = auth.currentUser ?: return AuthOutcome.Error(R.string.au_err_generic)
        if (!NetworkMonitor.isOnline) return AuthOutcome.Error(R.string.au_err_network)
        CloudSync.pause()                       // dejamos de escuchar para que no se vuelvan a crear datos
        val outcome = attempt {
            CloudSync.deleteAllUserData()       // primero los datos de la nube (todavía hay sesión)
            u.delete().await()                  // luego la cuenta
        }
        if (outcome is AuthOutcome.Ok) {
            user = null
            CloudSync.onUserChanged(null)
            AppLock.reset()
        } else {
            CloudSync.resume()
        }
        return outcome
    }

    // ── Utilidades ──
    private suspend fun attempt(block: suspend () -> Unit): AuthOutcome =
        try {
            block()
            AuthOutcome.Ok
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthOutcome.Error(messageFor(e))
        }

    private fun messageFor(e: Exception): Int = when {
        e is FirebaseNetworkException -> R.string.au_err_network
        e is FirebaseAuthException -> when (e.errorCode) {
            "ERROR_INVALID_EMAIL" -> R.string.au_err_invalid_email
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL", "ERROR_USER_NOT_FOUND" -> R.string.au_err_credentials
            "ERROR_EMAIL_ALREADY_IN_USE" -> R.string.au_err_email_in_use
            "ERROR_WEAK_PASSWORD" -> R.string.au_err_weak_password
            "ERROR_USER_DISABLED" -> R.string.au_err_disabled
            "ERROR_TOO_MANY_REQUESTS" -> R.string.au_err_too_many
            "ERROR_REQUIRES_RECENT_LOGIN" -> R.string.au_err_recent_login
            else -> R.string.au_err_generic
        }
        else -> R.string.au_err_generic
    }
}

// Convierte una Task de Firebase en algo que se puede "esperar" dentro de una corrutina
internal suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result -> cont.resume(result) }
    addOnFailureListener { error -> cont.resumeWithException(error) }
}
