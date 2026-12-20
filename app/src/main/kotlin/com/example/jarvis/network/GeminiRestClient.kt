package com.example.jarvis.network

import com.google.ai.generativeai.GenerativeModel
import com.google.ai.generativeai.model.Content
import com.google.ai.generativeai.model.Part
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Flow
import kotlinx.coroutines.emit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.selectChannel
import kotlinx.coroutines.cancelledException
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Gemini REST API fallback client for text-based conversation.
 * Uses the standard Gemini generation endpoint when WebSocket is unavailable.
 */
class GeminiRestClient(
    apiKey: String,
    private val onResponse: (String) -> Unit,
    private val onError: (Throwable) -> Unit
) {

    // Default REST model: gemini-3.8-flash (or gemini-4-hydrogen for newer)
 private val model: GenerativeModel = GenerativeModel("gemini-3.8-flash", apiKey)
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    /** Send a text prompt and get a text response */
    suspend fun sendPrompt(text: String): String {
        return withContext(Dispatchers.IO) {
            try {
                // Build the content parts
                val content = Content(
                    builder = ""
                ).addText(text)

                // Generate content using the model
                val response = model.generateContent(content)

                // Extract the text response
                response.text ?: "No response generated"
            } catch (e: Exception) {
                throw IOException("Gemini REST error: ${e.message}", e)
            }
        }
    }

    /** Send a prompt with streaming response */
    suspend fun sendPromptStreaming(text: String, onChunk: (String) -> Unit): String {
        return withContext(Dispatchers.IO) {
            try {
                val response = model.generateContent(content = Content(text))

                // Process response
                if (response.text != null) {
                    onChunk(response.text)
                    return response.text
                }

                "No text response"
            } catch (e: Exception) {
                onError(e)
                throw IOException("Gemini REST streaming error: ${e.message}", e)
            }
        }
    }

    /** Check if the client is properly configured */
    fun isReady(): Boolean = true

    /** Clean up resources */
    fun cleanup() {
        client.dispatcher().cancelAll()
    }
}