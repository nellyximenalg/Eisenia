package com.example.eisenia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.theme.*

// Destinos de la barra inferior. Los define AppNavigation y los usa EiseniaBottomBar
class MainNavActions(
    val onAlerts: () -> Unit = {},
    val onLog: () -> Unit = {},       // Bitácora
    val onProfile: () -> Unit = {}    // Perfil
)

val LocalMainNav = compositionLocalOf { MainNavActions() }

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = EiseniaGreen,
            contentColor = Color.White,
            disabledContainerColor = EiseniaLine,
            disabledContentColor = Color(0xFFB0B5BA)
        )
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        if (trailingIcon != null) {
            Spacer(Modifier.width(8.dp))
            Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, EiseniaLine),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = EiseniaGreen)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun EiseniaTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    onClick: (() -> Unit)? = null   // si lo pasas, el campo no se escribe: solo abre algo al tocarlo
) {
    var visible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(label.uppercase(), fontSize = 12.sp, color = EiseniaBrown)
        Spacer(Modifier.height(6.dp))
        Box {
            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                readOnly = onClick != null,
                placeholder = { Text(placeholder, color = EiseniaGray) },
                leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = EiseniaGray) },
                trailingIcon = if (isPassword) {
                    {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(R.string.pw_toggle_desc)
                            )
                        }
                    }
                } else null,
                visualTransformation = if (isPassword && !visible) PasswordVisualTransformation()
                else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                ),
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EiseniaField,
                    unfocusedContainerColor = EiseniaField,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            // Capa transparente que atrapa el toque (un TextField normal se "come" el clic)
            if (onClick != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { onClick() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EiseniaTopBar(title: String, onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(title, fontSize = 16.sp, color = EiseniaBrown) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EiseniaBottomBar(selectedIndex: Int, onDashboard: () -> Unit) {
    // Con el teclado abierto se oculta la barra para dejar espacio al escribir
    if (WindowInsets.isImeVisible) return
    val nav = LocalMainNav.current
    val items = listOf(
        stringResource(R.string.nav_dashboard) to Icons.Filled.Dashboard,
        stringResource(R.string.nav_log) to Icons.Filled.MenuBook,
        stringResource(R.string.nav_alerts) to Icons.Filled.Notifications,
        stringResource(R.string.nav_profile) to Icons.Filled.Person
    )
    NavigationBar(containerColor = EiseniaSurface) {
        items.forEachIndexed { index, (label, icon) ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    when (index) {
                        0 -> onDashboard()
                        1 -> nav.onLog()
                        2 -> nav.onAlerts()
                        3 -> nav.onProfile()
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EiseniaGreen,
                    selectedTextColor = EiseniaGreen,
                    indicatorColor = EiseniaGreenLight
                )
            )
        }
    }
}