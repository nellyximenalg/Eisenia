package com.example.eisenia.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource
import com.example.eisenia.R

// ───────────── Compartir un hilo (menú de compartir del teléfono) ─────────────
internal fun sharePost(context: Context, post: CommunityPost) {
    val ctx = localizedContext(context)
    val tagText = categoryRes(post.tag)?.let { ctx.getString(it) } ?: post.tag
    val text = buildString {
        append(post.title).append("\n\n")
        append(post.body).append("\n\n")
        append(ctx.getString(R.string.cm_share_footer, post.author, tagText))
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, post.title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, ctx.getString(R.string.cm_share_thread)))
}

// ───────────── Avatar con la inicial (y punto verde si está en línea) ─────────────
private val avatarColors = listOf(
    EiseniaSoftRedBorder, EiseniaGreenLight, EiseniaSoftAmber, EiseniaSoftBlue, EiseniaSoftPurple
)

@Composable
internal fun AuthorAvatar(
    author: String,
    online: Boolean,
    size: Dp = 44.dp,
    fontSize: TextUnit = 18.sp
) {
    Box {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(avatarColors[(author.hashCode() and Int.MAX_VALUE) % avatarColors.size]),
            contentAlignment = Alignment.Center
        ) {
            Text(
                author.take(1).uppercase(),
                fontSize = fontSize, fontWeight = FontWeight.Bold, color = EiseniaBrown
            )
        }
        if (online) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(EiseniaSurface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3DBE5C))
            )
        }
    }
}

// ───────────── Pantalla del hilo ─────────────
@Composable
fun ThreadScreen(
    postId: String,
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    val post = CommunityStore.post(postId)
    if (post == null) {
        Scaffold(
            containerColor = EiseniaBg,
            topBar = { EiseniaTopBar(stringResource(R.string.cm_thread_title), onBack) },
            bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
        ) { padding ->
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text(stringResource(R.string.cm_unavailable), color = EiseniaGray) }
        }
    } else {
        ThreadContent(post, onBack, onDashboard)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ThreadContent(
    post: CommunityPost,
    onBack: () -> Unit,
    onDashboard: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val replies = CommunityStore.repliesOf(post.id)
    val liked = CommunityStore.likedIds.contains(post.id)
    var draft by rememberSaveable { mutableStateOf("") }
    val imeVisible = WindowInsets.isImeVisible

    // Al enviar una respuesta, baja hasta ella
    val scroll = rememberScrollState()
    var lastCount by remember { mutableIntStateOf(replies.size) }
    LaunchedEffect(replies.size) {
        if (replies.size > lastCount) {
            withFrameNanos { }
            scroll.animateScrollTo(scroll.maxValue)
        }
        lastCount = replies.size
    }

    val screenTitle = when (post.section) {
        CommunitySection.CHAT -> stringResource(R.string.cm_thread_title)
        CommunitySection.SABER -> stringResource(R.string.cm_post_title)
        CommunitySection.TRUEQUE -> stringResource(R.string.cm_sec_swap)
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(screenTitle, fontSize = 16.sp, color = EiseniaBrown) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = { sharePost(context, post) }) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.rd_share), tint = EiseniaGreen)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.imePadding()) {
                ReplyBar(
                    value = draft,
                    onChange = { draft = it },
                    onSend = {
                        CommunityStore.addReply(post.id, draft)
                        draft = ""
                        focusManager.clearFocus()
                    }
                )
                // Con el teclado abierto se oculta la barra de navegación para no estorbar
                if (!imeVisible) EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // ───────── El hilo completo ─────────
            val shape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(EiseniaSurface)
                    .border(1.dp, EiseniaLine, shape)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AuthorAvatar(post.author, post.online)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayAuthor(post.author), fontSize = 14.sp, color = EiseniaBrown)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Schedule, null, tint = EiseniaGray, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(displayWhen(post.whenLabel), fontSize = 11.sp, color = EiseniaGray)
                        }
                    }
                    Text(
                        categoryLabel(post.tag), fontSize = 10.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EiseniaGreenLight)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(post.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown, lineHeight = 28.sp)
                Spacer(Modifier.height(8.dp))
                // Texto completo (sin recortes)
                Text(post.body, fontSize = 15.sp, color = EiseniaBrown, lineHeight = 22.sp)

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = EiseniaField)
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (liked) CommunityStore.likedIds.remove(post.id)
                                else CommunityStore.likedIds.add(post.id)
                            }
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(R.string.cm_like),
                            tint = if (liked) Color(0xFFD9534F) else EiseniaGray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${post.likes + if (liked) 1 else 0}", fontSize = 13.sp, color = EiseniaGray)
                    }
                    Spacer(Modifier.width(18.dp))
                    Icon(Icons.Filled.ChatBubbleOutline, null, tint = EiseniaGray, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${replies.size}", fontSize = 13.sp, color = EiseniaGray)
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.dp, EiseniaLine, CircleShape)
                            .clickable { sharePost(context, post) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Share, null, tint = EiseniaGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.rd_share), fontSize = 12.sp, color = EiseniaGreen, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // ───────── Respuestas ─────────
            Spacer(Modifier.height(22.dp))
            Text(
                stringResource(R.string.cm_replies, replies.size),
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown
            )
            Spacer(Modifier.height(12.dp))

            if (replies.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.ChatBubbleOutline, null, tint = EiseniaGray, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.cm_no_replies),
                        fontSize = 13.sp, color = EiseniaGray
                    )
                }
            } else {
                replies.forEach { reply ->
                    ReplyCard(reply)
                    Spacer(Modifier.height(12.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ReplyCard(reply: CommunityReply) {
    val mine = reply.author == "tú"
    val liked = CommunityStore.likedReplyIds.contains(reply.id)
    val bubble = RoundedCornerShape(16.dp)

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        AuthorAvatar(reply.author, online = false, size = 36.dp, fontSize = 15.sp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(bubble)
                    .background(if (mine) EiseniaGreenLight else EiseniaSurface)
                    .border(1.dp, if (mine) EiseniaSoftGreenBorder else EiseniaLine, bubble)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (mine) stringResource(R.string.cm_you_cap) else reply.author,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown,
                        modifier = Modifier.weight(1f)
                    )
                    Text(displayWhen(reply.whenLabel), fontSize = 11.sp, color = EiseniaGray)
                }
                Spacer(Modifier.height(4.dp))
                Text(reply.text, fontSize = 14.sp, color = EiseniaBrown, lineHeight = 20.sp)
            }
            Row(
                modifier = Modifier
                    .padding(top = 4.dp, start = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (liked) CommunityStore.likedReplyIds.remove(reply.id)
                        else CommunityStore.likedReplyIds.add(reply.id)
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.cm_like),
                    tint = if (liked) Color(0xFFD9534F) else EiseniaGray,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("${reply.likes + if (liked) 1 else 0}", fontSize = 11.sp, color = EiseniaGray)
            }
        }
    }
}

@Composable
private fun ReplyBar(value: String, onChange: (String) -> Unit, onSend: () -> Unit) {
    val enabled = value.isNotBlank()
    Surface(color = Color.White, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text(stringResource(R.string.cm_reply_hint), color = EiseniaGray, fontSize = 14.sp) },
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EiseniaField,
                    unfocusedContainerColor = EiseniaField,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = onSend,
                enabled = enabled,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (enabled) EiseniaGreen else EiseniaField)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.cm_send_reply),
                    tint = if (enabled) Color.White else EiseniaGray
                )
            }
        }
    }
}