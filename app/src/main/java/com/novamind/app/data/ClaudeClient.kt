package com.novamind.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val role: String, val text: String)

/** Minimal client for the Anthropic Messages API (no third-party libraries). */
object ClaudeClient {
    private const val ENDPOINT = "https://api.anthropic.com/v1/messages"

    suspend fun chat(
        apiKey: String,
        model: String,
        system: String,
        history: List<ChatMessage>,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val messages = JSONArray()
            history.forEach {
                messages.put(JSONObject().put("role", it.role).put("content", it.text))
            }
            val body = JSONObject()
                .put("model", model)
                .put("max_tokens", 2048)
                .put("messages", messages)
            if (system.isNotBlank()) body.put("system", system)

            val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 90_000
                doOutput = true
                setRequestProperty("content-type", "application/json")
                setRequestProperty("x-api-key", apiKey)
                setRequestProperty("anthropic-version", "2023-06-01")
            }
            try {
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val raw = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    val msg = runCatching {
                        JSONObject(raw).getJSONObject("error").getString("message")
                    }.getOrDefault(raw.take(200))
                    error("Error $code: $msg")
                }
                val content = JSONObject(raw).getJSONArray("content")
                buildString {
                    for (i in 0 until content.length()) {
                        val block = content.getJSONObject(i)
                        if (block.optString("type") == "text") append(block.getString("text"))
                    }
                }.ifBlank { "(jawaban kosong)" }
            } finally {
                conn.disconnect()
            }
        }
    }
}
