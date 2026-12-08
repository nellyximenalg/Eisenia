package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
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
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*

@Composable
fun PermissionsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var notifications by remember { mutableStateOf(AppNotifications.enabled(context)) }
    var bluetooth by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.BLUETOOTH_CONNECT
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    // Permisos reales del sistema
    val notificationLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifications = granted
        ProfileStore.pushEnabled = granted
    }
    val bluetoothLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted -> bluetooth = granted }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.pm_title), onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.permisos_ilustracion),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.pm_heading), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.pm_intro),
                color = EiseniaGray, textAlign = TextAlign.Center, fontSize = 14.sp
            )
            Spacer(Modifier.height(20.dp))

            PermissionCard(
                Icons.Filled.Notifications, stringResource(R.string.pf_notifications),
                stringResource(R.string.pm_notif_desc),
                notifications
            ) {
                if (!notifications) {
                    if (android.os.Build.VERSION.SDK_INT >= 33) {
                        notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notifications = AppNotifications.enabled(context)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            PermissionCard(
                Icons.Filled.Bluetooth, stringResource(R.string.pm_bluetooth),
                stringResource(R.string.pm_bt_desc),
                bluetooth
            ) {
                if (!bluetooth) bluetoothLauncher.launch(android.Manifest.permission.BLUETOOTH_CONNECT)
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(EiseniaGreenLight)
                    .border(1.dp, EiseniaSoftGreenBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Filled.Security, null, tint = EiseniaGreen)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.pm_privacy_title), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
                    Text(
                        stringResource(R.string.pm_privacy_text),
                        fontSize = 13.sp, color = EiseniaGray
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                stringResource(R.string.sa_continue), onClick = onContinue,
                enabled = true,      // los permisos son opcionales: se pueden activar después
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
            )
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.pm_later), fontSize = 12.sp, color = EiseniaGray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, EiseniaLine, RoundedCornerShape(20.dp))
            .background(EiseniaField)
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, null, tint = EiseniaGreen, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EiseniaBrown)
                Text(
                    stringResource(if (granted) R.string.pm_allowed else R.string.pm_allow),
                    fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    color = if (granted) Color.White else EiseniaGray,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (granted) EiseniaGreen else EiseniaLine)
                        .clickable { onToggle() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(description, fontSize = 13.sp, color = EiseniaGray)
        }
    }
}