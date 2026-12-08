package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(
    method: CompostMethod,
    progressKey: String,          // id de la composta
    defaultStep: Int,             // pasos ya completados si todavía no hay avance guardado
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onFinish: () -> Unit          // al completar el último paso (100%)
) {
    val steps = remember(method) { guideStepsFor(method) }

    // Pasos COMPLETADOS (0 = ninguno). Es un estado: al cambiarlo, el progreso se actualiza solo
    val completed = GuideProgress.get(progressKey, defaultStep).coerceIn(0, steps.size)

    // Se abre en el siguiente paso por completar (o en el primero si ya terminaste y quieres repasar)
    val startStep = if (completed >= steps.size) 0 else completed
    val pagerState = rememberPagerState(initialPage = startStep, pageCount = { steps.size })
    val scope = rememberCoroutineScope()

    val current = pagerState.currentPage
    val progress = completed / steps.size.toFloat()
    val percent = (progress * 100).roundToInt()

    val pageDone = current < completed          // este paso ya está completado
    val pageNext = current == completed         // este es el siguiente por completar

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.gd_title), fontSize = 16.sp, color = EiseniaBrown) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    // Volver directo al Dashboard
                    IconButton(onClick = onDashboard) {
                        Icon(Icons.Filled.Home, contentDescription = stringResource(R.string.gd_go_dashboard), tint = EiseniaBrown)
                    }
                    // Ver el siguiente paso (sin completar el actual)
                    if (current < steps.lastIndex) {
                        IconButton(
                            onClick = { scope.launch { pagerState.animateScrollToPage(current + 1) } },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EiseniaSurface)
                                .border(1.dp, EiseniaLine, CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.gd_next), tint = EiseniaBrown)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
            )
        },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // Progreso (según los pasos completados)
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.gd_step_of, current + 1, steps.size),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark
                    )
                    Text(stringResource(R.string.gd_completed_count, completed, steps.size, percent), fontSize = 12.sp, color = EiseniaGray)
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = EiseniaGreen,
                    trackColor = EiseniaLine
                )
            }

            // Pasos (se deslizan)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                pageSpacing = 12.dp
            ) { page ->
                StepCard(step = steps[page], number = page + 1, done = page < completed)
            }

            // Puntos indicadores (los completados van llenos)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(steps.size) { i ->
                    val selected = i == current
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (i < completed || selected) EiseniaGreen else EiseniaLine)
                            .clickable { scope.launch { pagerState.animateScrollToPage(i) } }
                    )
                }
            }

            // Botón para marcar el paso
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                when {
                    pageDone -> OutlineButton(
                        text = stringResource(R.string.gd_done_toggle),
                        onClick = { GuideProgress.set(progressKey, current) },   // este paso y los siguientes vuelven a pendiente
                        leadingIcon = Icons.Filled.CheckCircle
                    )
                    pageNext -> PrimaryButton(
                        text = stringResource(if (current == steps.lastIndex) R.string.gd_complete_last else R.string.gd_mark_done),
                        onClick = {
                            GuideProgress.set(progressKey, current + 1)           // el progreso se actualiza solo
                            if (current == steps.lastIndex) onFinish()            // 100% → pantalla "Composta lista"
                            else scope.launch { pagerState.animateScrollToPage(current + 1) }
                        },
                        leadingIcon = Icons.Filled.Check
                    )
                    else -> PrimaryButton(
                        text = stringResource(R.string.gd_complete_first, completed + 1),
                        onClick = { scope.launch { pagerState.animateScrollToPage(completed) } },
                        enabled = false
                    )
                }
            }
            Text(
                stringResource(R.string.gd_autosave),
                fontSize = 11.sp, color = EiseniaGray, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepCard(step: GuideStep, number: Int, done: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(EiseniaField)
            .verticalScroll(rememberScrollState())
    ) {
        // Imagen + número del paso
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            StepImage(step.imageName)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(if (done) EiseniaGreen else EiseniaBrown.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    null, tint = Color.White, modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("$number", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Text(stringResource(step.titleRes), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(6.dp))
            Text(stringResource(step.subtitleRes), fontSize = 15.sp, fontStyle = FontStyle.Italic, color = EiseniaGray)
            Spacer(Modifier.height(14.dp))
            Text(stringResource(step.descriptionRes), fontSize = 15.sp, color = EiseniaBrown, lineHeight = 24.sp)

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = EiseniaLine)
            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, null, tint = EiseniaGray, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.gd_tips), fontSize = 12.sp, color = EiseniaBrown, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                step.tipsRes.forEach { tip ->
                    Text(
                        stringResource(tip),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = EiseniaGreen,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EiseniaGreenLight)
                            .border(1.dp, EiseniaSoftGreenBorder, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// Busca la imagen por nombre; si todavía no la has agregado, muestra un recuadro verde
@Composable
private fun StepImage(imageName: String) {
    val context = LocalContext.current
    val resId = remember(imageName) {
        context.resources.getIdentifier(imageName, "drawable", context.packageName)
    }
    if (resId != 0) {
        Image(
            painter = painterResource(resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier.fillMaxSize().background(EiseniaGreenLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(64.dp))
        }
    }
}