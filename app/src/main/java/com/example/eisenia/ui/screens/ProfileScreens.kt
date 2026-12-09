package com.example.eisenia.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.eisenia.R
import com.example.eisenia.ui.components.*
import com.example.eisenia.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf

/*
 * MAPA DEL PERFIL (cada cosa vive en UN solo lugar):
 *
 *  Perfil (hub)
 *   ├─ Mi información      → datos personales (sin contraseña)
 *   ├─ Seguridad           → cambiar contraseña · biometría · eliminar cuenta
 *   │    └─ Cambiar contraseña
 *   ├─ Notificaciones      → canales · tipos de alerta · umbrales
 *   ├─ Mis logros          → obtenidos / por lograr   (reemplaza "Mis compostas")
 *   ├─ Ajustes             → modo oscuro · idioma · sugerencias
 *   ├─ Ayuda y contacto    → contacto rápido · mensaje
 *   └─ Cerrar sesión       → solo aquí
 */

private val PfLine: Color get() = EiseniaLine
private val DangerRed: Color get() = if (AppSettings.darkMode) Color(0xFFE5675A) else Color(0xFFC0392B)

// ═════════════════════════ Componentes compartidos ═════════════════════════

@Composable
private fun PfSectionLabel(text: String) {
    Text(
        text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = EiseniaGray,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun PfCard(
    modifier: Modifier = Modifier,
    color: Color = EiseniaSurface,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(color),
        content = content
    )
}

@Composable
private fun PfDivider() {
    HorizontalDivider(color = PfLine, modifier = Modifier.padding(start = 70.dp))
}

@Composable
private fun PfRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    tint: Color = EiseniaGreen,
    titleColor: Color = EiseniaBrown,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = titleColor)
            if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = EiseniaGray)
        }
        if (trailing != null) trailing()
        else if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = EiseniaGray)
    }
}

@Composable
private fun PfSwitch(checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked, onCheckedChange = onChange, enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White, checkedTrackColor = EiseniaGreen,
            uncheckedThumbColor = EiseniaGray, uncheckedTrackColor = EiseniaLine,
            uncheckedBorderColor = Color.Transparent
        )
    )
}

@Composable
private fun PfAvatar(size: Dp, showCamera: Boolean = false) {
    Box(Modifier.size(size)) {
        val custom = remember(ProfileStore.photo) { ProfileStore.photo?.let { ProfilePhoto.decode(it) } }
        if (custom != null) {
            Image(
                bitmap = custom,
                contentDescription = stringResource(R.string.pf_photo_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape).border(3.dp, EiseniaGreenLight, CircleShape)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.avatar_perfil),
                contentDescription = stringResource(R.string.pf_photo_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape).border(3.dp, EiseniaGreenLight, CircleShape)
            )
        }
        if (showCamera) {
            Box(
                Modifier.align(Alignment.BottomEnd).size(size * 0.3f).clip(CircleShape).background(EiseniaGreen),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.PhotoCamera, null, tint = Color.White, modifier = Modifier.size(size * 0.16f)) }
        }
    }
}

@Composable
private fun PfConfirmDialog(
    title: String,
    text: String,
    imageRes: Int,
    confirmText: String,
    confirmIcon: ImageVector,
    dismissText: String,
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(EiseniaSurface).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Icon(Icons.Filled.Close, stringResource(R.string.pf_close), tint = EiseniaGray, modifier = Modifier.size(20.dp).clickable { onDismiss() })
            }
            Image(
                painter = painterResource(imageRes), contentDescription = null,
                contentScale = ContentScale.FillWidth,      // se ve completa, sin recortar
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            )
            Spacer(Modifier.height(16.dp))
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            Spacer(Modifier.height(6.dp))
            Text(text, fontSize = 14.sp, color = EiseniaGray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = if (destructive) DangerRed else EiseniaGreen, contentColor = Color.White)
            ) {
                Icon(confirmIcon, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onDismiss) {
                Text(dismissText, color = EiseniaGreen, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            }
        }
    }
}

// Pantalla genérica con barra superior y fondo (para las sub-pantallas del perfil)
@Composable
private fun PfScaffold(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(containerColor = EiseniaBg, topBar = { EiseniaTopBar(title, onBack) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            content = content
        )
    }
}

// ═════════════════════════ 1. PERFIL (hub) ═════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onDashboard: () -> Unit,
    onInfo: () -> Unit,
    onSecurity: () -> Unit,
    onNotifications: () -> Unit,
    onAchievements: () -> Unit,
    onPreferences: () -> Unit,
    onHelp: () -> Unit,
    onRateApp: () -> Unit,
    onLogout: () -> Unit
) {
    var confirmLogout by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.pf_my_profile), fontSize = 16.sp, color = EiseniaBrown) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
            )
        },
        bottomBar = { EiseniaBottomBar(selectedIndex = 3, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            PfAvatar(96.dp)
            Spacer(Modifier.height(12.dp))
            Text(ProfileStore.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            Text(ProfileStore.email, fontSize = 13.sp, color = EiseniaGray)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.pf_badge), fontSize = 12.sp, color = EiseniaGreen,
                modifier = Modifier.clip(CircleShape).background(EiseniaGreenLight).padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(16.dp))

            // Resumen: ahora con 3 datos, y "Logros" lleva a Mis logros
            PfCard {
                Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProfileStat("${CompostStore.all.size}", stringResource(R.string.pf_stat_composts), Modifier.weight(1f))
                    VerticalStatDivider()
                    ProfileStat("${AchievementStore.ecoPoints}", stringResource(R.string.pf_stat_points), Modifier.weight(1f))
                    VerticalStatDivider()
                    ProfileStat(
                        "${AchievementStore.unlocked.size}/${AchievementStore.all.size}", stringResource(R.string.pf_stat_achievements),
                        Modifier.weight(1f).clickable { onAchievements() }
                    )
                }
            }

            PfSectionLabel(stringResource(R.string.pf_section_account))
            PfCard {
                PfRow(Icons.Filled.PersonOutline, stringResource(R.string.pf_my_info), stringResource(R.string.pf_my_info_sub), onClick = onInfo)
                PfDivider()
                PfRow(Icons.Filled.Lock, stringResource(R.string.pf_security), stringResource(R.string.pf_security_sub), onClick = onSecurity)
                PfDivider()
                PfRow(Icons.Filled.Notifications, stringResource(R.string.pf_notifications), stringResource(R.string.pf_notifications_sub), onClick = onNotifications)
            }

            PfSectionLabel(stringResource(R.string.pf_section_progress))
            PfCard {
                PfRow(
                    Icons.Filled.EmojiEvents, stringResource(R.string.pf_achievements),
                    stringResource(R.string.pf_achievements_sub, AchievementStore.unlocked.size, AchievementStore.pending.size),
                    onClick = onAchievements
                )
            }

            PfSectionLabel(stringResource(R.string.pf_section_app))
            PfCard {
                PfRow(Icons.Filled.Settings, stringResource(R.string.pf_settings), stringResource(R.string.pf_settings_sub), onClick = onPreferences)
                PfDivider()
                PfRow(Icons.Filled.SupportAgent, stringResource(R.string.pf_help), stringResource(R.string.pf_help_sub), onClick = onHelp)
                PfDivider()
                PfRow(
                    icon = Icons.Filled.StarRate,
                    title = stringResource(R.string.pf_rate_app),
                    subtitle = stringResource(R.string.pf_rate_app_sub),
                    onClick = onRateApp
                )
            }

            Spacer(Modifier.height(20.dp))
            PfCard(color = EiseniaSoftRed) {
                PfRow(
                    Icons.AutoMirrored.Filled.Logout, stringResource(R.string.pf_logout),
                    tint = DangerRed, titleColor = DangerRed, onClick = { confirmLogout = true }
                )
            }

            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.pf_version, ProfileStore.appVersion), fontSize = 10.sp, color = EiseniaGray)
            Text(stringResource(R.string.pf_privacy), fontSize = 12.sp, color = EiseniaGray)
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmLogout) {
        PfConfirmDialog(
            title = stringResource(R.string.pf_logout_title),
            text = stringResource(R.string.pf_logout_text),
            imageRes = R.drawable.dialogo_gusano,
            confirmText = stringResource(R.string.pf_logout_confirm),
            confirmIcon = Icons.AutoMirrored.Filled.Logout,
            dismissText = stringResource(R.string.pf_logout_keep),
            onConfirm = { confirmLogout = false; onLogout() },
            onDismiss = { confirmLogout = false }
        )
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
        Text(label, fontSize = 10.sp, color = EiseniaGray)
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(Modifier.width(1.dp).height(32.dp).background(PfLine))
}

// ═════════════════════════ 2. MI INFORMACIÓN ═════════════════════════

@Composable
fun PersonalInfoScreen(onBack: () -> Unit) {
    var name by remember { mutableStateOf(ProfileStore.name) }
    var email by remember { mutableStateOf(ProfileStore.email) }
    var phone by remember { mutableStateOf(ProfileStore.phone) }
    var location by remember { mutableStateOf(ProfileStore.location) }

    // Foto: se elige de la galería del teléfono (selector de fotos de Android, sin pedir permisos)
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    ProfilePhoto.encode(context, uri)
                }
                if (encoded != null) ProfileStore.photo = encoded
            }
        }
    }
    val pickPhoto = {
        picker.launch(
            androidx.activity.result.PickVisualMediaRequest(
                androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    // Fecha real en que se creó la cuenta (la da Firebase)
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    val createdTimestamp = AuthManager.user?.metadata?.creationTimestamp ?: 0L
    val createdText = if (createdTimestamp > 0L) {
        java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG, locale)
            .format(java.util.Date(createdTimestamp))
    } else "—"

    PfScaffold(stringResource(R.string.pf_my_info), onBack) {
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.clickable { pickPhoto() }) { PfAvatar(96.dp, showCamera = true) }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.pf_change_photo), fontSize = 13.sp, color = EiseniaGreen,
                fontWeight = FontWeight.Medium, modifier = Modifier.clickable { pickPhoto() }.padding(4.dp)
            )
            if (ProfileStore.photo != null) {
                Text(
                    stringResource(R.string.pf_remove_photo), fontSize = 12.sp, color = EiseniaGray,
                    modifier = Modifier.clickable { ProfileStore.photo = null }.padding(4.dp)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        EiseniaTextField(stringResource(R.string.pf_field_name), name, { name = it }, stringResource(R.string.pf_ph_name), Icons.Filled.PersonOutline)
        Spacer(Modifier.height(14.dp))
        EiseniaTextField(stringResource(R.string.pf_field_email), email, { }, stringResource(R.string.pf_ph_email), Icons.Filled.Email, keyboardType = KeyboardType.Email)   // el correo es el de tu cuenta: no se edita
        Spacer(Modifier.height(14.dp))
        EiseniaTextField(stringResource(R.string.pf_field_phone), phone, { phone = it }, "+00 000 000 000", Icons.Filled.Phone, keyboardType = KeyboardType.Phone)
        Spacer(Modifier.height(14.dp))
        EiseniaTextField(stringResource(R.string.pf_field_location), location, { location = it }, stringResource(R.string.pf_ph_location), Icons.Filled.LocationOn)
        Spacer(Modifier.height(16.dp))

        PfCard {
            PfRow(
                Icons.Filled.CalendarToday, stringResource(R.string.pf_created_on), createdText,
                trailing = { Icon(Icons.Filled.Info, null, tint = EiseniaGray, modifier = Modifier.size(18.dp)) }
            )
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton(stringResource(R.string.pf_save), onClick = {
            ProfileStore.name = name.trim()
            ProfileStore.phone = phone.trim()
            ProfileStore.location = location.trim()
            onBack()
        }, enabled = name.isNotBlank() && email.contains("@"))
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.pf_info_footer),
            fontSize = 10.sp, color = EiseniaGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
    }
}

// ═════════════════════════ 3. SEGURIDAD ═════════════════════════
// Aquí vive TODO lo de contraseña / acceso / eliminar cuenta (antes estaba en 3 lugares).

@Composable
fun SecurityScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onAccountDeleted: () -> Unit,
    onSetupPin: () -> Unit
) {
    var confirmDelete by remember { mutableStateOf(false) }
    var pinOptions by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Int?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val bioTitle = stringResource(R.string.lk_bio_title)
    val bioSubtitle = stringResource(R.string.lk_bio_enable_subtitle)
    val cancelText = stringResource(R.string.lg_cancel)

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            containerColor = EiseniaSurface,
            text = { Text(stringResource(text), color = EiseniaBrown) },
            confirmButton = {
                TextButton(onClick = { message = null }) {
                    Text(stringResource(R.string.sa_ok), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    if (pinOptions) {
        AlertDialog(
            onDismissRequest = { pinOptions = false },
            containerColor = EiseniaSurface,
            title = { Text(stringResource(R.string.lk_pin), color = EiseniaBrown, fontWeight = FontWeight.Bold) },
            confirmButton = {
                TextButton(onClick = { pinOptions = false; onSetupPin() }) {
                    Text(stringResource(R.string.lk_pin_change), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinOptions = false; AppLock.removePin() }) {
                    Text(stringResource(R.string.lk_pin_remove), color = EiseniaDangerText)
                }
            }
        )
    }

    PfScaffold(stringResource(R.string.pf_security), onBack) {
        PfSectionLabel(stringResource(R.string.pf_section_access))
        PfCard {
            PfRow(Icons.Filled.Lock, stringResource(R.string.pf_change_password), stringResource(R.string.pf_change_password_sub), onClick = onChangePassword)
            PfDivider()
            PfRow(
                Icons.Filled.Dialpad, stringResource(R.string.lk_pin),
                stringResource(if (AppLock.hasPin) R.string.lk_pin_on else R.string.lk_pin_off),
                onClick = { if (AppLock.hasPin) pinOptions = true else onSetupPin() }
            )
            PfDivider()
            PfRow(
                Icons.Filled.Fingerprint, stringResource(R.string.pf_biometrics), stringResource(R.string.pf_biometrics_sub),
                trailing = {
                    PfSwitch(AppLock.biometricEnabled) { wantOn ->
                        if (!wantOn) {
                            AppLock.enableBiometric(false)
                        } else {
                            val host = context.requireFragmentActivity()
                            if (host == null || !biometricAvailable(host)) {
                                message = R.string.lk_bio_unavailable
                            } else {
                                // Se confirma con la huella antes de activarla
                                showBiometricPrompt(
                                    host, bioTitle, bioSubtitle, cancelText,
                                    onSuccess = { AppLock.enableBiometric(true) },
                                    onFailure = { cancelled -> if (!cancelled) message = R.string.lk_bio_failed }
                                )
                            }
                        }
                    }
                }
            )
        }

        PfSectionLabel(stringResource(R.string.pf_danger_zone))
        PfCard {
            PfRow(
                Icons.Filled.DeleteOutline, stringResource(R.string.pf_delete_account), stringResource(R.string.pf_delete_sub),
                tint = DangerRed, titleColor = DangerRed, onClick = { confirmDelete = true }
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmDelete) {
        PfConfirmDialog(
            title = stringResource(R.string.pf_delete_account),
            text = stringResource(R.string.pf_delete_text),
            imageRes = R.drawable.dialogo_gusano_triste,
            confirmText = stringResource(R.string.pf_delete_confirm),
            confirmIcon = Icons.Filled.DeleteOutline,
            dismissText = stringResource(R.string.pf_delete_keep),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                scope.launch {
                    when (val result = AuthManager.deleteAccount()) {
                        AuthOutcome.Ok -> onAccountDeleted()
                        is AuthOutcome.Error -> message = result.message
                    }
                }
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

// ═════════════════════════ 4. CAMBIAR CONTRASEÑA ═════════════════════════

@Composable
fun ChangePasswordScreen(onBack: () -> Unit, onChanged: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    val minLen = pass.length >= 8
    val hasNumber = pass.any { it.isDigit() }
    val hasUpper = pass.any { it.isUpperCase() }
    val matches = pass.isNotEmpty() && pass == confirm
    val valid = current.isNotEmpty() && minLen && hasNumber && hasUpper && matches && pass != current

    PfScaffold(stringResource(R.string.pf_change_password), onBack) {
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(EiseniaGreenLight),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.Shield, null, tint = EiseniaGreen) }
            Spacer(Modifier.height(12.dp))
            Text(stringResource(R.string.pf_secure_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.pf_secure_text),
                fontSize = 14.sp, color = EiseniaGray, textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(20.dp))

        PfCard {
            Column(Modifier.padding(16.dp)) {
                EiseniaTextField(stringResource(R.string.pf_current_password), current, { current = it }, stringResource(R.string.pf_ph_current), Icons.Filled.Lock, isPassword = true)
                Spacer(Modifier.height(14.dp))
                EiseniaTextField(stringResource(R.string.pf_new_password), pass, { pass = it }, stringResource(R.string.pf_ph_new), Icons.Filled.Lock, isPassword = true)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PwRule(stringResource(R.string.pf_rule_len), minLen, Modifier.weight(1f))
                    PwRule(stringResource(R.string.pf_rule_number), hasNumber, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PwRule(stringResource(R.string.pf_rule_upper), hasUpper, Modifier.weight(1f))
                    PwRule(stringResource(R.string.pf_rule_match), matches, Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                EiseniaTextField(stringResource(R.string.pf_confirm_password), confirm, { confirm = it }, stringResource(R.string.pf_ph_confirm), Icons.Filled.Lock, isPassword = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(EiseniaGreenLight).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Info, null, tint = EiseniaGreen, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.pf_sessions_note),
                fontSize = 12.sp, color = EiseniaGreen
            )
        }
        Spacer(Modifier.height(20.dp))
        error?.let {
            Text(stringResource(it), fontSize = 12.sp, color = EiseniaDangerText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        PrimaryButton(
            if (valid) stringResource(R.string.pf_change_password_btn) else stringResource(R.string.pf_fill_fields),
            onClick = {
                scope.launch {
                    busy = true
                    error = null
                    when (val result = AuthManager.changePassword(current, pass)) {
                        AuthOutcome.Ok -> onChanged()
                        is AuthOutcome.Error -> error = result.message
                    }
                    busy = false
                }
            },
            enabled = valid && !busy
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.pf_cancel_back), color = EiseniaGreen, fontWeight = FontWeight.Medium, fontSize = 13.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable { onBack() }
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PwRule(text: String, ok: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (ok) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, null,
            tint = if (ok) EiseniaGreen else EiseniaGray, modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 11.sp, color = if (ok) EiseniaGreen else EiseniaGray)
    }
}

// ═════════════════════════ 5. NOTIFICACIONES ═════════════════════════

@Composable
fun NotificationPrefsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showDenied by remember { mutableStateOf(false) }

    // ¿El teléfono permite las notificaciones? Se vuelve a revisar al regresar de los ajustes del sistema
    var resumeTick by remember { mutableIntStateOf(0) }
    val host = remember(context) { context.requireFragmentActivity() }
    DisposableEffect(host) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) resumeTick++
        }
        host?.lifecycle?.addObserver(observer)
        onDispose { host?.lifecycle?.removeObserver(observer) }
    }
    val systemEnabled = remember(resumeTick, ProfileStore.pushEnabled) { AppNotifications.enabled(context) }

    fun openSystemSettings() {
        runCatching {
            context.startActivity(
                android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            )
        }
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        ProfileStore.pushEnabled = granted
        if (!granted) showDenied = true
        resumeTick++
    }

    if (showDenied) {
        AlertDialog(
            onDismissRequest = { showDenied = false },
            containerColor = EiseniaSurface,
            text = { Text(stringResource(R.string.nt_denied), color = EiseniaBrown) },
            confirmButton = {
                TextButton(onClick = { showDenied = false; openSystemSettings() }) {
                    Text(stringResource(R.string.nt_open_settings), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDenied = false }) {
                    Text(stringResource(R.string.lg_cancel), color = EiseniaGray)
                }
            }
        )
    }

    PfScaffold(stringResource(R.string.pf_notifications), onBack) {
        // Aviso si el teléfono las tiene bloqueadas
        if (!systemEnabled) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(EiseniaSoftRed).padding(14.dp)
            ) {
                Text(stringResource(R.string.nt_system_off_title), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                Spacer(Modifier.height(2.dp))
                Text(stringResource(R.string.nt_system_off_text), fontSize = 12.sp, color = EiseniaBrown)
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.nt_open_settings), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen,
                    modifier = Modifier.clickable {
                        if (android.os.Build.VERSION.SDK_INT >= 33) {
                            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else openSystemSettings()
                    }
                )
            }
        }

        PfSectionLabel(stringResource(R.string.pf_section_channels))
        PfCard {
            PfRow(
                Icons.Filled.PhoneAndroid, stringResource(R.string.pf_push), stringResource(R.string.pf_push_sub),
                trailing = {
                    PfSwitch(ProfileStore.pushEnabled && systemEnabled) { wantOn ->
                        when {
                            !wantOn -> ProfileStore.pushEnabled = false
                            AppNotifications.enabled(context) -> ProfileStore.pushEnabled = true
                            android.os.Build.VERSION.SDK_INT >= 33 ->
                                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            else -> showDenied = true
                        }
                    }
                }
            )
            PfDivider()
            // El correo necesita un servidor que lo envíe: todavía no está disponible
            PfRow(
                Icons.Filled.Email, stringResource(R.string.pf_field_email), stringResource(R.string.nt_email_soon),
                trailing = { PfSwitch(false, enabled = false) { } }
            )
        }

        PfSectionLabel(stringResource(R.string.pf_section_alert_types))
        PfCard {
            PfRow(
                Icons.Filled.Warning, stringResource(R.string.pf_critical), stringResource(R.string.pf_critical_sub),
                tint = DangerRed,
                trailing = { PfSwitch(ProfileStore.criticalAlerts) { ProfileStore.criticalAlerts = it } }
            )
            PfDivider()
            PfRow(
                Icons.Filled.Notifications, stringResource(R.string.pf_maintenance), stringResource(R.string.pf_maintenance_sub),
                trailing = { PfSwitch(ProfileStore.maintenanceReminders) { ProfileStore.maintenanceReminders = it } }
            )
        }

        PfSectionLabel(stringResource(R.string.pf_section_thresholds))
        PfCard {
            Column(Modifier.padding(16.dp)) {
                ThresholdRow(stringResource(R.string.pf_max_temp), "${ProfileStore.maxTemp.toInt()}°C", Icons.Filled.Thermostat, DangerRed,
                    ProfileStore.maxTemp, 20f..50f) { ProfileStore.maxTemp = it }
                Spacer(Modifier.height(16.dp))
                ThresholdRow(stringResource(R.string.pf_min_humidity), "${ProfileStore.minHumidity.toInt()}%", Icons.Filled.WaterDrop, EiseniaGreen,
                    ProfileStore.minHumidity, 20f..80f) { ProfileStore.minHumidity = it }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.pf_thresholds_note),
            fontSize = 12.sp, color = DangerRed,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(EiseniaSoftRed).padding(14.dp)
        )

        // Para comprobar que todo funciona en tu teléfono
        Spacer(Modifier.height(16.dp))
        com.example.eisenia.ui.components.OutlineButton(
            text = stringResource(R.string.nt_send_test),
            onClick = {
                if (AppNotifications.enabled(context)) AppNotifications.sendTest(context) else showDenied = true
            },
            leadingIcon = Icons.Filled.Notifications
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ThresholdRow(
    label: String, valueText: String, icon: ImageVector, tint: Color,
    value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown, modifier = Modifier.weight(1f))
        Text(
            valueText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen,
            modifier = Modifier.clip(CircleShape).background(EiseniaGreenLight).padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
    Slider(
        value = value, onValueChange = onChange, valueRange = range,
        colors = SliderDefaults.colors(thumbColor = EiseniaGreen, activeTrackColor = EiseniaGreen, inactiveTrackColor = EiseniaField)
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(stringResource(R.string.pf_range_min, range.start.toInt()), fontSize = 10.sp, color = EiseniaGray)
        Text(stringResource(R.string.pf_range_max, range.endInclusive.toInt()), fontSize = 10.sp, color = EiseniaGray)
    }
}

// ═════════════════════════ 6. MIS LOGROS ═════════════════════════

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }   // 0 = Obtenidos, 1 = Por lograr
    val context = LocalContext.current
    val activity = remember(context) { context.requireFragmentActivity() }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val list = if (tab == 0) AchievementStore.unlocked else AchievementStore.pending

    // Al salir de la pantalla se libera la orientación (no al girar el celular)
    DisposableEffect(activity) {
        onDispose {
            if (activity != null && !activity.isChangingConfigurations) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val toPortrait: () -> Unit = {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    BackHandler(enabled = isLandscape) { toPortrait() }

    if (isLandscape) {
        AchievementsLandscape(tab, onTab = { tab = it }, onBack = toPortrait)
    } else {
        PfScaffold(stringResource(R.string.pf_achievements), onBack) {
            Spacer(Modifier.height(8.dp))
            AchievementBanner()
            Spacer(Modifier.height(16.dp))
            AchievementSummary()
            Spacer(Modifier.height(12.dp))
            com.example.eisenia.ui.components.OutlineButton(
                text = stringResource(R.string.logro_land_button),
                onClick = {
                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                },
                leadingIcon = Icons.Filled.ScreenRotation
            )
            Spacer(Modifier.height(16.dp))
            AchievementTabs(tab) { tab = it }
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { AchievementCard(it) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ───────────── Logros en horizontal: tablero de progreso ─────────────

@Composable
private fun AchievementsLandscape(tab: Int, onTab: (Int) -> Unit, onBack: () -> Unit) {
    val all = AchievementStore.all
    val unlocked = AchievementStore.unlocked
    val pending = AchievementStore.pending
    val list = if (tab == 0) unlocked else pending
    val fraction = if (all.isEmpty()) 0f else unlocked.size.toFloat() / all.size
    val percent = (fraction * 100).toInt()
    val pointsLeft = pending.sumOf { it.points }
    val next = pending.maxByOrNull { it.fraction }   // el que está más cerca de completarse
    val level = stringResource(
        when {
            percent >= 100 -> R.string.logro_level_4
            percent >= 60 -> R.string.logro_level_3
            percent >= 25 -> R.string.logro_level_2
            else -> R.string.logro_level_1
        }
    )

    Row(
        Modifier.fillMaxSize().background(EiseniaBg).safeDrawingPadding().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Panel izquierdo: nivel y avance general
        Column(
            Modifier.width(210.dp).fillMaxHeight().clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(EiseniaGreen, EiseniaGreenDark)))
                .verticalScroll(rememberScrollState()).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Text(stringResource(R.string.pf_achievements), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(118.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { fraction }, modifier = Modifier.fillMaxSize(),
                    color = Color.White, trackColor = Color.White.copy(alpha = 0.2f), strokeWidth = 10.dp
                )
                Text("$percent%", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            Spacer(Modifier.height(10.dp))
            Text(level, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.pf_achievements_count, unlocked.size, all.size),
                fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(12.dp))
            AchievementBanner()
        }

        // Lado derecho: todo el detalle (se desliza)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(220.dp),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AchievementStat(Icons.Filled.EmojiEvents, "${unlocked.size}", stringResource(R.string.logro_stat_done), Modifier.weight(1f))
                    AchievementStat(Icons.Filled.Flag, "${pending.size}", stringResource(R.string.logro_stat_pending), Modifier.weight(1f))
                    AchievementStat(Icons.Filled.Star, "${AchievementStore.ecoPoints}", stringResource(R.string.logro_stat_points), Modifier.weight(1f))
                    AchievementStat(Icons.Filled.CardGiftcard, "+$pointsLeft", stringResource(R.string.logro_stat_left), Modifier.weight(1f))
                }
            }
            if (next != null) {
                item(span = { GridItemSpan(maxLineSpan) }) { NextAchievement(next) }
            }
            item(span = { GridItemSpan(maxLineSpan) }) { AchievementPath(all) }
            item(span = { GridItemSpan(maxLineSpan) }) { AchievementTabs(tab, onTab) }
            items(list) { AchievementDetailCard(it) }
        }
    }
}

@Composable
private fun AchievementStat(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(EiseniaSurface).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = EiseniaSalmon, modifier = Modifier.size(20.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
        Text(label, fontSize = 10.sp, color = EiseniaGray, textAlign = TextAlign.Center)
    }
}

@Composable
private fun NextAchievement(a: Achievement) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(EiseniaGreenLight).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(EiseniaSurface), contentAlignment = Alignment.Center) {
            Icon(a.icon, null, tint = EiseniaGreen, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.logro_next), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            Text(stringResource(a.titleRes), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Text(stringResource(a.descRes), fontSize = 12.sp, color = EiseniaGray)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { a.fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = EiseniaSalmon, trackColor = EiseniaSurface
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("+${a.points}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EiseniaGreen)
            Text(stringResource(R.string.pf_pts), fontSize = 10.sp, color = EiseniaGray)
        }
    }
}

// Todas las medallas en fila: de un vistazo se ve cuáles faltan
@Composable
private fun AchievementPath(all: List<Achievement>) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(EiseniaSurface).padding(14.dp)) {
        Text(stringResource(R.string.logro_path), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            all.forEach { a ->
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(if (a.unlocked) EiseniaGreen else EiseniaField),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        a.icon, stringResource(a.titleRes),
                        tint = if (a.unlocked) Color.White else EiseniaGray.copy(alpha = 0.5f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementDetailCard(a: Achievement) {
    val done = a.unlocked
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(EiseniaSurface).padding(14.dp)) {
        AchievementCardHeader(a)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(a.descRes), fontSize = 12.sp, color = EiseniaGray, minLines = 2)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (done) 1f else a.fraction },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = if (done) EiseniaGreen else EiseniaSalmon, trackColor = EiseniaField
        )
        Spacer(Modifier.height(6.dp))
        Text(
            if (done) stringResource(R.string.logro_completed)
            else stringResource(R.string.logro_remaining, a.progress, a.goal, (a.goal - a.progress).coerceAtLeast(0)),
            fontSize = 11.sp, fontWeight = FontWeight.Medium, color = if (done) EiseniaGreen else EiseniaGray
        )
    }
}

@Composable
private fun AchievementCardHeader(a: Achievement) {
    val done = a.unlocked
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(if (done) EiseniaGreenLight else EiseniaField),
            contentAlignment = Alignment.Center
        ) { Icon(if (done) a.icon else Icons.Filled.Lock, null, tint = if (done) EiseniaGreen else EiseniaGray) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(a.titleRes), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Text("+${a.points} " + stringResource(R.string.pf_pts), fontSize = 11.sp, color = EiseniaGray)
        }
        Text(
            "${if (done) 100 else (a.fraction * 100).toInt()}%",
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (done) EiseniaGreen else EiseniaSalmon
        )
    }
}

@Composable
private fun AchievementBanner() {
    Image(
        painter = painterResource(R.drawable.logros_banner), contentDescription = null,
        contentScale = ContentScale.FillWidth,          // se ve completa, sin recortar
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
    )
}

@Composable
private fun AchievementSummary() {
    val unlocked = AchievementStore.unlocked.size
    val total = AchievementStore.all.size
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(EiseniaGreen, EiseniaGreenDark))).padding(20.dp)
    ) {
        Text(stringResource(R.string.pf_points_earned), fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
        Text("${AchievementStore.ecoPoints}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { unlocked.toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = Color.White, trackColor = Color.White.copy(alpha = 0.25f)
        )
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.pf_achievements_count, unlocked, total), fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun AchievementTabs(tab: Int, onSelect: (Int) -> Unit) {
    val labels = listOf(
        stringResource(R.string.pf_tab_earned, AchievementStore.unlocked.size),
        stringResource(R.string.pf_tab_pending, AchievementStore.pending.size)
    )
    Row(Modifier.fillMaxWidth().clip(CircleShape).background(EiseniaField).padding(4.dp)) {
        labels.forEachIndexed { i, label ->
            Box(
                Modifier.weight(1f).clip(CircleShape)
                    .background(if (tab == i) EiseniaSurface else Color.Transparent)
                    .clickable { onSelect(i) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label, fontSize = 13.sp,
                    fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal,
                    color = if (tab == i) EiseniaGreen else EiseniaGray
                )
            }
        }
    }
}

@Composable
private fun AchievementCard(a: Achievement) {
    val done = a.unlocked
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(EiseniaSurface).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(if (done) EiseniaGreenLight else EiseniaField),
            contentAlignment = Alignment.Center
        ) {
            Icon(if (done) a.icon else Icons.Filled.Lock, null, tint = if (done) EiseniaGreen else EiseniaGray)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(stringResource(a.titleRes), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = if (done) EiseniaBrown else EiseniaGray)
            Text(stringResource(a.descRes), fontSize = 12.sp, color = EiseniaGray)
            if (!done) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { a.fraction },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    color = EiseniaSalmon, trackColor = EiseniaField
                )
                Spacer(Modifier.height(4.dp))
                Text("${a.progress} / ${a.goal}", fontSize = 11.sp, color = EiseniaGray)
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "+${a.points}", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = if (done) EiseniaGreen else EiseniaGray
            )
            Text(stringResource(R.string.pf_pts), fontSize = 10.sp, color = EiseniaGray)
            if (done) Icon(Icons.Filled.CheckCircle, null, tint = EiseniaGreen, modifier = Modifier.size(18.dp))
        }
    }
}

// ═════════════════════════ 7. AJUSTES (solo preferencias de la app) ═════════════════════════

@Composable
fun PreferencesScreen(onBack: () -> Unit) {
    var showLanguages by remember { mutableStateOf(false) }

    PfScaffold(stringResource(R.string.pf_settings), onBack) {
        PfSectionLabel(stringResource(R.string.pf_section_prefs))
        PfCard {
            PfRow(
                Icons.Filled.DarkMode, stringResource(R.string.pf_dark_mode), stringResource(R.string.pf_dark_mode_sub),
                trailing = { PfSwitch(AppSettings.darkMode) { AppSettings.changeDarkMode(it) } }   // cambia toda la app al instante
            )
            PfDivider()
            PfRow(
                Icons.Filled.Language, stringResource(R.string.pf_language), AppSettings.language.label,
                onClick = { showLanguages = true }
            )
            PfDivider()
            PfRow(
                Icons.Filled.Lightbulb, stringResource(R.string.pf_suggestions), stringResource(R.string.pf_suggestions_sub),
                trailing = { PfSwitch(ProfileStore.suggestions) { ProfileStore.suggestions = it } }
            )
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showLanguages) {
        PfLanguageDialog(
            selected = AppSettings.language,
            onSelect = { AppSettings.changeLanguage(it); showLanguages = false },
            onDismiss = { showLanguages = false }
        )
    }
}

@Composable
private fun PfLanguageDialog(selected: AppLanguage, onSelect: (AppLanguage) -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(EiseniaSurface).padding(vertical = 20.dp)
        ) {
            Text(
                stringResource(R.string.pf_language_choose), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = EiseniaGreen, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == selected
                Row(
                    Modifier.fillMaxWidth().clickable { onSelect(lang) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        lang.label, fontSize = 16.sp, modifier = Modifier.weight(1f),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) EiseniaGreen else EiseniaBrown
                    )
                    if (isSelected) Icon(Icons.Filled.Check, null, tint = EiseniaGreen)
                }
            }
        }
    }
}

// ═════════════════════════ 8. AYUDA Y CONTACTO ═════════════════════════

// ⚠ CAMBIA ESTOS DATOS por los reales del equipo antes de entregar la app.
private const val HELP_PHONE_SHOWN = "+52 55 1234 5678"      // lo que se ve en pantalla
private const val HELP_PHONE_DIAL = "+525512345678"            // lo que marca el teléfono (con +)
private const val HELP_WHATSAPP = "525512345678"               // WhatsApp: código de país + número, sin + ni espacios
private const val HELP_WEBSITE_SHOWN = "www.eisenia.eco"       // texto que se ve en la fila
private const val HELP_WEBSITE_URL = "https://www.google.com"  // todavía no hay sitio web: abre Google

@Composable
fun HelpScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    val openError = stringResource(R.string.pf_open_error)
    val chatPrefill = stringResource(R.string.pf_chat_prefill)
    val msgSent = stringResource(R.string.pf_msg_sent)
    val msgQueued = stringResource(R.string.pf_msg_queued)
    val msgError = stringResource(R.string.pf_msg_error)

    // Abre otra app (marcador, navegador, WhatsApp). Si el teléfono no tiene ninguna que pueda, avisa.
    fun open(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, openError, Toast.LENGTH_SHORT).show()
        }
    }

    PfScaffold(stringResource(R.string.pf_help), onBack) {
        Spacer(Modifier.height(8.dp))
        Image(
            painter = painterResource(R.drawable.ayuda_banner), contentDescription = null,
            contentScale = ContentScale.FillWidth,          // se ve completa, sin recortar
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        )
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.pf_help_heading), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.pf_help_intro),
            fontSize = 13.sp, color = EiseniaGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )

        PfSectionLabel(stringResource(R.string.pf_section_quick))
        PfCard {
            PfRow(Icons.Filled.Call, HELP_PHONE_SHOWN, stringResource(R.string.pf_call), onClick = {
                // Abre el marcador con el número ya escrito (el usuario solo pulsa llamar)
                open(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$HELP_PHONE_DIAL")))
            })
            PfDivider()
            PfRow(Icons.Filled.Language, HELP_WEBSITE_SHOWN, stringResource(R.string.pf_website), tint = EiseniaSalmon, onClick = {
                open(Intent(Intent.ACTION_VIEW, Uri.parse(HELP_WEBSITE_URL)))
            })
            PfDivider()
            PfRow(Icons.Filled.ChatBubbleOutline, stringResource(R.string.pf_chat_hours), stringResource(R.string.pf_live_chat), tint = EiseniaSalmon, onClick = {
                // Abre WhatsApp (o el navegador si no está instalado) con un mensaje inicial ya escrito
                val url = "https://wa.me/$HELP_WHATSAPP?text=${Uri.encode(chatPrefill)}"
                open(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            })
        }

        PfSectionLabel(stringResource(R.string.pf_section_message))
        PfCard {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.pf_message_intro), fontSize = 12.sp, color = EiseniaGray)
                Spacer(Modifier.height(14.dp))
                HelpField(stringResource(R.string.pf_subject), subject, { subject = it }, stringResource(R.string.pf_ph_subject), singleLine = true)
                Spacer(Modifier.height(12.dp))
                HelpField(stringResource(R.string.pf_message), message, { message = it }, stringResource(R.string.pf_ph_message), singleLine = false)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    stringResource(R.string.pf_send),
                    onClick = {
                        sending = true
                        scope.launch {
                            val result = SupportMessages.send(subject, message)
                            sending = false
                            when (result) {
                                SendResult.SENT -> {
                                    Toast.makeText(context, msgSent, Toast.LENGTH_LONG).show()
                                    subject = ""; message = ""
                                }
                                SendResult.QUEUED -> {
                                    Toast.makeText(context, msgQueued, Toast.LENGTH_LONG).show()
                                    subject = ""; message = ""
                                }
                                SendResult.ERROR ->
                                    Toast.makeText(context, msgError, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = subject.isNotBlank() && message.isNotBlank() && !sending,
                    trailingIcon = Icons.AutoMirrored.Filled.Send
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HelpField(label: String, value: String, onChange: (String) -> Unit, placeholder: String, singleLine: Boolean) {
    Text(label.uppercase(), fontSize = 11.sp, color = EiseniaBrown)
    Spacer(Modifier.height(6.dp))
    TextField(
        value = value, onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().then(if (singleLine) Modifier else Modifier.height(120.dp)),
        placeholder = { Text(placeholder, color = EiseniaGray) },
        singleLine = singleLine,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = EiseniaField, unfocusedContainerColor = EiseniaField,
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
        )
    )
}