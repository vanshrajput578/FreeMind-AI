package com.vansh.freemind.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.vansh.freemind.R

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        com.vansh.freemind.util.ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        findViewById<android.view.View>(R.id.settingsContainer)?.let {
            com.vansh.freemind.util.ThemeManager.applyDynamicBackground(it)
        }
    }
}
