package com.example.eisenia.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// ─────────────────────────────────────────────────────────────
// Paleta Eisenia con modo claro / oscuro.
// Son "getters": leen AppSettings.darkMode (un estado de Compose),
// así que cualquier pantalla que use estos colores se redibuja sola
// al cambiar el modo. No hay que tocar cada pantalla.
// ─────────────────────────────────────────────────────────────
private val isDark: Boolean get() = AppSettings.darkMode

val EiseniaSalmon = Color(0xFFE8907F)

val EiseniaGreen: Color get() = if (isDark) Color(0xFF4F9A5C) else Color(0xFF2D5233)
val EiseniaGreenDark: Color get() = if (isDark) Color(0xFF8CCB98) else Color(0xFF1B3A1F)
val EiseniaGreenDeep: Color get() = if (isDark) Color(0xFF1F4026) else Color(0xFF1B3A1F)
val EiseniaGreenLight: Color get() = if (isDark) Color(0xFF1F3325) else Color(0xFFEAF5EA)
val EiseniaBrown: Color get() = if (isDark) Color(0xFFF1E6DF) else Color(0xFF4A2C20)
val EiseniaGray: Color get() = if (isDark) Color(0xFF9AA3AE) else Color(0xFF6B7280)

val EiseniaBg: Color get() = if (isDark) Color(0xFF0F1612) else Color(0xFFFAFAFA)
val EiseniaSurface: Color get() = if (isDark) Color(0xFF19221C) else Color(0xFFFFFFFF)   // tarjetas (antes Color.White)
val EiseniaField: Color get() = if (isDark) Color(0xFF232D26) else Color(0xFFF0F2F5)     // campos, pestañas
val EiseniaLine: Color get() = if (isDark) Color(0xFF2F3A33) else Color(0xFFE5E8EA)      // bordes, divisores, pistas

// Tonos suaves usados en alertas, chips, tarjetas de colores
val EiseniaSoftRed: Color get() = if (isDark) Color(0xFF3A2421) else Color(0xFFFDEFEC)
val EiseniaSoftRedBorder: Color get() = if (isDark) Color(0xFF5C3A35) else Color(0xFFF3CFC8)
val EiseniaSoftGreenBorder: Color get() = if (isDark) Color(0xFF2F5A3A) else Color(0xFFBFDCC4)
val EiseniaSoftBlue: Color get() = if (isDark) Color(0xFF1F2D45) else Color(0xFFD9E6FB)
val EiseniaSoftPurple: Color get() = if (isDark) Color(0xFF2E2640) else Color(0xFFE6DDF2)
val EiseniaSoftAmber: Color get() = if (isDark) Color(0xFF3A3018) else Color(0xFFFFF3D6)
val EiseniaSoftAmberBorder: Color get() = if (isDark) Color(0xFF5A4A1E) else Color(0xFFE8D49A)
val EiseniaCream: Color get() = if (isDark) Color(0xFF241F18) else Color(0xFFF9F4EC)
val EiseniaDanger: Color get() = if (isDark) Color(0xFFE5675A) else Color(0xFFC0392B)   // rojo de alertas
val EiseniaDangerText: Color get() = if (isDark) Color(0xFFF0A79C) else Color(0xFF8A3B35)
val EiseniaAmberText: Color get() = if (isDark) Color(0xFFE6C566) else Color(0xFF8A6A12)
