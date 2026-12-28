package com.arpc.shop.features.compras

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.ui.formatLegacyQuantity
import com.arpc.shop.core.ui.formatMoney
import com.arpc.shop.core.ui.formatQuantity
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ShoppingQuantitySummary(
    required: Double?,
    stock: Double?,
    minimum: Double?,
    toBuy: Double?,
    unit: String?,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        QuantityPill("Requerido", formatQuantity(required, unit), emphasized = false)
        QuantityPill("En stock", formatQuantity(stock, unit), emphasized = false)
        QuantityPill("Mínimo", formatQuantity(minimum, unit), emphasized = false)
        QuantityPill("Comprar", formatQuantity(toBuy, unit), emphasized = true)
    }
}

@Composable
private fun QuantityPill(label: String, valueWithUnit: String, emphasized: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (emphasized) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (emphasized) MaterialTheme.colorScheme.onPrimaryContainer
                       else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(6.dp))
            Text(
                text = valueWithUnit,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingViewModel = koinViewModel(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    var showAddPriceDialog by remember { mutableStateOf(false) }
    var showAddStoreDialog by remember { mutableStateOf(false) }

    fun openUrl(url: String) {
        if (url.startsWith("http")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    val normalItems = remember(uiState.items) {
        uiState.items.filter { !it.id.contains("conflict") }
    }
    val conflictItems = remember(uiState.items) {
        uiState.items.filter { it.id.contains("conflict") }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Compras y Precios") },
                actions = { TextButton(onClick = { showAddStoreDialog = true }) { Text("Tiendas") } },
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
            FloatingActionButton(onClick = { showAddPriceDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Registrar precio")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Text(
                text = uiState.periodName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (uiState.items.isEmpty() && uiState.prices.isEmpty() && uiState.stores.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.padding(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Lista de Compras",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "No hay menús programados para el mes siguiente. Planifica un menú para generar tu lista de compras.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.stores.isNotEmpty()) {
                        item { Text("Tiendas configuradas", style = MaterialTheme.typography.titleLarge) }
                        items(uiState.stores, key = { it.id }) { store ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(store.name, style = MaterialTheme.typography.titleMedium)
                                    Text(store.region, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        store.url,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable { openUrl(store.url) }
                                    )
                                }
                            }
                        }
                    }

                    if (normalItems.isNotEmpty()) {
                        item {
                            Text(
                                text = "Ingredientes Requeridos",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        items(normalItems, key = { it.id }) { item ->
                            val isEnoughStock = item.toBuyQuantity <= 0.0

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isEnoughStock && !item.isPurchased) 0.6f else 1.0f),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isPurchased) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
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
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Checkbox(
                                                checked = item.isPurchased,
                                                onCheckedChange = { viewModel.togglePurchased(item.id) }
                                            )
                                            Text(
                                                text = item.ingredientName,
                                                style = MaterialTheme.typography.titleMedium,
                                                modifier = Modifier.padding(start = 8.dp)
                                            )
                                        }

                                        Text(
                                            text = if (item.isPurchased) "Comprado" else if (isEnoughStock) "Suficiente en stock" else "Pendiente",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (item.isPurchased) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    val reqValue = if (item.quantityValue > 0.0) item.quantityValue else item.quantity.toDoubleOrNull() ?: 0.0

                                    ShoppingQuantitySummary(
                                        required = reqValue,
                                        stock = item.stockAtGeneration,
                                        minimum = item.minAtGeneration,
                                        toBuy = item.toBuyQuantity,
                                        unit = item.unit
                                    )
                                }
                            }
                        }
                    }

                    if (conflictItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Revisar unidades (Sin conversión)",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Los siguientes ingredientes tienen unidades no convertibles a su unidad canónica o carecen de unidad canónica configurada:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        items(conflictItems, key = { it.id }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Column(modifier = Modifier.padding(start = 12.dp)) {
                                            Text(
                                                text = item.ingredientName,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "Cantidad original: " + formatLegacyQuantity(item.quantity, item.unit),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                            Text(
                                                text = "No se pudo convertir «${item.unit}» a la unidad del ingrediente",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.prices.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Precios Registrados por Tienda",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        items(uiState.prices, key = { it.id }) { price ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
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
                                                text = price.ingredientName,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "Tienda: ${price.storeName} · Fecha: ${dateFormatter.format(Date(price.observedAt))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = formatMoney(price.price),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (price.productUrl.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "🔗 Abrir enlace del producto",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { openUrl(price.productUrl) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPriceDialog) {
        var ingredientName by remember { mutableStateOf("") }
        var storeName by remember { mutableStateOf("Supermercado") }
        var priceInput by remember { mutableStateOf("") }
        var productUrl by remember { mutableStateOf("https://") }

        AlertDialog(
            onDismissRequest = { showAddPriceDialog = false },
            title = { Text("Registrar Precio de Ingrediente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ingredientName,
                        onValueChange = { ingredientName = it },
                        label = { Text("Ingrediente") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.items.filter { it.ingredientName.contains(ingredientName, ignoreCase = true) }
                        .take(4)
                        .forEach { item ->
                            TextButton(onClick = { ingredientName = item.ingredientName }) {
                                Text("Usar ${item.ingredientName}")
                            }
                        }
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Tienda / Supermercado") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    uiState.stores.take(4).forEach { store ->
                        TextButton(onClick = { storeName = store.name }) { Text(store.name) }
                    }
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Precio (€)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = productUrl,
                        onValueChange = { productUrl = it },
                        label = { Text("URL de producto (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = priceInput.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (ingredientName.isNotBlank() && p > 0) {
                            viewModel.addPriceObservation(
                                ingredientName = ingredientName,
                                storeName = storeName,
                                productUrl = if (productUrl.length > 8) productUrl else "",
                                price = p,
                                isManual = true
                            )
                        }
                        showAddPriceDialog = false
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPriceDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showAddStoreDialog) {
        var storeName by remember { mutableStateOf("") }
        var region by remember { mutableStateOf("") }
        var storeUrl by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showAddStoreDialog = false },
            title = { Text("Configurar tienda") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Nombre del supermercado") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text("Región o ciudad") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeUrl,
                        onValueChange = { storeUrl = it },
                        label = { Text("URL de la tienda") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = storeName.isNotBlank() && region.isNotBlank() &&
                        (storeUrl.startsWith("https://") || storeUrl.startsWith("http://")),
                    onClick = {
                        viewModel.addStore(storeName, region, storeUrl)
                        showAddStoreDialog = false
                    }
                ) { Text("Guardar tienda") }
            },
            dismissButton = {
                TextButton(onClick = { showAddStoreDialog = false }) { Text("Cancelar") }
            }
        )
    }
}
