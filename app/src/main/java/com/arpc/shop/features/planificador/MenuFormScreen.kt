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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MenuFormScreen(
    viewModel: MenuFormViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale("es", "ES")) }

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
                title = { Text("Crear Menú") },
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

            // Start Date Display & Quick modifiers or inputs
            OutlinedTextField(
                value = dateFormatter.format(Date(state.startDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha de Inicio (dd/MM/yyyy)") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("Timestamp actual: ${state.startDate}") }
            )

            // End Date Display
            OutlinedTextField(
                value = dateFormatter.format(Date(state.endDate)),
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha de Fin (dd/MM/yyyy)") },
                modifier = Modifier.fillMaxWidth(),
                supportingText = { Text("Por defecto 7 días de duración") }
            )

            // Buttons to adjust dates easily for testing/usage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val current = state.startDate
                        viewModel.updateStartDate(current)
                        viewModel.updateEndDate(current + 6L * 24 * 60 * 60 * 1000)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reiniciar 7 días")
                }
                Button(
                    onClick = {
                        val nextWeek = state.startDate + 7L * 24 * 60 * 60 * 1000
                        viewModel.updateStartDate(nextWeek)
                        viewModel.updateEndDate(nextWeek + 6L * 24 * 60 * 60 * 1000)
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
                onClick = { viewModel.saveMenu(onSaved) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Menú")
            }
        }
    }
}
