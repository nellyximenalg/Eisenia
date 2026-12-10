package com.example.eisenia.ui.screens

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R
import androidx.compose.runtime.Composable
import androidx.annotation.StringRes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// Las categorías (categories) son la clave con la que se filtran las publicaciones: no las traduzcas aquí.
// Su texto traducido sale de categoryRes() al mostrarlas en pantalla.
enum class CommunitySection(@StringRes val labelRes: Int, val categories: List<String>) {
    CHAT(R.string.cm_sec_chat, listOf("Éxitos", "Dudas", "Soporte Técnico")),
    SABER(R.string.cm_sec_learn, listOf("Aporte", "Guía", "Tips")),
    TRUEQUE(R.string.cm_sec_swap, listOf("Ofrezco", "Busco", "Regalo"))
}

@StringRes
fun categoryRes(category: String): Int? = when (category) {
    "Éxitos" -> R.string.cm_cat_wins
    "Dudas" -> R.string.cm_cat_doubts
    "Soporte Técnico" -> R.string.cm_cat_support
    "Aporte" -> R.string.cm_cat_contrib
    "Guía" -> R.string.cm_cat_guide
    "Tips" -> R.string.cm_cat_tips
    "Ofrezco" -> R.string.cm_cat_offer
    "Busco" -> R.string.cm_cat_seek
    "Regalo" -> R.string.cm_cat_gift
    else -> null
}

@Composable
fun categoryLabel(category: String): String = categoryRes(category)?.let { stringResource(it) } ?: category

// Lo que escribe la app por el usuario ("tú", "ahora") se guarda como clave y se traduce al mostrarse.
@Composable
fun displayAuthor(author: String): String = if (author == "tú") stringResource(R.string.cm_you) else author

@Composable
fun displayWhen(label: String): String {
    if (label == "ahora") return stringResource(R.string.cm_now)
    if (label == "ayer") return stringResource(R.string.cm_yesterday)
    val m = Regex("""hace (\d+) (min|h|horas?|d|días?)""").matchEntire(label) ?: return label
    val n = m.groupValues[1].toInt()
    return when (m.groupValues[2]) {
        "min" -> stringResource(R.string.cm_ago_min, n)
        "h", "hora", "horas" -> stringResource(R.string.cm_ago_hours, n)
        else -> stringResource(R.string.cm_ago_days, n)
    }
}

data class CommunityPost(
    val id: String,
    val section: CommunitySection,
    val author: String,
    val whenLabel: String,
    val tag: String,            // categoría (una de section.categories)
    val title: String,
    val body: String,
    val likes: Int,
    val online: Boolean = false
)

data class CommunityReply(
    val id: String,
    val postId: String,
    val author: String,
    val whenLabel: String,
    val text: String,
    val likes: Int = 0
)

val samplePosts = listOf(
    // ───────── Chat ─────────
    CommunityPost(
        "c1", CommunitySection.CHAT, "mateo garcía", "hace 2 horas", "Soporte Técnico",
        "¿Cómo manejar el exceso de humedad?",
        "He notado que mi composta tiene un olor fuerte esta semana. Creo que puse demasiadas cáscaras y poco material seco.",
        likes = 24, online = true
    ),
    CommunityPost(
        "c2", CommunitySection.CHAT, "sofía arboleda", "hace 5 horas", "Éxitos",
        "Mi primera cosecha de humus",
        "¡Finalmente! Después de 4 meses, mis lombrices Eisenia han hecho un trabajo increíble. Miren este color y esta textura.",
        likes = 156, online = true
    ),
    CommunityPost(
        "c3", CommunitySection.CHAT, "luis hernández", "ayer", "Dudas",
        "¿Cada cuánto debo voltear la pila?",
        "Estoy empezando con una composta seca y no sé si voltearla cada semana o cada dos. ¿Qué les ha funcionado?",
        likes = 18
    ),
    // ───────── Saber ─────────
    CommunityPost(
        "s1", CommunitySection.SABER, "equipo eisenia", "hace 1 día", "Guía",
        "Qué restos sí y cuáles no van a la composta",
        "Cáscaras de fruta, café molido y hojas secas son ideales. Evita carnes, lácteos, aceites y excremento de mascotas.",
        likes = 210, online = true
    ),
    CommunityPost(
        "s2", CommunitySection.SABER, "equipo eisenia", "hace 3 días", "Tips",
        "Cómo saber si tu composta ya está lista",
        "Debe oler a tierra húmeda, tener color oscuro y que ya no se distingan los restos originales.",
        likes = 134, online = true
    ),
    CommunityPost(
        "s3", CommunitySection.SABER, "valeria soto", "hace 2 días", "Aporte",
        "Mi truco: cartón de huevo para airear la pila",
        "Pongo cartón de huevo triturado entre capas y la pila respira mucho mejor. Casi no huele y se descompone rápido.",
        likes = 47
    ),
    // ───────── Trueque ─────────
    CommunityPost(
        "t1", CommunitySection.TRUEQUE, "carla ruiz", "hace 4 horas", "Ofrezco",
        "Cambio humus por cartón y hojas secas",
        "Tengo humus de sobra de mi última cosecha. Lo cambio por material seco para mi composta.",
        likes = 12
    ),
    CommunityPost(
        "t2", CommunitySection.TRUEQUE, "andrés molina", "ayer", "Busco",
        "Busco lombrices rojas para iniciar mi vermicomposta",
        "Soy nuevo en esto y quiero empezar con una charola pequeña. Puedo dar a cambio semillas de albahaca.",
        likes = 8
    ),
    CommunityPost(
        "t3", CommunitySection.TRUEQUE, "diego ramírez", "hace 2 horas", "Regalo",
        "Regalo costales de hojas secas",
        "Junté 3 costales de hojas secas del jardín. Pasen por ellos esta semana, son ideales para composta seca.",
        likes = 15
    )
)

val sampleReplies = listOf(
    // c1 · exceso de humedad
    CommunityReply(
        "r1", "c1", "valeria soto", "hace 1 hora",
        "Me pasó lo mismo cuando puse muchas cáscaras. Agrega cartón triturado o hojas secas hasta que la mezcla se sienta como esponja escurrida.",
        likes = 6
    ),
    CommunityReply(
        "r2", "c1", "carla ruiz", "hace 1 hora",
        "Voltéala para que entre aire y deja la tapa entreabierta un par de días. Si huele a amoníaco, le falta material seco.",
        likes = 4
    ),
    CommunityReply(
        "r3", "c1", "equipo eisenia", "hace 45 min",
        "Buena pregunta, Mateo. Una buena proporción es 2 partes de material café por 1 de verde. En la guía paso a paso de tu composta está el detalle.",
        likes = 9
    ),
    // c2 · primera cosecha
    CommunityReply("r4", "c2", "luis hernández", "hace 4 horas", "¡Felicidades, Sofía! ¿Cuánto tardó tu vermicompostero en llenarse?", likes = 3),
    CommunityReply(
        "r5", "c2", "sofía arboleda", "hace 4 horas",
        "Gracias, Luis. Unos 4 meses, alimentándolas dos veces por semana y con poca comida cada vez.",
        likes = 5
    ),
    CommunityReply("r6", "c2", "andrés molina", "hace 3 horas", "Qué buen color. Yo apenas estoy empezando y me motiva mucho.", likes = 2),
    CommunityReply(
        "r7", "c2", "equipo eisenia", "hace 2 horas",
        "¡Excelente trabajo! Recuerda separar las lombrices del humus antes de usarlo en tus plantas.",
        likes = 11
    ),
    // c3 · cada cuánto voltear
    CommunityReply(
        "r8", "c3", "equipo eisenia", "hace 20 horas",
        "En composta seca basta con voltear cada 2 o 3 semanas. Es un proceso lento y no necesita tanto aire como una tradicional.",
        likes = 8
    ),
    CommunityReply(
        "r9", "c3", "mateo garcía", "hace 18 horas",
        "A mí me funcionó cada dos semanas, rociando un poco de agua al voltear.",
        likes = 2
    ),
    // s1 · qué restos sí y no
    CommunityReply("r10", "s1", "diego ramírez", "hace 20 horas", "¿Las cáscaras de cítricos sí se pueden?", likes = 1),
    CommunityReply(
        "r11", "s1", "equipo eisenia", "hace 19 horas",
        "Sí, pero en poca cantidad: demasiado cítrico acidifica la mezcla y puede espantar a las lombrices.",
        likes = 7
    ),
    CommunityReply("r12", "s1", "valeria soto", "hace 10 horas", "Súper útil, la compartí con mi familia.", likes = 3),
    // s2 · composta lista
    CommunityReply(
        "r13", "s2", "carla ruiz", "hace 2 días",
        "Yo también hago la prueba del puño: si se desmorona y huele a tierra húmeda, ya está lista.",
        likes = 5
    ),
    CommunityReply("r14", "s2", "luis hernández", "hace 2 días", "¿Y si todavía veo pedacitos de cáscara?", likes = 1),
    CommunityReply(
        "r15", "s2", "equipo eisenia", "hace 2 días",
        "Tamízala y regresa los trozos grandes a la pila para que terminen de descomponerse.",
        likes = 6
    ),
    // s3 · cartón de huevo
    CommunityReply("r16", "s3", "sofía arboleda", "hace 1 día", "¡Genial idea! Lo pruebo hoy mismo.", likes = 2),
    CommunityReply("r17", "s3", "andrés molina", "hace 1 día", "¿Importa si el cartón tiene tinta?", likes = 0),
    CommunityReply("r18", "s3", "valeria soto", "hace 1 día", "Uso solo el gris, sin tinta ni brillos.", likes = 3),
    // t1 · humus por cartón
    CommunityReply("r19", "t1", "andrés molina", "hace 3 horas", "Me interesa. ¿Cuánto humus tienes?", likes = 0),
    CommunityReply("r20", "t1", "carla ruiz", "hace 3 horas", "Como 3 kg. ¿Te queda bien el sábado por la mañana?", likes = 1),
    // t2 · lombrices
    CommunityReply(
        "r21", "t2", "carla ruiz", "hace 20 horas",
        "Te puedo dar un puñado de lombrices rojas, ya tengo de sobra en mi vermicompostero.",
        likes = 4
    ),
    CommunityReply("r22", "t2", "andrés molina", "hace 19 horas", "¡Gracias! ¿Cuándo te queda bien?", likes = 0),
    // t3 · hojas secas
    CommunityReply("r23", "t3", "luis hernández", "hace 1 hora", "Me interesan 2 costales, ¿siguen disponibles?", likes = 0),
    CommunityReply("r24", "t3", "diego ramírez", "hace 1 hora", "Sí, aparto 2 para ti.", likes = 1)
)

// Estado compartido (se conserva mientras la app esté abierta)
object CommunityStore {
    val posts = mutableStateListOf<CommunityPost>()
    val replies = mutableStateListOf<CommunityReply>()
    val likedIds = mutableStateListOf<String>()
    val likedReplyIds = mutableStateListOf<String>()

    private val db get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()
    private var postsReg: ListenerRegistration? = null
    private var repliesReg: ListenerRegistration? = null

    /** Empieza a escuchar Firestore. Se puede llamar varias veces sin problema. */
    fun start() {
        if (postsReg == null) {
            postsReg = db.collection("posts").addSnapshotListener { snap, err ->
                if (err != null || snap == null) { postsReg = null; return@addSnapshotListener }
                val myUid = auth.currentUser?.uid
                val list = snap.documents.mapNotNull { d ->
                    val sec = runCatching { CommunitySection.valueOf(d.getString("section") ?: "") }
                        .getOrNull() ?: return@mapNotNull null
                    val ms = d.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.toDate()?.time ?: System.currentTimeMillis()
                    ms to CommunityPost(
                        id = d.id,
                        section = sec,
                        author = if (d.getString("userId") == myUid) "tú" else d.getString("author") ?: "Usuario",
                        whenLabel = timeLabel(ms),
                        tag = d.getString("tag") ?: "",
                        title = d.getString("title") ?: "",
                        body = d.getString("body") ?: "",
                        likes = (d.getLong("likes") ?: 0L).toInt(),
                        online = false
                    )
                }.sortedByDescending { it.first }.map { it.second }
                posts.clear()
                posts.addAll(list)
            }
        }
        if (repliesReg == null) {
            repliesReg = db.collection("replies").addSnapshotListener { snap, err ->
                if (err != null || snap == null) { repliesReg = null; return@addSnapshotListener }
                val myUid = auth.currentUser?.uid
                val list = snap.documents.map { d ->
                    val ms = d.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.toDate()?.time ?: System.currentTimeMillis()
                    ms to CommunityReply(
                        id = d.id,
                        postId = d.getString("postId") ?: "",
                        author = if (d.getString("userId") == myUid) "tú" else d.getString("author") ?: "Usuario",
                        whenLabel = timeLabel(ms),
                        text = d.getString("text") ?: ""
                    )
                }.sortedBy { it.first }.map { it.second }
                replies.clear()
                replies.addAll(list)
            }
        }
    }

    fun post(id: String): CommunityPost? = posts.firstOrNull { it.id == id }

    fun repliesOf(postId: String): List<CommunityReply> = replies.filter { it.postId == postId }

    fun replyCount(postId: String): Int = replies.count { it.postId == postId }

    fun publishPost(section: CommunitySection, tag: String, title: String, body: String) {
        val user = auth.currentUser ?: return
        db.collection("posts").add(
            hashMapOf(
                "userId" to user.uid,
                "author" to (user.displayName ?: user.email?.substringBefore("@") ?: "Usuario"),
                "section" to section.name,
                "tag" to tag,
                "title" to title,
                "body" to body,
                "likes" to 0,
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    fun addReply(postId: String, text: String) {
        val user = auth.currentUser ?: return
        db.collection("replies").add(
            hashMapOf(
                "userId" to user.uid,
                "author" to (user.displayName ?: user.email?.substringBefore("@") ?: "Usuario"),
                "postId" to postId,
                "text" to text.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        )
    }

    private fun timeLabel(ms: Long): String {
        val min = (System.currentTimeMillis() - ms) / 60000
        return when {
            min < 1 -> "ahora"
            min < 60 -> "hace $min min"
            min < 1440 -> "hace ${min / 60} h"
            else -> "hace ${min / 1440} d"
        }
    }
}