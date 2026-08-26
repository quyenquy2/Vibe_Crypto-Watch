package com.example.cryptowatch.data.remote.websocket

import android.util.Log
import com.example.cryptowatch.domain.model.PriceUpdate
import com.example.cryptowatch.domain.model.WebSocketConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject

class CryptoWebSocketDataSource(
    private val okHttpClient: OkHttpClient
) {
    private val tag = "CryptoWebSocket"

    private val _connectionState = MutableStateFlow(WebSocketConnectionState.DISCONNECTED)
    val connectionState: StateFlow<WebSocketConnectionState> = _connectionState.asStateFlow()

    private var activeWebSocket: WebSocket? = null

    companion object {
        // Multi-stream for top assets
        private const val BINANCE_WS_URL =
            "wss://stream.binance.com:9443/stream?streams=btcusdt@ticker/ethusdt@ticker/solusdt@ticker/bnbusdt@ticker/adausdt@ticker/xrpusdt@ticker/dogeusdt@ticker/avaxusdt@ticker/dotusdt@ticker/linkusdt@ticker/maticusdt@ticker/nearusdt@ticker/suiusdt@ticker"
        private const val BINANCE_FALLBACK_URL = "wss://stream.binance.com:9443/ws/!miniTicker@arr"
    }

    fun observePriceUpdates(): Flow<PriceUpdate> = callbackFlow {
        _connectionState.value = WebSocketConnectionState.CONNECTING

        val request = Request.Builder()
            .url(BINANCE_WS_URL)
            .build()

        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(tag, "WebSocket connected successfully")
                _connectionState.value = WebSocketConnectionState.CONNECTED
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    // Try parsing stream wrapper: {"stream":"btcusdt@ticker","data":{...}}
                    if (text.startsWith("{")) {
                        val json = JSONObject(text)
                        if (json.has("data")) {
                            val dataObj = json.getJSONObject("data")
                            parseAndSendTicker(dataObj, this@callbackFlow::trySend)
                        } else if (json.has("s") && json.has("c")) {
                            // Direct ticker object
                            parseAndSendTicker(json, this@callbackFlow::trySend)
                        }
                    } else if (text.startsWith("[")) {
                        // Array of mini tickers
                        val jsonArray = JSONArray(text)
                        for (i in 0 until jsonArray.length()) {
                            val item = jsonArray.getJSONObject(i)
                            parseAndSendTicker(item, this@callbackFlow::trySend)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(tag, "Error parsing WebSocket message: ${e.message}")
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(tag, "WebSocket closing: $code / $reason")
                _connectionState.value = WebSocketConnectionState.DISCONNECTED
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(tag, "WebSocket closed")
                _connectionState.value = WebSocketConnectionState.DISCONNECTED
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(tag, "WebSocket failure: ${t.message}")
                _connectionState.value = WebSocketConnectionState.RECONNECTING
            }
        }

        activeWebSocket = okHttpClient.newWebSocket(request, listener)

        awaitClose {
            Log.d(tag, "Closing WebSocket on flow cancellation")
            activeWebSocket?.close(1000, "Flow closed")
            activeWebSocket = null
            _connectionState.value = WebSocketConnectionState.DISCONNECTED
        }
    }

    private fun parseAndSendTicker(
        json: JSONObject,
        emitter: (PriceUpdate) -> Any
    ) {
        val rawSymbol = json.optString("s", "")
        if (rawSymbol.isEmpty()) return

        // Standardize symbol: e.g. BTCUSDT -> BTC
        val cleanSymbol = if (rawSymbol.endsWith("USDT", ignoreCase = true)) {
            rawSymbol.substring(0, rawSymbol.length - 4).uppercase()
        } else {
            rawSymbol.uppercase()
        }

        val priceStr = json.optString("c", json.optString("lastPrice", "0"))
        val price = priceStr.toDoubleOrNull() ?: return

        val changePercentStr = json.optString("P", json.optString("priceChangePercent", ""))
        val changePercent = changePercentStr.toDoubleOrNull()

        val highStr = json.optString("h", json.optString("highPrice", ""))
        val high = highStr.toDoubleOrNull()

        val lowStr = json.optString("l", json.optString("lowPrice", ""))
        val low = lowStr.toDoubleOrNull()

        val volumeStr = json.optString("v", json.optString("volume", ""))
        val volume = volumeStr.toDoubleOrNull()

        val update = PriceUpdate(
            symbol = cleanSymbol,
            price = price,
            priceChange24h = changePercent,
            high24h = high,
            low24h = low,
            volume24h = volume
        )
        emitter(update)
    }

    fun reconnect() {
        activeWebSocket?.cancel()
        _connectionState.value = WebSocketConnectionState.CONNECTING
    }
}
