package com.arpc.shop.features.compras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.database.Ingredient
import com.arpc.shop.core.ui.fmtQty
import com.arpc.shop.core.ui.fmtUnitPrice
import com.arpc.shop.core.units.Units
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    var showAddDialog by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<InventoryStockItemUi?>(null) }
    var minTarget by remember { mutableStateOf<InventoryStockItemUi?>(null) }
    var urlTarget by remember { mutableStateOf<InventoryStockItemUi?>(null) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Stock actual",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "El mínimo es opcional: 0 significa sin mínimo configurado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.refreshPrices() },
                    enabled = !uiState.isRefreshingPrices
                ) {
                    Text(if (uiState.isRefreshingPrices) "Actualizando…" else "Actualizar precios")
                }
            }

            uiState.message?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (uiState.items.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "No hay registros de stock.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Registra lo que tienes en casa. La lista de compras descontará este stock y solo avisará de stock bajo si fijas un mínimo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { showAddDialog = true }) {
                            Text("Registrar stock inicial")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.items, key = { it.id }) { item ->
                        InventoryStockCard(
                            item = item,
                            dateFormatter = dateFormatter,
                            onAdjust = { adjustTarget = item },
                            onEditMin = { minTarget = item },
                            onOpenUrls = { urlTarget = item }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddStockDialog(
            ingredients = uiState.ingredients,
            onDismiss = { showAddDialog = false },
            onConfirm = { ingredientId, name, quantity, unit ->
                viewModel.addStock(ingredientId, name, quantity, unit)
                showAddDialog = false
            }
        )
    }

    adjustTarget?.let { item ->
        AdjustStockDialog(
            item = item,
            onDismiss = { adjustTarget = null },
            onConfirm = { delta, origin ->
                viewModel.adjustStock(item.id, delta, origin)
                adjustTarget = null
            }
        )
    }

    minTarget?.let { item ->
        MinThresholdDialog(
            item = item,
            onDismiss = { minTarget = null },
            onConfirm = { value ->
                viewModel.setMinThreshold(item.id, value)
                minTarget = null
            }
        )
    }

    urlTarget?.let { item ->
        val ingredientId = item.ingredientId
        if (ingredientId != null) {
            IngredientUrlsDialog(
                ingredientId = ingredientId,
                ingredientName = item.ingredientName,
                canonicalUnit = item.canonicalUnit,
                existingUrls = uiState.storeUrls.filter { it.ingredientId == ingredientId },
                stores = uiState.stores,
                conversions = uiState.conversions,
                onDismiss = { urlTarget = null },
                onAddUrl = { storeId, url, qty, unit ->
                    viewModel.addIngredientUrl(ingredientId, storeId, url, qty, unit)
                },
                onDeleteUrl = { urlId -> viewModel.deleteIngredientUrl(urlId) }
            )
        }
    }
}

@Composable
private fun InventoryStockCard(
    item: InventoryStockItemUi,
    dateFormatter: SimpleDateFormat,
    onAdjust: () -> Unit,
    onEditMin: () -> Unit,
    onOpenUrls: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isLowStock) {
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
            Text(
                text = item.ingredientName,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Stock restante: " + fmtQty(item.currentStock, item.unit),
                style = MaterialTheme.typography.bodyLarge,
                color = if (item.isLowStock) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (item.minThreshold > 0.0) {
                    "Mínimo deseado: " + fmtQty(item.minThreshold, item.unit)
                } else {
                    "Sin mínimo configurado"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (item.isLowStock) {
                Text(
                    text = "⚠️ Stock bajo (mínimo: " + fmtQty(item.minThreshold, item.unit) + ")",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            if (item.monthlyNeeded != null) {
                Text(
                    text = "Necesidad del próximo mes: " +
                        fmtQty(item.monthlyNeeded, item.monthlyNeededUnit ?: item.unit),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.bestStoreName != null && item.bestUnitPrice != null) {
                Text(
                    text = "Mejor precio: " + fmtUnitPrice(item.bestUnitPrice, item.canonicalUnit) +
                        " en " + item.bestStoreName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAdjust) { Text("Ajustar") }
                OutlinedButton(onClick = onEditMin) { Text("Mínimo") }
                if (item.ingredientId != null) {
                    OutlinedButton(onClick = onOpenUrls) {
                        Text(if (item.urlCount > 0) "Precios (" + item.urlCount + ")" else "Precios")
                    }
                }
            }

            item.history.lastOrNull()?.let { movement ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Último movimiento: " + movement.origin + " (" +
                        fmtQty(movement.amount, item.unit) + ") · " +
                        dateFormatter.format(Date(movement.dateTimestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddStockDialog(
    ingredients: List<Ingredient>,
    onDismiss: () -> Unit,
    onConfirm: (ingredientId: Long?, name: String, quantity: Double, unit: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantityInput by remember { mutableStateOf("") }
    var unitInput by remember { mutableStateOf("g") }
    var unitExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val suggestions = remember(name) {
        if (name.isBlank()) emptyList()
        else ingredients.filter { it.name.contains(name.trim(), ignoreCase = true) }.take(4)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar Stock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Ingrediente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                suggestions.forEach { ingredient ->
                    TextButton(onClick = {
                        name = ingredient.name
                        unitInput = Units.baseUnitFor(ingredient.canonicalUnit) ?: "g"
                    }) {
                        Text("Usar " + ingredient.name)
                    }
                }
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { quantityInput = it; error = null },
                    label = { Text("Cantidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedUnitDropdown(
                    unitInput = unitInput,
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = it },
                    onUnitChange = { unitInput = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityInput.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                    if (name.isBlank()) {
                        error = "Indica el ingrediente"
                        return@Button
                    }
                    if (qty <= 0.0) {
                        error = "Indica una cantidad mayor que 0"
                        return@Button
                    }
                    if (unitInput.isBlank()) {
                        error = "Indica la unidad"
                        return@Button
                    }
                    val match = ingredients.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
                    onConfirm(match?.id, name.trim(), qty, unitInput.trim())
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExposedUnitDropdown(
    unitInput: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onUnitChange: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandedChange(!expanded) },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = unitInput,
            onValueChange = { onUnitChange(it) },
            label = { Text("Unidad (g, kg, ml, l, unidad)") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .fillMaxWidth(),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            Units.STANDARD_UNITS.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit) },
                    onClick = {
                        onUnitChange(unit)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun AdjustStockDialog(
    item: InventoryStockItemUi,
    onDismiss: () -> Unit,
    onConfirm: (delta: Double, origin: String) -> Unit
) {
    var amountInput by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("Ajuste manual") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustar stock: " + item.ingredientName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Stock actual: " + fmtQty(item.currentStock, item.unit) +
                        ". Usa números negativos para descontar.",
                    style = MaterialTheme.typography.bodySmall
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it; error = null },
                    label = { Text("Cantidad (+ o -)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Origen / Motivo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val delta = amountInput.trim().replace(',', '.').toDoubleOrNull()
                    if (delta == null || delta == 0.0) {
                        error = "Indica una cantidad distinta de 0"
                        return@Button
                    }
                    onConfirm(delta, origin)
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun MinThresholdDialog(
    item: InventoryStockItemUi,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var minInput by remember { mutableStateOf(if (item.minThreshold > 0.0) item.minThreshold.toString() else "") }
    var error by remember { mutableStateOf<String?>(null) }

    val need = item.monthlyNeeded
    val needInStockUnit = if (need != null) {
        Units.convert(need, item.monthlyNeededUnit ?: item.unit, item.unit) ?: need
    } else {
        null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mínimo de " + item.ingredientName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Stock mínimo deseado expresado en " + item.unit + ". Escribe 0 para quedarte sin mínimo configurado (no se generarán alertas).",
                    style = MaterialTheme.typography.bodySmall
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = minInput,
                    onValueChange = { minInput = it; error = null },
                    label = { Text("Mínimo (" + item.unit + ")") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (needInStockUnit != null) {
                    TextButton(
                        onClick = { minInput = needInStockUnit.toString() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Usar necesidad del mes: " + fmtQty(needInStockUnit, item.unit))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = if (minInput.isBlank()) 0.0 else minInput.trim().replace(',', '.').toDoubleOrNull()
                    if (value == null || value < 0.0) {
                        error = "Indica un número mayor o igual que 0"
                        return@Button
                    }
                    onConfirm(value)
                }
            ) {
                Text("Guardar mínimo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
