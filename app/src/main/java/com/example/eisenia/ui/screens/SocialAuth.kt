package com.example.eisenia.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

// ───────────────────────────────────────────────────────────────
// Inicio de sesión con Google → Firebase Authentication
// El ID de cliente web lo toma solo de google-services.json
// (después de agregar tu SHA-1 y activar Google en Firebase Authentication).
// ───────────────────────────────────────────────────────────────
object AuthConfig {
    // Opcional: si prefieres, pega aquí tu ID de cliente web y se usará en lugar del automático
    val GOOGLE_WEB_CLIENT_ID: String = ""

    // Lee "default_web_client_id", que el plugin de Google Services genera desde google-services.json
    fun webClientId(context: Context): String {
        if (GOOGLE_WEB_CLIENT_ID.isNotBlank()) return GOOGLE_WEB_CLIENT_ID
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (id != 0) context.getString(id) else ""
    }
}

private sealed class GoogleResult {
    data class Success(val idToken: String) : GoogleResult()
    object Cancelled : GoogleResult()
    object NoAccount : GoogleResult()
    object Failed : GoogleResult()
}

private suspend fun googleSignIn(activity: Activity, webClientId: String): GoogleResult {
    return try {
        val manager = CredentialManager.create(activity)
        val option = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val credential = manager.getCredential(activity, request).credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            GoogleResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
        } else {
            GoogleResult.Failed
        }
    } catch (e: GetCredentialCancellationException) {
        GoogleResult.Cancelled
    } catch (e: NoCredentialException) {
        GoogleResult.NoAccount
    } catch (e: GetCredentialException) {
        GoogleResult.Failed
    } catch (e: Exception) {
        GoogleResult.Failed
    }
}

// Credential Manager necesita la Activity real (no el contexto "traducido" de la app)
private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Devuelve la función que debes llamar al tocar "Google":
 *     val signIn = rememberSocialSignIn { ...entró a la app... }
 *     OutlineButton("Google", onClick = { signIn() })
 * También dibuja los avisos de error.
 */
@Composable
fun rememberSocialSignIn(onSuccess: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var errorRes by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }

    errorRes?.let { message ->
        AlertDialog(
            onDismissRequest = { errorRes = null },
            containerColor = EiseniaSurface,
            text = { Text(stringResource(message), color = EiseniaBrown) },
            confirmButton = {
                TextButton(onClick = { errorRes = null }) {
                    Text(stringResource(R.string.sa_ok), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    return {
        val clientId = AuthConfig.webClientId(context)
        val activity = context.findActivity()
        if (clientId.isBlank()) {
            errorRes = R.string.sa_error_not_configured
        } else if (activity == null) {
            errorRes = R.string.sa_error_generic
        } else if (!busy) {
            busy = true
            scope.launch {
                when (val result = googleSignIn(activity, clientId)) {
                    is GoogleResult.Success -> {
                        when (val outcome = AuthManager.signInWithGoogle(result.idToken)) {
                            AuthOutcome.Ok -> onSuccess()
                            is AuthOutcome.Error -> errorRes = outcome.message
                        }
                    }
                    GoogleResult.Cancelled -> Unit
                    GoogleResult.NoAccount -> errorRes = R.string.sa_error_no_account
                    GoogleResult.Failed -> errorRes = R.string.sa_error_generic
                }
                busy = false
            }
        }
    }
}
