package com.arpc.shop.core.price

internal sealed interface FetchOutcome {
    data class Success(
        val price: Double,
        val currency: String = "EUR",
        val packageHint: String? = null
    ) : FetchOutcome

    data object NotFound : FetchOutcome

    data class Failure(
        val message: String
    ) : FetchOutcome
}
