package com.arpc.shop.core.price

import java.net.URI

internal fun isAutomatable(url: String): Boolean = runCatching {
    val trimmed = url.trim()
    val uri = URI(trimmed)
    val scheme = uri.scheme?.lowercase()
    val host = uri.host?.lowercase() ?: ""
    (scheme == "http" || scheme == "https") &&
        (host == "hiperdino.es" || host.endsWith(".hiperdino.es"))
}.getOrDefault(false)
