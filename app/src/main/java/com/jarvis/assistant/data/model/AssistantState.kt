package com.jarvis.assistant.data.model

enum class AssistantState { IDLE, CONNECTING, LISTENING, THINKING, SPEAKING, RECONNECTING, ERROR }
data class UiState(val state: AssistantState = AssistantState.IDLE, val muted: Boolean = false, val message: String = "Ready")
data class JarvisSettings(val apiKey: String = "", val model: String = "models/gemini-3.8-live", val voice: String = "Aoede", val personality: String = "Assistant Mode", val language: String = "Auto", val userName: String = "Boss")
