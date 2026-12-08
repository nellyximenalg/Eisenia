package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*

// Cada sección es un par (id del título, id del texto) de strings.xml
private val termsSections = listOf(
    R.string.tm_s1_title to R.string.tm_s1_body,
    R.string.tm_s2_title to R.string.tm_s2_body,
    R.string.tm_s3_title to R.string.tm_s3_body,
    R.string.tm_s4_title to R.string.tm_s4_body,
    R.string.tm_s5_title to R.string.tm_s5_body
)

@Composable
fun TermsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.tm_title), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(horizontal = 20.dp).fillMaxSize()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, null, tint = EiseniaGreen)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.tm_privacy), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.tm_intro),
                color = EiseniaGray, fontSize = 14.sp
            )
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaField)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                termsSections.forEach { (title, body) ->
                    Text(stringResource(title), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(body), fontSize = 13.sp, color = EiseniaGray)
                    Spacer(Modifier.height(14.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = EiseniaGreen, checkmarkColor = Color.White, uncheckedColor = EiseniaGray)
                )
                Text(stringResource(R.string.tm_accept), fontSize = 13.sp)
            }
            PrimaryButton(stringResource(R.string.common_continue), onClick = onContinue, enabled = accepted)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.tm_updated), fontSize = 11.sp, color = EiseniaGray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}