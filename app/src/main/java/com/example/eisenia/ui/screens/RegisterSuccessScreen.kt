package com.example.eisenia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun RegisterSuccessScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EiseniaBg)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Box(contentAlignment = Alignment.BottomCenter) {
            Image(
                painter = painterResource(R.drawable.growth_success),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth().height(230.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
            Box(
                modifier = Modifier
                    .offset(y = 28.dp)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(EiseniaGreen),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(30.dp)) }
        }
        Spacer(Modifier.height(48.dp))
        Text(
            stringResource(R.string.rs_title), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
            color = EiseniaBrown, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.rs_text),
            color = EiseniaGray, textAlign = TextAlign.Center, fontSize = 15.sp
        )
        Spacer(Modifier.height(20.dp))
        Surface(
            shape = CircleShape,
            color = EiseniaSoftRed,
            border = BorderStroke(1.dp, EiseniaSoftRedBorder)
        ) {
            Text(
                stringResource(R.string.rs_badge), color = EiseniaSalmon, fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton(stringResource(R.string.common_continue), onClick = onContinue)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.rs_footer), fontSize = 11.sp, color = EiseniaGray)
        Spacer(Modifier.height(8.dp))
    }
}