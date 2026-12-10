package com.example.eisenia.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.*
import com.example.eisenia.ui.theme.*
import java.util.UUID
import kotlin.math.roundToInt

// ═════════════════════════ BITÁCORA (pantalla principal) ═════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogScreen(
    onDashboard: () -> Unit,
    onNewNote: () -> Unit,
    onEditNote: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }       // NoteType.name o null = todas
    var compostaFilter by rememberSaveable { mutableStateOf<String?>(null) }   // id de composta o null = todas
    var noteToDelete by remember { mutableStateOf<LogNote?>(null) }
    var needCompost by remember { mutableStateOf(false) }

    val all = LogStore.sorted
    val filtered = all.filter { n ->
        (typeFilter == null || n.type.name == typeFilter) &&
                (compostaFilter == null || n.compostaId == compostaFilter) &&
                (query.isBlank() || n.title.contains(query, ignoreCase = true) || n.text.contains(query, ignoreCase = true))
    }

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.lg_title), fontSize = 16.sp, color = EiseniaBrown) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = EiseniaBg)
            )
        },
        bottomBar = { EiseniaBottomBar(selectedIndex = 1, onDashboard = onDashboard) },
        floatingActionButton = {
            // Distinto al "+" redondo del Dashboard y al "Nuevo hilo" de Comunidad:
            // botón extendido con ícono de nota
            ExtendedFloatingActionButton(
                onClick = { if (CompostStore.all.isEmpty()) needCompost = true else onNewNote() },
                icon = { Icon(Icons.Filled.NoteAdd, contentDescription = null) },
                text = { Text(stringResource(R.string.lg_new_note), fontWeight = FontWeight.Bold) },
                containerColor = EiseniaGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            LogSummaryCard()
            Spacer(Modifier.height(16.dp))

            // Búsqueda
            TextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.lg_search_hint), color = EiseniaGray, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = EiseniaGray) },
                trailingIcon = {
                    if (query.isNotEmpty()) Icon(
                        Icons.Filled.Clear, null, tint = EiseniaGray,
                        modifier = Modifier.clickable { query = "" }
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EiseniaField, unfocusedContainerColor = EiseniaField,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.height(12.dp))

            // Filtros por tipo
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LogChip(stringResource(R.string.lg_filter_all), null, typeFilter == null, EiseniaGreen) { typeFilter = null }
                NoteType.entries.forEach { t ->
                    LogChip(stringResource(t.labelRes), t.icon, typeFilter == t.name, t.accent) {
                        typeFilter = if (typeFilter == t.name) null else t.name
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Filtro por composta
            CompostaFilter(selectedId = compostaFilter, onSelect = { compostaFilter = it })

            // Recordatorio de volteo (según tus propias notas)
            LogTurnTip()

            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.lg_recent), fontSize = 18.sp,
                fontWeight = FontWeight.Bold, color = EiseniaBrown
            )
            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                LogEmptyState(hasNotes = all.isNotEmpty())
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filtered.forEach { note ->
                        LogNoteCard(note, onEdit = { onEditNote(note.id) }, onDelete = { noteToDelete = note })
                    }
                }
            }
            Spacer(Modifier.height(96.dp))   // espacio para que el botón no tape la última nota
        }
    }

    if (needCompost) {
        AlertDialog(
            onDismissRequest = { needCompost = false },
            containerColor = EiseniaSurface,
            text = { Text(stringResource(R.string.lg_need_composta), color = EiseniaBrown) },
            confirmButton = {
                TextButton(onClick = { needCompost = false }) {
                    Text(stringResource(R.string.sa_ok), color = EiseniaGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            containerColor = EiseniaSurface,
            title = { Text(stringResource(R.string.lg_delete_title), color = EiseniaBrown, fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.lg_delete_text), color = EiseniaGray) },
            confirmButton = {
                TextButton(onClick = { LogStore.delete(note.id); noteToDelete = null }) {
                    Text(stringResource(R.string.lg_delete), color = EiseniaDangerText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) {
                    Text(stringResource(R.string.lg_cancel), color = EiseniaGreen)
                }
            }
        )
    }
}

@Composable
private fun LogSummaryCard() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(EiseniaGreen, EiseniaGreenDark)))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.MenuBook, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.lg_summary_title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(2.dp))
        Text(stringResource(R.string.lg_summary_sub), fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            SummaryStat("${LogStore.notes.size}", stringResource(R.string.lg_stat_notes), Modifier.weight(1f))
            SummaryStat("${LogStore.thisWeekCount}", stringResource(R.string.lg_stat_week), Modifier.weight(1f))
            SummaryStat("${LogStore.compostasWithNotes}", stringResource(R.string.pf_stat_composts), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
private fun LogChip(label: String, icon: ImageVector?, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (selected) accent else EiseniaField)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (selected) Color.White else accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            label, fontSize = 13.sp, fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else EiseniaBrown
        )
    }
}

@Composable
private fun CompostaFilter(selectedId: String?, onSelect: (String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = if (selectedId == null) stringResource(R.string.lg_all_composts)
    else CompostStore.all.firstOrNull { it.id == selectedId }?.name ?: stringResource(R.string.lg_all_composts)

    Box {
        Row(
            Modifier
                .clip(CircleShape)
                .border(1.dp, EiseniaLine, CircleShape)
                .clickable { open = true }
                .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 13.sp, color = EiseniaBrown)
            Icon(Icons.Filled.ArrowDropDown, null, tint = EiseniaGray)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            ProvideAppLocale {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.lg_all_composts)) },
                    onClick = { onSelect(null); open = false }
                )
                CompostStore.all.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(c.name) },
                        onClick = { onSelect(c.id); open = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun LogTurnTip() {
    val days = LogStore.daysSinceLastTurn ?: return    // si nunca has anotado un volteo, no se muestra
    val due = days >= 7
    Spacer(Modifier.height(14.dp))
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (due) EiseniaSoftAmber else EiseniaGreenLight)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Autorenew, null,
            tint = if (due) EiseniaAmberText else EiseniaGreen, modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                stringResource(R.string.lg_tip_title), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = if (due) EiseniaAmberText else EiseniaGreen
            )
            Text(
                if (due) stringResource(R.string.lg_tip_turn_due, days) else stringResource(R.string.lg_tip_turn_ok, days),
                fontSize = 12.sp, color = EiseniaBrown
            )
        }
    }
}

@Composable
private fun LogEmptyState(hasNotes: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            if (hasNotes) Icons.Filled.SearchOff else Icons.Filled.EditNote, null,
            tint = EiseniaGray, modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(if (hasNotes) R.string.lg_no_results else R.string.lg_empty_title),
            fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(if (hasNotes) R.string.lg_no_results_text else R.string.lg_empty_text),
            fontSize = 13.sp, color = EiseniaGray, textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun LogNoteCard(note: LogNote, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(EiseniaSurface)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Tipo de nota
            Row(
                Modifier.clip(CircleShape).background(note.type.softBg).padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(note.type.icon, null, tint = note.type.accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(note.type.labelRes), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = note.type.accent)
            }
            Spacer(Modifier.weight(1f))
            Text(noteDateLabel(note.timestamp), fontSize = 11.sp, color = EiseniaGray)
        }
        Spacer(Modifier.height(10.dp))
        Text(note.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = EiseniaBrown)
        if (note.text.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(note.text, fontSize = 13.sp, color = EiseniaGray)
        }

        // Mediciones / cantidad (solo si la nota las tiene)
        if (note.temp != null || note.humidity != null || note.amountKg != null) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                note.temp?.let { MetricPill(Icons.Filled.Thermostat, "${"%.1f".format(it)} °C") }
                note.humidity?.let { MetricPill(Icons.Filled.WaterDrop, "$it %") }
                note.amountKg?.let { MetricPill(Icons.Filled.Recycling, "${"%.1f".format(it)} kg") }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Eco, null, tint = EiseniaGreen, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                findComposta(note.compostaId).name, fontSize = 12.sp, color = EiseniaGray,
                modifier = Modifier.weight(1f), maxLines = 1
            )
            IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Edit, stringResource(R.string.lg_edit_cd), tint = EiseniaGray, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.DeleteOutline, stringResource(R.string.lg_delete), tint = EiseniaGray, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun MetricPill(icon: ImageVector, text: String) {
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(EiseniaField).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = EiseniaGreen, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown)
    }
}

// ═════════════════════════ FORMULARIO: NUEVA / EDITAR NOTA ═════════════════════════

@Composable
fun NoteFormScreen(
    noteId: String?,          // null = nota nueva
    compostaId: String?,      // composta preseleccionada (por ejemplo desde Estado)
    presetType: String?,      // tipo preseleccionado (por ejemplo "APPLICATION")
    onBack: () -> Unit
) {
    val editing = remember(noteId) { LogStore.byId(noteId) }

    var type by remember {
        mutableStateOf(
            editing?.type
                ?: presetType?.let { runCatching { NoteType.valueOf(it) }.getOrNull() }
                ?: NoteType.OBSERVATION
        )
    }
    var composta by remember { mutableStateOf(editing?.compostaId ?: compostaId ?: CompostStore.all.firstOrNull()?.id ?: "") }
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var text by remember { mutableStateOf(editing?.text ?: "") }
    var temp by remember { mutableStateOf(editing?.temp?.toString() ?: "") }
    var humidity by remember { mutableStateOf(editing?.humidity?.toString() ?: "") }
    var amount by remember { mutableStateOf(editing?.amountKg?.toString() ?: "") }
    val dateStamp = remember { editing?.timestamp ?: System.currentTimeMillis() }

    val selectedComposta = findComposta(composta)
    val canSave = title.isNotBlank()

    Scaffold(
        containerColor = EiseniaBg,
        topBar = {
            EiseniaTopBar(
                stringResource(if (editing == null) R.string.lg_new_note else R.string.lg_edit_note),
                onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // ── Tipo de nota ──
            FormLabel(stringResource(R.string.lg_form_type))
            NoteType.entries.chunked(2).forEach { rowTypes ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowTypes.forEach { t ->
                        TypeOption(t, selected = t == type, modifier = Modifier.weight(1f)) { type = t }
                    }
                    if (rowTypes.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }

            // ── Composta ──
            Spacer(Modifier.height(6.dp))
            FormLabel(stringResource(R.string.lg_form_composta))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompostStore.all.forEach { c ->
                    LogChip(c.name, Icons.Filled.Eco, selected = c.id == composta, accent = EiseniaGreen) { composta = c.id }
                }
            }

            // ── Título y detalles ──
            Spacer(Modifier.height(20.dp))
            EiseniaTextField(
                stringResource(R.string.lg_form_title), title, { title = it },
                stringResource(R.string.lg_ph_title), Icons.Filled.EditNote
            )
            Spacer(Modifier.height(14.dp))
            FormLabel(stringResource(R.string.lg_form_text))
            TextField(
                value = text, onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text(stringResource(R.string.lg_ph_text), color = EiseniaGray) },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = EiseniaField, unfocusedContainerColor = EiseniaField,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                )
            )

            // ── Campos según el tipo ──
            if (type.usesMeasurements) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EiseniaTextField(
                        stringResource(R.string.lg_form_temp), temp, { temp = it },
                        "${"%.1f".format(selectedComposta.temp)}", Icons.Filled.Thermostat,
                        modifier = Modifier.weight(1f), keyboardType = KeyboardType.Decimal
                    )
                    EiseniaTextField(
                        stringResource(R.string.lg_form_humidity), humidity, { humidity = it },
                        "${selectedComposta.humidity}", Icons.Filled.WaterDrop,
                        modifier = Modifier.weight(1f), keyboardType = KeyboardType.Number
                    )
                }
            }
            if (type.usesAmount) {
                Spacer(Modifier.height(14.dp))
                EiseniaTextField(
                    stringResource(R.string.lg_form_amount), amount, { amount = it },
                    "0.5", Icons.Filled.Recycling, keyboardType = KeyboardType.Decimal
                )
            }

            // ── Fecha (se guarda sola) ──
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(EiseniaSurface).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CalendarToday, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.lg_form_date), fontSize = 11.sp, color = EiseniaGray)
                    Text(noteDateLabel(dateStamp), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = EiseniaBrown)
                }
            }

            // ── Guardar ──
            Spacer(Modifier.height(24.dp))
            PrimaryButton(
                stringResource(if (editing == null) R.string.lg_form_save else R.string.pf_save),
                onClick = {
                    val note = LogNote(
                        id = editing?.id ?: UUID.randomUUID().toString(),
                        compostaId = composta,
                        type = type,
                        title = title.trim(),
                        text = text.trim(),
                        timestamp = dateStamp,
                        temp = if (type.usesMeasurements) parseDecimal(temp) else null,
                        humidity = if (type.usesMeasurements) parseDecimal(humidity)?.roundToInt() else null,
                        amountKg = if (type.usesAmount) parseDecimal(amount) else null
                    )
                    if (editing != null) LogStore.update(note) else LogStore.add(note)
                    onBack()
                },
                enabled = canSave,
                leadingIcon = Icons.Filled.Check
            )
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(R.string.pf_cancel_back), color = EiseniaGreen, fontWeight = FontWeight.Medium, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally).clickable { onBack() }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun parseDecimal(s: String): Float? = s.trim().replace(',', '.').toFloatOrNull()

@Composable
private fun FormLabel(text: String) {
    Text(
        text.uppercase(), fontSize = 12.sp, color = EiseniaBrown,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun TypeOption(type: NoteType, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .clip(shape)
            .background(if (selected) type.softBg else EiseniaSurface)
            .border(if (selected) 2.dp else 1.dp, if (selected) type.accent else EiseniaLine, shape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(type.icon, null, tint = type.accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(type.labelRes), fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = EiseniaBrown
        )
    }
}
