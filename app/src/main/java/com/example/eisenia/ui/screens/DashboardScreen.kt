package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onNewBatch: () -> Unit,
    onOpenCompost: (String) -> Unit,
    onOpenMonitor: (String) -> Unit,
    onOpenRecommendations: (String) -> Unit,
    onOpenCommunity: () -> Unit,                      // <-- NUEVO
    onOpenGuide: (String) -> Unit                     // abre la guía paso a paso de esa composta
) {
    val compostas = CompostStore.all                  // solo las que TÚ creas
    if (compostas.isEmpty()) {
        EmptyDashboard(onNewBatch = onNewBatch, onOpenCommunity = onOpenCommunity)
        return
    }
    val pagerState = rememberPagerState(pageCount = { compostas.size })
    val current = compostas[pagerState.currentPage.coerceIn(0, compostas.lastIndex)]

    // Si acabas de crear una composta: nos deslizamos a ella y avisamos
    val snackbarHost = remember { androidx.compose.material3.SnackbarHostState() }
    val createdId = CompostStore.justCreatedId
    val createdMsg = stringResource(R.string.ds_created)
    LaunchedEffect(createdId) {
        if (createdId != null) {
            val index = compostas.indexOfFirst { it.id == createdId }
            if (index >= 0) pagerState.animateScrollToPage(index)
            snackbarHost.showSnackbar(createdMsg)
            CompostStore.consumeCreated()
        }
    }

    // Tareas marcadas por el usuario (se guardan en el teléfono)
    fun isDone(task: Task) = AlertStore.isTaskDone(current.id, task.key, task.done)
    val pending = current.tasks.count { !isDone(it) }

    Scaffold(
        containerColor = EiseniaBg,
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = {}) },
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHost) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewBatch,
                containerColor = EiseniaGreen, contentColor = Color.White, shape = CircleShape
            ) { Icon(Icons.Filled.Add, stringResource(R.string.ds_add)) }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    stringResource(R.string.ds_community), color = EiseniaGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier                                   // <-- NUEVO: ahora se puede tocar
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenCommunity() }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
            Text(stringResource(R.string.ds_hello_again), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
            Text(stringResource(R.string.ds_on_track), color = EiseniaGray, fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))

            // Compostas deslizables
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp
            ) { page ->
                CompostaCard(
                    composta = compostas[page],
                    onClick = { onOpenCompost(compostas[page].id) },
                    onRecommendations = { onOpenRecommendations(compostas[page].id) },
                    onOpenGuide = { onOpenGuide(compostas[page].id) }
                )
            }

            // Puntos indicadores
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(compostas.size) { i ->
                    val selected = i == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) EiseniaGreen else EiseniaLine)
                    )
                }
            }

            // Sensores (cambian con la composta seleccionada)
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.ds_sensors), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                // Abre Monitoreo en Tiempo Real de la composta seleccionada
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenMonitor(current.id) }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.ds_view_charts), fontSize = 13.sp, color = EiseniaGray)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = EiseniaGray)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SensorCard(
                    Icons.Filled.Thermostat, Color(0xFFD9534F), stringResource(R.string.sensor_temp),
                    current.temp.roundToInt().toString(), "°C",
                    stringResource(if (current.tempOk) R.string.ds_optimal else R.string.ds_check),
                    if (current.tempOk) EiseniaGreen else EiseniaSalmon,
                    Modifier.weight(1f),
                    onClick = { onOpenMonitor(current.id) }
                )
                SensorCard(
                    Icons.Filled.WaterDrop, Color(0xFF3B82F6), stringResource(R.string.sensor_humidity),
                    current.humidity.toString(), "%",
                    stringResource(if (current.humidityOk) R.string.ds_optimal else R.string.ds_check),
                    if (current.humidityOk) EiseniaGreen else EiseniaSalmon,
                    Modifier.weight(1f),
                    onClick = { onOpenMonitor(current.id) }
                )
            }

            // Tareas (cambian con la composta seleccionada)
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarMonth, null, tint = EiseniaGreen)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ds_tasks_title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                }
                Text(stringResource(R.string.ds_pending_today, pending), color = EiseniaSalmon, fontSize = 13.sp)
            }
            Spacer(Modifier.height(12.dp))
            current.tasks.forEach { task ->
                val done = isDone(task)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(EiseniaSurface)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { AlertStore.setTaskDone(current.id, task.key, !done) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            null, tint = if (done) EiseniaGreen else EiseniaGray
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        stringResource(task.titleRes), fontSize = 15.sp,
                        color = if (done) EiseniaGray else EiseniaBrown,
                        textDecoration = if (done) TextDecoration.LineThrough else null
                    )
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompostaCard(
    composta: Composta,
    onClick: () -> Unit,
    onRecommendations: () -> Unit,
    onOpenGuide: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(EiseniaGreenLight)
            .clickable { onClick() }
    ) {
        // FillWidth = la imagen ocupa todo el ancho y se ve completa, sin recortes
        Image(
            painter = painterResource(composta.image),
            contentDescription = composta.name,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
        Column(modifier = Modifier.padding(16.dp)) {
            // Fase y porcentaje salen del paso en el que va la guía de esta composta
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(stringResource(R.string.ds_phase, stringResource(composta.phaseRes)), EiseniaGreen, Color.White)
                Chip(stringResource(R.string.ds_completed, composta.completedPercent), EiseniaSurface, EiseniaGreen)
                // Acceso directo a las recomendaciones de uso de este tipo de composta
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EiseniaGreenLight)
                        .border(1.dp, EiseniaSoftGreenBorder, CircleShape)
                        .clickable { onRecommendations() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lightbulb, null, tint = EiseniaGreen, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.ds_recommendations), fontSize = 11.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(composta.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                    Text(composta.startedLabel(), fontSize = 13.sp, color = EiseniaGray)
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = EiseniaGreenDark)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.ds_maturity), fontSize = 12.sp, color = EiseniaGreenDark)
                Text(stringResource(R.string.cd_day_label, composta.dayNumber, composta.totalDays), fontSize = 12.sp, color = EiseniaGreenDark, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { composta.progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = EiseniaGreen, trackColor = EiseniaSoftGreenBorder
            )

            // Acceso directo a la guía con los pasos
            Spacer(Modifier.height(14.dp))
            val totalSteps = guideStepsFor(composta.method).size
            val doneSteps = composta.guideStep
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(EiseniaGreen)
                    .clickable { onOpenGuide() }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.MenuBook, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    when {
                        doneSteps >= totalSteps -> stringResource(R.string.guide_review)
                        doneSteps == 0 -> stringResource(R.string.guide_start, totalSteps)
                        else -> stringResource(R.string.ds_guide_continue, doneSteps, totalSteps)
                    },
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun Chip(text: String, bg: Color, fg: Color) {
    Text(
        text, fontSize = 11.sp, color = fg, fontWeight = FontWeight.Medium,
        modifier = Modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun SensorCard(
    icon: ImageVector, iconTint: Color, label: String,
    value: String, unit: String, status: String, statusColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(EiseniaSurface)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Icon(icon, null, tint = iconTint)
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 13.sp, color = EiseniaGray)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
            Text(" $unit", fontSize = 13.sp, color = EiseniaGray, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
            Spacer(Modifier.width(6.dp))
            Text(status, fontSize = 11.sp, color = statusColor, fontWeight = FontWeight.Bold)
        }
    }
}
// Perfil nuevo: todavía no hay compostas
@Composable
private fun EmptyDashboard(onNewBatch: () -> Unit, onOpenCommunity: () -> Unit) {
    Scaffold(
        containerColor = EiseniaBg,
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = {}) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    stringResource(R.string.ds_community), color = EiseniaGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenCommunity() }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.height(48.dp))
            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(EiseniaGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(64.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.ds_hello_name, ProfileStore.name.substringBefore(' ')),
                fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown
            )
            Spacer(Modifier.height(8.dp))
            Text(
                androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.ds_empty_title),
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.ds_empty_text),
                fontSize = 14.sp, color = EiseniaGray, lineHeight = 21.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            com.example.eisenia.ui.components.PrimaryButton(
                androidx.compose.ui.res.stringResource(com.example.eisenia.R.string.ds_empty_button),
                onClick = onNewBatch,
                leadingIcon = Icons.Filled.Add
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
