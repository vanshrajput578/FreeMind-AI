package com.jarvis.assistant.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.security.crypto.MasterKey
import androidx.security.crypto.EncryptedSharedPreferences
import com.jarvis.assistant.data.model.JarvisSettings
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class AppPreferences(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(
        context, "jarvis_secure_prefs",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    fun load() = JarvisSettings(
        apiKey = prefs.getString("apiKey", "").orEmpty(),
        model = prefs.getString("model", "models/gemini-3.8-live").orEmpty(),
        voice = prefs.getString("voice", "Aoede").orEmpty(),
        personality = prefs.getString("personality", "Assistant Mode").orEmpty(),
        language = prefs.getString("language", "Auto").orEmpty(),
        userName = prefs.getString("userName", "Boss").orEmpty()
    )
    fun save(s: JarvisSettings, replaceKey: Boolean): Boolean {
        val e = prefs.edit().putString("model", s.model).putString("voice", s.voice)
            .putString("personality", s.personality).putString("language", s.language)
            .putString("userName", s.userName.ifBlank { "Boss" }.trim())
        if (replaceKey && s.apiKey.isNotBlank()) e.putString("apiKey", s.apiKey.trim())
        return e.commit()
    }
}
