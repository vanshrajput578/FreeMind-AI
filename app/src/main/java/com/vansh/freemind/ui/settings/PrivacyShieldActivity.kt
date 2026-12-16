package com.vansh.freemind.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.vansh.freemind.databinding.ActivityPrivacyShieldBinding
import com.vansh.freemind.util.ThemeManager
import com.vansh.freemind.security.DeveloperInfo

class PrivacyShieldActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPrivacyShieldBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityPrivacyShieldBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ThemeManager.applyDynamicBackground(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnJoinOfficialTelegram.setOnClickListener {
            openUrl(DeveloperInfo.TELEGRAM_URL)
        }

        binding.btnJoinTelegram.setOnClickListener {
            openUrl(DeveloperInfo.TELEGRAM_URL)
        }

        binding.btnJoinInstagram.setOnClickListener {
            openUrl(DeveloperInfo.INSTAGRAM_URL)
        }

        binding.btnJoinYoutube.setOnClickListener {
            openUrl(DeveloperInfo.YOUTUBE_URL)
        }
    }

    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
