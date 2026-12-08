package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import com.example.eisenia.R

// Los textos de cada paso viven en strings.xml (ES/EN/PT); aquí solo se guardan sus ids.
data class GuideStep(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    @StringRes val descriptionRes: Int,
    val tipsRes: List<Int>,   // ids de strings.xml (@StringRes)
    val imageName: String     // nombre del archivo en res/drawable (sin .png)
)

fun guideStepsFor(method: CompostMethod): List<GuideStep> = when (method) {
    CompostMethod.VERMI -> vermiSteps
    CompostMethod.TRADICIONAL -> tradicionalSteps
    CompostMethod.SECA -> secaSteps
}

// ─────────────── VERMICOMPOSTA ───────────────
private val vermiSteps = listOf(
    GuideStep(
        R.string.gv_vermi_1_title,
        R.string.gv_vermi_1_sub,
        R.string.gv_vermi_1_desc,
        listOf(R.string.gv_vermi_1_tip1, R.string.gv_vermi_1_tip2, R.string.gv_vermi_1_tip3),
        "guia_vermi_1"
    ),
    GuideStep(
        R.string.gv_vermi_2_title,
        R.string.gv_vermi_2_sub,
        R.string.gv_vermi_2_desc,
        listOf(R.string.gv_vermi_2_tip1, R.string.gv_vermi_2_tip2, R.string.gv_vermi_2_tip3),
        "guia_vermi_2"
    ),
    GuideStep(
        R.string.gv_vermi_3_title,
        R.string.gv_vermi_3_sub,
        R.string.gv_vermi_3_desc,
        listOf(R.string.gv_vermi_3_tip1, R.string.gv_vermi_3_tip2),
        "guia_vermi_3"
    ),
    GuideStep(
        R.string.gv_vermi_4_title,
        R.string.gv_vermi_4_sub,
        R.string.gv_vermi_4_desc,
        listOf(R.string.gv_vermi_4_tip1, R.string.gv_vermi_4_tip2, R.string.gv_vermi_4_tip3),
        "guia_vermi_4"
    ),
    GuideStep(
        R.string.gv_vermi_5_title,
        R.string.gv_vermi_5_sub,
        R.string.gv_vermi_5_desc,
        listOf(R.string.gv_vermi_5_tip1, R.string.gv_vermi_5_tip2, R.string.gv_vermi_5_tip3),
        "guia_vermi_5"
    ),
    GuideStep(
        R.string.gv_vermi_6_title,
        R.string.gv_vermi_6_sub,
        R.string.gv_vermi_6_desc,
        listOf(R.string.gv_vermi_6_tip1, R.string.gv_vermi_6_tip2, R.string.gv_vermi_6_tip3),
        "guia_vermi_6"
    ),
    GuideStep(
        R.string.gv_vermi_7_title,
        R.string.gv_vermi_7_sub,
        R.string.gv_vermi_7_desc,
        listOf(R.string.gv_vermi_7_tip1, R.string.gv_vermi_7_tip2, R.string.gv_vermi_7_tip3),
        "guia_vermi_7"
    ),
    GuideStep(
        R.string.gv_vermi_8_title,
        R.string.gv_vermi_8_sub,
        R.string.gv_vermi_8_desc,
        listOf(R.string.gv_vermi_8_tip1, R.string.gv_vermi_8_tip2, R.string.gv_vermi_8_tip3),
        "guia_vermi_8"
    )
)

// ─────────────── COMPOSTA TRADICIONAL ───────────────
private val tradicionalSteps = listOf(
    GuideStep(
        R.string.gv_trad_1_title,
        R.string.gv_trad_1_sub,
        R.string.gv_trad_1_desc,
        listOf(R.string.gv_trad_1_tip1, R.string.gv_trad_1_tip2, R.string.gv_trad_1_tip3),
        "guia_trad_1"
    ),
    GuideStep(
        R.string.gv_trad_2_title,
        R.string.gv_trad_2_sub,
        R.string.gv_trad_2_desc,
        listOf(R.string.gv_trad_2_tip1, R.string.gv_trad_2_tip2, R.string.gv_trad_2_tip3),
        "guia_trad_2"
    ),
    GuideStep(
        R.string.gv_trad_3_title,
        R.string.gv_trad_3_sub,
        R.string.gv_trad_3_desc,
        listOf(R.string.gv_trad_3_tip1, R.string.gv_trad_3_tip2, R.string.gv_trad_3_tip3),
        "guia_trad_3"
    ),
    GuideStep(
        R.string.gv_trad_4_title,
        R.string.gv_trad_4_sub,
        R.string.gv_trad_4_desc,
        listOf(R.string.gv_trad_4_tip1, R.string.gv_trad_4_tip2, R.string.gv_trad_4_tip3),
        "guia_trad_4"
    ),
    GuideStep(
        R.string.gv_trad_5_title,
        R.string.gv_trad_5_sub,
        R.string.gv_trad_5_desc,
        listOf(R.string.gv_trad_5_tip1, R.string.gv_trad_5_tip2, R.string.gv_trad_5_tip3),
        "guia_trad_5"
    ),
    GuideStep(
        R.string.gv_trad_6_title,
        R.string.gv_trad_6_sub,
        R.string.gv_trad_6_desc,
        listOf(R.string.gv_trad_6_tip1, R.string.gv_trad_6_tip2, R.string.gv_trad_6_tip3),
        "guia_trad_6"
    ),
    GuideStep(
        R.string.gv_trad_7_title,
        R.string.gv_trad_7_sub,
        R.string.gv_trad_7_desc,
        listOf(R.string.gv_trad_7_tip1, R.string.gv_trad_7_tip2, R.string.gv_trad_7_tip3),
        "guia_trad_7"
    ),
    GuideStep(
        R.string.gv_trad_8_title,
        R.string.gv_trad_8_sub,
        R.string.gv_trad_8_desc,
        listOf(R.string.gv_trad_8_tip1, R.string.gv_trad_8_tip2, R.string.gv_trad_8_tip3),
        "guia_trad_8"
    )
)

// ─────────────── COMPOSTA SECA ───────────────
private val secaSteps = listOf(
    GuideStep(
        R.string.gv_seca_1_title,
        R.string.gv_seca_1_sub,
        R.string.gv_seca_1_desc,
        listOf(R.string.gv_seca_1_tip1, R.string.gv_seca_1_tip2, R.string.gv_seca_1_tip3),
        "guia_seca_1"
    ),
    GuideStep(
        R.string.gv_seca_2_title,
        R.string.gv_seca_2_sub,
        R.string.gv_seca_2_desc,
        listOf(R.string.gv_seca_2_tip1, R.string.gv_seca_2_tip2, R.string.gv_seca_2_tip3),
        "guia_seca_2"
    ),
    GuideStep(
        R.string.gv_seca_3_title,
        R.string.gv_seca_3_sub,
        R.string.gv_seca_3_desc,
        listOf(R.string.gv_seca_3_tip1, R.string.gv_seca_3_tip2, R.string.gv_seca_3_tip3),
        "guia_seca_3"
    ),
    GuideStep(
        R.string.gv_seca_4_title,
        R.string.gv_seca_4_sub,
        R.string.gv_seca_4_desc,
        listOf(R.string.gv_seca_4_tip1, R.string.gv_seca_4_tip2, R.string.gv_seca_4_tip3),
        "guia_seca_4"
    ),
    GuideStep(
        R.string.gv_seca_5_title,
        R.string.gv_seca_5_sub,
        R.string.gv_seca_5_desc,
        listOf(R.string.gv_seca_5_tip1, R.string.gv_seca_5_tip2, R.string.gv_seca_5_tip3),
        "guia_seca_5"
    ),
    GuideStep(
        R.string.gv_seca_6_title,
        R.string.gv_seca_6_sub,
        R.string.gv_seca_6_desc,
        listOf(R.string.gv_seca_6_tip1, R.string.gv_seca_6_tip2, R.string.gv_seca_6_tip3),
        "guia_seca_6"
    ),
    GuideStep(
        R.string.gv_seca_7_title,
        R.string.gv_seca_7_sub,
        R.string.gv_seca_7_desc,
        listOf(R.string.gv_seca_7_tip1, R.string.gv_seca_7_tip2, R.string.gv_seca_7_tip3),
        "guia_seca_7"
    ),
    GuideStep(
        R.string.gv_seca_8_title,
        R.string.gv_seca_8_sub,
        R.string.gv_seca_8_desc,
        listOf(R.string.gv_seca_8_tip1, R.string.gv_seca_8_tip2, R.string.gv_seca_8_tip3),
        "guia_seca_8"
    )
)
