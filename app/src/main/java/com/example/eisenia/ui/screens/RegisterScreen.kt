package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: () -> Unit,
    onGoLogin: () -> Unit,
    onTerms: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var accepted by remember { mutableStateOf(false) }

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    // Google → Firebase: el perfil toma el nombre y correo de la cuenta y seguimos
    val signIn = rememberSocialSignIn { onRegister() }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rgs_title), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(EiseniaGreenLight),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(36.dp)) }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.rgs_join), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
            Text(
                stringResource(R.string.rgs_subtitle),
                color = EiseniaGray, textAlign = TextAlign.Center, fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))

            EiseniaTextField(stringResource(R.string.rgs_name), name, { name = it }, stringResource(R.string.rgs_name_ph), Icons.Filled.Person)
            Spacer(Modifier.height(14.dp))
            EiseniaTextField(stringResource(R.string.fld_email), email, { email = it }, stringResource(R.string.fld_email_ph), Icons.Filled.Email, keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(14.dp))
            EiseniaTextField(stringResource(R.string.fld_password), password, { password = it }, stringResource(R.string.pw_req_len), Icons.Filled.Lock, isPassword = true)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = EiseniaGreen, checkmarkColor = androidx.compose.ui.graphics.Color.White, uncheckedColor = EiseniaGray)
                )
                Text(stringResource(R.string.rgs_accept) + " ", fontSize = 13.sp, color = EiseniaGray)
                Text(
                    stringResource(R.string.rgs_terms), fontSize = 13.sp, color = EiseniaGreen,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onTerms() }
                )
            }
            Spacer(Modifier.height(10.dp))
            error?.let {
                Text(stringResource(it), fontSize = 12.sp, color = EiseniaDangerText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
            }
            PrimaryButton(
                stringResource(if (loading) R.string.rgs_loading else R.string.rgs_submit),
                onClick = {
                    when {
                        name.isBlank() || email.isBlank() || password.isBlank() -> error = R.string.au_err_fill
                        !email.contains("@") -> error = R.string.au_err_invalid_email
                        password.length < 8 -> error = R.string.au_err_weak_password
                        else -> scope.launch {
                            loading = true
                            error = null
                            when (val result = AuthManager.signUp(name.trim(), email.trim(), password)) {
                                AuthOutcome.Ok -> onRegister()
                                is AuthOutcome.Error -> error = result.message
                            }
                            loading = false
                        }
                    }
                },
                enabled = accepted && !loading,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.rgs_or), fontSize = 11.sp, color = EiseniaGray)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlineButton("Google", onClick = { signIn() })
            }
            Spacer(Modifier.height(20.dp))
            Row {
                Text(stringResource(R.string.rgs_have_account) + " ", color = EiseniaGray, fontSize = 14.sp)
                Text(
                    stringResource(R.string.rgs_login_link), color = EiseniaGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    modifier = Modifier.clickable { onGoLogin() }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}