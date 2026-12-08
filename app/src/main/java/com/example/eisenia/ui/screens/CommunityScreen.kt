package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.OutlineButton
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import androidx.compose.ui.res.stringResource

@Composable
fun CommunityScreen(
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onOpenPost: (String) -> Unit
) {
    val posts = CommunityStore.posts
    var section by rememberSaveable { mutableStateOf(CommunitySection.CHAT) }
    var query by rememberSaveable { mutableStateOf("") }
    var tagFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var showNewPost by remember { mutableStateOf(false) }

    val inSection = posts.filter { it.section == section }
    val visible = inSection.filter { p ->
        (tagFilter == null || p.tag == tagFilter) &&
                (query.isBlank() ||
                        p.title.contains(query, ignoreCase = true) ||
                        p.body.contains(query, ignoreCase = true) ||
                        p.author.contains(query, ignoreCase = true))
    }

    Scaffold(
        containerColor = EiseniaBg,
        // Misma barra que el resto de las pantallas (sin logo)
        topBar = { EiseniaTopBar(stringResource(R.string.ds_community), onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) },
        floatingActionButton = {
            // Distinto al "+" redondo verde del Dashboard: botón extendido, café y con lápiz
            ExtendedFloatingActionButton(
                onClick = { showNewPost = true },
                icon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                text = { Text(stringResource(R.string.cm_new_thread), fontWeight = FontWeight.Bold) },
                containerColor = Color(0xFF4A2C20),
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            CommunityHero()
            Spacer(Modifier.height(16.dp))

            // ───────── Buscador + filtro ─────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.cm_search), color = EiseniaGray, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = EiseniaGray) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = EiseniaField,
                        unfocusedContainerColor = EiseniaField,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(Modifier.width(10.dp))
                FilterButton(
                    tags = section.categories,      // siempre todas las categorías de la pestaña
                    selected = tagFilter,
                    onSelect = { tagFilter = it }
                )
            }

            Spacer(Modifier.height(14.dp))
            SectionTabs(selected = section, onSelect = { section = it; tagFilter = null })
            Spacer(Modifier.height(20.dp))

            // ───────── Lista ─────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when (section) {
                        CommunitySection.CHAT -> stringResource(R.string.cm_popular)
                        CommunitySection.SABER -> stringResource(R.string.cm_to_learn)
                        CommunitySection.TRUEQUE -> stringResource(R.string.cm_active_swaps)
                    },
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown
                )
                if (tagFilter != null || query.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { tagFilter = null; query = "" }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.cm_see_all), fontSize = 13.sp, color = EiseniaGreen)
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                            tint = EiseniaGreen, modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            if (visible.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.SearchOff, null, tint = EiseniaGray, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.cm_no_results), fontSize = 14.sp, color = EiseniaGray)
                }
            } else {
                visible.forEach { post ->
                    PostCard(post, onOpen = { onOpenPost(post.id) })
                    Spacer(Modifier.height(14.dp))
                }
            }

            Spacer(Modifier.height(6.dp))
            NewcomerBanner()
            // Espacio para que el botón flotante no tape el último contenido
            Spacer(Modifier.height(96.dp))
        }
    }

    if (showNewPost) {
        NewPostSheet(
            section = section,
            onDismiss = { showNewPost = false },
            onPublish = { category, title, body ->
                posts.add(
                    0,
                    CommunityPost(
                        id = "p${System.currentTimeMillis()}",
                        section = section,
                        author = "tú",
                        whenLabel = "ahora",
                        tag = category,
                        title = title,
                        body = body,
                        likes = 0,
                        online = true
                    )
                )
                tagFilter = null
                query = ""
                showNewPost = false
            }
        )
    }
}

// ─────────────── Banner superior ───────────────
@Composable
private fun CommunityHero() {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(shape)
    ) {
        Image(
            painter = painterResource(R.drawable.comunidad_banner),
            contentDescription = stringResource(R.string.cm_banner_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        // Degradado oscuro abajo para que el texto se lea sobre la ilustración
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC1B3A1F)),
                        startY = 120f
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.cm_banner_title), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(R.string.cm_banner_text),
                fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f), lineHeight = 16.sp
            )
        }
    }
}

// ─────────────── Filtro por categoría ───────────────
@Composable
private fun FilterButton(tags: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val active = selected != null
    Box {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (active) EiseniaGreen else EiseniaField)
                .clickable { open = true },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.FilterList, contentDescription = stringResource(R.string.cm_filter),
                tint = if (active) Color.White else EiseniaGreen
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.cm_all)) },
                onClick = { onSelect(null); open = false }
            )
            tags.forEach { tag ->
                DropdownMenuItem(
                    text = { Text(categoryLabel(tag)) },
                    onClick = { onSelect(tag); open = false }
                )
            }
        }
    }
}

// ─────────────── Pestañas Chat / Saber / Trueque ───────────────
@Composable
private fun SectionTabs(selected: CommunitySection, onSelect: (CommunitySection) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(EiseniaField)
            .padding(4.dp)
    ) {
        CommunitySection.entries.forEach { sec ->
            val sel = sec == selected
            val icon = when (sec) {
                CommunitySection.CHAT -> Icons.Filled.ChatBubbleOutline
                CommunitySection.SABER -> Icons.Filled.MenuBook
                CommunitySection.TRUEQUE -> Icons.Filled.SwapHoriz
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (sel) EiseniaGreen else Color.Transparent)
                    .clickable { onSelect(sec) }
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = if (sel) Color.White else EiseniaGray, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(sec.labelRes), fontSize = 13.sp,
                    color = if (sel) Color.White else EiseniaGray,
                    fontWeight = if (sel) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

// ─────────────── Tarjeta de hilo ───────────────
@Composable
private fun PostCard(post: CommunityPost, onOpen: () -> Unit) {
    val context = LocalContext.current
    val liked = CommunityStore.likedIds.contains(post.id)
    val replyCount = CommunityStore.replyCount(post.id)
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EiseniaSurface)
            .border(1.dp, EiseniaLine, shape)
            .clickable { onOpen() }            // abre el hilo completo
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AuthorAvatar(post.author, post.online)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(displayAuthor(post.author), fontSize = 14.sp, color = EiseniaBrown, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

        Spacer(Modifier.height(12.dp))
        Text(post.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown, lineHeight = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            post.body, fontSize = 13.sp, color = EiseniaGray, lineHeight = 18.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = EiseniaField)
        Spacer(Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Me gusta (se puede marcar y desmarcar)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (liked) CommunityStore.likedIds.remove(post.id)
                        else CommunityStore.likedIds.add(post.id)
                    }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (liked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.cm_like),
                    tint = if (liked) Color(0xFFD9534F) else EiseniaGray,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("${post.likes + if (liked) 1 else 0}", fontSize = 12.sp, color = EiseniaGray)
            }
            Spacer(Modifier.width(14.dp))
            // Respuestas: abre el hilo
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpen() }
                    .padding(vertical = 2.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.ChatBubbleOutline, contentDescription = stringResource(R.string.cm_view_replies), tint = EiseniaGray, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("$replyCount", fontSize = 12.sp, color = EiseniaGray)
            }
            Spacer(Modifier.weight(1f))
            // Compartir
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { sharePost(context, post) }
                    .padding(6.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.rd_share), tint = EiseniaGray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ─────────────── "¿Eres nuevo?" ───────────────
@Composable
private fun NewcomerBanner() {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EiseniaSoftRed)
            .border(1.dp, EiseniaSoftRedBorder, shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(EiseniaSoftRedBorder),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.Groups, null, tint = EiseniaDangerText) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(stringResource(R.string.cm_new_here), fontSize = 11.sp, color = EiseniaDangerText, letterSpacing = 1.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                stringResource(R.string.cm_welcome_group),
                fontSize = 13.sp, color = EiseniaBrown, lineHeight = 18.sp
            )
        }
    }
}

// ─────────────── Hoja: nuevo hilo (con categoría) ───────────────
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewPostSheet(
    section: CommunitySection,
    onDismiss: () -> Unit,
    onPublish: (category: String, title: String, body: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val canPublish = category != null && title.isNotBlank() && body.isNotBlank()

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = EiseniaField,
        unfocusedContainerColor = EiseniaField,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EiseniaSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(stringResource(R.string.cm_new_thread), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
            Text(stringResource(R.string.cm_in_section, stringResource(section.labelRes)), fontSize = 13.sp, color = EiseniaGray)

            Spacer(Modifier.height(18.dp))
            Text(stringResource(R.string.cm_category_label), fontSize = 11.sp, color = EiseniaBrown, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                section.categories.forEach { cat ->
                    CategoryChip(categoryLabel(cat), selected = cat == category) { category = cat }
                }
            }
            if (category == null) {
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.cm_pick_category), fontSize = 11.sp, color = EiseniaSalmon)
            }

            Spacer(Modifier.height(16.dp))
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(stringResource(R.string.cm_hint_title), color = EiseniaGray) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            TextField(
                value = body,
                onValueChange = { body = it },
                placeholder = { Text(stringResource(R.string.cm_hint_body), color = EiseniaGray) },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlineButton(stringResource(R.string.lg_cancel), onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryButton(
                    stringResource(R.string.cm_publish),
                    onClick = { category?.let { onPublish(it, title.trim(), body.trim()) } },
                    enabled = canPublish,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) EiseniaGreen else EiseniaField)
            .border(1.dp, if (selected) EiseniaGreen else EiseniaLine, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else EiseniaBrown
        )
    }
}