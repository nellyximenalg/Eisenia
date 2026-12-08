package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes

private val AmberBg: Color get() = EiseniaSoftAmber
private val AmberBorder: Color get() = EiseniaSoftAmberBorder
private val AmberText: Color get() = EiseniaAmberText
private val AmberStrong = Color(0xFFB8860B)

// ═════════════════════════════════════════════════════════
//  APLICACIÓN DIRECTA
// ═════════════════════════════════════════════════════════
@Composable
fun ApplyScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onFullGuide: () -> Unit
) {
    val guide = remember(method) { useGuideFor(method) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rc_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            GuideHero(R.drawable.uso_aplicacion)

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(12.dp))
                HeaderCard(
                    title = stringResource(R.string.rc_card_apply),
                    description = stringResource(guide.applyDescriptionRes),
                    topRow = {
                        SoftChip(stringResource(R.string.ug_chip_soil), EiseniaGreenLight, EiseniaGreen, Icons.Filled.Eco)
                        SoftChip(stringResource(R.string.rc_level_easy), AmberBg, AmberText)
                    }
                )

                Spacer(Modifier.height(24.dp))
                SectionTitle(stringResource(R.string.ug_steps))
                Spacer(Modifier.height(14.dp))
                guide.applySteps.forEachIndexed { i, step ->
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(EiseniaLine),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(stringResource(step.titleRes), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                            Spacer(Modifier.height(2.dp))
                            Text(stringResource(step.textRes), fontSize = 13.sp, color = EiseniaGray, lineHeight = 19.sp)
                        }
                    }
                }

                // Aviso importante
                val warnShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(warnShape)
                        .background(AmberBg)
                        .border(1.dp, AmberBorder, warnShape)
                ) {
                    Box(Modifier.fillMaxWidth().height(4.dp).background(AmberStrong))
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(EiseniaSoftAmberBorder),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Filled.Warning, null, tint = AmberStrong, modifier = Modifier.size(20.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(stringResource(R.string.ug_warning), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberText)
                            Spacer(Modifier.height(2.dp))
                            Text(stringResource(guide.applyWarningRes), fontSize = 12.sp, color = AmberText, lineHeight = 17.sp)
                        }
                    }
                }

                // Pie
                Spacer(Modifier.height(28.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFullGuide() }
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.ug_full_guide),
                        fontSize = 11.sp, color = EiseniaGray, letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

// ═════════════════════════════════════════════════════════
//  DETALLES DEL ABONO (Beneficios)
// ═════════════════════════════════════════════════════════
@Composable
fun BenefitsScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onStart: () -> Unit,
    onFrequency: () -> Unit
) {
    val guide = remember(method) { useGuideFor(method) }
    var favorite by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.ug_details_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            GuideHero(R.drawable.uso_beneficios)

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(12.dp))
                HeaderCard(
                    title = stringResource(R.string.rc_card_benefits),
                    description = stringResource(guide.benefitsIntroRes),
                    topRow = {
                        SoftChip(stringResource(R.string.ug_complexity), AmberBg, AmberText)
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { favorite = !favorite }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                null,
                                tint = if (favorite) EiseniaSalmon else EiseniaGray,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.ug_favorite), fontSize = 12.sp, color = EiseniaGray)
                        }
                    },
                    bottom = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(EiseniaGreenLight)
                                .border(1.dp, EiseniaSoftGreenBorder, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Filled.Info, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(stringResource(guide.benefitsFactRes), fontSize = 13.sp, color = EiseniaGreenDark)
                        }
                    }
                )

                // Ventajas principales
                Spacer(Modifier.height(24.dp))
                Text(stringResource(R.string.ug_main_benefits), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                Spacer(Modifier.height(12.dp))
                val icons = listOf(Icons.Filled.Eco, Icons.Filled.WaterDrop, Icons.Filled.Shield, Icons.Filled.AutoAwesome)
                val tints = listOf(EiseniaGreen, AmberStrong, EiseniaGreen, AmberStrong)
                guide.benefits.forEachIndexed { i, b ->
                    val shape = RoundedCornerShape(18.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(EiseniaSurface)
                            .border(1.dp, EiseniaLine, shape)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(icons[i], null, tint = tints[i], modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(stringResource(b.titleRes), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                            Spacer(Modifier.height(2.dp))
                            Text(stringResource(b.textRes), fontSize = 13.sp, color = EiseniaGray, lineHeight = 19.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Impacto en el cultivo
                Spacer(Modifier.height(14.dp))
                val chartShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(chartShape)
                        .background(EiseniaSurface)
                        .border(1.dp, EiseniaLine, chartShape)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timeline, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.ug_impact), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.ug_compare), fontSize = 12.sp, color = EiseniaGray)
                    Spacer(Modifier.height(14.dp))
                    CompareChart(guide.chart)
                }

                // Acciones
                Spacer(Modifier.height(24.dp))
                PrimaryButton(stringResource(R.string.ug_start_apply), onClick = onStart)
                Spacer(Modifier.height(12.dp))
                val linkPre = stringResource(R.string.ug_link_pre)
                val linkLabel = stringResource(R.string.rc_card_frequency)
                val linkPost = stringResource(R.string.ug_link_post)
                val linkText = buildAnnotatedString {
                    append("$linkPre ")
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "frecuencia",
                            styles = TextLinkStyles(
                                SpanStyle(
                                    color = EiseniaGreen,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            )
                        ) { onFrequency() }
                    ) { append(linkLabel) }
                    append(" $linkPost")
                }
                Text(
                    linkText, fontSize = 12.sp, color = EiseniaGray, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CompareChart(bars: List<ChartBar>) {
    val common = EiseniaLine

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.height(130.dp).width(28.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(100, 75, 50, 25, 0).forEach {
                    Text("$it", fontSize = 10.sp, color = EiseniaGray)
                }
            }
            Canvas(modifier = Modifier.weight(1f).height(130.dp)) {
                val w = size.width
                val h = size.height

                repeat(5) { i ->
                    val y = h * i / 4
                    drawLine(
                        EiseniaLine,
                        Offset(0f, y),
                        Offset(w, y),
                        1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                }

                val groupW = w / bars.size
                val barW = groupW * 0.22f
                val gap = 2.dp.toPx()
                val radius = CornerRadius(4.dp.toPx())

                bars.forEachIndexed { i, b ->
                    val cx = groupW * i + groupW / 2
                    val hCommon = h * b.common / 100f
                    val hCompost = h * b.compost / 100f
                    drawRoundRect(
                        common,
                        Offset(cx - barW - gap, h - hCommon),
                        Size(barW, hCommon),
                        radius
                    )
                    drawRoundRect(
                        EiseniaGreen,
                        Offset(cx + gap, h - hCompost),
                        Size(barW, hCompost),
                        radius
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp)) {
            bars.forEach {
                Text(
                    stringResource(it.labelRes), fontSize = 11.sp, color = EiseniaGray, textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(common))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.ug_common_soil), fontSize = 11.sp, color = EiseniaGray)
            Spacer(Modifier.width(16.dp))
            Box(Modifier.size(8.dp).clip(CircleShape).background(EiseniaGreen))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.ug_with_compost), fontSize = 11.sp, color = EiseniaGray)
        }
    }
}

// ═════════════════════════════════════════════════════════
//  FRECUENCIA DE USO
// ═════════════════════════════════════════════════════════
@Composable
fun FrequencyScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    val guide = remember(method) { useGuideFor(method) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val msgReminderExists = stringResource(R.string.ug_reminder_exists)
    val msgReminderCreated = stringResource(R.string.ug_reminder_created)

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rc_card_frequency), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            GuideHero(R.drawable.uso_frecuencia)

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.ug_calendar_guide), fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif, color = EiseniaGreenDark
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(guide.frequencyIntroRes), fontSize = 14.sp, color = EiseniaGray, lineHeight = 21.sp)

                // Tabla
                Spacer(Modifier.height(18.dp))
                val tableShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tableShape)
                        .background(EiseniaSurface)
                        .border(1.dp, EiseniaLine, tableShape)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EiseniaLine)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(stringResource(R.string.ug_category), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EiseniaGreenDark, modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.ug_frequency), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EiseniaGreenDark, modifier = Modifier.width(130.dp))
                    }
                    guide.frequencyRows.forEachIndexed { i, row ->
                        if (i > 0) HorizontalDivider(color = EiseniaLine)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(EiseniaGreenLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(categoryIcon(row.categoryRes), null, tint = EiseniaGreen, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(stringResource(row.categoryRes), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = EiseniaGreenDark)
                                    Text(stringResource(row.doseRes), fontSize = 10.sp, color = EiseniaGray)
                                }
                            }
                            Column(modifier = Modifier.width(130.dp)) {
                                Text(stringResource(row.frequencyRes), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown)
                                Spacer(Modifier.height(3.dp))
                                LevelChip(row.levelRes)
                            }
                        }
                    }
                }

                // Pro-tip
                Spacer(Modifier.height(18.dp))
                val tipShape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(tipShape)
                        .background(EiseniaSoftAmber)
                        .border(1.dp, EiseniaSoftAmber, tipShape)
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Info, null, tint = AmberStrong, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.ug_pro_tip), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberText)
                        Spacer(Modifier.height(2.dp))
                        Text(stringResource(guide.proTipRes), fontSize = 12.sp, color = EiseniaGray, lineHeight = 17.sp)
                    }
                }

                // Recordatorio
                Spacer(Modifier.height(22.dp))
                PrimaryButton(
                    stringResource(R.string.ug_set_reminder),
                    onClick = {
                        val id = "rec-${method.id}"
                        val exists = AlertStore.extraTasks.any { it.id == id }
                        if (!exists) {
                            AlertStore.extraTasks.add(
                                TaskItem(
                                    id = id,
                                    compostaId = compostaIdFor(method),
                                    title = "",
                                    whenLabel = "",
                                    today = false,
                                    titleRes = R.string.ug_reminder_title,
                                    whenRes = guide.reminderWhenRes
                                )
                            )
                        }
                        scope.launch {
                            snackbar.showSnackbar(
                                if (exists) msgReminderExists else msgReminderCreated
                            )
                        }
                    },
                    leadingIcon = Icons.Filled.Notifications
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    stringResource(R.string.ug_reminder_note),
                    fontSize = 12.sp, fontStyle = FontStyle.Italic, color = EiseniaGray,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun categoryIcon(@StringRes category: Int): ImageVector = when (category) {
    R.string.ug_cat_veg -> Icons.Filled.Eco
    R.string.ug_cat_flowers -> Icons.Filled.LocalFlorist
    R.string.ug_cat_herbs -> Icons.Filled.Grass
    R.string.ug_cat_pots -> Icons.Filled.Spa
    R.string.ug_cat_trees -> Icons.Filled.Park
    R.string.ug_cat_lawn -> Icons.Filled.Landscape
    else -> Icons.Filled.Eco
}

@Composable
private fun LevelChip(@StringRes level: Int) {
    val (bg, fg) = when (level) {
        R.string.ug_level_intense -> EiseniaGreen to Color.White
        R.string.ug_level_medium -> EiseniaGreenLight to EiseniaGreen
        else -> EiseniaLine to EiseniaGray
    }
    Text(
        stringResource(level), fontSize = 10.sp, fontWeight = FontWeight.Medium, color = fg,
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

// ═════════════════════════════════════════════════════════
//  Componentes compartidos
// ═════════════════════════════════════════════════════════
@Composable
private fun GuideHero(@DrawableRes image: Int) {
    Image(
        painter = painterResource(image),
        contentDescription = null,
        contentScale = ContentScale.FillWidth,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SoftChip(text: String, bg: Color, fg: Color, icon: ImageVector? = null) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, fontSize = 11.sp, color = fg, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(EiseniaGreen)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
    }
}

@Composable
private fun HeaderCard(
    title: String,
    description: String,
    topRow: @Composable RowScope.() -> Unit,
    bottom: (@Composable ColumnScope.() -> Unit)? = null
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .clip(shape)
            .background(EiseniaSurface)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            content = topRow
        )
        Spacer(Modifier.height(10.dp))
        Text(
            title, fontSize = 28.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif, color = EiseniaGreenDark
        )
        Spacer(Modifier.height(8.dp))
        Text(description, fontSize = 14.sp, color = EiseniaGray, lineHeight = 21.sp)
        if (bottom != null) {
            Spacer(Modifier.height(14.dp))
            bottom()
        }
    }
}