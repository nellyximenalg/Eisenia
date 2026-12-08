package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*

@Composable
fun LandingScreen(onRegister: () -> Unit, onLogin: () -> Unit, onTerms: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EiseniaBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.logo_eisenia),
            contentDescription = stringResource(R.string.ld_logo_desc),
            modifier = Modifier.size(110.dp).clip(RoundedCornerShape(28.dp))
        )
        Spacer(Modifier.height(8.dp))
        Text("Eisenia", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
        Text(
            stringResource(R.string.ld_tagline),
            textAlign = TextAlign.Center, color = EiseniaGray, fontSize = 14.sp
        )
        Spacer(Modifier.height(20.dp))
        Image(
            painter = painterResource(R.drawable.landing_jardin),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.ld_welcome), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.ld_intro),
            textAlign = TextAlign.Center, color = EiseniaGray, fontSize = 14.sp
        )
        Spacer(Modifier.height(28.dp))
        PrimaryButton(stringResource(R.string.ld_register), onClick = onRegister, leadingIcon = Icons.Filled.PersonAdd)
        Spacer(Modifier.height(12.dp))
        OutlineButton(stringResource(R.string.ld_login), onClick = onLogin, leadingIcon = Icons.AutoMirrored.Filled.Login)
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.ld_terms), fontSize = 12.sp, color = EiseniaGray,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onTerms() }
        )
    }
}