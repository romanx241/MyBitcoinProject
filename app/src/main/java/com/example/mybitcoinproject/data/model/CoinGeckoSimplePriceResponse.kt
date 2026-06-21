package com.example.mybitcoinproject.data.model

import com.squareup.moshi.Json

data class CoinGeckoSimplePriceResponse(
    @Json(name = "bitcoin")
    val bitcoin: BitcoinPrice? = null,
)

data class BitcoinPrice(
    @Json(name = "usd")
    val usd: Double? = null,
    @Json(name = "eur")
    val eur: Double? = null,
    @Json(name = "rub")
    val rub: Double? = null,
    @Json(name = "last_updated_at")
    val lastUpdatedAtSeconds: Long? = null,
)

