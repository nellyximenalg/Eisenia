package com.example.eisenia.ui.screens

data class UseTip(val title: String, val text: String)
data class ApplyStep(val title: String, val text: String)
data class Benefit(val title: String, val text: String)
data class ChartBar(val label: String, val common: Int, val compost: Int)
data class FrequencyRow(
    val category: String,
    val frequency: String,
    val level: String,      // Intenso / Medio / Bajo
    val dose: String
)

data class UseGuide(
    // Hub
    val intro: String,
    val tips: List<UseTip>,
    // Aplicación directa
    val applyDescription: String,
    val applyShort: String,
    val applySteps: List<ApplyStep>,
    val applyWarning: String,
    // Beneficios (4 ventajas: suelo, agua, protección, nutrientes)
    val benefitsIntro: String,
    val benefitsShort: String,
    val benefitsFact: String,
    val benefits: List<Benefit>,
    val chart: List<ChartBar>,
    // Frecuencia de uso
    val frequencyIntro: String,
    val frequencyShort: String,
    val frequencyRows: List<FrequencyRow>,
    val proTip: String,
    val reminderWhen: String
)

data class Impact(val level: String, val co2Text: String, val progress: Float)

// Usa el mismo dato de CO₂ que la pantalla "Composta Lista"
fun impactFor(method: CompostMethod): Impact {
    val co2Text = readyInfoFor(method).co2
    val kg = co2Text.substringBefore(" ").toFloatOrNull() ?: 0f
    val level = when {
        kg >= 15f -> "Oro"
        kg >= 10f -> "Plata"
        else -> "Bronce"
    }
    return Impact(level, co2Text, (kg / 25f).coerceIn(0f, 1f))
}

fun compostaIdFor(method: CompostMethod): String =
    CompostStore.all.firstOrNull { it.method == method }?.id ?: "jardin"

fun useGuideFor(method: CompostMethod): UseGuide = when (method) {
    CompostMethod.TRADICIONAL -> tradicionalGuide
    CompostMethod.VERMI -> vermiGuide
    CompostMethod.SECA -> secaGuide
}

private const val STEP_LOG_TITLE = "Registra la aplicación"
private const val STEP_LOG_TEXT =
    "Anota la fecha y el lugar en tu Bitácora para llevar un control exacto y programar la siguiente aplicación."
private const val FREQ_INTRO =
    "La frecuencia ideal de aplicación asegura un suelo siempre fértil y equilibrado sin sobre-fertilizar."

// ─────────────── COMPOSTA TRADICIONAL ───────────────
private val tradicionalGuide = UseGuide(
    intro = "Aprende a transformar tus desechos en el “oro negro” de tu huerto urbano.",
    tips = listOf(
        UseTip(
            "Humedad Ideal",
            "Antes de aplicar, la composta debe sentirse húmeda como una esponja escurrida, no empapada. Si gotea al apretarla, déjala orear unas horas o mezcla material seco."
        ),
        UseTip(
            "Exposición Solar",
            "Protege tus macetas recién abonadas del sol directo extremo durante las primeras 24 horas."
        ),
        UseTip(
            "Mezcla Correcta",
            "Usa una proporción de 1 parte de composta por cada 3 partes de tierra común del jardín."
        )
    ),
    applyDescription = "Aprende cómo mezclar la composta con la tierra superficial de tus plantas para un crecimiento óptimo.",
    applyShort = "Cómo mezclar la composta con la tierra superficial de tus plantas.",
    applySteps = listOf(
        ApplyStep(
            "Verifica que esté madura",
            "Tu composta debe verse oscura y suelta, con olor a tierra húmeda y sin restos reconocibles. Si aún se ve cruda, deja que madure más."
        ),
        ApplyStep(
            "Preparar la base",
            "Limpia la superficie de la tierra eliminando malezas o restos secos para facilitar la absorción."
        ),
        ApplyStep(
            "Capa de abono",
            "Añade una capa de 2 a 3 cm de composta madura alrededor de la base de tus plantas."
        ),
        ApplyStep(
            "Mezcla suave",
            "Usa una pequeña pala o tus manos para integrar la composta con los primeros 5 cm de tierra."
        ),
        ApplyStep(
            "Cubre con mulch",
            "Opcional: cubre con hojas secas o paja para conservar la humedad y frenar las malezas."
        ),
        ApplyStep(
            "Riego inicial",
            "Riega ligeramente para asentar el sustrato y activar los microorganismos de la composta."
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarning = "Evita que la composta toque directamente el tallo principal de las plantas jóvenes para prevenir posibles hongos por humedad.",
    benefitsIntro = "La composta no es solo abono; es el corazón de un huerto urbano sostenible. Transforma tus residuos en vitalidad para tus plantas.",
    benefitsShort = "Fortalece el suelo y ayuda a las plantas a resistir plagas y enfermedades.",
    benefitsFact = "¿Sabías que el compostaje doméstico puede reducir tus residuos hogareños hasta en un 40%?",
    benefits = listOf(
        Benefit("Salud del Suelo", "Mejora la estructura del suelo, permitiendo una mejor aireación y retención de nutrientes."),
        Benefit("Retención de Agua", "Actúa como una esponja natural, ayudando a reducir la necesidad de riego frecuente."),
        Benefit("Protección Natural", "Favorece microorganismos benéficos que ayudan a las plantas a resistir enfermedades sin químicos agresivos."),
        Benefit("Nutrientes Vitales", "Aporta nitrógeno, fósforo y potasio de liberación lenta para un crecimiento sostenido.")
    ),
    chart = listOf(
        ChartBar("Nutrientes", 40, 95),
        ChartBar("Humedad", 30, 85),
        ChartBar("Vitalidad", 55, 90)
    ),
    frequencyIntro = FREQ_INTRO,
    frequencyShort = "Cada cuánto aplicar tu composta según el tipo de planta.",
    frequencyRows = listOf(
        FrequencyRow("Hortalizas", "Cada 4 semanas", "Intenso", "Capa de 2-3 cm"),
        FrequencyRow("Flores", "Cada 6 semanas", "Medio", "Capa de 2 cm"),
        FrequencyRow("Hierbas aromáticas", "Cada 6 semanas", "Medio", "Un puñado por planta"),
        FrequencyRow("Plantas de maceta", "Cada 2 meses", "Bajo", "2 cucharadas por maceta"),
        FrequencyRow("Árboles", "2 veces al año", "Bajo", "Capa de 5 cm al pie"),
        FrequencyRow("Césped", "Cada 3 meses", "Medio", "Capa fina de 1 cm")
    ),
    proTip = "En climas muy cálidos o secos, acorta el intervalo una semana y cubre el suelo con hojas secas para conservar la humedad del sustrato.",
    reminderWhen = "En 4 semanas"
)

// ─────────────── VERMICOMPOSTA (humus de lombriz) ───────────────
private val vermiGuide = UseGuide(
    intro = "Aprende a usar el humus de tus lombrices, el “oro negro” de tu huerto urbano.",
    tips = listOf(
        UseTip(
            "Humedad Ideal",
            "El humus debe sentirse húmedo y suelto, nunca pegajoso. Si está muy mojado, extiéndelo unas horas a la sombra antes de aplicarlo."
        ),
        UseTip(
            "Exposición Solar",
            "Aplica por la mañana o al atardecer y evita el sol directo del mediodía: los microorganismos del humus son sensibles al calor."
        ),
        UseTip(
            "Mezcla Correcta",
            "Mezcla 1 parte de humus por cada 4 o 5 partes de tierra. Es muy concentrado: con poco rinde mucho."
        )
    ),
    applyDescription = "Aprende cómo aplicar el humus de lombriz en tus plantas, en dosis pequeñas, para un crecimiento vigoroso.",
    applyShort = "Cómo usar el humus de lombriz en la tierra de tus plantas.",
    applySteps = listOf(
        ApplyStep(
            "Separa las lombrices",
            "Antes de aplicar, retira las lombrices y sus capullos del humus y devuélvelos al vermicompostero."
        ),
        ApplyStep(
            "Verifica el humus",
            "Debe verse oscuro, suelto y sin olor, sin restos reconocibles de comida."
        ),
        ApplyStep(
            "Prepara la tierra",
            "Afloja los primeros 5 cm de la tierra de la maceta o del huerto con una pala pequeña."
        ),
        ApplyStep(
            "Agrega una dosis pequeña",
            "Coloca 1 o 2 puñados de humus por planta (1 o 2 cucharadas en macetas pequeñas), alrededor de la base."
        ),
        ApplyStep(
            "Mezcla suave",
            "Integra el humus con la capa superior de tierra sin dañar las raíces."
        ),
        ApplyStep(
            "Riego inicial",
            "Riega ligeramente para que el humus se asiente y se activen los microorganismos."
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarning = "El humus de lombriz es muy concentrado. No lo uses puro en semilleros ni lo apliques en exceso: puede saturar el sustrato. Mézclalo siempre con tierra.",
    benefitsIntro = "El humus de lombriz es uno de los abonos más concentrados. Con poco rinde mucho y deja tus plantas más vigorosas.",
    benefitsShort = "Descubre por qué el humus de lombriz es un abono tan concentrado.",
    benefitsFact = "¿Sabías que unos pocos puñados de humus bastan para una maceta mediana? Es un abono muy rendidor.",
    benefits = listOf(
        Benefit("Salud del Suelo", "El humus de lombriz es rico en microorganismos y mejora la estructura y la aireación del suelo."),
        Benefit("Retención de Agua", "Su textura esponjosa retiene la humedad y ayuda a espaciar los riegos."),
        Benefit("Protección Natural", "Favorece microorganismos benéficos que ayudan a las plantas a resistir enfermedades."),
        Benefit("Nutrientes Vitales", "Aporta nutrientes en formas que las plantas absorben con facilidad, en dosis pequeñas.")
    ),
    chart = listOf(
        ChartBar("Nutrientes", 40, 98),
        ChartBar("Humedad", 30, 80),
        ChartBar("Vitalidad", 55, 95)
    ),
    frequencyIntro = FREQ_INTRO,
    frequencyShort = "Cada cuánto y cuánto humus aplicar según el tipo de planta.",
    frequencyRows = listOf(
        FrequencyRow("Hortalizas", "Cada 4 semanas", "Intenso", "1-2 puñados por planta"),
        FrequencyRow("Flores", "Cada 6 semanas", "Medio", "1 puñado por planta"),
        FrequencyRow("Hierbas aromáticas", "Cada 6 semanas", "Medio", "1 cucharada por maceta"),
        FrequencyRow("Plantas de maceta", "Cada 2 meses", "Bajo", "2 cucharadas por maceta"),
        FrequencyRow("Árboles", "2 veces al año", "Bajo", "2-3 puñados al pie"),
        FrequencyRow("Césped", "Cada 3 meses", "Bajo", "Capa muy fina de 0.5 cm")
    ),
    proTip = "Si dudas, aplica menos: el humus de lombriz es muy concentrado y es mejor repetir la aplicación que excederte.",
    reminderWhen = "En 4 semanas"
)

// ─────────────── COMPOSTA SECA ───────────────
private val secaGuide = UseGuide(
    intro = "Aprende a usar tu composta seca como mejorador y cobertura para tu huerto urbano.",
    tips = listOf(
        UseTip(
            "Humedad Ideal",
            "La composta seca absorbe agua: humedécela un poco antes de aplicarla y riega después para activarla."
        ),
        UseTip(
            "Exposición Solar",
            "Como cobertura protege el suelo de la evaporación. En macetas evita capas muy gruesas que se resequen bajo el sol."
        ),
        UseTip(
            "Mezcla Correcta",
            "Mezcla 1 parte de composta por cada 2 partes de tierra, o extiéndela como cobertura de 3 a 5 cm sin enterrarla."
        )
    ),
    applyDescription = "Aprende cómo usar la composta seca como cobertura o mezclarla con la tierra para mejorar el suelo de tus plantas.",
    applyShort = "Cómo usar la composta seca como cobertura o mejorador del suelo.",
    applySteps = listOf(
        ApplyStep(
            "Verifica que esté lista",
            "Debe verse oscura y desmenuzable, sin trozos grandes de cartón o ramas sin descomponer. Tamiza lo que falte."
        ),
        ApplyStep(
            "Prepara la superficie",
            "Retira malezas y restos secos alrededor de las plantas y afloja ligeramente la tierra."
        ),
        ApplyStep(
            "Humedece la composta",
            "Rocía un poco de agua para que no absorba la humedad del suelo al aplicarla."
        ),
        ApplyStep(
            "Extiende la cobertura",
            "Esparce una capa de 3 a 5 cm de composta alrededor de las plantas, sin tocar el tallo."
        ),
        ApplyStep(
            "Incorpora si lo necesitas",
            "Para mejorar el suelo, mezcla 1 parte de composta con 2 de tierra en los primeros 5 cm."
        ),
        ApplyStep(
            "Riego inicial",
            "Riega para asentar la composta y que empiece a liberar sus nutrientes poco a poco."
        ),
        ApplyStep(STEP_LOG_TITLE, STEP_LOG_TEXT)
    ),
    applyWarning = "No apliques composta con trozos grandes sin descomponer sobre plantas jóvenes: pueden quitarle nitrógeno al suelo mientras terminan de degradarse.",
    benefitsIntro = "La composta seca convierte hojas, cartón y ramas en un mejorador del suelo que protege y alimenta tus plantas sin costo.",
    benefitsShort = "Mejora el suelo y conserva la humedad con tu composta seca.",
    benefitsFact = "¿Sabías que las hojas secas y el cartón son material valioso? Reutilizarlos reduce residuos y mejora tu suelo sin gastar.",
    benefits = listOf(
        Benefit("Salud del Suelo", "Aporta materia orgánica que suaviza el suelo y mejora su aireación."),
        Benefit("Retención de Agua", "Como cobertura reduce la evaporación y mantiene la humedad del suelo por más tiempo."),
        Benefit("Protección Natural", "Una capa de composta seca ayuda a frenar malezas y protege las raíces de cambios bruscos de temperatura."),
        Benefit("Nutrientes Vitales", "Libera nutrientes lentamente: es ideal como mejorador del suelo más que como abono de arranque.")
    ),
    chart = listOf(
        ChartBar("Nutrientes", 40, 70),
        ChartBar("Humedad", 30, 90),
        ChartBar("Vitalidad", 55, 75)
    ),
    frequencyIntro = FREQ_INTRO,
    frequencyShort = "Cada cuánto y qué grosor de capa aplicar según la planta.",
    frequencyRows = listOf(
        FrequencyRow("Hortalizas", "Cada 3 semanas", "Intenso", "Capa de 3-4 cm"),
        FrequencyRow("Flores", "Cada 5 semanas", "Medio", "Capa de 3 cm"),
        FrequencyRow("Hierbas aromáticas", "Cada 5 semanas", "Medio", "Capa de 2 cm"),
        FrequencyRow("Plantas de maceta", "Cada 6 semanas", "Medio", "Capa de 2 cm"),
        FrequencyRow("Árboles", "3 veces al año", "Medio", "Capa de 5-8 cm al pie"),
        FrequencyRow("Césped", "Cada 2 meses", "Medio", "Capa fina de 1 cm")
    ),
    proTip = "En climas muy secos, cubre la composta con una capa de hojas y riega después de aplicarla para que se active.",
    reminderWhen = "En 3 semanas"
)