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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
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
    var communityRatings by remember { mutableStateOf<CloudSync.CommunityRatings?>(null) }
    var isLoadingCommunity by remember { mutableStateOf(false) }

    val loadCommunity: () -> Unit = {
        scope.launch {
            isLoadingCommunity = true
            communityRatings = CloudSync.loadCommunityRatings()
            isLoadingCommunity = false
        }
    }

    LaunchedEffect(Unit) {
        CloudSync.loadAppRating()?.let { saved ->
            if (rating == 0 && !isSending) {
                rating = saved.rating
                feedback = saved.comment
                submitted = true
            }
        }
        loadCommunity()
    }

    val ratingLabels = listOf(
        stringResource(R.string.rt_label_0),
        stringResource(R.string.rt_label_1),
        stringResource(R.string.rt_label_2),
        stringResource(R.string.rt_label_3),
        stringResource(R.string.rt_label_4),
        stringResource(R.string.rt_label_5)
    )
    val toastThanksMsg = stringResource(R.string.rt_toast_thanks, rating)
    val errAuthMsg = stringResource(R.string.rt_err_auth)
    val errNetworkMsg = stringResource(R.string.rt_err_network)
    val errSaveMsg = stringResource(R.string.rt_err_save)
    val errNoUrlMsg = stringResource(R.string.rt_err_no_url)
    val errBrowserMsg = stringResource(R.string.rt_err_browser)

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar(stringResource(R.string.rt_title), onBack) }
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
                text = stringResource(R.string.rt_heading),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = EiseniaGreenDark,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.rt_subtitle),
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
                    text = stringResource(R.string.rt_overall_label),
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
                            contentDescription = stringResource(R.string.rt_star_cd, i),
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
                    text = stringResource(R.string.rt_comment_label),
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
                            stringResource(R.string.rt_comment_placeholder),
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
                        isSending -> stringResource(R.string.rt_sending)
                        submitted -> stringResource(R.string.rt_submitted)
                        else -> stringResource(R.string.rt_submit)
                    },
                    enabled = rating > 0 && !submitted && !isSending,
                    onClick = {
                        isSending = true
                        scope.launch {
                            val result = CloudSync.saveAppRating(rating, feedback)
                            isSending = false
                            result.onSuccess {
                                submitted = true
                                Toast.makeText(context, toastThanksMsg, Toast.LENGTH_SHORT).show()
                                loadCommunity()
                            }.onFailure { error ->
                                val msg = when ((error as? CloudSync.RatingErrorException)?.messageRes) {
                                    R.string.rt_err_auth -> errAuthMsg
                                    R.string.rt_err_network -> errNetworkMsg
                                    else -> errSaveMsg
                                }
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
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
                    text = stringResource(R.string.rt_survey_title),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = EiseniaGreenDark,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.rt_survey_desc),
                    fontSize = 12.sp,
                    color = EiseniaBrown,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                OutlineButton(
                    text = stringResource(R.string.rt_survey_btn),
                    leadingIcon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = {
                        val cleanUrl = formUrl.trim()
                        if (cleanUrl.isBlank()) {
                            Toast.makeText(context, errNoUrlMsg, Toast.LENGTH_SHORT).show()
                            return@OutlineButton
                        }
                        runCatching {
                            val uri = Uri.parse(cleanUrl)
                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, errBrowserMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Tarjeta de Opinión de la Comunidad (Promedio y Distribución)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaSurface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.rt_community_title),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = EiseniaGreenDark
                    )
                    if (isLoadingCommunity) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = EiseniaGreen
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                val stats = communityRatings
                if (stats == null || stats.total == 0) {
                    Text(
                        text = stringResource(R.string.rt_community_empty),
                        fontSize = 13.sp,
                        color = EiseniaGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%.1f", stats.average),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = EiseniaGreenDark
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                for (i in 1..5) {
                                    val filled = i <= kotlin.math.round(stats.average).toInt()
                                    Icon(
                                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                        tint = if (filled) Color(0xFFF5B041) else EiseniaGray.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (stats.total == 1) {
                                    stringResource(R.string.rt_community_total_single)
                                } else {
                                    stringResource(R.string.rt_community_total, stats.total)
                                },
                                fontSize = 11.sp,
                                color = EiseniaGray
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (star in 5 downTo 1) {
                                val count = stats.counts[star] ?: 0
                                val fraction = if (stats.total > 0) count.toFloat() / stats.total else 0f
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "$star★",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = EiseniaGray,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(EiseniaField)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fraction)
                                                .clip(CircleShape)
                                                .background(Color(0xFFF5B041))
                                        )
                                    }
                                    Text(
                                        text = "$count",
                                        fontSize = 11.sp,
                                        color = EiseniaGray,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}