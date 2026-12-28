package com.arpc.shop.features.compras

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.arpc.shop.core.database.IngredientStoreUrlEntity
import com.arpc.shop.core.database.StoreEntity
import com.arpc.shop.core.database.UnitConversionEntity
import com.arpc.shop.core.price.isAutomatable
import com.arpc.shop.core.ui.formatMoney
import com.arpc.shop.core.ui.formatPackage
import com.arpc.shop.core.ui.formatUnitPrice
import com.arpc.shop.features.recetario.form.COMMON_UNITS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngredientUrlsDialog(
    ingredientId: Long,
    ingredientName: String,
    canonicalUnit: String = "g",
    existingUrls: List<IngredientStoreUrlEntity>,
    stores: List<StoreEntity>,
    conversions: List<UnitConversionEntity>,
    onDismiss: () -> Unit,
    onAddUrl: (storeId: String, url: String, qty: Double, unit: String) -> Unit,
    onDeleteUrl: (urlId: Long) -> Unit
) {
    val context = LocalContext.current
    var showForm by remember { mutableStateOf(false) }

    val cheapest = remember(existingUrls) { cheapestOption(existingUrls) }

    fun openUrl(url: String) {
        if (url.startsWith("http")) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "URLs de Producto: $ingredientName",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (showForm) {
                    AddUrlForm(
                        stores = stores,
                        onCancel = { showForm = false },
                        onConfirm = { storeId, url, qty, unit ->
                            onAddUrl(storeId, url, qty, unit)
                            showForm = false
                        }
                    )
                } else {
                    OutlinedButton(
                        onClick = { showForm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(start = 4.dp))
                        Text("Añadir nueva URL de tienda")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (existingUrls.isEmpty()) {
                        Text(
                            text = "No hay URLs registradas para este ingrediente.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(existingUrls, key = { it.id }) { urlItem ->
                                val storeName = stores.firstOrNull { it.id == urlItem.storeId }?.name ?: urlItem.storeId
                                val isCheapest = cheapest != null && cheapest.id == urlItem.id
                                val isAuto = isAutomatable(urlItem.url)

                                val unitPrice = urlItem.lastPrice?.let { price ->
                                    computeUnitPrice(
                                        price = price,
                                        packageQuantity = urlItem.packageQuantity,
                                        packageUnit = urlItem.packageUnit,
                                        canonicalUnit = canonicalUnit,
                                        conversions = conversions,
                                        ingredientId = ingredientId
                                    )
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCheapest) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = storeName,
                                                        style = MaterialTheme.typography.titleMedium
                                                    )
                                                    if (isCheapest) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = " ⭐ Más barato por unidad",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "Paquete: " + formatPackage(urlItem.packageQuantity, urlItem.packageUnit),
                                                    style = MaterialTheme.typography.bodySmall
                                                )

                                                if (!isAuto) {
                                                    Text(
                                                        text = "Precio manual (no automatizable)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }

                                                if (urlItem.lastPrice != null) {
                                                    Text(
                                                        text = "Precio: " + formatMoney(urlItem.lastPrice),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = if (unitPrice != null) {
                                                            "Precio/unidad: " + formatUnitPrice(unitPrice, canonicalUnit)
                                                        } else {
                                                            "No comparable: revisa el tamaño del paquete"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (unitPrice != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { onDeleteUrl(urlItem.id) }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar URL")
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "🔗 ${urlItem.url}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { openUrl(urlItem.url) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text("Cerrar") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddUrlForm(
    stores: List<StoreEntity>,
    onCancel: () -> Unit,
    onConfirm: (storeId: String, url: String, qty: Double, unit: String) -> Unit
) {
    var selectedStoreId by remember { mutableStateOf(stores.firstOrNull()?.id ?: "") }
    var storeExpanded by remember { mutableStateOf(false) }
    var urlInput by remember { mutableStateOf("https://") }
    var qtyInput by remember { mutableStateOf("") }
    var unitInput by remember { mutableStateOf("kg") }
    var unitExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val filteredUnits = remember(unitInput) {
        COMMON_UNITS.filter { it.contains(unitInput.trim(), ignoreCase = true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (error != null) {
            Text(text = error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        // Store Selector Dropdown
        ExposedDropdownMenuBox(
            expanded = storeExpanded,
            onExpandedChange = { storeExpanded = !storeExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            val storeName = stores.firstOrNull { it.id == selectedStoreId }?.name ?: "Seleccionar tienda"
            OutlinedTextField(
                value = storeName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tienda *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = storeExpanded) },
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                singleLine = true
            )
            ExposedDropdownMenu(expanded = storeExpanded, onDismissRequest = { storeExpanded = false }) {
                stores.forEach { store ->
                    DropdownMenuItem(
                        text = { Text(store.name) },
                        onClick = {
                            selectedStoreId = store.id
                            storeExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it; error = null },
            label = { Text("URL de Producto *") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = qtyInput,
                onValueChange = { qtyInput = it; error = null },
                label = { Text("Cant. Paquete *") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = !unitExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = unitInput,
                    onValueChange = { unitInput = it; unitExpanded = true; error = null },
                    label = { Text("Unidad *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable).fillMaxWidth(),
                    singleLine = true
                )
                ExposedDropdownMenu(expanded = unitExpanded, onDismissRequest = { unitExpanded = false }) {
                    filteredUnits.forEach { u ->
                        DropdownMenuItem(text = { Text(u) }, onClick = { unitInput = u; unitExpanded = false })
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel) { Text("Cancelar") }
            Button(
                onClick = {
                    val qty = qtyInput.trim().toDoubleOrNull() ?: 0.0
                    if (selectedStoreId.isBlank()) {
                        error = "Debes seleccionar una tienda"
                        return@Button
                    }
                    if (!urlInput.startsWith("http")) {
                        error = "URL debe comenzar con http:// o https://"
                        return@Button
                    }
                    if (qty <= 0.0) {
                        error = "Sin el tamaño del paquete no se puede comparar por unidad"
                        return@Button
                    }
                    if (unitInput.isBlank()) {
                        error = "Unidad de paquete requerida"
                        return@Button
                    }
                    onConfirm(selectedStoreId, urlInput.trim(), qty, unitInput.trim())
                }
            ) {
                Text("Guardar URL")
            }
        }
    }
}
