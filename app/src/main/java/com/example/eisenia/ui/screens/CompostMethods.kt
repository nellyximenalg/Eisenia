package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import com.example.eisenia.R

enum class CompostMethod(
    val id: String,
    val title: String,
    val shortDesc: String,
    val detail: String,
    @DrawableRes val image: Int
) {
    VERMI(
        "vermicomposta", "Vermicomposta",
        "Lombrices que transforman tus restos en humus.",
        "Proceso con lombrices que transforma tus residuos orgánicos en humus rico en nutrientes.",
        R.drawable.metodo_vermicomposta
    ),
    TRADICIONAL(
        "tradicional", "Composta Tradicional",
        "Restos de frutas, verduras y cáscaras frescas.",
        "Proceso natural que utiliza desechos verdes y cafés para crear composta rica en nutrientes.",
        R.drawable.metodo_tradicional
    ),
    SECA(
        "seca", "Composta Seca",
        "Hojas secas, cartón y pequeñas ramas.",
        "Proceso con materia seca como hojas, cartón y ramas pequeñas, con poca humedad.",
        R.drawable.metodo_seca
    );

    companion object {
        fun fromId(id: String?): CompostMethod =
            entries.firstOrNull { it.id == id } ?: TRADICIONAL
    }
}