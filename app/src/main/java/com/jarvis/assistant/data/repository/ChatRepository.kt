package com.jarvis.assistant.data.repository

import android.content.Context
import com.jarvis.assistant.data.model.ChatMessage
import org.json.JSONArray
import org.json.JSONObject

class ChatRepository(context: Context) {
    private val prefs = context.getSharedPreferences("jarvis_history", Context.MODE_PRIVATE)
    @Synchronized fun all(): List<ChatMessage> {
        val arr = runCatching { JSONArray(prefs.getString("messages", "[]")) }.getOrDefault(JSONArray())
        return (0 until arr.length()).mapNotNull { i -> runCatching {
            val o = arr.getJSONObject(i); ChatMessage(o.getLong("id"), o.getString("role"), o.getString("text"), o.getLong("timestamp"))
        }.getOrNull() }
    }
    @Synchronized fun add(role: String, text: String) {
        if (text.isBlank()) return
        val list = all().takeLast(299).toMutableList()
        list.add(ChatMessage(System.currentTimeMillis(), role, text, System.currentTimeMillis()))
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("id", it.id).put("role", it.role).put("text", it.text).put("timestamp", it.timestamp)) }
        prefs.edit().putString("messages", arr.toString()).apply()
    }
    fun clear() { prefs.edit().remove("messages").apply() }
}
