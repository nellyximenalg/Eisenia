package com.example.eisenia.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*
import java.util.Locale

private val BlueHumidity = Color(0xFF3B82F6)

@Composable
fun StatusScreen(
    composta: Composta,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onViewDetails: () -> Unit,
    onOpenGuide: () -> Unit,
    onAddNote: () -> Unit,
    onDeleted: () -> Unit = {}
) {
    var chartTab by remember { mutableIntStateOf(0) }   // 0 = Temperatura, 1 = Humedad
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.cs_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // ───────── Estado general ─────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cs_general), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Text(
                    stringResource(R.string.cs_phase, stringResource(composta.phaseRes)), fontSize = 11.sp, color = EiseniaGreen,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, EiseniaGreen, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            // Al tocar este recuadro se abre la guía paso a paso
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(EiseniaGreenLight)
                    .border(1.dp, EiseniaSoftGreenBorder, RoundedCornerShape(24.dp))
                    .clickable { onOpenGuide() }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Image(
                            painter = painterResource(composta.image),
                            contentDescription = composta.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .border(2.dp, EiseniaSoftGreenBorder, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(EiseniaGreen),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp)) }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(composta.happyTitleRes), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                        Spacer(Modifier.height(2.dp))
                        Text(stringResource(composta.happyMessageRes), fontSize = 13.sp, color = EiseniaGray)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.cs_cycle_progress), fontSize = 11.sp, color = EiseniaGreenDark)
                    Text("${composta.completedPercent}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { composta.progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = EiseniaGreen,
                    trackColor = EiseniaSoftGreenBorder
                )
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.cs_started, composta.startShort()), fontSize = 10.sp, color = EiseniaGray)
                    }
                    Text(stringResource(R.string.cs_estimated, composta.endShort()), fontSize = 10.sp, color = EiseniaGray)
                }

                // Acceso a la guía (muestra el paso donde te quedaste)
                Spacer(Modifier.height(14.dp))
                val savedStep = composta.guideStep
                val totalSteps = guideStepsFor(composta.method).size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(EiseniaSurface.copy(alpha = 0.75f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MenuBook, null, tint = EiseniaGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (savedStep >= totalSteps) stringResource(R.string.guide_review)
                        else if (savedStep == 0) stringResource(R.string.guide_start, totalSteps)
                        else stringResource(R.string.cs_guide_continue, savedStep + 1, totalSteps),
                        fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EiseniaGreenDark,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = EiseniaGreen)
                }
            }

            // ───────── Sensores en vivo (solo temperatura y humedad) ─────────
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cs_live_sensors), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Row(
                    modifier = Modifier.clickable { onViewDetails() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.cs_view_details), fontSize = 13.sp, color = EiseniaGray)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = EiseniaGray)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LiveSensorCard(
                    icon = Icons.Filled.Thermostat, iconTint = Color(0xFFD9534F),
                    value = String.format(Locale.US, "%.1f", composta.temp), unit = "°C",
                    label = stringResource(R.string.sensor_temp_caps), ok = composta.tempOk, showTrend = true,
                    modifier = Modifier.weight(1f)
                )
                LiveSensorCard(
                    icon = Icons.Filled.WaterDrop, iconTint = BlueHumidity,
                    value = composta.humidity.toString(), unit = "%",
                    label = stringResource(R.string.sensor_humidity_caps), ok = composta.humidityOk, showTrend = false,
                    modifier = Modifier.weight(1f)
                )
            }

            // ───────── Historial reciente (solo temperatura y humedad) ─────────
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.cs_history), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChartChip(stringResource(R.string.sensor_temp_caps), selected = chartTab == 0) { chartTab = 0 }
                ChartChip(stringResource(R.string.sensor_humidity_caps), selected = chartTab == 1) { chartTab = 1 }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaField)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Timeline, null, tint = EiseniaGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(if (chartTab == 0) R.string.cs_var_temp else R.string.cs_var_hum),
                        fontSize = 11.sp, color = EiseniaBrown, fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(12.dp))
                if (chartTab == 0) {
                    val maxV = composta.tempSeries.max()
                    val yMax = ((maxV / 20).toInt() + 1) * 20f
                    LineChart(values = composta.tempSeries, yMax = yMax, color = EiseniaSalmon)
                } else {
                    LineChart(values = composta.humiditySeries, yMax = 100f, color = BlueHumidity)
                }
            }

            // ───────── Próximas tareas ─────────
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cs_upcoming), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Icon(Icons.Filled.History, null, tint = EiseniaGray)
            }
            Spacer(Modifier.height(12.dp))
            composta.upcoming.forEach { task ->
                UpcomingCard(task)
                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(EiseniaLine)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Filled.Info, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(stringResource(R.string.cs_tip), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
                    Spacer(Modifier.height(2.dp))
                    Text("\"${stringResource(composta.tipRes)}\"", fontSize = 13.sp, fontStyle = FontStyle.Italic, color = EiseniaGray)
                }
            }

            val alertRes = composta.alertRes
            if (alertRes != null) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(EiseniaSoftRed)
                        .border(1.dp, EiseniaSoftRedBorder, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Warning, null, tint = EiseniaDangerText, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(alertRes), fontSize = 13.sp, color = EiseniaDangerText)
                }
            }

            // ───────── Última bitácora (tomada de tus notas) ─────────
            val lastNote = LogStore.latestFor(composta.id)
            val lastText = if (lastNote != null) lastNote.text.ifBlank { lastNote.title } else stringResource(composta.lastLogRes)
            val agoDays = composta.lastLogAgoDays
            val lastAgo = if (lastNote != null) relativeAgo(lastNote.timestamp) else when {
                agoDays == null -> stringResource(R.string.cd_no_notes)
                agoDays == 1 -> stringResource(R.string.lg_ago_day)
                else -> stringResource(R.string.lg_ago_days, agoDays)
            }
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaField)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.History, null, tint = EiseniaBrown, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.cs_last_log), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EiseniaBrown)
                    }
                    Text(lastAgo, fontSize = 11.sp, color = EiseniaGray)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "\"$lastText\"",
                    fontSize = 13.sp, fontStyle = FontStyle.Italic, color = EiseniaGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(EiseniaLine)
                        .padding(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlineButton(stringResource(R.string.cs_add_note), onClick = onAddNote)
            }

            // Solo las compostas que tú creaste se pueden eliminar
            if (CompostStore.isCreated(composta.id)) {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, EiseniaSoftRedBorder, RoundedCornerShape(16.dp))
                        .clickable { confirmDelete = true }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DeleteOutline, null, tint = EiseniaDangerText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.cs_delete),
                        fontSize = 14.sp, fontWeight = FontWeight.Medium, color = EiseniaDangerText
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = EiseniaSurface,
            title = {
                Text(
                    androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.cs_delete_title),
                    color = EiseniaBrown, fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.cs_delete_text, composta.name),
                    color = EiseniaGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    CompostStore.delete(composta.id)
                    onDeleted()
                }) {
                    Text(
                        androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.cs_delete_confirm),
                        color = EiseniaDangerText, fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.lg_cancel), color = EiseniaGreen)
                }
            }
        )
    }
}

@Composable
private fun LiveSensorCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    unit: String,
    label: String,
    ok: Boolean,
    showTrend: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (ok) EiseniaSurface else EiseniaSoftRed)
            .border(1.dp, if (ok) EiseniaLine else EiseniaSoftRedBorder, shape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = iconTint)
            if (showTrend) {
                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = EiseniaGray, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                color = if (ok) EiseniaBrown else EiseniaSalmon
            )
            Text(
                unit, fontSize = 13.sp, color = if (ok) EiseniaGray else EiseniaSalmon,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = EiseniaGray)
    }
}

@Composable
private fun ChartChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = if (selected) Color.White else EiseniaGray,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) EiseniaGreen else Color.Transparent)
            .border(1.dp, if (selected) EiseniaGreen else EiseniaLine, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    )
}

@Composable
private fun LineChart(values: List<Float>, yMax: Float, color: Color) {
    val xLabels = listOf("08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00")

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.height(140.dp).width(30.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(4, 3, 2, 1, 0).forEach { i ->
                    Text((yMax * i / 4).toInt().toString(), fontSize = 10.sp, color = EiseniaGray)
                }
            }
            Canvas(modifier = Modifier.weight(1f).height(140.dp)) {
                val w = size.width
                val h = size.height

                // Líneas de la cuadrícula
                repeat(5) { i ->
                    val y = h * i / 4
                    drawLine(
                        color = EiseniaLine,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }

                val stepX = w / (values.size - 1)
                val pts = values.mapIndexed { i, v ->
                    Offset(i * stepX, h - (v / yMax) * h)
                }

                fun curve(path: Path) {
                    path.moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        val p0 = pts[i - 1]
                        val p1 = pts[i]
                        val cx = (p0.x + p1.x) / 2
                        path.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                }

                val line = Path().also { curve(it) }
                val area = Path().also {
                    curve(it)
                    it.lineTo(w, h)
                    it.lineTo(0f, h)
                    it.close()
                }

                drawPath(
                    area,
                    Brush.verticalGradient(listOf(color.copy(alpha = 0.35f), color.copy(alpha = 0.02f)))
                )
                drawPath(
                    line, color,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 30.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            xLabels.forEach { Text(it, fontSize = 9.sp, color = EiseniaGray) }
        }
    }
}

@Composable
private fun UpcomingCard(task: UpcomingTask) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (task.urgent) EiseniaSoftRed else EiseniaField)
            .border(1.dp, if (task.urgent) EiseniaSoftRedBorder else EiseniaLine, shape)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (task.urgent) EiseniaSoftRed else EiseniaLine),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (task.urgent) Icons.Filled.WaterDrop else Icons.Filled.Timeline,
                null,
                tint = if (task.urgent) EiseniaSalmon else EiseniaGray
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(task.categoryRes), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    color = if (task.urgent) EiseniaSalmon else EiseniaGray
                )
                Text(
                    stringResource(task.whenRes), fontSize = 10.sp, color = EiseniaGray,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EiseniaSurface)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(stringResource(task.titleRes), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Text(stringResource(task.descriptionRes), fontSize = 12.sp, color = EiseniaGray)
        }
    }
}