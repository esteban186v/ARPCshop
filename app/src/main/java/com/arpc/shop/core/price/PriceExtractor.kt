package com.arpc.shop.core.price

internal data class PriceReading(
    val price: Double,
    val currency: String = "EUR",
    val packageHint: String? = null
)

internal fun extractPrice(html: String): PriceReading? {
    if (html.isBlank()) return null

    // 1. Meta tag product:price:amount
    val metaPriceRegex = Regex(
        """<meta\s+[^>]*?(?:property|name)=["']product:price:amount["']\s+content=["']([\d.,]+)["']""",
        RegexOption.IGNORE_CASE
    )
    val metaPriceMatch = metaPriceRegex.find(html) ?: Regex(
        """<meta\s+[^>]*?content=["']([\d.,]+)["']\s+(?:property|name)=["']product:price:amount["']""",
        RegexOption.IGNORE_CASE
    ).find(html)

    var priceVal: Double? = metaPriceMatch?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()

    // 2. Meta tag product:price:currency
    val metaCurrencyRegex = Regex(
        """<meta\s+[^>]*?(?:property|name)=["']product:price:currency["']\s+content=["']([A-Z]{3})["']""",
        RegexOption.IGNORE_CASE
    )
    val currencyVal = metaCurrencyRegex.find(html)?.groupValues?.get(1)?.uppercase() ?: "EUR"

    // 3. Fallback to productData JSON if meta price is missing
    if (priceVal == null) {
        val productDataRegex = Regex(
            """productData\s*=\s*\{[^}]*?"price"\s*:\s*"?([\d.,]+)"?""",
            RegexOption.IGNORE_CASE
        )
        val pdMatch = productDataRegex.find(html)
        priceVal = pdMatch?.groupValues?.get(1)?.replace(',', '.')?.toDoubleOrNull()
    }

    if (priceVal == null || priceVal <= 0.0 || !priceVal.isFinite()) {
        return null
    }

    // 4. Extract packageHint if present in item_variant
    val variantRegex = Regex(
        """"(?:item_variant|variant)"\s*:\s*"([^"]+)"""",
        RegexOption.IGNORE_CASE
    )
    val packageHintVal = variantRegex.find(html)?.groupValues?.get(1)?.trim()

    return PriceReading(
        price = priceVal,
        currency = currencyVal,
        packageHint = packageHintVal
    )
}
