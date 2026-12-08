package com.example.eisenia.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.eisenia.R

// Los textos viven en strings.xml (ES/EN/PT); aquí solo se guardan sus ids.
// En pantalla se muestran con stringResource(method.titleRes), etc.
enum class CompostMethod(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val shortDescRes: Int,
    @StringRes val detailRes: Int,
    @DrawableRes val image: Int
) {
    VERMI(
        "vermicomposta", R.string.cm_vermi_title,
        R.string.cm_vermi_short,
        R.string.cm_vermi_detail,
        R.drawable.metodo_vermicomposta
    ),
    TRADICIONAL(
        "tradicional", R.string.cm_trad_title,
        R.string.cm_trad_short,
        R.string.cm_trad_detail,
        R.drawable.metodo_tradicional
    ),
    SECA(
        "seca", R.string.cm_seca_title,
        R.string.cm_seca_short,
        R.string.cm_seca_detail,
        R.drawable.metodo_seca
    );

    companion object {
        fun fromId(id: String?): CompostMethod =
            entries.firstOrNull { it.id == id } ?: TRADICIONAL
    }
}
