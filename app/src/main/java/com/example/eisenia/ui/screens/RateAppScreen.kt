package com.example.eisenia.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun RateAppScreen(
    onBack: () -> Unit,
    formUrl: String = "https://docs.google.com/forms/d/e/1FAIpQLSdhgkAKO3sFg6P_G4sZA1pjtLVNGaKHZMAsSkIM95IPfMRc6A/viewform?usp=publish-editor"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rating by remember { mutableIntStateOf(0) }
    var feedback by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        CloudSync.loadAppRating()?.let { saved ->
            if (rating == 0 && !isSending) {
                rating = saved.rating
                feedback = saved.comment
                submitted = true
            }
        }
    }

    val ratingLabels = listOf(
        "Toca una estrella para calificar",
        "Muy mala · Necesita muchas mejoras",
        "Mala · Faltan detalles importantes",
        "Regular · Cumple con lo básico",
        "Buena · Muy útil para mi composta",
        "¡Excelente! · Me encanta Eisenia"
    )

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar("Valoración de la app", onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))

            // Ícono principal
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(EiseniaGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Eco,
                    contentDescription = null,
                    tint = EiseniaGreen,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "¿Qué te parece Eisenia?",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = EiseniaGreenDark,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tu opinión nos ayuda a mejorar las guías, alertas y el seguimiento de tu composta.",
                fontSize = 13.sp,
                color = EiseniaGray,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(20.dp))

            // Tarjeta de estrellas y comentario rápido dentro de la app
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaSurface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CALIFICACIÓN GENERAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = EiseniaGray
                )
                Spacer(Modifier.height(12.dp))

                // Selector de 5 estrellas
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        val selected = i <= rating
                        Icon(
                            imageVector = if (selected) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Estrella $i",
                            tint = if (selected) Color(0xFFF5B041) else EiseniaGray.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !isSending) {
                                    rating = i
                                    submitted = false
                                }
                                .padding(2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = ratingLabels[rating],
                    fontSize = 13.sp,
                    fontWeight = if (rating > 0) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (rating > 0) EiseniaGreen else EiseniaGray,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                // Campo de comentario rápido
                Text(
                    text = "COMENTARIO O SUGERENCIA (OPCIONAL)",
                    fontSize = 11.sp,
                    color = EiseniaBrown,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                TextField(
                    value = feedback,
                    onValueChange = {
                        feedback = it.take(1000)
                        submitted = false
                    },
                    enabled = !isSending,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    placeholder = {
                        Text(
                            "Cuéntanos qué función te sirvió más o qué mejorarías...",
                            color = EiseniaGray,
                            fontSize = 13.sp
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = EiseniaField,
                        unfocusedContainerColor = EiseniaField,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                Spacer(Modifier.height(16.dp))

                PrimaryButton(
                    text = when {
                        isSending -> "ENVIANDO..."
                        submitted -> "¡VALORACIÓN ENVIADA!"
                        else -> "ENVIAR VALORACIÓN"
                    },
                    enabled = rating > 0 && !submitted && !isSending,
                    onClick = {
                        isSending = true
                        scope.launch {
                            val result = CloudSync.saveAppRating(rating, feedback)
                            isSending = false
                            result.onSuccess {
                                submitted = true
                                Toast.makeText(
                                    context,
                                    "¡Gracias por calificar Eisenia con $rating/5 estrellas!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure { error ->
                                Toast.makeText(
                                    context,
                                    error.localizedMessage ?: "No se pudo guardar tu valoración. Verifica tu conexión.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Tarjeta para abrir el Google Form externo (cumple también navegación externa)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaGreenLight)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "¿Quieres darnos una opinión más detallada?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = EiseniaGreenDark,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Responde nuestra encuesta completa sobre satisfacción y funciones de composta.",
                    fontSize = 12.sp,
                    color = EiseniaBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = "Abrir encuesta completa",
                    leadingIcon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = {
                        val cleanUrl = formUrl.trim()
                        if (cleanUrl.isBlank()) {
                            Toast.makeText(context, "Aún no has configurado el enlace de la encuesta", Toast.LENGTH_SHORT).show()
                            return@OutlineButton
                        }
                        runCatching {
                            val uri = Uri.parse(cleanUrl)
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}