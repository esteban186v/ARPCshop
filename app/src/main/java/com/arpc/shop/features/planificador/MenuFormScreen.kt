package com.arpc.shop.features.planificador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arpc.shop.features.planificador.template.CalendarDayPicker
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MenuFormScreen(
    templateId: Long? = null,
    viewModel: MenuFormViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var initialized by androidx.compose.runtime.saveable.rememberSaveable(templateId) { mutableStateOf(false) }

    LaunchedEffect(templateId) {
        if (!initialized || viewModel.uiState.value.templateId != templateId) {
            viewModel.openForm(templateId)
            initialized = true
        }
    }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun pickDate(value: Long, update: (Long) -> Unit) {
        val date = java.util.Calendar.getInstance().apply { timeInMillis = value }
        android.app.DatePickerDialog(
            context,
            { _, year, month, day ->
                date.clear()
                date.set(year, month, day)
                update(date.timeInMillis)
            },
            date.get(java.util.Calendar.YEAR),
            date.get(java.util.Calendar.MONTH),
            date.get(java.util.Calendar.DAY_OF_MONTH)
        ).show()
    }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-ES")) }

    val daysOfWeek = listOf(
        1 to "Lunes",
        2 to "Martes",
        3 to "Miércoles",
        4 to "Jueves",
        5 to "Viernes",
        6 to "Sábado",
        7 to "Domingo"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.templateId != null) "Crear desde Plantilla" else "Crear Menú") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.source?.let { Text("Creando desde plantilla: $it", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }

            // Summary calculation: N días · plantilla de M días · se repite K veces
            if (state.templateId != null && state.templateDayCount > 0) {
                val datesCount = if (state.selectedDates.isNotEmpty()) state.selectedDates.size else 7
                val repeatCount = (datesCount + state.templateDayCount - 1) / state.templateDayCount
                val summaryText = "$datesCount días · plantilla de ${state.templateDayCount} días · se repite $repeatCount veces"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (state.legacyOrder) {
                Text("Plantilla antigua sin fechas. Se usará el orden de registro. Revisa las semanas después de copiar.")
            }
            if (state.incomplete) {
                Text("Hay comidas sin receta. Si se eliminó una receta, podrás reemplazarla en el nuevo menú.")
            }

            // Warnings Banner
            if (state.warnings.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        state.warnings.forEach { warning ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }
                }
            }

            if (state.errors.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    state.errors.forEach { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.name,
                onValueChange = { viewModel.updateName(it) },
                label = { Text("Nombre del Menú") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Calendar Day Picker
            Text(
                text = "Seleccionar días en el calendario",
                style = MaterialTheme.typography.titleMedium
            )

            CalendarDayPicker(
                selectedDates = state.selectedDates,
                onDateToggle = { viewModel.toggleDate(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Start & End Date Fallback Displays
            OutlinedButton(
                onClick = { pickDate(state.startDate, viewModel::updateStartDate) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Inicio · ${dateFormatter.format(Date(state.startDate))}") }

            OutlinedButton(
                onClick = { pickDate(state.endDate, viewModel::updateEndDate) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Fin · ${dateFormatter.format(Date(state.endDate))}") }

            // Buttons to adjust dates easily for testing/usage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = {
                        val current = calendarDay(System.currentTimeMillis())
                        viewModel.updateStartDate(current)
                        viewModel.updateEndDate(calendarDay(current, 6))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Desde hoy")
                }
                Button(
                    onClick = {
                        val nextWeek = calendarDay(state.startDate, 7)
                        viewModel.updateStartDate(nextWeek)
                        viewModel.updateEndDate(calendarDay(nextWeek, 6))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Semana Siguiente")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Días de la semana incluidos",
                style = MaterialTheme.typography.titleMedium
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                daysOfWeek.forEach { (dayNum, dayName) ->
                    val selected = state.selectedDays.contains(dayNum)
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.toggleDay(dayNum) },
                        label = { Text(dayName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                enabled = !state.saving && (templateId == null || state.source != null),
                onClick = { viewModel.saveMenu { scope.launch { onSaved() } } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.templateId != null) "Aplicar Plantilla" else "Guardar Menú")
            }
        }
    }
}
