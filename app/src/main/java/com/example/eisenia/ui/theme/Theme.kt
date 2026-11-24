package com.example.eisenia.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun EiseniaTheme(
    darkTheme: Boolean = AppSettings.darkMode,
    content: @Composable () -> Unit
) {
    // Esquema completo con los colores de Eisenia: así Checkbox, Switch, TextField,
    // flechas, etc. tienen buen contraste en claro y en oscuro (antes usaban el morado por defecto).
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = EiseniaGreen, onPrimary = Color.White,
            primaryContainer = EiseniaGreenLight, onPrimaryContainer = EiseniaBrown,
            secondary = EiseniaSalmon, onSecondary = Color.White,
            background = EiseniaBg, onBackground = EiseniaBrown,
            surface = EiseniaSurface, onSurface = EiseniaBrown,
            surfaceVariant = EiseniaField, onSurfaceVariant = EiseniaGray,
            outline = EiseniaLine, outlineVariant = EiseniaLine
        )
    } else {
        lightColorScheme(
            primary = EiseniaGreen, onPrimary = Color.White,
            primaryContainer = EiseniaGreenLight, onPrimaryContainer = EiseniaBrown,
            secondary = EiseniaSalmon, onSecondary = Color.White,
            background = EiseniaBg, onBackground = EiseniaBrown,
            surface = EiseniaSurface, onSurface = EiseniaBrown,
            surfaceVariant = EiseniaField, onSurfaceVariant = EiseniaGray,
            outline = EiseniaLine, outlineVariant = EiseniaLine
        )
    }

    // Íconos de la barra de estado/navegación claros u oscuros según el modo
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(colorScheme = colorScheme, typography = Typography) {
        // Surface raíz: define el color de fondo y el color por defecto de íconos/textos
        // imePadding: el contenido sube cuando sale el teclado y no tapa lo que escribes
        Surface(
            modifier = Modifier.imePadding(),
            color = colorScheme.background,
            contentColor = colorScheme.onBackground
        ) {
            content()
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
