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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*

private val termsSections = listOf(
    "1. ACEPTACIÓN DE LOS TÉRMINOS" to "Al utilizar la aplicación Eisenia, usted acepta cumplir y estar sujeto a los siguientes términos y condiciones de uso. Eisenia proporciona herramientas para el monitoreo y gestión de procesos de compostaje doméstico y comunitario.",
    "2. USO DE DATOS Y SENSORES" to "Nuestra aplicación recopila datos de sensores (temperatura, humedad, pH) para proporcionar recomendaciones personalizadas. Estos datos se utilizan para mejorar la eficiencia de su compostaje y se manejan con estricta confidencialidad.",
    "3. RESPONSABILIDAD DEL USUARIO" to "El usuario es responsable de mantener la integridad de sus dispositivos de monitoreo y de seguir las guías de seguridad proporcionadas para el manejo de residuos orgánicos y mantenimiento de la composta.",
    "4. PROPIEDAD INTELECTUAL" to "Todo el contenido, logotipos y algoritmos de optimización de compostaje presentes en Eisenia son propiedad exclusiva de la plataforma y están protegidos por leyes de propiedad intelectual.",
    "5. MODIFICACIONES" to "Nos reservamos el derecho de modificar estos términos en cualquier momento. El uso continuado de la aplicación después de dichos cambios constituye la aceptación de los nuevos términos."
)

@Composable
fun TermsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar("Términos y Condiciones", onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(horizontal = 20.dp).fillMaxSize()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, null, tint = EiseniaGreen)
                Spacer(Modifier.width(8.dp))
                Text("Tu Privacidad", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreen)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Para continuar usando Eisenia, por favor lee y acepta nuestros términos de servicio y política de privacidad.",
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
                    Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                    Spacer(Modifier.height(4.dp))
                    Text(body, fontSize = 13.sp, color = EiseniaGray)
                    Spacer(Modifier.height(14.dp))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = accepted,
                    onCheckedChange = { accepted = it },
                    colors = CheckboxDefaults.colors(checkedColor = EiseniaGreen, checkmarkColor = Color.White, uncheckedColor = EiseniaGray)
                )
                Text("He leído y acepto los términos y condiciones y la política de privacidad.", fontSize = 13.sp)
            }
            PrimaryButton("CONTINUAR", onClick = onContinue, enabled = accepted)
            Spacer(Modifier.height(8.dp))
            Text(
                "Última actualización: Septiembre 2024", fontSize = 11.sp, color = EiseniaGray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}