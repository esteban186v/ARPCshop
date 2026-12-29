package com.arpc.shop.features.compras

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.price.isAutomatable
import com.arpc.shop.core.ui.fmtMoney
import com.arpc.shop.core.ui.fmtQty
import com.arpc.shop.core.ui.fmtUnitPrice
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingViewModel = koinViewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToInventory: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    var showAddPriceDialog by remember { mutableStateOf(false) }
    var showAddStoreDialog by remember { mutableStateOf(false) }
    var urlsDialogTarget by remember { mutableStateOf<Pair<Long, String>?>(null) }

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
    val storeNamesById = remember(uiState.stores) { uiState.stores.associate { it.id to it.name } }
    val ingredientsById = remember(uiState.ingredients) { uiState.ingredients.associateBy { it.id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Compras y Precios") },
                actions = {
                    TextButton(onClick = onNavigateToInventory) { Text("Inventario") }
                    TextButton(onClick = { showAddStoreDialog = true }) { Text("Tiendas") }
                },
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.periodName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (uiState.isRefreshingPrices) {
                        Text(
                            text = "Actualizando precios de las URLs…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.priceMessage?.let { message ->
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { viewModel.refreshPrices() },
                    enabled = !uiState.isRefreshingPrices
                ) {
                    Text(if (uiState.isRefreshingPrices) "Actualizando…" else "Actualizar precios")
                }
            }

            if (uiState.items.isEmpty() && uiState.prices.isEmpty() && uiState.stores.isEmpty() &&
                uiState.storeUrls.isEmpty()
            ) {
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
                    if (uiState.storePlan.isNotEmpty()) {
                        item {
                            Text("Lista de compras por tienda", style = MaterialTheme.typography.titleLarge)
                        }
                        item {
                            Text(
                                text = "Cada ingrediente se asigna a la tienda donde su precio por unidad es más económico. Los que aún no tienen precio aparecen al final.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(uiState.storePlan, key = { it.storeName }) { plan ->
                            StorePlanCard(plan = plan)
                        }
                    }

                    if (normalItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ingredientes Requeridos",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        items(normalItems, key = { it.id }) { item ->
                            val isEnoughStock = item.toBuyQuantity <= 0.0
                            val options = uiState.storeUrls.filter {
                                item.ingredientId != null && it.ingredientId == item.ingredientId
                            }
                            val best = cheapestOption(options)
                            val bestStoreName = best?.let { storeNamesById[it.storeId] ?: it.storeId }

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
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                            text = if (item.isPurchased) {
                                                "Comprado"
                                            } else if (isEnoughStock) {
                                                "Suficiente en stock"
                                            } else {
                                                "Comprar: " + fmtQty(item.toBuyQuantity, item.unit)
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (item.isPurchased) {
                                                MaterialTheme.colorScheme.primary
                                            } else if (isEnoughStock) {
                                                MaterialTheme.colorScheme.secondary
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }

                                    val reqValue = if (item.quantityValue > 0.0) {
                                        item.quantityValue
                                    } else {
                                        item.quantity.toDoubleOrNull() ?: 0.0
                                    }

                                    QuantitySummaryRow(
                                        required = reqValue,
                                        stock = item.stockAtGeneration,
                                        minimum = item.minAtGeneration,
                                        toBuy = item.toBuyQuantity,
                                        unit = item.unit
                                    )

                                    if (best != null && best.lastUnitPrice != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Más barato: " + fmtUnitPrice(best.lastUnitPrice, item.unit) +
                                                    " en " + (bestStoreName ?: "tienda") +
                                                    " (" + fmtMoney(best.lastPrice) + ")",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    val itemIngredientId = item.ingredientId
                                    if (itemIngredientId != null) {
                                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                            TextButton(onClick = {
                                                urlsDialogTarget = Pair(itemIngredientId, item.ingredientName)
                                            }) {
                                                Text("Precios y URLs (" + options.size + ")")
                                            }
                                        }
                                    }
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
                                text = "Estas cantidades no se han podido pasar a una unidad fija (g, ml o unidad) y no se han sumado. Cambia la unidad en la receta o añade una conversión para el ingrediente.",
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    ConflictQuantityRow(
                                        name = item.ingredientName,
                                        quantity = item.quantity,
                                        unit = item.unit
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.storeUrls.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Precios por URL de tienda",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Precios leídos automáticamente de las URLs que registraste por ingrediente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        items(
                            uiState.storeUrls.sortedWith(
                                compareBy(
                                    { ingredientsById[it.ingredientId]?.name?.lowercase() ?: "" },
                                    { it.storeId }
                                )
                            ),
                            key = { it.id }
                        ) { urlItem ->
                            StoreUrlPriceCard(
                                urlItem = urlItem,
                                ingredientName = ingredientsById[urlItem.ingredientId]?.name ?: "Ingrediente #" + urlItem.ingredientId,
                                canonicalUnit = ingredientsById[urlItem.ingredientId]?.canonicalUnit,
                                storeName = storeNamesById[urlItem.storeId] ?: urlItem.storeId,
                                dateFormatter = dateFormatter,
                                onOpenUrl = { openUrl(urlItem.url) }
                            )
                        }
                    }

                    if (uiState.stores.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Tiendas configuradas", style = MaterialTheme.typography.titleLarge)
                        }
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

                    if (uiState.prices.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Precios Registrados Manualmente",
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
                                            text = fmtMoney(price.price),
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

    urlsDialogTarget?.let { target ->
        val ingredientId = target.first
        val ingredient = ingredientsById[ingredientId]
        IngredientUrlsDialog(
            ingredientId = ingredientId,
            ingredientName = target.second,
            canonicalUnit = com.arpc.shop.core.units.Units.fixedBaseFor(ingredient?.canonicalUnit),
            existingUrls = uiState.storeUrls.filter { it.ingredientId == ingredientId },
            stores = uiState.stores,
            conversions = uiState.conversions,
            onDismiss = { urlsDialogTarget = null },
            onAddUrl = { storeId, url, qty, unit ->
                viewModel.addIngredientUrl(ingredientId, storeId, url, qty, unit)
            },
            onDeleteUrl = { urlId -> viewModel.deleteIngredientUrl(urlId) }
        )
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

@Composable
private fun StorePlanCard(
    plan: StorePlan
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (plan.hasPrices) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.storeName,
                    style = MaterialTheme.typography.titleMedium
                )
                if (plan.hasPrices) {
                    Text(
                        text = "Estimado: " + fmtMoney(plan.estimatedTotal),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (!plan.hasPrices) {
                Text(
                    text = "Estos ingredientes todavía no tienen ninguna URL con precio. Añade una URL o registra un precio manual.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            plan.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• " + item.ingredientName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = fmtQty(item.toBuy, item.unit),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (item.estimatedCost != null) {
                            Text(
                                text = fmtMoney(item.estimatedCost),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreUrlPriceCard(
    urlItem: IngredientStoreUrlEntity,
    ingredientName: String,
    canonicalUnit: String?,
    storeName: String,
    dateFormatter: SimpleDateFormat,
    onOpenUrl: () -> Unit
) {
    val automatizable = isAutomatable(urlItem.url)
    val statusText = when (urlItem.lastStatus) {
        "OK" -> "Actualizado " + (urlItem.lastCheckedAt?.let { dateFormatter.format(Date(it)) } ?: "")
        "NOT_FOUND" -> "No encontrado en la tienda (HTTP 404)"
        "ERROR" -> "Error al leer el precio: " + urlItem.lastError
        else -> if (automatizable) "Pendiente de actualizar" else "Precio manual (tienda no automatizable)"
    }
    val statusColor = when (urlItem.lastStatus) {
        "OK" -> MaterialTheme.colorScheme.primary
        "NOT_FOUND", "ERROR" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val baseUnit = com.arpc.shop.core.units.Units.fixedBaseFor(canonicalUnit)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredientName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = storeName + " · Paquete: " + fmtQty(urlItem.packageQuantity, urlItem.packageUnit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (urlItem.lastPrice != null) {
                        Text(
                            text = fmtMoney(urlItem.lastPrice, urlItem.currency),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = "Sin precio",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (urlItem.lastUnitPrice != null) {
                        Text(
                            text = fmtUnitPrice(urlItem.lastUnitPrice, baseUnit),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = statusColor
            )
            Text(
                text = "🔗 " + urlItem.url,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onOpenUrl() }
            )
        }
    }
}
