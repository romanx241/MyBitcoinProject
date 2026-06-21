package com.example.mybitcoinproject.data

import com.example.mybitcoinproject.data.model.BitcoinPrice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class BtcPrices(
    val usd: Double,
    val eur: Double,
    val rub: Double,
    val lastUpdatedAtSeconds: Long?,
)

class BitcoinRepository(
    private val api: CoinGeckoApi,
) {
    suspend fun fetchPrices(): BtcPrices = withContext(Dispatchers.IO) {
        val res = api.simplePrice()
        val btc: BitcoinPrice = res.bitcoin ?: error("CoinGecko: пустой ответ bitcoin")

        val usd = btc.usd ?: error("CoinGecko: нет цены USD")
        val eur = btc.eur ?: error("CoinGecko: нет цены EUR")
        val rub = btc.rub ?: error("CoinGecko: нет цены RUB")

        BtcPrices(
            usd = usd,
            eur = eur,
            rub = rub,
            lastUpdatedAtSeconds = btc.lastUpdatedAtSeconds,
        )
    }
}

