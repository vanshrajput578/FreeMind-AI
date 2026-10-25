package com.jarvis.assistant.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.audio.AudioPlayer
import com.jarvis.assistant.audio.AudioRecorder
import com.jarvis.assistant.data.local.AppPreferences
import com.jarvis.assistant.data.model.*
import com.jarvis.assistant.data.repository.ChatRepository
import com.jarvis.assistant.network.GeminiLiveWebSocket
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow\nimport kotlinx.coroutines.selects.select
import java.util.concurrent.atomic.AtomicBoolean

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val preferences = AppPreferences(app)
    val settings get() = preferences.load()
    private val history = ChatRepository(app)
    private val mutable = MutableStateFlow(UiState())
    val uiState = mutable.asStateFlow()
    private var live: GeminiLiveWebSocket? = null
    private var recorder: AudioRecorder? = null
    private var player: AudioPlayer? = null
    private val busy = AtomicBoolean(false)
    private var audioJob: Job? = null
    fun toggleMute() { val m = !mutable.value.muted; mutable.value = mutable.value.copy(muted=m); recorder?.setMuted(m) }
    fun transcriptHistory() = history.all()
    fun clearHistory() = history.clear()
    fun start() {
        if (!busy.compareAndSet(false, true)) return
        viewModelScope.launch {
            mutable.value = UiState(AssistantState.CONNECTING, mutable.value.muted, "Connecting to Gemini…")
            val s = preferences.load()
            if (s.apiKey.isBlank()) { mutable.value = UiState(AssistantState.ERROR, message="Add your Gemini API key in Settings."); busy.set(false); return@launch }
            try {
                player = AudioPlayer().also { it.start(viewModelScope) }
                val p = player!!
                val rec = AudioRecorder()
                val ws = GeminiLiveWebSocket(object : GeminiLiveWebSocket.Listener {
                    override fun onReady() { mutable.value = UiState(AssistantState.LISTENING, mutable.value.muted, "Live session ready") }
                    override fun onState(state: String) {
                        when(state) {
                            "LISTENING" -> mutable.value = mutable.value.copy(state=AssistantState.LISTENING, message="Listening")
                            "THINKING" -> mutable.value = mutable.value.copy(state=AssistantState.THINKING, message="Processing response")
                            "SPEAKING" -> mutable.value = mutable.value.copy(state=AssistantState.SPEAKING, message="JARVIS speaking")
                            "INTERRUPTED" -> { p.flushAndClear(); mutable.value = mutable.value.copy(state=AssistantState.LISTENING, message="Listening") }
                        }
                    }
                    override fun onAudio(pcm: ByteArray) { p.enqueue(pcm); mutable.value = mutable.value.copy(state=AssistantState.SPEAKING, message="JARVIS speaking") }
                    override fun onTranscript(role: String, text: String, final: Boolean) { history.add(role, text) }
                    override fun onFailure(message: String) { mutable.value = UiState(AssistantState.ERROR, mutable.value.muted, message) }
                    override fun onGoAway() { mutable.value = UiState(AssistantState.RECONNECTING, mutable.value.muted, "Session ending; reconnect by restarting") }
                })
                live = ws
                ws.connect(s.apiKey, s.model, s.voice, systemPrompt(s))
                recorder = rec
                rec.setMuted(mutable.value.muted)
                rec.start(viewModelScope)
                audioJob = viewModelScope.launch {
                    while (isActive) {
                        select<Unit> {
                            rec.chunks.onReceive { ws.sendAudio(it) }
                            rec.levels.onReceive { /* amplitude is consumed by the UI through visualizer bridge in the Activity */ }
                        }
                    }
                }
            } catch (e: Exception) {
                live?.close(); live = null
                recorder?.stop(); recorder = null
                player?.stop(); player = null
                mutable.value = UiState(AssistantState.ERROR, mutable.value.muted, e.message ?: "Could not start the live session.")
                busy.set(false)
            }
        }
    }
    fun stop() {
        viewModelScope.launch {
            audioJob?.cancelAndJoin(); audioJob = null
            live?.close(); live = null
            recorder?.stop(); recorder = null
            player?.stop(); player = null
            busy.set(false)
            mutable.value = UiState(AssistantState.IDLE, mutable.value.muted, "Session stopped")
        }
    }
    private fun systemPrompt(s: JarvisSettings): String {
        val tone = when(s.personality) { "Friendly" -> "Conversational, relaxed and natural."; "Helpful" -> "Detailed when useful, clear and step-oriented."; else -> "Concise, intelligent, composed and professional." }
        val lang = when(s.language) { "English" -> "Respond in English."; "Hinglish" -> "Use natural Hindi/Hinglish code-switching."; else -> "Match the user's language." }
        return "You are JARVIS Assistant, a conversational voice AI. Address the user as ${s.userName.ifBlank { "Boss" }} naturally. $tone $lang Keep spoken replies clear. You cannot control Android, launch apps, send messages, place calls, access contacts, control Bluetooth/Wi-Fi or operate hardware. Explain limits and never claim an action you did not perform."
    }
    override fun onCleared() { live?.close(); viewModelScope.launch { recorder?.stop(); player?.stop() }; super.onCleared() }
}
