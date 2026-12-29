package com.example.mvvmdemo

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL


class CryptoApiClient {
    private val coinIds = mapOf(
        "BTC" to "bitcoin",
        "ETH" to "ethereum",
        "SOL" to "solana",
        "TON" to "the-open-network",
        "LTC" to "litecoin"
    )

    suspend fun fetchPrice(cryptoSymbol: String, fiatSymbol: String): Double {
        return withContext(Dispatchers.IO) {
            val coinId = coinIds[cryptoSymbol] ?: throw IllegalArgumentException("Неизвестная монета: $cryptoSymbol")
            val fiat = fiatSymbol.lowercase()
            val url = "https://api.coingecko.com/api/v3/simple/price?ids=$coinId&vs_currencies=$fiat"
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 7_000
            connection.readTimeout = 7_000

            try {
                val code = connection.responseCode
                if (code == 429) {
                    throw IOException("Слишком много запросов, попробуйте позже (429)")
                }
                if (code != HttpURLConnection.HTTP_OK) {
                    throw IOException("HTTP $code")
                }

                val json = connection.inputStream.bufferedReader().use{ it.readText()}
                JSONObject(json).getJSONObject(coinId).getDouble(fiat)
            }

            finally {
                connection.disconnect()
            }
        }

    }
}