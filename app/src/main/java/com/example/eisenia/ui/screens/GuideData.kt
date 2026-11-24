package com.example.eisenia.ui.screens

data class GuideStep(
    val title: String,
    val subtitle: String,
    val description: String,
    val tips: List<String>,
    val imageName: String   // nombre del archivo en res/drawable (sin .png)
)

fun guideStepsFor(method: CompostMethod): List<GuideStep> = when (method) {
    CompostMethod.VERMI -> vermiSteps
    CompostMethod.TRADICIONAL -> tradicionalSteps
    CompostMethod.SECA -> secaSteps
}

// ─────────────── VERMICOMPOSTA ───────────────
private val vermiSteps = listOf(
    GuideStep(
        "Preparación del Contenedor",
        "Un hogar seguro para tus lombrices.",
        "Elige un contenedor opaco con tapa y hazle orificios de drenaje y ventilación. Coloca una charola debajo para recolectar el líquido sobrante (lixiviado).",
        listOf("Opaco y con tapa", "Orificios de drenaje", "Charola recolectora"),
        "guia_vermi_1"
    ),
    GuideStep(
        "Prepara la Cama",
        "Un lecho suave y húmedo.",
        "Humedece tiras de cartón o papel sin tinta hasta que queden como una esponja escurrida. Forma con ellas una cama esponjosa en el fondo del contenedor.",
        listOf("Cartón sin tinta", "Húmedo, no empapado", "Capa de 10-15cm"),
        "guia_vermi_2"
    ),
    GuideStep(
        "Agrega Tierra o Composta",
        "Siembra los microorganismos.",
        "Añade un puñado de tierra de jardín o composta madura sobre la cama. Aporta microorganismos y partículas que ayudan a las lombrices a digerir.",
        listOf("Un puñado basta", "Sin químicos"),
        "guia_vermi_3"
    ),
    GuideStep(
        "Introduce las Lombrices",
        "Eisenia fetida, la lombriz roja californiana.",
        "Coloca las lombrices sobre la cama y deja que se escondan solas. Mantén el contenedor en un lugar con sombra y luz suave durante los primeros días.",
        listOf("Luz tenue al inicio", "Lugar con sombra", "No las manipules mucho"),
        "guia_vermi_4"
    ),
    GuideStep(
        "Primera Alimentación",
        "Restos de cocina bien picados.",
        "Entierra restos de frutas y verduras picados bajo la cama, en un rincón. Evita carne, lácteos, grasas, comida picante y cantidades grandes de cítricos o cebolla.",
        listOf("Pica en trozos pequeños", "Evita carne y lácteos", "Empieza con poca comida"),
        "guia_vermi_5"
    ),
    GuideStep(
        "Humedad y Temperatura",
        "Un ambiente ideal para trabajar.",
        "Mantén la mezcla húmeda como una esponja escurrida y el contenedor entre 15 y 25 °C. Evita el sol directo y los lugares muy calientes o fríos.",
        listOf("15-25 °C", "Humedad 70-80%", "Lejos del sol directo"),
        "guia_vermi_6"
    ),
    GuideStep(
        "Revisa y Airea",
        "Evita malos olores y exceso de humedad.",
        "Una vez por semana remueve suavemente la capa superior. Si huele fuerte o hay demasiada humedad, agrega cartón seco y reduce la comida.",
        listOf("Mezcla suave", "Cartón si hay humedad", "Revisa el lixiviado"),
        "guia_vermi_7"
    ),
    GuideStep(
        "Cosecha el Humus",
        "Tu abono listo en unos 2 o 3 meses.",
        "Cuando el material se vea oscuro y suelto, como tierra, mueve el contenido a un lado y pon comida fresca en el otro. Las lombrices migrarán y podrás retirar el humus.",
        listOf("Oscuro y sin olor", "Deja migrar a las lombrices", "Úsalo en tus plantas"),
        "guia_vermi_8"
    )
)

// ─────────────── COMPOSTA TRADICIONAL ───────────────
private val tradicionalSteps = listOf(
    GuideStep(
        "Preparación del Contenedor",
        "Configura tu espacio de compostaje correctamente.",
        "Comienza preparando tu compostera. Coloca una capa base de materiales secos como hojas secas o cartón troceado. Esto asegura una buena aireación desde el fondo.",
        listOf("Asegura drenaje", "Usa cartón sin tinta", "Capa de 5-10cm"),
        "guia_trad_1"
    ),
    GuideStep(
        "Agrega los Residuos Verdes",
        "La fuente de nitrógeno de tu composta.",
        "Añade cáscaras, restos de frutas y verduras, café molido, bolsitas de té y pasto fresco. Evita carne, lácteos, grasas y heces de mascotas.",
        listOf("Trocea en pedazos pequeños", "Evita carne y lácteos", "Café y té son bienvenidos"),
        "guia_trad_2"
    ),
    GuideStep(
        "Alterna con Material Café",
        "Equilibra con carbono.",
        "Cubre los residuos verdes con hojas secas, cartón, paja o ramas pequeñas. Este material absorbe humedad y evita malos olores.",
        listOf("Aprox. 2 partes café por 1 verde", "Hojas secas y cartón", "Cubre siempre los verdes"),
        "guia_trad_3"
    ),
    GuideStep(
        "Humedece la Mezcla",
        "Húmeda como una esponja escurrida.",
        "Rocía agua hasta que la mezcla esté húmeda pero sin encharcarse. Haz la prueba del puño: si al apretarla sale una o dos gotas, está bien.",
        listOf("Prueba del puño", "Sin encharcar", "Cubre con tapa o tela"),
        "guia_trad_4"
    ),
    GuideStep(
        "Mezcla y Airea",
        "El oxígeno acelera el proceso.",
        "Voltea la pila con una horquilla o pala cada una o dos semanas, llevando lo de los bordes hacia el centro. Así se calienta de forma pareja.",
        listOf("Voltea cada 7-14 días", "Usa horquilla o pala", "Bordes al centro"),
        "guia_trad_5"
    ),
    GuideStep(
        "Monitorea Temperatura",
        "La fase termófila es la más activa.",
        "El centro de la pila debe calentarse, con 55 °C como valor ideal. Si pasa de 65 °C, voltea para ventilar; si está fría, revisa que tenga suficiente humedad y verdes.",
        listOf("55 °C ideal", "Más de 65 °C: voltea", "Usa el sensor Eisenia"),
        "guia_trad_6"
    ),
    GuideStep(
        "Fase de Maduración",
        "Dale tiempo a que termine.",
        "Cuando la temperatura baje, deja de agregar residuos nuevos y deja reposar la pila varias semanas. Mantén la humedad y cúbrela de la lluvia.",
        listOf("Sin residuos nuevos", "Cubre de la lluvia", "Ten paciencia"),
        "guia_trad_7"
    ),
    GuideStep(
        "Cosecha tu Composta",
        "Oscura, suelta y con olor a tierra.",
        "Cuando ya no reconozcas los restos originales y huela a tierra húmeda, tu composta está lista. Tamízala si quieres y úsala en tu huerto o macetas.",
        listOf("Tamiza si hace falta", "Úsala en tu huerto", "Guarda el sobrante"),
        "guia_trad_8"
    )
)

// ─────────────── COMPOSTA SECA ───────────────
private val secaSteps = listOf(
    GuideStep(
        "Elige y Prepara el Espacio",
        "Un lugar ventilado y con buen drenaje.",
        "Escoge un rincón con sombra parcial y arma un corral con tarimas o malla. Coloca ramas gruesas en la base para que circule el aire desde abajo.",
        listOf("Lugar ventilado", "Base de ramas", "Sombra parcial"),
        "guia_seca_1"
    ),
    GuideStep(
        "Reúne Materiales Secos",
        "Hojas, cartón y ramas pequeñas.",
        "Junta hojas secas, cartón y papel sin tinta, paja y ramas pequeñas. Evita madera tratada, papel brillante y plásticos.",
        listOf("Sin tinta ni brillos", "Sin madera tratada", "Mezcla varios tipos"),
        "guia_seca_2"
    ),
    GuideStep(
        "Tritura y Corta",
        "Entre más pequeño, más rápido.",
        "Corta el cartón en tiras y las ramas en trozos pequeños. Triturar el material acelera la descomposición y mejora la aireación.",
        listOf("Piezas de 2-5cm", "Cartón en tiras", "Ramas pequeñas"),
        "guia_seca_3"
    ),
    GuideStep(
        "Arma las Capas",
        "Alterna y activa.",
        "Forma capas de hojas, cartón y ramas finas. Agrega un poco de restos verdes o de composta madura para activar la descomposición.",
        listOf("Capas de 10-15cm", "Un poco de verde activa", "Composta madura ayuda"),
        "guia_seca_4"
    ),
    GuideStep(
        "Humedece Ligeramente",
        "Seca no significa sin agua.",
        "Rocía agua hasta que el material quede apenas húmedo, sin que escurra. Los microorganismos necesitan algo de humedad para trabajar.",
        listOf("Rocía, no empapes", "Apenas húmedo", "Revisa cada semana"),
        "guia_seca_5"
    ),
    GuideStep(
        "Cubre y Protege",
        "Evita que se seque o se empape.",
        "Tapa la pila con una malla o lona transpirable. Así conserva la humedad, se protege de la lluvia y sigue entrando aire.",
        listOf("Tapa transpirable", "Protege de la lluvia", "Evita el sol directo"),
        "guia_seca_6"
    ),
    GuideStep(
        "Voltea de Vez en Cuando",
        "Un proceso lento, pero constante.",
        "Cada dos o tres semanas voltea la pila para airearla y revisa que no se haya secado por completo. Si está muy seca, rocía un poco de agua.",
        listOf("Cada 2-3 semanas", "Revisa la humedad", "Es un proceso lento"),
        "guia_seca_7"
    ),
    GuideStep(
        "Cosecha el Material",
        "Oscuro y desmenuzable.",
        "Cuando el material esté oscuro y se deshaga entre los dedos, está listo. Tamiza las ramas que falten por descomponerse y úsalo como cobertura o mejorador del suelo.",
        listOf("Desmenuzable y oscuro", "Úsalo como cobertura", "Tamiza las ramas"),
        "guia_seca_8"
    )
)