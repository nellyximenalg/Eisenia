package com.example.eisenia.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eisenia.R
import com.example.eisenia.ui.components.EiseniaBottomBar
import com.example.eisenia.ui.components.EiseniaTextField
import com.example.eisenia.ui.components.EiseniaTopBar
import com.example.eisenia.ui.components.PrimaryButton
import com.example.eisenia.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    method: CompostMethod,
    onBack: () -> Unit,
    onDashboard: () -> Unit,
    onFinish: (name: String, startMillis: Long, location: String) -> Unit,
    onDiscard: () -> Unit
) {
    var name by remember { mutableStateOf("Mi Composta") }
    var date by remember { mutableStateOf(LocalDate.now().toString()) }
    var location by remember { mutableStateOf("Balcón Principal") }
    var expanded by remember { mutableStateOf(true) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())

    Scaffold(
        containerColor = EiseniaBg,
        topBar = { EiseniaTopBar("Configuración de Composta", onBack) },
        bottomBar = { EiseniaBottomBar(selectedIndex = 0, onDashboard = onDashboard) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Image(
                painter = painterResource(R.drawable.config_composta),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .border(3.dp, EiseniaSoftGreenBorder, CircleShape)
            )
            Spacer(Modifier.height(12.dp))
            Text("Detalles del Proceso", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EiseniaGreenDark)
            Text(
                "Personaliza tu espacio de compostaje para un mejor seguimiento.",
                fontSize = 13.sp, color = EiseniaGray, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))

            EiseniaTextField("Nombre de composta", name, { name = it }, "Mi Composta", Icons.Filled.Eco)
            Spacer(Modifier.height(12.dp))
            EiseniaTextField(
                "Fecha de inicio", date, {}, "AAAA-MM-DD", Icons.Filled.CalendarMonth,
                onClick = { showDatePicker = true }
            )
            Spacer(Modifier.height(12.dp))
            EiseniaTextField("Ubicación", location, { location = it }, "Balcón Principal", Icons.Filled.LocationOn)
            Spacer(Modifier.height(16.dp))

            // Método seleccionado (viene de la pantalla anterior)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaField)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, null, tint = EiseniaGreen)
                    Spacer(Modifier.width(10.dp))
                    Text("Método Seleccionado", fontWeight = FontWeight.Medium, color = EiseniaBrown, modifier = Modifier.weight(1f))
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        null, tint = EiseniaGray
                    )
                }
                if (expanded) {
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(EiseniaSurface)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(method.title, fontWeight = FontWeight.Bold, color = EiseniaBrown)
                            Text(
                                "Activo", fontSize = 11.sp, color = EiseniaGreen,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .border(1.dp, EiseniaGreen, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(method.detail, fontSize = 13.sp, color = EiseniaGray)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(EiseniaLine)
                    .padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(EiseniaLine),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Filled.CheckCircle, null, tint = EiseniaGreen, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Consejo de ubicación", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EiseniaBrown)
                    Text(
                        "Mantén tu composta en un lugar sombreado y con ventilación para evitar olores y mantener la humedad óptima.",
                        fontSize = 12.sp, color = EiseniaGray
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            PrimaryButton("CREAR COMPOSTA", onClick = {
                val startMillis = runCatching {
                    LocalDate.parse(date).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                }.getOrDefault(System.currentTimeMillis())
                onFinish(name.trim().ifBlank { "Mi Composta" }, startMillis, location.trim())
            })
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.clickable { onDiscard() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Delete, null, tint = EiseniaBrown, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Eliminar Borrador", color = EiseniaBrown, fontSize = 14.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    // Calendario
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                            .toString()   // formato AAAA-MM-DD
                    }
                    showDatePicker = false
                }) { Text("Aceptar", color = EiseniaGreen) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = EiseniaGray)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = EiseniaGreen,
                    todayDateBorderColor = EiseniaGreen,
                    todayContentColor = EiseniaGreen
                )
            )
        }
    }
}