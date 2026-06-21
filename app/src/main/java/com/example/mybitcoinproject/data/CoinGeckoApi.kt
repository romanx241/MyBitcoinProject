package com.example.mybitcoinproject.data

import com.example.mybitcoinproject.data.model.CoinGeckoSimplePriceResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CoinGeckoApi {
    @GET("api/v3/simple/price")
    suspend fun simplePrice(
        @Query("ids") ids: String = "bitcoin",
        @Query("vs_currencies") vsCurrencies: String = "usd,eur,rub",
        @Query("include_last_updated_at") includeLastUpdatedAt: Boolean = true,
    ): CoinGeckoSimplePriceResponse
}

