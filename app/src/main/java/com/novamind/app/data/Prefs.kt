package com.novamind.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

const val DEFAULT_MODEL = "claude-sonnet-5-5"
const val DEFAULT_SYSTEM =
    "Kamu NovaMind, asisten AI yang hangat, jelas, dan ringkas. " +
        "Jawab dalam bahasa yang dipakai pengguna."

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("novamind", Context.MODE_PRIVATE)

    var apiKey: String
        get() = sp.getString("api_key", "").orEmpty()
        set(v) = sp.edit().putString("api_key", v).apply()

    var model: String
        get() = sp.getString("model", DEFAULT_MODEL).orEmpty().ifBlank { DEFAULT_MODEL }
        set(v) = sp.edit().putString("model", v).apply()

    var system: String
        get() = sp.getString("system", DEFAULT_SYSTEM).orEmpty()
        set(v) = sp.edit().putString("system", v).apply()

    fun loadMessages(): List<ChatMessage> = runCatching {
        val arr = JSONArray(sp.getString("history", "[]"))
        (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            ChatMessage(o.getString("role"), o.getString("text"))
        }
    }.getOrDefault(emptyList())

    fun saveMessages(list: List<ChatMessage>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("role", it.role).put("text", it.text)) }
        sp.edit().putString("history", arr.toString()).apply()
    }
}
