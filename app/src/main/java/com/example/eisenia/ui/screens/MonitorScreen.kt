package com.example.eisenia.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.theme.*
import java.util.Locale
import com.example.eisenia.ui.components.LocalMainNav
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource
import androidx.annotation.StringRes

private val HumidityBlue = Color(0xFF3B82F6)
private val TempRed = Color(0xFFD9534F)

private class ChartSeries(val values: List<Float>, val color: Color)

// ─────────────────────────────────────────────────────────────
//  Pantalla principal: elige vista vertical u horizontal
// ─────────────────────────────────────────────────────────────
@Composable
fun MonitorScreen(
    composta: Composta,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onSensorHelp: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    var param by rememberSaveable { mutableIntStateOf(0) }   // 0 = Temperatura, 1 = Humedad
    var range by rememberSaveable { mutableIntStateOf(2) }   // 0 = 1H, 1 = 6H, 2 = 24H, 3 = 7D
    val info = remember(composta.id) { monitorInfoFor(composta.id) }

    // Al salir de esta pantalla se libera la orientación (no al girar el celular)
    DisposableEffect(activity) {
        onDispose {
            if (activity != null && !activity.isChangingConfigurations) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    // En horizontal, "atrás" regresa a la vista vertical
    BackHandler(enabled = isLandscape) {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    if (isLandscape) {
        LandscapeMonitor(
            composta = composta,
            info = info,
            param = param,
            onParam = { param = it },
            range = range,
            onRange = { range = it },
            onBack = { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT },
            onDashboard = onDashboard
        )
    } else {
        PortraitMonitor(
            composta = composta,
            info = info,
            onBack = onBack,
            onDashboard = onDashboard,
            onSensorHelp = onSensorHelp,
            onOpenLandscape = { p ->
                param = p
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        )
    }
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

// ─────────────────────────────────────────────────────────────
//  VISTA VERTICAL
// ─────────────────────────────────────────────────────────────
@Composable
private fun PortraitMonitor(
    composta: Composta,
    info: MonitorInfo,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onSensorHelp: () -> Unit,
    onOpenLandscape: (Int) -> Unit
) {
    val anyIssue = !composta.tempOk || !composta.humidityOk

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.mon_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Banner de conexión (rojo y tocable si el sensor perdió el contacto)
            val sensorOnline = SensorStore.isOnline(composta.id)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (sensorOnline) EiseniaGreen else EiseniaDanger)
                    .then(if (sensorOnline) Modifier else Modifier.clickable { onSensorHelp() })
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (sensorOnline) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                    null, tint = Color.White, modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (sensorOnline) stringResource(R.string.mon_connected)
                    else androidx.compose.ui.res.stringResource(R.string.sn_banner_offline),
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (sensorOnline) {
                    Text(stringResource(R.string.mon_signal, info.signal), color = Color.White, fontSize = 10.sp)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            // Imagen del sensor (se difumina hacia el fondo)
            Box {
                Image(
                    painter = painterResource(R.drawable.monitor_sensor),
                    contentDescription = stringResource(R.string.mon_sensor_desc),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(70.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, EiseniaBg)))
                )
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(4.dp))

                // Tarjetas de sensores (tocar = ver en horizontal)
                Row(
                    modifier = Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SensorStatusCard(
                        icon = Icons.Filled.Thermostat, iconBg = EiseniaSoftRed, iconTint = TempRed,
                        title = stringResource(R.string.sensor_temp_caps),
                        value = String.format(Locale.US, "%.1f", composta.temp), unit = "°C",
                        ok = composta.tempOk, trend = trendOf(composta.tempSeries),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOpenLandscape(0) }
                    )
                    SensorStatusCard(
                        icon = Icons.Filled.WaterDrop, iconBg = EiseniaSoftBlue, iconTint = HumidityBlue,
                        title = stringResource(R.string.sensor_humidity_caps),
                        value = composta.humidity.toString(), unit = "%",
                        ok = composta.humidityOk, trend = trendOf(composta.humiditySeries),
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { onOpenLandscape(1) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ScreenRotation, null, tint = EiseniaGray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.mon_tap_hint), fontSize = 11.sp, color = EiseniaGray)
                }

                // Histórico 24h con las dos líneas
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.mon_history_24), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(EiseniaField)
                        .padding(16.dp)
                ) {
                    Text(
                        stringResource(R.string.mon_history_text),
                        fontSize = 12.sp, color = EiseniaGray
                    )
                    Spacer(Modifier.height(12.dp))
                    MonitorChart(
                        series = listOf(
                            ChartSeries(composta.tempSeries, EiseniaSalmon),
                            ChartSeries(composta.humiditySeries, EiseniaGreen)
                        ),
                        yMax = 100f,
                        xLabels = xLabelsFor(2)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        LegendDot(EiseniaSalmon, stringResource(R.string.mon_legend_temp))
                        Spacer(Modifier.width(16.dp))
                        LegendDot(EiseniaGreen, stringResource(R.string.mon_legend_hum))
                    }
                }

                // Estado de la composta
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.mon_compost_state), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(EiseniaGreenLight)
                        .border(1.dp, EiseniaSoftGreenBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EiseniaSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (anyIssue) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                            null,
                            tint = if (anyIssue) EiseniaSalmon else EiseniaGreen
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(stringResource(R.string.mon_rec_title), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EiseniaBrown)
                        Spacer(Modifier.height(4.dp))
                        Text(stringResource(info.recommendation), fontSize = 13.sp, color = EiseniaGray, lineHeight = 19.sp)
                    }
                }

                // Batería del sensor
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(EiseniaField)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(EiseniaGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${info.battery}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.mon_battery), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EiseniaBrown)
                        Text(stringResource(R.string.mon_model), fontSize = 10.sp, color = EiseniaGray)
                    }
                    Icon(Icons.Filled.Info, null, tint = EiseniaGray)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  VISTA HORIZONTAL
// ─────────────────────────────────────────────────────────────
@Composable
private fun LandscapeMonitor(
    composta: Composta,
    info: MonitorInfo,
    param: Int,
    onParam: (Int) -> Unit,
    range: Int,
    onRange: (Int) -> Unit,
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    val mainNav = LocalMainNav.current
    val isTemp = param == 0
    val color = if (isTemp) EiseniaSalmon else HumidityBlue
    val base = if (isTemp) composta.tempSeries else composta.humiditySeries
    val series = remember(composta.id, param, range) { seriesFor(base, range, if (isTemp) 1f else 1.5f) }

    val minV = series.min().roundToInt()
    val maxV = series.max().roundToInt()
    val avgV = series.average().roundToInt()
    val unit = if (isTemp) "°C" else "%"
    val yMax = if (isTemp) ((series.max() / 20).toInt() + 1) * 20f else 100f
    val currentValue = if (isTemp) String.format(Locale.US, "%.1f", composta.temp) else composta.humidity.toString()
    val ok = if (isTemp) composta.tempOk else composta.humidityOk
    val trend = trendOf(base)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(EiseniaBg)
            .safeDrawingPadding()
    ) {
        // Barra lateral
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(84.dp)
                .background(EiseniaSurface)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_eisenia),
                contentDescription = "Eisenia",
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.height(8.dp))
            RailItem(Icons.Filled.Dashboard, stringResource(R.string.nav_dashboard), selected = true, onClick = onDashboard)
            RailItem(Icons.Filled.MenuBook, stringResource(R.string.nav_log), selected = false, onClick = mainNav.onLog)
            RailItem(Icons.Filled.Notifications, stringResource(R.string.nav_alerts), selected = false, onClick = mainNav.onAlerts)
            RailItem(Icons.Filled.Person, stringResource(R.string.nav_profile), selected = false, onClick = mainNav.onProfile)
        }

        // Contenido
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Text(stringResource(R.string.mon_title), fontSize = 22.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown)
            }
            Spacer(Modifier.height(8.dp))

            // Parámetro activo + estado de conexión
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(stringResource(R.string.mon_param_active), fontSize = 10.sp, color = EiseniaGray, letterSpacing = 1.sp)
                    Spacer(Modifier.height(6.dp))
                    ParamSelector(selected = param, onSelect = onParam)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EiseniaGreenLight)
                            .border(1.dp, EiseniaSoftGreenBorder, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(EiseniaGreen))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.mon_connected_dot), fontSize = 12.sp, color = EiseniaGreenDark)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.mon_last_reading, info.lastReadingMin), fontSize = 11.sp, color = EiseniaGray)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Sync, null, tint = EiseniaGreen, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.mon_synced), fontSize = 11.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Tarjeta del parámetro
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(EiseniaField)
                ) {
                    Box {
                        Image(
                            painter = painterResource(R.drawable.monitor_sensor),
                            contentDescription = null,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(Brush.verticalGradient(listOf(Color.Transparent, EiseniaField)))
                        )
                    }
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isTemp) EiseniaSoftRed else EiseniaSoftBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (isTemp) Icons.Filled.Thermostat else Icons.Filled.WaterDrop,
                                    null, tint = if (isTemp) TempRed else HumidityBlue
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    stringResource(if (isTemp) R.string.mon_temperature else R.string.mon_humidity),
                                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EiseniaBrown
                                )
                                Text(stringResource(R.string.mon_main_sensor), fontSize = 12.sp, color = EiseniaGray)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(currentValue, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
                            Text(" $unit", fontSize = 16.sp, color = EiseniaGray, modifier = Modifier.padding(bottom = 6.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusChip(ok)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.mon_trend, stringResource(trend)), fontSize = 9.sp, color = EiseniaGray)
                        }
                    }
                }

                // Historial con gráfica
                Column(
                    modifier = Modifier
                        .weight(1.6f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(EiseniaField)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(if (isTemp) R.string.mon_history_temp else R.string.mon_history_hum),
                            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown,
                            modifier = Modifier.weight(1f)
                        )
                        RangeSelector(selected = range, onSelect = onRange)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatBox(stringResource(R.string.mon_min), "$minV $unit", EiseniaBrown, Modifier.weight(1f))
                        StatBox(stringResource(R.string.mon_max), "$maxV $unit", EiseniaBrown, Modifier.weight(1f))
                        StatBox(stringResource(R.string.mon_avg), "$avgV $unit", EiseniaGreen, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    MonitorChart(
                        series = listOf(ChartSeries(series, color)),
                        yMax = yMax,
                        xLabels = xLabelsFor(range),
                        chartHeight = 120.dp
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Componentes
// ─────────────────────────────────────────────────────────────
@Composable
private fun RailItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) EiseniaGreenLight else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Icon(icon, label, tint = if (selected) EiseniaGreen else EiseniaGray, modifier = Modifier.size(22.dp))
        }
        Text(
            label, fontSize = 10.sp,
            color = if (selected) EiseniaGreen else EiseniaGray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun ParamSelector(selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(EiseniaField)
            .border(1.dp, EiseniaLine, shape)
            .padding(4.dp)
    ) {
        listOf(Icons.Filled.Thermostat to stringResource(R.string.mon_temperature), Icons.Filled.WaterDrop to stringResource(R.string.mon_humidity))
            .forEachIndexed { i, (icon, label) ->
                val sel = i == selected
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) EiseniaSurface else Color.Transparent)
                        .clickable { onSelect(i) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null, tint = if (sel) EiseniaGreen else EiseniaGray, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        label, fontSize = 13.sp,
                        color = if (sel) EiseniaGreenDark else EiseniaGray,
                        fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
    }
}

@Composable
private fun RangeSelector(selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(EiseniaLine)
            .padding(3.dp)
    ) {
        listOf("1H", "6H", "24H", "7D").forEachIndexed { i, label ->
            val sel = i == selected
            Text(
                label, fontSize = 11.sp,
                color = if (sel) EiseniaGreenDark else EiseniaGray,
                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (sel) EiseniaSurface else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(EiseniaField)
            .border(1.dp, EiseniaLine, shape)
            .padding(12.dp)
    ) {
        Text(label.uppercase(), fontSize = 9.sp, color = EiseniaGray)
        Spacer(Modifier.height(4.dp))
        Text(
            value, fontSize = 18.sp, fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace, color = valueColor
        )
    }
}

@Composable
private fun SensorStatusCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    value: String,
    unit: String,
    ok: Boolean,
    @StringRes trend: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(EiseniaField)
            .border(1.dp, EiseniaLine, shape)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = iconTint, modifier = Modifier.size(20.dp)) }
            StatusChip(ok)
        }
        Spacer(Modifier.height(10.dp))
        Text(title, fontSize = 12.sp, color = EiseniaGray)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
            Text(" $unit", fontSize = 13.sp, color = EiseniaGray, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = EiseniaLine)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(EiseniaGray))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.mon_trend, stringResource(trend)), fontSize = 9.sp, color = EiseniaGray)
        }
    }
}

@Composable
private fun StatusChip(ok: Boolean) {
    val c = if (ok) EiseniaGreen else EiseniaSalmon
    Text(
        stringResource(if (ok) R.string.mon_optimal else R.string.mon_attention),
        fontSize = 10.sp,
        color = c,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (ok) EiseniaGreenLight else EiseniaSoftRed)
            .border(1.dp, c.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 10.sp, color = EiseniaGray)
    }
}

@Composable
private fun MonitorChart(
    series: List<ChartSeries>,
    yMax: Float,
    xLabels: List<String>,
    chartHeight: Dp = 140.dp
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.height(chartHeight).width(30.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(4, 3, 2, 1, 0).forEach { i ->
                    Text((yMax * i / 4).toInt().toString(), fontSize = 10.sp, color = EiseniaGray)
                }
            }
            Canvas(modifier = Modifier.weight(1f).height(chartHeight)) {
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

                series.forEach { s ->
                    val stepX = w / (s.values.size - 1)
                    val pts = s.values.mapIndexed { i, v ->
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
                        Brush.verticalGradient(listOf(s.color.copy(alpha = 0.25f), s.color.copy(alpha = 0.02f)))
                    )
                    drawPath(
                        line, s.color,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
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

// ─────────────────────────────────────────────────────────────
//  Datos de ejemplo derivados de cada composta
// ─────────────────────────────────────────────────────────────
@StringRes
private fun trendOf(values: List<Float>): Int {
    val d = values.last() - values.first()
    return when {
        d > 1f -> R.string.mon_trend_up
        d < -1f -> R.string.mon_trend_down
        else -> R.string.mon_trend_stable
    }
}

// range: 0 = 1H, 1 = 6H, 2 = 24H, 3 = 7D
@Composable
private fun xLabelsFor(range: Int): List<String> {
    val now = stringResource(R.string.mon_now)
    return when (range) {
        0 -> listOf("-60m", "-50m", "-40m", "-30m", "-20m", "-10m", now)
        1 -> listOf("-6h", "-5h", "-4h", "-3h", "-2h", "-1h", now)
        2 -> listOf("08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00")
        else -> listOf(
            stringResource(R.string.mon_day1), stringResource(R.string.mon_day2), stringResource(R.string.mon_day3),
            stringResource(R.string.mon_day4), stringResource(R.string.mon_day5), stringResource(R.string.mon_day6),
            stringResource(R.string.mon_day7)
        )
    }
}

private fun seriesFor(base: List<Float>, range: Int, amp: Float): List<Float> {
    val last = base.last()
    val avg = base.average().toFloat()
    val raw = when (range) {
        0 -> listOf(-0.8f, -0.5f, -0.2f, 0.1f, 0.3f, 0.2f, 0f).map { last + it * amp }
        1 -> listOf(-1.6f, -0.9f, 0.4f, 1.1f, 0.6f, -0.3f, 0f).map { last + it * amp }
        2 -> base
        else -> listOf(-2.0f, 1.0f, -0.6f, 1.6f, 0.4f, -1.2f, 0f).map { avg + it * amp }
    }
    return raw.map { it.coerceIn(0f, 100f) }
}