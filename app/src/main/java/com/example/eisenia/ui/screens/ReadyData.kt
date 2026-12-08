package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.eisenia.R

data class ReadyInfo(
    @DrawableRes val image: Int,
    val harvest: String,
    val co2: String,
    @StringRes val quality: Int,
    @StringRes val duration: Int,
    @StringRes val finalState: Int
)

fun readyInfoFor(method: CompostMethod): ReadyInfo = when (method) {
    CompostMethod.TRADICIONAL -> ReadyInfo(
        image = R.drawable.lista_tradicional,
        harvest = "12.5 kg",
        co2 = "18.4 kg",
        quality = R.string.rd_quality_aplus,
        duration = R.string.rd_duration_trad,
        finalState = R.string.rd_final_ok
    )
    CompostMethod.VERMI -> ReadyInfo(
        image = R.drawable.lista_vermi,
        harvest = "8.2 kg",
        co2 = "11.6 kg",
        quality = R.string.rd_quality_a,
        duration = R.string.rd_duration_vermi,
        finalState = R.string.rd_final_ok
    )
    CompostMethod.SECA -> ReadyInfo(
        image = R.drawable.lista_seca,
        harvest = "15.0 kg",
        co2 = "9.8 kg",
        quality = R.string.rd_quality_bplus,
        duration = R.string.rd_duration_seca,
        finalState = R.string.rd_final_ok
    )
}