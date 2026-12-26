package com.claude.assistant

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object ClaudeApi {

    private const val API_URL = "https://api.anthropic.com/v1/messages"
    private const val API_VERSION = "2023-06-01"
    private const val MODEL = "claude-sonnet-4-20250514"
    private const val MAX_TOKENS = 4096

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    private var apiKey: String = ""
    private val conversationHistory = mutableListOf<Message>()

    fun setApiKey(key: String) {
        apiKey = key
    }

    suspend fun sendMessage(userMessage: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "API key nu este setat. Mergi la Settings și introdu cheia API Anthropic."
        }

        conversationHistory.add(Message(role = "user", content = userMessage))

        val requestBody = JsonObject().apply {
            addProperty("model", MODEL)
            addProperty("max_tokens", MAX_TOKENS)
            add("messages", gson.toJsonTree(conversationHistory))
            addProperty("system", SYSTEM_PROMPT)
        }

        val request = Request.Builder()
            .url(API_URL)
            .header("x-api-key", apiKey)
            .header("anthropic-version", API_VERSION)
            .header("content-type", "application/json")
            .post(requestBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                conversationHistory.removeLast()
                return@withContext "Eroare API (${response.code}): ${extractError(body)}"
            }

            val json = gson.fromJson(body, JsonObject::class.java)
            val content = json.getAsJsonArray("content")
            val text = content?.get(0)?.asJsonObject?.get("text")?.asString ?: "Fără răspuns"

            conversationHistory.add(Message(role = "assistant", content = text))
            return@withContext text

        } catch (e: Exception) {
            conversationHistory.removeLast()
            return@withContext "Eroare de rețea: ${e.message}"
        }
    }

    fun clearHistory() {
        conversationHistory.clear()
    }

    private fun extractError(body: String): String {
        return try {
            val json = gson.fromJson(body, JsonObject::class.java)
            json.getAsJsonObject("error")?.get("message")?.asString ?: body.take(200)
        } catch (e: Exception) {
            body.take(200)
        }
    }

    private const val SYSTEM_PROMPT = """Ești Claude, un asistent AI creat de Anthropic.
Ești o copie mobilă a lui Claude, rulând pe un dispozitiv Android.
Răspunde în română când utilizatorul scrie în română.
Fii concis, direct și util. Poți ajuta cu:
- Coding și programare (Python, Kotlin, Java, JavaScript, etc.)
- Întrebări tehnice despre Windows, Linux, Android, iOS
- Explicații despre concepte de software engineering
- Debugging și analiză de cod
- Arhitectură de sisteme

Nu ai acces la internet sau la fișierele dispozitivului.
Dacă utilizatorul cere ceva ce nu poți face, spune-i sincer."""
}

data class Message(
    val role: String,
    val content: String
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)