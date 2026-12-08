package com.example.eisenia.ui.screens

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*

@Composable
fun NewBatchScreen(
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onContinue: (CompostMethod) -> Unit
) {
    var selected by remember { mutableStateOf<CompostMethod?>(null) }
    var grams by remember { mutableFloatStateOf(500f) }
    val tipLabel = stringResource(R.string.nb_tip_label)
    val tipText = stringResource(R.string.nb_tip_text)

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.nb_title), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Text(stringResource(R.string.nb_heading), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreenDark)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.nb_subtitle),
                color = EiseniaGray, fontSize = 14.sp
            )
            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.nb_select_type), fontSize = 12.sp, color = EiseniaBrown)
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(1.dp, EiseniaLine, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.nb_organic), fontSize = 11.sp, color = EiseniaGreen)
                }
            }
            Spacer(Modifier.height(12.dp))

            // Carrusel: se desliza horizontalmente
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(CompostMethod.entries) { method ->
                    MethodCard(method, isSelected = method == selected) { selected = method }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Balance, null, tint = EiseniaBrown, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.nb_amount), fontSize = 12.sp, color = EiseniaBrown)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${grams.toInt()}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreenDark)
                    Text(" G", fontSize = 12.sp, color = EiseniaGray, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            Slider(
                value = grams,
                onValueChange = { grams = it },
                valueRange = 0f..2000f,
                steps = 39, // saltos de 50 g
                colors = SliderDefaults.colors(
                    thumbColor = EiseniaGreen,
                    activeTrackColor = EiseniaGreen,
                    inactiveTrackColor = EiseniaSalmon,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                )
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0G", fontSize = 10.sp, color = EiseniaGray)
                Text("1KG", fontSize = 10.sp, color = EiseniaGray)
                Text("2KG", fontSize = 10.sp, color = EiseniaGray)
            }

            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaSoftRed)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(EiseniaSurface),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.CalendarMonth, null, tint = EiseniaGreen) }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.nb_summary), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.nb_category), fontSize = 13.sp, color = EiseniaGray)
                        Text(selected?.let { stringResource(it.titleRes) } ?: stringResource(R.string.nb_none), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.nb_weight), fontSize = 13.sp, color = EiseniaGray)
                        Text("${grams.toInt()}g", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(EiseniaGreenLight)
                    .border(1.dp, EiseniaSoftGreenBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Filled.Info, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$tipLabel ") }
                        append(tipText)
                    },
                    fontSize = 13.sp, color = EiseniaGray
                )
            }

            Spacer(Modifier.height(20.dp))
            if (selected == null) {
                Text(
                    stringResource(R.string.nb_select_hint),
                    fontSize = 12.sp, color = EiseniaGray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(8.dp))
            }
            PrimaryButton(
                stringResource(R.string.nb_continue),
                onClick = { selected?.let(onContinue) },
                enabled = selected != null,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MethodCard(method: CompostMethod, isSelected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .width(230.dp)
            .clip(shape)
            .background(EiseniaField)
            .border(if (isSelected) 2.dp else 1.dp, if (isSelected) EiseniaGreen else EiseniaLine, shape)
            .clickable { onClick() }
    ) {
        Box {
            Image(
                painter = painterResource(method.image),
                contentDescription = stringResource(method.titleRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(130.dp)
            )
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) EiseniaGreen else Color(0xCCFFFFFF))
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isSelected) Icons.Filled.Check else Icons.Filled.Add,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else EiseniaGreen,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(stringResource(method.titleRes).uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(2.dp))
            Text(stringResource(method.shortDescRes), fontSize = 12.sp, color = EiseniaGray, minLines = 2, maxLines = 2)
        }
    }
}