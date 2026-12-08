package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import androidx.annotation.StringRes
import com.example.eisenia.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    onDashboard: () -> Unit,
    onOpenAlert: (String) -> Unit                     // <-- CAMBIÓ (antes onOpenCompost)
) {
    val notifications = AlertStore.notifications
    val tasks = AlertStore.tasks
    var tab by rememberSaveable { mutableIntStateOf(0) }   // 0 = Notificaciones, 1 = Tareas
    // Solo alertas de compostas que existen en tu perfil
    val mine = notifications.filter { CompostStore.find(it.compostaId) != null }
    val urgent = mine.filter { it.type == AlertType.URGENT }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.al_title), fontSize = 16.sp, color = EiseniaBrown) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
            )
        },
        bottomBar = { EiseniaBottomBar(selectedIndex = 2, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            CriticalBanner(urgent)
            Spacer(Modifier.height(16.dp))
            TabSwitch(selected = tab, onSelect = { tab = it })
            Spacer(Modifier.height(16.dp))

            if (tab == 0) {
                NotificationsSection(notifications, onOpenAlert)   // <-- CAMBIÓ
            } else {
                TasksSection(tasks)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ─────────────── Banner ───────────────
@Composable
private fun CriticalBanner(urgent: List<AlertItem>) {
    val hasUrgent = urgent.isNotEmpty()
    val brush = if (hasUrgent) {
        Brush.horizontalGradient(listOf(Color(0xFFE0877B), EiseniaDangerText))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF5E8F66), EiseniaGreen))
    }
    val checkComposts = stringResource(R.string.al_check_composts)
    val title = when {
        !hasUrgent -> stringResource(R.string.al_none_urgent)
        urgent.size == 1 -> stringResource(R.string.al_one_urgent)
        else -> stringResource(R.string.al_n_urgent, urgent.size)
    }
    val subtitle = if (hasUrgent) urgent.first().hint.ifBlank { checkComposts }
    else stringResource(R.string.al_all_good)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (hasUrgent) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                    null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(if (hasUrgent) R.string.al_critical else R.string.al_all_ok),
                    fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, lineHeight = 28.sp)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Notifications, null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
    }
}

// ─────────────── Pestañas ───────────────
@Composable
private fun TabSwitch(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(EiseniaLine)
            .padding(5.dp)
    ) {
        listOf(stringResource(R.string.pf_notifications), stringResource(R.string.al_tasks)).forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (sel) EiseniaSurface else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label, fontSize = 14.sp,
                    color = if (sel) EiseniaBrown else EiseniaGray,
                    fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

// ─────────────── Notificaciones ───────────────
@Composable
private fun NotificationsSection(
    notifications: SnapshotStateList<AlertItem>,
    onOpenAlert: (String) -> Unit                     // <-- CAMBIÓ
) {
    val visible = notifications.filter { CompostStore.find(it.compostaId) != null }
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.al_recent), fontSize = 11.sp, color = EiseniaGray, letterSpacing = 1.sp)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { AlertStore.clearAll() }
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Delete, null, tint = EiseniaGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.al_clear), fontSize = 14.sp, color = EiseniaGreen)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(72.dp).clip(CircleShape).background(EiseniaGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.NotificationsNone, null, tint = EiseniaGreen, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.al_no_notifs), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.al_no_notifs_text),
                    fontSize = 13.sp, color = EiseniaGray, textAlign = TextAlign.Center
                )
            }
        } else {
            visible.forEach { item ->
                AlertCard(
                    item = item,
                    compostaName = findComposta(item.compostaId).name,
                    onClick = { onOpenAlert(item.id) }          // <-- CAMBIÓ: abre el detalle de la alerta
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

internal class AlertStyle(                              // <-- CAMBIÓ: private -> internal
    val bg: Color,
    val border: Color,
    val iconBg: Color,
    val iconTint: Color,
    @StringRes val chipTextRes: Int,
    val chipBg: Color,
    val chipFg: Color,
    val chipBorder: Color
)

internal fun styleFor(type: AlertType): AlertStyle = when (type) {   // <-- CAMBIÓ: private -> internal
    AlertType.URGENT -> AlertStyle(
        bg = EiseniaSoftRed, border = EiseniaSoftRedBorder,
        iconBg = EiseniaSoftRedBorder, iconTint = EiseniaDangerText,
        chipTextRes = R.string.al_chip_urgent, chipBg = Color(0xFF7A2E2A), chipFg = Color.White,
        chipBorder = Color(0xFF7A2E2A)
    )
    AlertType.PENDING -> AlertStyle(
        bg = EiseniaSurface, border = EiseniaLine,
        iconBg = EiseniaField, iconTint = EiseniaGray,
        chipTextRes = R.string.al_chip_pending, chipBg = EiseniaSurface, chipFg = EiseniaBrown,
        chipBorder = EiseniaLine
    )
    AlertType.DONE -> AlertStyle(
        bg = EiseniaGreenLight, border = EiseniaSoftGreenBorder,
        iconBg = EiseniaGreenLight, iconTint = EiseniaGreen,
        chipTextRes = R.string.al_chip_done, chipBg = EiseniaSalmon, chipFg = Color.White,
        chipBorder = EiseniaSalmon
    )
}

internal fun iconFor(kind: AlertKind): ImageVector = when (kind) {   // <-- CAMBIÓ: private -> internal
    AlertKind.TEMP -> Icons.Filled.Thermostat
    AlertKind.HUMIDITY -> Icons.Filled.WaterDrop
    AlertKind.STRUCTURE -> Icons.Filled.Air
    AlertKind.FEED -> Icons.Filled.Eco
    AlertKind.MAINTENANCE -> Icons.Filled.Build
}

@Composable
private fun AlertCard(item: AlertItem, compostaName: String, onClick: () -> Unit) {
    val s = styleFor(item.type)
    val shape = RoundedCornerShape(20.dp)
    val icon = if (item.type == AlertType.DONE) Icons.Filled.CheckCircle else iconFor(item.kind)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(s.bg)
            .border(1.dp, s.border, shape)
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(46.dp).clip(CircleShape).background(s.iconBg),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = s.iconTint) }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(s.chipTextRes),
                    fontSize = 10.sp, color = s.chipFg,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(s.chipBg)
                        .border(1.dp, s.chipBorder, CircleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                item.message,
                fontSize = 12.sp, color = EiseniaGray, lineHeight = 17.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Schedule, null, tint = EiseniaGray, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "${item.whenLabel} · $compostaName",
                    fontSize = 10.sp, color = EiseniaGray,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = EiseniaGray)
    }
}

// ─────────────── Tareas ───────────────
@Composable
private fun TasksSection(tasks: List<TaskItem>) {
    // Solo tareas de compostas que existen en tu perfil
    val mine = tasks.filter { CompostStore.find(it.compostaId) != null }
    val today = mine.filter { it.today }
    val upcoming = mine.filter { !it.today }

    if (mine.isEmpty()) {
        Text(
            stringResource(R.string.al_no_tasks),
            fontSize = 13.sp, color = EiseniaGray, modifier = Modifier.padding(vertical = 24.dp)
        )
        return
    }

    Column {
        TaskHeader(stringResource(R.string.al_today), stringResource(R.string.al_pending_count, today.count { !it.done }))
        Spacer(Modifier.height(12.dp))
        today.forEach { task ->
            TaskRow(task) { AlertStore.toggleTask(task.id) }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(10.dp))
        TaskHeader(stringResource(R.string.al_upcoming), stringResource(R.string.al_scheduled_count, upcoming.count { !it.done }))
        Spacer(Modifier.height(12.dp))
        upcoming.forEach { task ->
            TaskRow(task) { AlertStore.toggleTask(task.id) }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TaskHeader(title: String, count: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 11.sp, color = EiseniaGray, letterSpacing = 1.sp)
        Text(count, fontSize = 12.sp, color = EiseniaSalmon)
    }
}

@Composable
private fun TaskRow(task: TaskItem, onToggle: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EiseniaSurface)
            .border(1.dp, EiseniaLine, shape)
            .clickable { onToggle() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (task.done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            null,
            tint = if (task.done) EiseniaGreen else EiseniaGray
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (task.titleRes != 0) stringResource(task.titleRes) else task.title, fontSize = 15.sp,
                color = if (task.done) EiseniaGray else EiseniaBrown,
                textDecoration = if (task.done) TextDecoration.LineThrough else null
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${findComposta(task.compostaId).name} · ${if (task.whenRes != 0) stringResource(task.whenRes) else task.whenLabel}",
                fontSize = 11.sp, color = EiseniaGray
            )
        }
    }
}