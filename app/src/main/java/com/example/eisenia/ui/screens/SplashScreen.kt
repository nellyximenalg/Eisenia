package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFEFF9F0), Color(0xFFCFE3D3)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(R.drawable.logo_eisenia),
                contentDescription = stringResource(R.string.sp_logo_desc),
                modifier = Modifier.size(180.dp).clip(RoundedCornerShape(32.dp))
            )
            Spacer(Modifier.height(24.dp))
            Text("Eisenia", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.sp_tagline),
                fontSize = 14.sp, color = EiseniaGray, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(64.dp))
            CircularProgressIndicator(color = EiseniaGreen, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.sp_loading), fontSize = 14.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium)
            Text(stringResource(R.string.sp_preparing), fontSize = 11.sp, color = EiseniaGray, letterSpacing = 1.sp)
        }
    }
}