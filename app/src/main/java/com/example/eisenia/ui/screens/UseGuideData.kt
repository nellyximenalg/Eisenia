package com.example.eisenia.ui.screens

import androidx.annotation.StringRes
import com.example.eisenia.R

// Los textos viven en strings.xml (ES/EN/PT); aquí solo se guardan sus ids.
data class UseTip(@StringRes val titleRes: Int, @StringRes val textRes: Int)
data class ApplyStep(@StringRes val titleRes: Int, @StringRes val textRes: Int)
data class Benefit(@StringRes val titleRes: Int, @StringRes val textRes: Int)
data class ChartBar(@StringRes val labelRes: Int, val common: Int, val compost: Int)
data class FrequencyRow(
    @StringRes val categoryRes: Int,
    @StringRes val frequencyRes: Int,
    @StringRes val levelRes: Int,      // Intenso / Medio / Bajo
    @StringRes val doseRes: Int
)

data class UseGuide(
    // Hub
    @StringRes val introRes: Int,
    val tips: List<UseTip>,
    // Aplicación directa
    @StringRes val applyDescriptionRes: Int,
    @StringRes val applyShortRes: Int,
    val applySteps: List<ApplyStep>,
    @StringRes val applyWarningRes: Int,
    // Beneficios (4 ventajas: suelo, agua, protección, nutrientes)
    @StringRes val benefitsIntroRes: Int,
    @StringRes val benefitsShortRes: Int,
    @StringRes val benefitsFactRes: Int,
    val benefits: List<Benefit>,
    val chart: List<ChartBar>,
    // Frecuencia de uso
    @StringRes val frequencyIntroRes: Int,
    @StringRes val frequencyShortRes: Int,
    val frequencyRows: List<FrequencyRow>,
    @StringRes val proTipRes: Int,
    @StringRes val reminderWhenRes: Int
)

data class Impact(@StringRes val levelRes: Int, val co2Text: String, val progress: Float)

// Usa el mismo dato de CO₂ que la pantalla "Composta Lista"
fun impactFor(method: CompostMethod): Impact {
    val co2Text = readyInfoFor(method).co2
    val kg = co2Text.substringBefore(" ").toFloatOrNull() ?: 0f
    val levelRes = when {
        kg >= 15f -> R.string.ug_level_gold
        kg >= 10f -> R.string.ug_level_silver
        else -> R.string.ug_level_bronze
    }
    return Impact(levelRes, co2Text, (kg / 25f).coerceIn(0f, 1f))
}

fun compostaIdFor(method: CompostMethod): String =
    CompostStore.all.firstOrNull { it.method == method }?.id ?: "jardin"

fun useGuideFor(method: CompostMethod): UseGuide = when (method) {
    CompostMethod.TRADICIONAL -> tradicionalGuide
    CompostMethod.VERMI -> vermiGuide
    CompostMethod.SECA -> secaGuide
}

private val STEP_LOG_TITLE = R.string.ug_log_title
private val STEP_LOG_TEXT =
    R.string.ug_log_text
private val FREQ_INTRO =
    R.string.ug_freq_intro

// ─────────────── COMPOSTA TRADICIONAL ───────────────
private val tradicionalGuide = UseGuide(
    introRes = R.string.ug_trad_intro,
    tips = listOf(
        UseTip(
            R.string.ug_tip_humidity,
            R.string.ug_trad_tip1_text
        ),
        UseTip(
            R.string.ug_tip_sun,
            R.string.ug_trad_tip2_text
        ),
        UseTip(
            R.string.ug_tip_mix,
            R.string.ug_trad_tip3_text
        )
    ),
    applyDescriptionRes = R.string.ug_trad_apply_desc,
    applyShortRes = R.string.ug_trad_apply_short,
    applySteps = listOf(
        ApplyStep(
            R.string.ug_trad_step1_title,
            R.string.ug_trad_step1_text
        ),
        ApplyStep(
            R.string.ug_trad_step2_title,
            R.string.ug_trad_step2_text
        ),
        ApplyStep(
            R.string.ug_trad_step3_title,
            R.string.ug_trad_step3_text
        ),
        ApplyStep(
            R.string.ug_trad_step4_title,
            R.string.ug_trad_step4_text
        ),
        ApplyStep(
            R.string.ug_trad_step5_title,
            R.string.ug_trad_step5_text
        ),
        ApplyStep(
            R.string.ug_trad_step6_title,
            R.string.ug_trad_step6_text
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarningRes = R.string.ug_trad_apply_warning,
    benefitsIntroRes = R.string.ug_trad_ben_intro,
    benefitsShortRes = R.string.ug_trad_ben_short,
    benefitsFactRes = R.string.ug_trad_ben_fact,
    benefits = listOf(
        Benefit(R.string.ug_ben_soil, R.string.ug_trad_ben1_text),
        Benefit(R.string.ug_ben_water, R.string.ug_trad_ben2_text),
        Benefit(R.string.ug_ben_protection, R.string.ug_trad_ben3_text),
        Benefit(R.string.ug_ben_nutrients, R.string.ug_trad_ben4_text)
    ),
    chart = listOf(
        ChartBar(R.string.ug_chart_nutrients, 40, 95),
        ChartBar(R.string.ug_chart_humidity, 30, 85),
        ChartBar(R.string.ug_chart_vitality, 55, 90)
    ),
    frequencyIntroRes = FREQ_INTRO,
    frequencyShortRes = R.string.ug_trad_freq_short,
    frequencyRows = listOf(
        FrequencyRow(R.string.ug_cat_veg, R.string.ug_trad_freq1_frequency, R.string.ug_level_intense, R.string.ug_trad_freq1_dose),
        FrequencyRow(R.string.ug_cat_flowers, R.string.ug_trad_freq2_frequency, R.string.ug_level_medium, R.string.ug_trad_freq2_dose),
        FrequencyRow(R.string.ug_cat_herbs, R.string.ug_trad_freq3_frequency, R.string.ug_level_medium, R.string.ug_trad_freq3_dose),
        FrequencyRow(R.string.ug_cat_pots, R.string.ug_trad_freq4_frequency, R.string.ug_level_low, R.string.ug_trad_freq4_dose),
        FrequencyRow(R.string.ug_cat_trees, R.string.ug_trad_freq5_frequency, R.string.ug_level_low, R.string.ug_trad_freq5_dose),
        FrequencyRow(R.string.ug_cat_lawn, R.string.ug_trad_freq6_frequency, R.string.ug_level_medium, R.string.ug_trad_freq6_dose)
    ),
    proTipRes = R.string.ug_trad_pro_tip,
    reminderWhenRes = R.string.ug_trad_reminder_when
)

// ─────────────── VERMICOMPOSTA (humus de lombriz) ───────────────
private val vermiGuide = UseGuide(
    introRes = R.string.ug_vermi_intro,
    tips = listOf(
        UseTip(
            R.string.ug_tip_humidity,
            R.string.ug_vermi_tip1_text
        ),
        UseTip(
            R.string.ug_tip_sun,
            R.string.ug_vermi_tip2_text
        ),
        UseTip(
            R.string.ug_tip_mix,
            R.string.ug_vermi_tip3_text
        )
    ),
    applyDescriptionRes = R.string.ug_vermi_apply_desc,
    applyShortRes = R.string.ug_vermi_apply_short,
    applySteps = listOf(
        ApplyStep(
            R.string.ug_vermi_step1_title,
            R.string.ug_vermi_step1_text
        ),
        ApplyStep(
            R.string.ug_vermi_step2_title,
            R.string.ug_vermi_step2_text
        ),
        ApplyStep(
            R.string.ug_vermi_step3_title,
            R.string.ug_vermi_step3_text
        ),
        ApplyStep(
            R.string.ug_vermi_step4_title,
            R.string.ug_vermi_step4_text
        ),
        ApplyStep(
            R.string.ug_vermi_step5_title,
            R.string.ug_vermi_step5_text
        ),
        ApplyStep(
            R.string.ug_vermi_step6_title,
            R.string.ug_vermi_step6_text
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarningRes = R.string.ug_vermi_apply_warning,
    benefitsIntroRes = R.string.ug_vermi_ben_intro,
    benefitsShortRes = R.string.ug_vermi_ben_short,
    benefitsFactRes = R.string.ug_vermi_ben_fact,
    benefits = listOf(
        Benefit(R.string.ug_ben_soil, R.string.ug_vermi_ben1_text),
        Benefit(R.string.ug_ben_water, R.string.ug_vermi_ben2_text),
        Benefit(R.string.ug_ben_protection, R.string.ug_vermi_ben3_text),
        Benefit(R.string.ug_ben_nutrients, R.string.ug_vermi_ben4_text)
    ),
    chart = listOf(
        ChartBar(R.string.ug_chart_nutrients, 40, 98),
        ChartBar(R.string.ug_chart_humidity, 30, 80),
        ChartBar(R.string.ug_chart_vitality, 55, 95)
    ),
    frequencyIntroRes = FREQ_INTRO,
    frequencyShortRes = R.string.ug_vermi_freq_short,
    frequencyRows = listOf(
        FrequencyRow(R.string.ug_cat_veg, R.string.ug_vermi_freq1_frequency, R.string.ug_level_intense, R.string.ug_vermi_freq1_dose),
        FrequencyRow(R.string.ug_cat_flowers, R.string.ug_vermi_freq2_frequency, R.string.ug_level_medium, R.string.ug_vermi_freq2_dose),
        FrequencyRow(R.string.ug_cat_herbs, R.string.ug_vermi_freq3_frequency, R.string.ug_level_medium, R.string.ug_vermi_freq3_dose),
        FrequencyRow(R.string.ug_cat_pots, R.string.ug_vermi_freq4_frequency, R.string.ug_level_low, R.string.ug_vermi_freq4_dose),
        FrequencyRow(R.string.ug_cat_trees, R.string.ug_vermi_freq5_frequency, R.string.ug_level_low, R.string.ug_vermi_freq5_dose),
        FrequencyRow(R.string.ug_cat_lawn, R.string.ug_vermi_freq6_frequency, R.string.ug_level_low, R.string.ug_vermi_freq6_dose)
    ),
    proTipRes = R.string.ug_vermi_pro_tip,
    reminderWhenRes = R.string.ug_vermi_reminder_when
)

// ─────────────── COMPOSTA SECA ───────────────
private val secaGuide = UseGuide(
    introRes = R.string.ug_seca_intro,
    tips = listOf(
        UseTip(
            R.string.ug_tip_humidity,
            R.string.ug_seca_tip1_text
        ),
        UseTip(
            R.string.ug_tip_sun,
            R.string.ug_seca_tip2_text
        ),
        UseTip(
            R.string.ug_tip_mix,
            R.string.ug_seca_tip3_text
        )
    ),
    applyDescriptionRes = R.string.ug_seca_apply_desc,
    applyShortRes = R.string.ug_seca_apply_short,
    applySteps = listOf(
        ApplyStep(
            R.string.ug_seca_step1_title,
            R.string.ug_seca_step1_text
        ),
        ApplyStep(
            R.string.ug_seca_step2_title,
            R.string.ug_seca_step2_text
        ),
        ApplyStep(
            R.string.ug_seca_step3_title,
            R.string.ug_seca_step3_text
        ),
        ApplyStep(
            R.string.ug_seca_step4_title,
            R.string.ug_seca_step4_text
        ),
        ApplyStep(
            R.string.ug_seca_step5_title,
            R.string.ug_seca_step5_text
        ),
        ApplyStep(
            R.string.ug_seca_step6_title,
            R.string.ug_seca_step6_text
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarningRes = R.string.ug_seca_apply_warning,
    benefitsIntroRes = R.string.ug_seca_ben_intro,
    benefitsShortRes = R.string.ug_seca_ben_short,
    benefitsFactRes = R.string.ug_seca_ben_fact,
    benefits = listOf(
        Benefit(R.string.ug_ben_soil, R.string.ug_seca_ben1_text),
        Benefit(R.string.ug_ben_water, R.string.ug_seca_ben2_text),
        Benefit(R.string.ug_ben_protection, R.string.ug_seca_ben3_text),
        Benefit(R.string.ug_ben_nutrients, R.string.ug_seca_ben4_text)
    ),
    chart = listOf(
        ChartBar(R.string.ug_chart_nutrients, 40, 70),
        ChartBar(R.string.ug_chart_humidity, 30, 90),
        ChartBar(R.string.ug_chart_vitality, 55, 75)
    ),
    frequencyIntroRes = FREQ_INTRO,
    frequencyShortRes = R.string.ug_seca_freq_short,
    frequencyRows = listOf(
        FrequencyRow(R.string.ug_cat_veg, R.string.ug_seca_freq1_frequency, R.string.ug_level_intense, R.string.ug_seca_freq1_dose),
        FrequencyRow(R.string.ug_cat_flowers, R.string.ug_seca_freq2_frequency, R.string.ug_level_medium, R.string.ug_seca_freq2_dose),
        FrequencyRow(R.string.ug_cat_herbs, R.string.ug_seca_freq3_frequency, R.string.ug_level_medium, R.string.ug_seca_freq3_dose),
        FrequencyRow(R.string.ug_cat_pots, R.string.ug_seca_freq4_frequency, R.string.ug_level_medium, R.string.ug_seca_freq4_dose),
        FrequencyRow(R.string.ug_cat_trees, R.string.ug_seca_freq5_frequency, R.string.ug_level_medium, R.string.ug_seca_freq5_dose),
        FrequencyRow(R.string.ug_cat_lawn, R.string.ug_seca_freq6_frequency, R.string.ug_level_medium, R.string.ug_seca_freq6_dose)
    ),
    proTipRes = R.string.ug_seca_pro_tip,
    reminderWhenRes = R.string.ug_seca_reminder_when
)