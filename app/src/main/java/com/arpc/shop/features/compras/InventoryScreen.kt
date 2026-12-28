package com.arpc.shop.features.compras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.ui.formatQuantity

data class StockItem(
    val id: String,
    val ingredientName: String,
    val currentStock: Double,
    val unit: String,
    val minThreshold: Double = 1.0,
    val monthlyNeeded: Double = 0.0,
    val ingredientId: Long? = null,
    val history: List<StockAdjustment> = emptyList()
)

data class StockAdjustment(
    val id: String,
    val amount: Double,
    val origin: String,
    val date: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onBackClick: () -> Unit = {},
    onOpenUrlsDialog: (ingredientId: Long, name: String) -> Unit = { _, _ -> }
) {
    var stockItems by remember {
        mutableStateOf(
            listOf(
                StockItem("1", "Arroz", 2.5, "kg", 1.0, 3.5, 10L, listOf(StockAdjustment("a1", 2.5, "Stock inicial", "20/12/2026"))),
                StockItem("2", "Leche", 0.5, "l", 2.0, 4.0, 11L, listOf(StockAdjustment("a2", 3.0, "Stock inicial", "20/12/2026"), StockAdjustment("a3", -2.5, "Consumo", "20/12/2026"))),
                StockItem("3", "Aceite", 1.0, "l", 0.5, 2.0, 12L, listOf(StockAdjustment("a4", 1.0, "Stock inicial", "20/12/2026")))
            )
        )
    }

    var selectedItemForAdjust by remember { mutableStateOf<StockItem?>(null) }
    var selectedItemForMinEdit by remember { mutableStateOf<StockItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Control de Stock e Inventario") },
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
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Registrar stock")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = "Stock del Mes en Curso",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (stockItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros de stock.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(stockItems, key = { it.id }) { item ->
                        val isLowStock = item.currentStock <= item.minThreshold

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isLowStock) {
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.ingredientName,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Stock restante: " + formatQuantity(item.currentStock, item.unit),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Mínimo deseado: " + formatQuantity(item.minThreshold, item.unit),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isLowStock) {
                                            Text(
                                                text = "⚠️ Stock bajo (mínimo: " + formatQuantity(item.minThreshold, item.unit) + ")",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(onClick = { selectedItemForAdjust = item }) {
                                            Text("Ajustar Stock")
                                        }
                                        OutlinedButton(onClick = { selectedItemForMinEdit = item }) {
                                            Text("Editar Mínimo")
                                        }
                                        if (item.ingredientId != null) {
                                            OutlinedButton(onClick = { onOpenUrlsDialog(item.ingredientId, item.ingredientName) }) {
                                                Text("URLs Tienda")
                                            }
                                        }
                                    }
                                }

                                if (item.history.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Último ajuste: ${item.history.last().origin} (" + formatQuantity(item.history.last().amount, item.unit) + " el ${item.history.last().date})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedItemForMinEdit?.let { item ->
        var minInput by remember { mutableStateOf(item.minThreshold.toString()) }

        AlertDialog(
            onDismissRequest = { selectedItemForMinEdit = null },
            title = { Text("Editar Mínimo: ${item.ingredientName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Stock mínimo deseado (${item.unit}):",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = minInput,
                        onValueChange = { minInput = it },
                        label = { Text("Umbral Mínimo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = { minInput = item.monthlyNeeded.toString() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Usar necesidad del mes como mínimo (" + formatQuantity(item.monthlyNeeded, item.unit) + ")")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newMin = minInput.toDoubleOrNull() ?: item.minThreshold
                        if (newMin >= 0.0) {
                            stockItems = stockItems.map { st ->
                                if (st.id == item.id) {
                                    val adj = StockAdjustment("adj_${System.currentTimeMillis()}", 0.0, "AJUSTE", "20/12/2026")
                                    st.copy(minThreshold = newMin, history = st.history + adj)
                                } else st
                            }
                        }
                        selectedItemForMinEdit = null
                    }
                ) {
                    Text("Guardar Mínimo")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForMinEdit = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    selectedItemForAdjust?.let { item ->
        var adjustAmount by remember { mutableStateOf("") }
        var adjustOrigin by remember { mutableStateOf("Ajuste manual") }

        AlertDialog(
            onDismissRequest = { selectedItemForAdjust = null },
            title = { Text("Ajustar stock: ${item.ingredientName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = adjustAmount,
                        onValueChange = { adjustAmount = it },
                        label = { Text("Cantidad (+ o -)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = adjustOrigin,
                        onValueChange = { adjustOrigin = it },
                        label = { Text("Origen / Motivo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amountVal = adjustAmount.toDoubleOrNull() ?: 0.0
                        if (amountVal != 0.0) {
                            stockItems = stockItems.map { st ->
                                if (st.id == item.id) {
                                    val newStock = (st.currentStock + amountVal).coerceAtLeast(0.0)
                                    val newAdj = StockAdjustment("adj_${System.currentTimeMillis()}", amountVal, adjustOrigin, "20/12/2026")
                                    st.copy(currentStock = newStock, history = st.history + newAdj)
                                } else st
                            }
                        }
                        selectedItemForAdjust = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedItemForAdjust = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var initialStock by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("kg") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Registrar Stock Inicial") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Ingrediente") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = initialStock,
                        onValueChange = { initialStock = it },
                        label = { Text("Cantidad Inicial") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unidad (ej: kg, l, g)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = initialStock.toDoubleOrNull() ?: 0.0
                        if (name.isNotBlank() && qty > 0) {
                            val newItem = StockItem(
                                id = "stock_${System.currentTimeMillis()}",
                                ingredientName = name.trim(),
                                currentStock = qty,
                                unit = unit.trim(),
                                history = listOf(StockAdjustment("adj_${System.currentTimeMillis()}", qty, "Stock inicial", "20/12/2026"))
                            )
                            stockItems = stockItems + newItem
                        }
                        showAddDialog = false
                    }
                ) {
                    Text("Registrar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
