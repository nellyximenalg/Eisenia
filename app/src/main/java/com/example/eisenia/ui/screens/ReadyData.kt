package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import com.example.eisenia.R

data class ReadyInfo(
    @DrawableRes val image: Int,
    val harvest: String,
    val co2: String,
    val quality: String,
    val duration: String,
    val finalState: String
)

fun readyInfoFor(method: CompostMethod): ReadyInfo = when (method) {
    CompostMethod.TRADICIONAL -> ReadyInfo(
        image = R.drawable.lista_tradicional,
        harvest = "12.5 kg",
        co2 = "18.4 kg",
        quality = "Excelente (A+)",
        duration = "12 May - 11 Jul",
        finalState = "Completado con éxito"
    )
    CompostMethod.VERMI -> ReadyInfo(
        image = R.drawable.lista_vermi,
        harvest = "8.2 kg",
        co2 = "11.6 kg",
        quality = "Excelente (A)",
        duration = "03 Sep - 02 Nov",
        finalState = "Completado con éxito"
    )
    CompostMethod.SECA -> ReadyInfo(
        image = R.drawable.lista_seca,
        harvest = "15.0 kg",
        co2 = "9.8 kg",
        quality = "Buena (B+)",
        duration = "20 Oct - 19 Dic",
        finalState = "Completado con éxito"
    )
}