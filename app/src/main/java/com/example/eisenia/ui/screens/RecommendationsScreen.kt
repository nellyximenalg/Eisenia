package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource

private class GuideCardData(
    val title: String,
    val tags: List<String>,
    val description: String,
    val level: String,
    @DrawableRes val image: Int,
    val onClick: () -> Unit
)

@Composable
fun RecommendationsScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onOpenApply: () -> Unit,
    onOpenBenefits: () -> Unit,
    onOpenFrequency: () -> Unit,
    onLog: () -> Unit
) {
    val guide = remember(method) { useGuideFor(method) }
    val impact = remember(method) { impactFor(method) }
    val levelColor = when (impact.levelRes) {
        R.string.ug_level_gold -> Color(0xFFE0A100)
        R.string.ug_level_silver -> Color(0xFF8E9AA3)
        else -> Color(0xFFB5703A)
    }

    val cards = listOf(
        GuideCardData(
            stringResource(R.string.rc_card_apply), listOf(stringResource(R.string.rc_tag_soil), stringResource(R.string.rc_tag_nutrition)),
            stringResource(guide.applyShortRes), stringResource(R.string.rc_level_easy), R.drawable.uso_aplicacion, onOpenApply
        ),
        GuideCardData(
            stringResource(R.string.rc_card_benefits), listOf(stringResource(R.string.rc_tag_health), stringResource(R.string.rc_tag_growth)),
            stringResource(guide.benefitsShortRes), stringResource(R.string.rc_level_basic), R.drawable.uso_beneficios, onOpenBenefits
        ),
        GuideCardData(
            stringResource(R.string.rc_card_frequency), listOf(stringResource(R.string.rc_tag_calendar), stringResource(R.string.rc_tag_planning)),
            stringResource(guide.frequencyShortRes), stringResource(R.string.rc_level_easy), R.drawable.uso_frecuencia, onOpenFrequency
        )
    )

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
            // Tarjeta principal
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2D5233), Color(0xFF3F6B46))))
                    .padding(20.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(R.string.rc_badge), fontSize = 11.sp, color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Text(
                        stringResource(method.titleRes), fontSize = 11.sp, color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(R.string.rc_ready), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(guide.introRes), fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f), lineHeight = 19.sp)
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onOpenApply,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EiseniaSurface,
                        contentColor = EiseniaGreenDark
                    )
                ) { Text(stringResource(R.string.rc_full_guide), fontWeight = FontWeight.Bold) }
            }

            // Guías destacadas (deslizable)
            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.rc_featured), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cards) { card -> GuideCard(card) }
            }

            // Consejos rápidos
            Spacer(Modifier.height(24.dp))
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(stringResource(R.string.rc_quick_tips), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                Spacer(Modifier.height(12.dp))
                val tipIcons = listOf(Icons.Filled.WaterDrop, Icons.Filled.WbSunny, Icons.Filled.Build)
                val tipBg = listOf(EiseniaGreenLight, EiseniaSoftRed, EiseniaSoftRed)
                val tipTint = listOf(EiseniaGreen, EiseniaSalmon, EiseniaSalmon)
                guide.tips.forEachIndexed { i, tip ->
                    TipCard(tipIcons[i], tipBg[i], tipTint[i], tip)
                    Spacer(Modifier.height(10.dp))
                }

                // Nivel de impacto (mismo dato que Composta Lista)
                Spacer(Modifier.height(6.dp))
                val impactShape = RoundedCornerShape(20.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(impactShape)
                        .background(EiseniaField)
                        .border(1.dp, EiseniaLine, impactShape)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(EiseniaSurface),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.EmojiEvents, null, tint = levelColor, modifier = Modifier.size(28.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.rc_impact_level, stringResource(impact.levelRes)), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EiseniaBrown)
                        Text(
                            stringResource(R.string.rc_avoided, impact.co2Text),
                            fontSize = 12.sp, color = EiseniaGray
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { impact.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = EiseniaGreen,
                            trackColor = EiseniaLine
                        )
                    }
                }

                // Registrar aplicación
                Spacer(Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .dashedBorder(Color(0xFFC7CDD1))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(EiseniaLine),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.CalendarMonth, null, tint = EiseniaGray) }
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.rc_log_title), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EiseniaBrown)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.rc_log_text),
                        fontSize = 12.sp, color = EiseniaGray, textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlineButton(stringResource(R.string.rc_log_btn), onClick = onLog)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GuideCard(card: GuideCardData) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .width(270.dp)
            .clip(shape)
            .background(EiseniaSurface)
            .border(1.dp, EiseniaLine, shape)
            .clickable { card.onClick() }
    ) {
        Box {
            Image(
                painter = painterResource(card.image),
                contentDescription = card.title,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                card.level, fontSize = 11.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(EiseniaGreenLight)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                card.tags.forEach { tag ->
                    Text(
                        tag, fontSize = 9.sp, color = EiseniaGray,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EiseniaLine)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                card.title, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif, color = EiseniaGreenDark,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                card.description, fontSize = 12.sp, color = EiseniaGray,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = EiseniaLine)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cs_view_details), fontSize = 12.sp, color = EiseniaGreenDark, fontWeight = FontWeight.Medium)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = EiseniaGreenDark, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun TipCard(icon: ImageVector, bg: Color, tint: Color, tip: UseTip) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EiseniaSurface)
            .border(1.dp, EiseniaLine, shape)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(bg),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(stringResource(tip.titleRes), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EiseniaBrown)
            Spacer(Modifier.height(2.dp))
            Text(stringResource(tip.textRes), fontSize = 12.sp, color = EiseniaGray, lineHeight = 17.sp)
        }
    }
}

private fun Modifier.dashedBorder(color: Color, radius: Dp = 20.dp): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        ),
        cornerRadius = CornerRadius(radius.toPx())
    )
}