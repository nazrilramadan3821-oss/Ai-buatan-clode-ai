package com.novamind.app

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novamind.app.data.ChatMessage
import com.novamind.app.data.ClaudeClient
import com.novamind.app.data.Prefs
import kotlinx.coroutines.launch

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = Prefs(app)

    val messages = mutableStateListOf<ChatMessage>().apply { addAll(prefs.loadMessages()) }

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var apiKey by mutableStateOf(prefs.apiKey)
        private set
    var model by mutableStateOf(prefs.model)
        private set
    var system by mutableStateOf(prefs.system)
        private set

    fun saveSettings(newKey: String, newModel: String, newSystem: String) {
        prefs.apiKey = newKey.trim()
        prefs.model = newModel.trim()
        prefs.system = newSystem
        apiKey = prefs.apiKey
        model = prefs.model
        system = prefs.system
        error = null
    }

    fun clearChat() {
        messages.clear()
        prefs.saveMessages(messages)
        error = null
    }

    fun dismissError() {
        error = null
    }

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || loading) return
        if (apiKey.isBlank()) {
            error = "Isi API key dulu di Pengaturan (ikon gerigi)."
            return
        }
        error = null
        messages.add(ChatMessage("user", clean))
        prefs.saveMessages(messages)
        loading = true
        val context = messages.takeLast(30).toList()
        viewModelScope.launch {
            ClaudeClient.chat(apiKey, model, system, context)
                .onSuccess { messages.add(ChatMessage("assistant", it)) }
                .onFailure { error = it.message ?: "Terjadi kesalahan jaringan." }
            prefs.saveMessages(messages)
            loading = false
        }
    }
}
