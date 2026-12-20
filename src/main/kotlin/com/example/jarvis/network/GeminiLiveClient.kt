package com.example.jarvis.network

import com.google.ai.generativeai.GenerativeModel
import com.google.ai.generativeai.model.GenerateContentResponse
import com.google.ai.generativeai.model.Content
import com.google.ai.generativeai.model.Part
import kotlinx.coroutines.Channel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.JobCancellationException
import kotlinx.coroutines.SelectInstance
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.internal.Internal
import okhttp3.BufferedSink
import okhttp3.Source
import java.nio.ByteBuffer
import java.util.concurrent.TimeUnit

/**
 * Gemini Live WebSocket client for bidirectional real-time conversation.
 * Handles the WebSocket connection, audio buffering, and message routing
 * between the user's microphone and Gemini's Live API.
 */
class GeminiLiveClient(
    apiKey: String,
    modelName: String = "gemini-1.5-flash-live",
    private val onMessage: (String) -> Unit,
    private val onError: (Throwable) -> Unit,
    private val onConnectionStateChanged: (Boolean) -> Unit
) {

     // Default Live model: gemini-live-1 (BidiGenerateContent)
 // Option: gemini-4-live for newer versions
 private val model: GenerativeModel = GenerativeModel("gemini-live-1", apiKey)
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var connecting = false
    private var connected = false

    /** Connect to Gemini Live WebSocket */
    suspend fun connect() {
        if (connected || connecting) return

        connecting = true
        onConnectionStateChanged(true)

        try {
            // Build the WebSocket upgrade request for Gemini Live
            val request = Request.Builder()
                .url("wss://generativelanguage.googleapis.com/v1beta/models/$modelName:stream?key=$apiKey")
                .header("Content-Type", "audio/pcm")
                .build()

            webSocket = client.newWebSocket(request, object : WebSocketListener() {

                override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
                    connected = true
                    connecting = false
                    onConnectionStateChanged(true)
                    Log.d("GeminiLiveClient", "WebSocket opened")

                    // Send initial configuration message
                    val configMsg = """{"config": {"response_modalities": ["TEXT", "AUDIO"]}}"""
                    webSocket.send(configMsg)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    // Handle text responses from Gemini
                    onMessage(text)
                }

                override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                    // Handle binary audio data
                    onMessage(bytes.toByteArray().toString())
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(code, reason)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    connected = false
                    connecting = false
                    onConnectionStateChanged(false)
                    Log.d("GeminiLiveClient", "WebSocket closed: $code $reason")
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable) {
                    connecting = false
                    connected = false
                    onConnectionStateChanged(false)
                    onError(t)
                    Log.e("GeminiLiveClient", "WebSocket failure", t)
                }
            })

            client.dispatcher().execute(webSocket!!)
        } catch (e: Exception) {
            connecting = false
            connected = false
            onConnectionStateChanged(false)
            onError(e)
        }
    }

    /** Send audio data to Gemini */
    suspend fun sendAudio(audioBytes: ByteBuffer) {
        if (webSocket != null && webSocket.isOpen) {
            // Convert ByteBuffer to bytes and send
            val bytes = ByteBuffer.allocate(audioBytes.remaining()).apply {
                put(audioBytes)
            }.array()
            webSocket.send(bytes)
        }
    }

    /** Disconnect from Gemini Live */
    suspend fun disconnect() {
        if (webSocket != null) {
            webSocket.close(1000, "Closing")
            webSocket = null
        }
        connecting = false
        connected = false
        onConnectionStateChanged(false)
    }

    /** Check if currently connected */
    fun isConnected(): Boolean = connected

    /** Check if in connecting state */
    fun isConnecting(): Boolean = connecting

    /** Clean up resources */
    fun cleanup() {
        disconnect()
        client.dispatcher().cancelAll()
    }
}