package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.*
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit, onSend: () -> Unit, onBackToLogin: () -> Unit) {
    var email by remember { mutableStateOf(AuthManager.user?.email ?: "") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    var sent by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (sent) {
        AlertDialog(
            onDismissRequest = { sent = false; onSend() },
            containerColor = EiseniaSurface,
            title = { Text(stringResource(R.string.au_reset_title), color = EiseniaBrown, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.au_reset_sent), color = EiseniaGray) },
            confirmButton = {
                TextButton(onClick = { sent = false; onSend() }) {
                    Text(stringResource(R.string.sa_ok), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.pw_recover_title), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.recuperar_gusano),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.pw_forgot_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.pw_forgot_text),
                color = EiseniaGray, textAlign = TextAlign.Center, fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))
            EiseniaTextField(stringResource(R.string.fld_email), email, { email = it }, stringResource(R.string.pw_email_ph), Icons.Filled.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(24.dp))
            error?.let {
                Text(stringResource(it), fontSize = 12.sp, color = EiseniaDangerText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
            }
            PrimaryButton(
                stringResource(if (loading) R.string.pw_sending else R.string.pw_send),
                onClick = {
                    if (!email.contains("@")) {
                        error = R.string.au_err_invalid_email
                    } else {
                        scope.launch {
                            loading = true
                            error = null
                            when (val result = AuthManager.sendPasswordReset(email.trim())) {
                                AuthOutcome.Ok -> sent = true
                                is AuthOutcome.Error -> error = result.message
                            }
                            loading = false
                        }
                    }
                },
                enabled = !loading
            )
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.pw_back_login), color = EiseniaGreen, fontWeight = FontWeight.Medium,
                fontSize = 13.sp, modifier = Modifier.clickable { onBackToLogin() }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun NewPasswordScreen(onBack: () -> Unit, onChanged: () -> Unit, onCancel: () -> Unit) {
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    val minLen = pass.length >= 8
    val hasNumber = pass.any { it.isDigit() }
    val hasSpecial = pass.any { !it.isLetterOrDigit() }
    val matches = pass.isNotEmpty() && pass == confirm
    val allValid = minLen && hasNumber && hasSpecial && matches

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.pw_new_title), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.growth_success),
                contentDescription = null,
                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.pw_create), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.pw_create_text), color = EiseniaGray, fontSize = 14.sp)
            }
            Spacer(Modifier.height(20.dp))
            EiseniaTextField(stringResource(R.string.pw_new_field), pass, { pass = it }, "••••••••", Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(14.dp))
            EiseniaTextField(stringResource(R.string.pw_confirm_field), confirm, { confirm = it }, "••••••••", Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaSoftRed)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Requirement(stringResource(R.string.pw_req_len), minLen)
                Requirement(stringResource(R.string.pw_req_num), hasNumber)
                Requirement(stringResource(R.string.pw_req_special), hasSpecial)
                HorizontalDivider()
                Requirement(stringResource(R.string.pw_req_match), matches)
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(stringResource(R.string.pw_change), onClick = onChanged, enabled = allValid)
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.pw_cancel), color = EiseniaGreen, fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onCancel() }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Requirement(text: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (ok) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (ok) EiseniaGreen else EiseniaGray,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = if (ok) EiseniaGreen else EiseniaGray)
    }
}