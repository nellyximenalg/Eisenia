package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.theme.*

// ═════════════════════════ HUELLA (real) ═════════════════════════

@Composable
fun FingerprintScreen(onBack: () -> Unit, onSuccess: () -> Unit, onUsePin: () -> Unit) {
    val context = LocalContext.current
    val activity = remember(context) { context.requireFragmentActivity() }
    var message by remember { mutableStateOf<Int?>(null) }

    val promptTitle = stringResource(R.string.lk_bio_title)
    val promptSubtitle = stringResource(R.string.lk_bio_subtitle)
    val promptCancel = stringResource(R.string.lg_cancel)

    fun askFingerprint() {
        val host = activity
        if (host == null || !biometricAvailable(host)) {
            message = R.string.lk_bio_unavailable
            return
        }
        message = null
        showBiometricPrompt(
            host, promptTitle, promptSubtitle, promptCancel,
            onSuccess = onSuccess,
            onFailure = { cancelled -> if (!cancelled) message = R.string.lk_bio_failed }
        )
    }

    // Al abrir la pantalla pide la huella sola
    LaunchedEffect(Unit) { askFingerprint() }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.lk_title_fp), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))
            Icon(Icons.Filled.Lock, null, tint = EiseniaGray, modifier = Modifier.size(72.dp))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.lk_touch_sensor), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(40.dp))
            Icon(
                Icons.Filled.Fingerprint, contentDescription = null,
                tint = EiseniaGreen,
                modifier = Modifier.size(180.dp).clip(CircleShape).clickable { askFingerprint() }
            )
            message?.let {
                Spacer(Modifier.height(16.dp))
                Text(stringResource(it), fontSize = 13.sp, color = EiseniaDangerText, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.weight(1f))
            if (AppLock.hasPin) {
                Text(
                    stringResource(R.string.lk_use_pin), color = EiseniaGreen, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onUsePin() }
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ═════════════════════════ PIN (real) ═════════════════════════

enum class PinMode { UNLOCK, CREATE }

@Composable
fun PinScreen(onBack: () -> Unit, onSuccess: () -> Unit, mode: PinMode = PinMode.UNLOCK) {
    var pin by remember { mutableStateOf("") }
    var first by remember { mutableStateOf<String?>(null) }       // CREATE: primer PIN escrito
    var error by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(pin) {
        if (pin.length == 4) {
            when (mode) {
                PinMode.UNLOCK -> {
                    if (AppLock.verifyPin(pin)) onSuccess() else error = R.string.lk_pin_wrong
                    pin = ""
                }
                PinMode.CREATE -> {
                    val firstPin = first
                    if (firstPin == null) {
                        first = pin
                        error = null
                    } else if (firstPin == pin) {
                        AppLock.createPin(pin)
                        onSuccess()
                    } else {
                        first = null
                        error = R.string.lk_pin_mismatch
                    }
                    pin = ""
                }
            }
        }
    }

    val heading = when {
        mode == PinMode.UNLOCK -> R.string.lk_pin_enter
        first == null -> R.string.lk_pin_create
        else -> R.string.lk_pin_confirm
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.lk_title_pin), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Icon(Icons.Filled.Lock, null, tint = EiseniaGray, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(12.dp))
            Text(stringResource(heading), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(6.dp))
            Text(
                error?.let { stringResource(it) } ?: " ",
                fontSize = 13.sp, color = EiseniaDangerText, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (i < pin.length) EiseniaGreen else EiseniaField)
                    )
                }
            }
            Spacer(Modifier.height(32.dp))

            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    row.forEach { d -> PinKey(d) { if (pin.length < 4) { pin += d; error = null } } }
                }
                Spacer(Modifier.height(16.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.size(72.dp))
                PinKey("0") { if (pin.length < 4) { pin += "0"; error = null } }
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).clickable { pin = pin.dropLast(1) },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.Backspace, null, tint = EiseniaGray) }
            }
        }
    }
}

@Composable
private fun PinKey(digit: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(EiseniaField)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(digit, fontSize = 26.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown) }
}
