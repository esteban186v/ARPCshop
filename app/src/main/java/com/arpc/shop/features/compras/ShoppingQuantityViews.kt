package com.arpc.shop.features.compras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arpc.shop.core.ui.fmtQty
import com.arpc.shop.core.ui.fmtQtyText
import com.arpc.shop.core.ui.fmtUnitPrice

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuantitySummaryRow(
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
        QuantityPill("Requerido", fmtQty(required, unit), emphasized = false)
        QuantityPill("En stock", fmtQty(stock, unit), emphasized = false)
        QuantityPill("Mínimo", fmtQty(minimum, unit), emphasized = false)
        QuantityPill("Comprar", fmtQty(toBuy, unit), emphasized = true)
    }
}

@Composable
fun ConflictQuantityRow(
    name: String,
    quantity: String?,
    unit: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Cantidad original: " + fmtQtyText(quantity, unit),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        Text(
            text = "No se pudo convertir «${unit.orEmpty()}» a la unidad del ingrediente",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
fun UnitPriceLabel(
    price: Double?,
    canonicalUnit: String?,
    isCheapest: Boolean = false,
    modifier: Modifier = Modifier
) {
    Text(
        text = if (price != null && price > 0.0) {
            "Precio/unidad: " + fmtUnitPrice(price, canonicalUnit)
        } else {
            "No comparable: revisa el tamaño del paquete"
        },
        style = MaterialTheme.typography.labelSmall,
        color = if (price != null && price > 0.0) {
            if (isCheapest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.error
        },
        modifier = modifier
    )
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
