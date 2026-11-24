package com.example.eisenia.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.*
import com.example.eisenia.ui.theme.*
import kotlinx.coroutines.delay

// ═════════════════════════ 1. ALERTA DE RANGO ═════════════════════════

@Composable
fun RangeAlertScreen(
    compostaId: String,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onOpenMonitor: (String) -> Unit,
    onNotifications: () -> Unit,
    onHelp: () -> Unit
) {
    val composta = findComposta(compostaId)
    val issues = rangeIssuesFor(composta)      // se recalcula con los datos y tus umbrales

    var refreshing by remember { mutableStateOf(false) }
    var updated by remember { mutableStateOf(false) }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(1200)          // TODO: pedir lectura real al sensor
            refreshing = false
            updated = true
        }
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rg_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 2, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Image(
                painter = painterResource(R.drawable.alerta_rango), contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(20.dp))

            if (issues.isEmpty()) {
                Icon(Icons.Filled.CheckCircle, null, tint = EiseniaGreen, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.rg_ok_heading), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.rg_ok_text, composta.name),
                    fontSize = 14.sp, color = EiseniaGray, textAlign = TextAlign.Center, lineHeight = 21.sp
                )
            } else {
                Text(
                    stringResource(R.string.rg_heading), fontSize = 22.sp,
                    fontWeight = FontWeight.Bold, color = EiseniaGreen, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.rg_text),
                    fontSize = 14.sp, color = EiseniaGray, textAlign = TextAlign.Center, lineHeight = 21.sp
                )
                Spacer(Modifier.height(20.dp))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    issues.forEach { issue -> RangeIssueCard(issue) { onOpenMonitor(compostaId) } }
                }
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(if (refreshing) R.string.rg_refreshing else R.string.rg_refresh),
                onClick = { refreshing = true },
                enabled = !refreshing,
                leadingIcon = Icons.Filled.Refresh
            )
            if (updated && !refreshing) {
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.rg_updated), fontSize = 12.sp, color = EiseniaGreen)
            }
            Spacer(Modifier.height(12.dp))
            OutlineButton(
                text = stringResource(R.string.rg_adjust_notifications),
                onClick = onNotifications,
                leadingIcon = Icons.Filled.Settings
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onHelp) {
                Text(
                    stringResource(R.string.rg_help) + "  ›", fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, color = EiseniaDangerText
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RangeIssueCard(issue: RangeIssue, onClick: () -> Unit) {
    val isTemp = issue.kind == RangeKind.TEMP
    val tip = when {
        isTemp && issue.high -> R.string.rg_tip_temp_high
        isTemp -> R.string.rg_tip_temp_low
        issue.high -> R.string.rg_tip_hum_high
        else -> R.string.rg_tip_hum_low
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(EiseniaSurface)
            .clickable { onClick() }
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(EiseniaDanger))
        Column(Modifier.weight(1f).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ErrorOutline, null, tint = EiseniaDanger, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(if (isTemp) R.string.rg_temperature else R.string.rg_humidity),
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown, modifier = Modifier.weight(1f)
                )
                Text(
                    issue.valueText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaDangerText,
                    modifier = Modifier.clip(CircleShape).background(EiseniaSoftRed).padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(stringResource(tip), fontSize = 12.sp, fontStyle = FontStyle.Italic, color = EiseniaGray, lineHeight = 17.sp)
        }
        Box(Modifier.width(44.dp).fillMaxHeight().background(EiseniaField), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = EiseniaGray, modifier = Modifier.size(18.dp))
        }
    }
}

// ═════════════════════════ 2. ESTADO DEL SENSOR (sin contacto) ═════════════════════════

@Composable
fun SensorStatusScreen(
    compostaId: String,
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    val context = LocalContext.current
    var state by remember { mutableIntStateOf(0) }      // 0 = esperando, 1 = conectando, 2 = conectado

    LaunchedEffect(state) {
        if (state == 1) {
            delay(1500)                                  // TODO: reconexión real con el sensor
            SensorStore.setOnline(compostaId)
            state = 2
            delay(900)
            onBack()
        }
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.sn_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Image(
                painter = painterResource(R.drawable.sensor_desconectado), contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(20.dp))
            Text(
                stringResource(R.string.sn_heading), fontSize = 22.sp, fontWeight = FontWeight.Bold,
                color = EiseniaBrown, textAlign = TextAlign.Center, lineHeight = 28.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.sn_text), fontSize = 14.sp, color = EiseniaGray,
                textAlign = TextAlign.Center, lineHeight = 21.sp
            )
            Spacer(Modifier.height(20.dp))

            // Pasos para solucionar
            val shape = RoundedCornerShape(20.dp)
            Column(
                Modifier.fillMaxWidth().clip(shape).background(EiseniaSoftRed)
                    .border(1.dp, EiseniaSoftRedBorder, shape).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(stringResource(R.string.sn_steps_title), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                StepRow(1, stringResource(R.string.sn_step1))
                StepRow(2, stringResource(R.string.sn_step2))
                StepRow(3, stringResource(R.string.sn_step3))
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(
                    when (state) {
                        1 -> R.string.sn_connecting
                        2 -> R.string.sn_connected
                        else -> R.string.sn_retry
                    }
                ),
                onClick = { state = 1 },
                enabled = state == 0,
                leadingIcon = if (state == 2) Icons.Filled.CheckCircle else Icons.Filled.Refresh
            )
            Spacer(Modifier.height(12.dp))
            OutlineButton(
                text = stringResource(R.string.sn_settings),
                onClick = {
                    // Ajustes de Wi-Fi del teléfono (el sensor usa Wi-Fi)
                    runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
                },
                leadingIcon = Icons.Filled.Tune
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CloudOff, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.sn_offline_mode), fontSize = 12.sp, color = EiseniaGray)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StepRow(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(EiseniaGreen),
            contentAlignment = Alignment.Center
        ) { Text("$number", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 13.sp, color = EiseniaBrown, lineHeight = 19.sp, modifier = Modifier.weight(1f))
    }
}

// ═════════════════════════ 3. SIN CONEXIÓN (offline) ═════════════════════════

@Composable
fun OfflineScreen(
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    var checking by remember { mutableStateOf(false) }
    var stillOffline by remember { mutableStateOf(false) }

    // Si vuelve el internet, regresamos solos
    LaunchedEffect(NetworkMonitor.isOnline) {
        if (NetworkMonitor.isOnline) onBack()
    }
    LaunchedEffect(checking) {
        if (checking) {
            NetworkMonitor.recheck()
            delay(1000)
            checking = false
            stillOffline = !NetworkMonitor.isOnline
        }
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.of_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(R.drawable.sin_conexion), contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                )
                // Insignia roja de "sin Wi-Fi" (se dibuja aquí, no va dentro de la imagen)
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(12.dp).size(44.dp)
                        .clip(CircleShape).background(EiseniaDanger),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.WifiOff, null, tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.of_heading), fontSize = 24.sp, fontWeight = FontWeight.Bold,
                color = EiseniaBrown, textAlign = TextAlign.Center, lineHeight = 30.sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.of_text), fontSize = 14.sp, color = EiseniaGray,
                textAlign = TextAlign.Center, lineHeight = 21.sp
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(if (checking) R.string.sn_connecting else R.string.sn_retry),
                onClick = { stillOffline = false; checking = true },
                enabled = !checking,
                leadingIcon = Icons.Filled.Refresh
            )
            if (stillOffline) {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.of_still_offline), fontSize = 12.sp, color = EiseniaDangerText, textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(24.dp))
            val shape = RoundedCornerShape(20.dp)
            Row(
                Modifier.fillMaxWidth().clip(shape).background(EiseniaSoftRed)
                    .border(1.dp, EiseniaSoftRedBorder, shape).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(EiseniaSoftRedBorder),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.WifiOff, null, tint = EiseniaDangerText, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.of_tip_title), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EiseniaGray)
                    Text(stringResource(R.string.of_tip_text), fontSize = 13.sp, color = EiseniaBrown, lineHeight = 18.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
