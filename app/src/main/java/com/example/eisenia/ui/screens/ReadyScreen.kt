package com.example.eisenia.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R

@Composable
fun ReadyScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onRecommendations: () -> Unit,
    onCloseCycle: () -> Unit
) {
    val info = readyInfoFor(method)
    val context = LocalContext.current
    val methodName = stringResource(method.titleRes)
    val qualityText = stringResource(info.quality)
    val shareText = stringResource(R.string.rd_share_text, methodName, info.harvest, info.co2, qualityText)
    val chooserTitle = stringResource(R.string.rd_share_chooser)

    fun share() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(send, chooserTitle))
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rd_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(EiseniaGreenLight, EiseniaBg), endY = 700f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))
                Image(
                    painter = painterResource(info.image),
                    contentDescription = methodName,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.rd_badge),
                    fontSize = 11.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EiseniaGreenLight)
                        .border(1.dp, EiseniaSoftGreenBorder, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.rd_congrats), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreenDark)
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.rd_text),
                    fontSize = 15.sp, color = EiseniaGray, textAlign = TextAlign.Center
                )

                // Tarjeta de resultados
                Spacer(Modifier.height(20.dp))
                val cardShape = RoundedCornerShape(24.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, cardShape)
                        .clip(cardShape)
                        .background(EiseniaSurface)
                        .padding(18.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        StatItem(
                            icon = Icons.Filled.ShoppingBag, iconTint = EiseniaSalmon,
                            label = stringResource(R.string.rd_harvest), value = info.harvest,
                            modifier = Modifier.weight(1f)
                        )
                        StatItem(
                            icon = Icons.Filled.Eco, iconTint = EiseniaGreen,
                            label = stringResource(R.string.rd_co2), value = info.co2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = EiseniaLine
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = EiseniaGreen, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.rd_quality_label), fontSize = 10.sp, color = EiseniaGray)
                            Text(qualityText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                            QualityDot(EiseniaSoftGreenBorder, Icons.Filled.Eco, EiseniaGreen)
                            QualityDot(Color(0xFFF8C9C2), Icons.Filled.Favorite, EiseniaSalmon)
                            QualityDot(Color(0xFFD9C8B6), Icons.Filled.Star, Color(0xFF7A5C3E))
                        }
                    }
                }

                // Detalles del ciclo
                Spacer(Modifier.height(24.dp))
                Text(
                    stringResource(R.string.rd_details),
                    fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                DetailRow(Icons.Filled.Eco, stringResource(R.string.rd_method), methodName)
                Spacer(Modifier.height(10.dp))
                DetailRow(Icons.Filled.CalendarMonth, stringResource(R.string.rd_duration_label), stringResource(info.duration))
                Spacer(Modifier.height(10.dp))
                DetailRow(Icons.Filled.CheckCircle, stringResource(R.string.rd_final_label), stringResource(info.finalState))

                // Botones
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    stringResource(R.string.rd_see_recs),
                    onClick = onRecommendations,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlineButton(
                        stringResource(R.string.rd_share), onClick = { share() },
                        modifier = Modifier.weight(1f), leadingIcon = Icons.Filled.Share
                    )
                    OutlineButton(
                        stringResource(R.string.rd_close), onClick = onCloseCycle,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatItem(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 10.sp, color = EiseniaGray)
        }
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaBrown)
    }
}

@Composable
private fun QualityDot(bg: Color, icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, EiseniaSurface, CircleShape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp)) }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EiseniaField)
            .border(1.dp, EiseniaLine, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = EiseniaGray, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 13.sp, color = EiseniaGray, modifier = Modifier.weight(1f))
        Text(
            value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark,
            textAlign = TextAlign.End, modifier = Modifier.weight(1f)
        )
    }
}