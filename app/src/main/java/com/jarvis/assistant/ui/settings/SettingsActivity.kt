package com.jarvis.assistant.ui.settings

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.jarvis.assistant.data.local.AppPreferences
import com.jarvis.assistant.data.model.JarvisSettings
import com.jarvis.assistant.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    private lateinit var b: ActivitySettingsBinding
    private lateinit var prefs: AppPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySettingsBinding.inflate(layoutInflater); setContentView(b.root)
        prefs = AppPreferences(this)
        val s = prefs.load()
        val models = listOf("Gemini 3.8 Live" to "models/gemini-3.8-live", "Gemini 3.8 Live Extended Thinking" to "models/gemini-3.8-live-extended-thinking", "Gemini 3.1 Flash Live (legacy preview)" to "models/gemini-3.1-flash-live-preview")
        val voices = listOf("Aoede", "Charon", "Kore", "Fenrir", "Puck", "Leda", "Orus", "Zephyr")
        val personalities = listOf("Assistant Mode", "Friendly", "Helpful")
        val languages = listOf("Auto", "English", "Hinglish")
        fun spinner(sp: android.widget.Spinner, data: List<String>, current: String) {
            sp.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, data)
            sp.setSelection(data.indexOf(current).coerceAtLeast(0))
        }
        spinner(b.modelSpinner, models.map { it.first }, models.firstOrNull { it.second == s.model }?.first ?: models[0].first)
        spinner(b.voiceSpinner, voices, s.voice)
        spinner(b.personalitySpinner, personalities, s.personality)
        spinner(b.languageSpinner, languages, s.language)
        b.nameInput.setText(s.userName.takeUnless { it == "Boss" }.orEmpty())
        b.apiKeyInput.hint = if (s.apiKey.isNotBlank()) "Credential saved — enter new key to replace" else "Paste Gemini API key"
        b.saveButton.setOnClickListener {
            val key = b.apiKeyInput.text?.toString().orEmpty().trim()
            if (s.apiKey.isBlank() && key.isBlank()) {
                b.keyLayout.error = "A Gemini API key is required for live sessions"
                return@setOnClickListener
            }
            b.keyLayout.error = null
            val modelLabel = b.modelSpinner.selectedItem.toString()
            val model = models.first { it.first == modelLabel }.second
            val updated = JarvisSettings(
                apiKey = key, model = model, voice = b.voiceSpinner.selectedItem.toString(),
                personality = b.personalitySpinner.selectedItem.toString(),
                language = b.languageSpinner.selectedItem.toString(),
                userName = b.nameInput.text?.toString().orEmpty().trim().ifBlank { "Boss" }
            )
            if (prefs.save(updated, key.isNotBlank())) {
                Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show(); finish()
            } else Toast.makeText(this, "Could not save settings. Try again.", Toast.LENGTH_LONG).show()
        }
    }
}
