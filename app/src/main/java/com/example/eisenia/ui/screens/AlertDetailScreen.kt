package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*

@Composable
fun AlertDetailScreen(
    alertId: String,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onOpenCompost: (String) -> Unit,
    onOpenRange: (String) -> Unit = {}
) {
    val item = AlertStore.notifications.firstOrNull { it.id == alertId }

    // Si la notificación ya no existe (por ejemplo, se limpió la lista) regresamos
    if (item == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    val s = styleFor(item.type)
    val shape = RoundedCornerShape(24.dp)
    val icon = if (item.type == AlertType.DONE) Icons.Filled.CheckCircle else iconFor(item.kind)
    val composta = findComposta(item.compostaId)

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.ad_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 2, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // ───────── Tarjeta principal con el mensaje completo ─────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(s.bg)
                    .border(1.dp, s.border, shape)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(s.iconBg),
                        contentAlignment = Alignment.Center
                    ) { Icon(icon, null, tint = s.iconTint, modifier = Modifier.size(28.dp)) }

                    Spacer(Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            stringResource(s.chipTextRes),
                            fontSize = 11.sp, color = s.chipFg,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(s.chipBg)
                                .border(1.dp, s.chipBorder, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            item.title,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold,
                            color = EiseniaBrown, lineHeight = 22.sp
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Mensaje completo (sin límite de líneas)
                Text(item.message, fontSize = 15.sp, color = EiseniaBrown, lineHeight = 22.sp)

                if (item.hint.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(item.hint, fontSize = 13.sp, color = EiseniaGray, lineHeight = 19.sp)
                }

                Spacer(Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(item.whenLabel, fontSize = 12.sp, color = EiseniaGray)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Spa, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(composta.name, fontSize = 12.sp, color = EiseniaGray)
                }
            }

            Spacer(Modifier.height(24.dp))

            PrimaryButton(
                text = stringResource(R.string.ad_view_status),
                onClick = { onOpenCompost(item.compostaId) }
            )

            // Alertas de temperatura / humedad: acceso a "Valores fuera de rango"
            if (item.type != AlertType.DONE && (item.kind == AlertKind.TEMP || item.kind == AlertKind.HUMIDITY)) {
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.rg_see_ranges),
                    leadingIcon = Icons.Filled.Warning,
                    onClick = { onOpenRange(item.compostaId) }
                )
            }

            if (item.type != AlertType.DONE) {
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = stringResource(R.string.ad_mark_done),
                    leadingIcon = Icons.Filled.CheckCircle,
                    onClick = {
                        AlertStore.markDone(item.id)
                        onBack()
                    }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}