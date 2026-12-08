package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.TrendingUp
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*

@Composable
fun OnboardingScreen(onStart: () -> Unit) {
    var dontShowAgain by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EiseniaField)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_eisenia),
            contentDescription = stringResource(R.string.ld_logo_desc),
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp))
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.ob_welcome_1), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreenDark)
        Text(stringResource(R.string.ob_welcome_2), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreen)
        Spacer(Modifier.height(16.dp))

        Image(
            painter = painterResource(R.drawable.onboarding_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(28.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.ob_intro),
            textAlign = TextAlign.Center, color = EiseniaGray, fontSize = 15.sp
        )
        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                R.drawable.onboarding_temperatura, Icons.Filled.Thermostat,
                stringResource(R.string.ob_temp), Modifier.weight(1f)
            )
            FeatureCard(
                R.drawable.onboarding_humedad, Icons.Filled.WaterDrop,
                stringResource(R.string.ob_humidity), Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(EiseniaCream),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.onboarding_progreso),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(110.dp).height(90.dp)
            )
            Spacer(Modifier.width(12.dp))
            Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = EiseniaGreen)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.ob_progress), color = EiseniaGreen, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Checkbox(
                checked = dontShowAgain,
                onCheckedChange = { dontShowAgain = it },
                colors = CheckboxDefaults.colors(checkedColor = EiseniaGreen, checkmarkColor = androidx.compose.ui.graphics.Color.White, uncheckedColor = EiseniaGray)
            )
            Text(stringResource(R.string.ob_dont_show), fontSize = 14.sp, color = EiseniaGray)
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(stringResource(R.string.ob_start), onClick = onStart, trailingIcon = Icons.AutoMirrored.Filled.ArrowForwardIos)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.ld_terms), fontSize = 11.sp, color = EiseniaGray, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FeatureCard(
    @DrawableRes image: Int,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(20.dp)).background(EiseniaCream),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Image(
                painter = painterResource(image),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(120.dp)
            )
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(30.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xCCFFFFFF))
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = EiseniaGreen, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            label, textAlign = TextAlign.Center, color = EiseniaGreen,
            fontWeight = FontWeight.Medium, fontSize = 14.sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}