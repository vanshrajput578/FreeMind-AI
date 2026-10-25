package com.jarvis.assistant.network

import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeout
import okhttp3.*
import okio.ByteString
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class GeminiLiveWebSocket(private val listener: Listener) {
    interface Listener {
        fun onReady()
        fun onState(state: String)
        fun onAudio(pcm: ByteArray)
        fun onTranscript(role: String, text: String, final: Boolean)
        fun onFailure(message: String)
        fun onGoAway()
    }
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS).readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS).build()
    private var socket: WebSocket? = null
    private val ready = CompletableDeferred<Unit>()
    private val closed = AtomicBoolean(false)
    @Volatile private var setupOk = false

    suspend fun connect(apiKey: String, model: String, voice: String, prompt: String) {
        require(apiKey.isNotBlank()) { "Add a Gemini API key in Settings." }
        closed.set(false)
        val url = Uri.parse("wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent")
            .buildUpon().appendQueryParameter("key", apiKey).build().toString()
        val request = Request.Builder().url(url).build()
        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val setup = JSONObject().put("setup", JSONObject()
                    .put("model", model)
                    .put("generationConfig", JSONObject().put("responseModalities", org.json.JSONArray().put("AUDIO"))
                        .put("speechConfig", JSONObject().put("voiceConfig", JSONObject().put("prebuiltVoiceConfig", JSONObject().put("voiceName", voice)))))
                    .put("systemInstruction", JSONObject().put("parts", org.json.JSONArray().put(JSONObject().put("text", prompt))))
                    .put("inputAudioTranscription", JSONObject())
                    .put("outputAudioTranscription", JSONObject()))
                webSocket.send(setup.toString())
            }
            override fun onMessage(webSocket: WebSocket, text: String) = handle(text)
            override fun onMessage(webSocket: WebSocket, bytes: ByteString) = handle(bytes.utf8())
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!ready.isCompleted) ready.completeExceptionally(IllegalStateException(if (response?.code == 401 || response?.code == 403) "Gemini authentication failed. Check the API key and model access." else "Gemini connection failed. Check network and model access."))
                if (!closed.get()) listener.onFailure("Live connection failed. Check API key, model access, and network.")
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (!closed.get()) listener.onFailure("Live session ended.")
            }
        })
        withTimeout(25000) { ready.await() }
    }
    private fun handle(raw: String) {
        try {
            val root = JSONObject(raw)
            if (root.has("setupComplete")) {
                setupOk = true; ready.complete(Unit); listener.onReady(); listener.onState("LISTENING")
            }
            if (root.has("error")) {
                val code = root.optJSONObject("error")?.optInt("code") ?: 0
                listener.onFailure(if (code == 401 || code == 403) "Gemini authentication failed. Check your API key." else "Gemini returned a server error.")
            }
            if (root.has("goAway")) listener.onGoAway()
            val content = root.optJSONObject("serverContent")
            if (content != null) {
                if (content.has("interrupted") && content.optBoolean("interrupted")) listener.onState("INTERRUPTED")
                val turn = content.optJSONObject("modelTurn")
                val parts = turn?.optJSONArray("parts")
                if (parts != null) for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    val inline = part.optJSONObject("inlineData")
                    if (inline != null) {
                        val mime = inline.optString("mimeType")
                        if (mime.startsWith("audio/pcm")) {
                            val data = inline.optString("data")
                            if (data.isNotEmpty()) listener.onAudio(Base64.decode(data, Base64.DEFAULT))
                        }
                    }
                    val text = part.optString("text")
                    if (text.isNotBlank()) listener.onTranscript("JARVIS", text, true)
                }
                content.optJSONObject("inputTranscription")?.optString("text")?.takeIf { it.isNotBlank() }?.let { listener.onTranscript("USER", it, true) }
                content.optJSONObject("outputTranscription")?.optString("text")?.takeIf { it.isNotBlank() }?.let { listener.onTranscript("JARVIS", it, true) }
                if (content.optBoolean("turnComplete")) listener.onState("THINKING")
            }
        } catch (_: Exception) { listener.onFailure("Received an unreadable server message. The session may need to be restarted.") }
    }
    fun sendAudio(pcm: ByteArray) {
        if (setupOk && !closed.get()) {
            val audio = JSONObject().put("mimeType", "audio/pcm;rate=16000").put("data", Base64.encodeToString(pcm, Base64.NO_WRAP))
            socket?.send(JSONObject().put("realtimeInput", JSONObject().put("audio", audio)).toString())
        }
    }
    fun close() {
        closed.set(true); setupOk = false
        socket?.close(1000, "User stopped session"); socket = null
        client.dispatcher.cancelAll()
    }
}
