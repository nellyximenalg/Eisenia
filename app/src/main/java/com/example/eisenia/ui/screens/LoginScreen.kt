package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.*
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text

@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit,
    onForgot: () -> Unit,
    onGoRegister: () -> Unit,
    onFingerprint: () -> Unit,
    onPin: () -> Unit
) {
    var email by remember { mutableStateOf(AuthManager.user?.email ?: "") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    var hint by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    hint?.let { message ->
        AlertDialog(
            onDismissRequest = { hint = null },
            containerColor = EiseniaSurface,
            text = { Text(stringResource(message), color = EiseniaBrown) },
            confirmButton = {
                TextButton(onClick = { hint = null }) {
                    Text(stringResource(R.string.sa_ok), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.ld_login), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(EiseniaGreen),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Eco, null, tint = Color.White, modifier = Modifier.size(38.dp)) }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.lgn_welcome), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreen)
            Text(
                stringResource(R.string.lgn_subtitle),
                color = EiseniaGray, textAlign = TextAlign.Center, fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))

            EiseniaTextField(stringResource(R.string.fld_email), email, { email = it }, stringResource(R.string.fld_email_ph), Icons.Filled.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    stringResource(R.string.pw_forgot_title), fontSize = 12.sp, color = EiseniaGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onForgot() }
                )
            }
            Spacer(Modifier.height(4.dp))
            EiseniaTextField(stringResource(R.string.fld_password), password, { password = it }, "••••••••", Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(24.dp))

            error?.let {
                Text(stringResource(it), fontSize = 12.sp, color = EiseniaDangerText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
            }
            PrimaryButton(
                stringResource(if (loading) R.string.lgn_loading else R.string.ld_login),
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        error = R.string.au_err_fill
                    } else {
                        scope.launch {
                            loading = true
                            error = null
                            when (val result = AuthManager.signIn(email.trim(), password)) {
                                AuthOutcome.Ok -> onLogin()
                                is AuthOutcome.Error -> error = result.message
                            }
                            loading = false
                        }
                    }
                },
                enabled = !loading,
                leadingIcon = Icons.AutoMirrored.Filled.Login
            )
            Spacer(Modifier.height(16.dp))

            // Botones nuevos de biometría
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlineButton(stringResource(R.string.lgn_fingerprint), onClick = {
                    when {
                        !AuthManager.isSignedIn -> hint = R.string.lk_hint_signin_first
                        !AppLock.biometricEnabled -> hint = R.string.lk_hint_enable_bio
                        else -> onFingerprint()
                    }
                }, modifier = Modifier.weight(1f), leadingIcon = Icons.Filled.Fingerprint)
                OutlineButton(stringResource(R.string.lgn_pin), onClick = {
                    when {
                        !AuthManager.isSignedIn -> hint = R.string.lk_hint_signin_first
                        !AppLock.hasPin -> hint = R.string.lk_hint_enable_pin
                        else -> onPin()
                    }
                }, modifier = Modifier.weight(1f), leadingIcon = Icons.Filled.Dialpad)
            }

            Spacer(Modifier.height(40.dp))
            Row {
                Text(stringResource(R.string.lgn_no_account) + " ", color = EiseniaGray, fontSize = 14.sp)
                Text(
                    stringResource(R.string.lgn_register_here), color = EiseniaSalmon, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    modifier = Modifier.clickable { onGoRegister() }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}