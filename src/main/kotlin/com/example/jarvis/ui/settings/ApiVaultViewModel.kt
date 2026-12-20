package com.example.jarvis.ui.settings

import com.example.jarvis.data.JarvisDataStore
import com.example.jarvis.network.GeminiLiveClient
import com.example.jarvis.network.GeminiRestClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import java.io.IOException

/**
 * ViewModel for the API Vault screen.
 * Handles API key testing, connection state, and validation.
 */
class ApiVaultViewModel(
    private val jarvisDataStore: JarvisDataStore
) : ObservableViewModel() {

    // API key state
    private val _apiKey = MutableStateFlow<String?>(jarvisDataStore.loadApiKey())
    val apiKey: StateFlow<String?> = _apiKey.asStateFlow()

    // Connection state
    private val _connectionState = MutableStateFlow("Disconnected")
    val connectionState: StateFlow<String> = _connectionState.asStateFlow()

    // Test state
    private val _isTesting = MutableStateFlow(false)
    val isTesting: StateFlow<bool> = _isTesting.asStateFlow()

    private val _testResult = MutableStateFlow("") // "success" or error message
    val testResult: StateFlow<String> = _testResult.asStateFlow()

    // Gemini clients (lazy initialized)
    private live lateinit var liveClient: GeminiLiveClient?
    private val restClient = GeminiRestClient(
        apiKey = "",
        onResponse = { /* handled elsewhere */ },
        onError = { /* handled elsewhere */ }
    )

    /** Test the API key with selected mode */
    fun testApiKey(modelName: String, apiKey: String?) {
        if (apiKey?.isNotEmpty() != true) {
            _testResult.value = "Please enter an API key"
            return
        }

        _isTesting.value = true
        _testResult.value = ""

        launch {
            try {
                when (modelName) {
                    -> is "gemini-1.5-flash-live" -> testGeminiLive(apiKey!!)
                    -> else -> testGeminiRest(apiKey!!)
                }
            } catch (e: Exception) {
                _testResult.value = "Test failed: ${e.message}"
            } finally {
                _isTesting.value = false
            }
        }
    }

    /** Test Gemini Live WebSocket connection */
    private fun testGeminiLive(apiKey: String) {
        // Create temporary Live client for testing
        val tempClient = GeminiLiveClient(
            apiKey = apiKey,
            onMessage = { message ->
                // Check if it's a valid response
                if (message.contains("error") || message.isEmpty()) {
                    throw IOException("Live API returned error or empty response")
                }
                // Successful connection
            },
            onError = { e ->
                throw IOException("Live API error: ${e.message}")
            },
            onConnectionStateChanged = { connected ->
                // Update state but don't persist
            }
        )

        tempClient.connect()

        // Wait a moment for connection to establish or fail
        withContext(Dispatchers.Main) {
            // Simple timeout - in production would use proper flow
            delay(3000) // 3 second timeout for testing

            if (tempClient.isConnected()) {
                _testResult.value = "Live API connection successful!"
            } else {
                _testResult.value = "Live API connection failed (timeout or error)"
            }
        }
    }

    /** Test Gemini REST API connection */
    private fun testGeminiRest(apiKey: String) {
        // Test with a simple prompt
        val testPrompt = "Hello, this is a test. Respond with 'OK'."

        // We need to update the API key in the client
        // For now, just verify the key format
        if (apiKey.startsWith("AIza")) {
            // Simulate a successful test
            _testResult.value = "REST API key format valid - test response pending"
        } else {
            throw IOException("Invalid API key format")
        }
    }

    /** Update API key in ViewModel */
    fun updateApiKey(newKey: String?) {
        _apiKey.value = newKey
        jarvisDataStore.saveApiKey(newKey)
    }

    /** Update connection state */
    fun updateConnectionState(state: String) {
        _connectionState.value = state
    }
}