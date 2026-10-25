package com.jarvis.assistant

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ActivityScenario
import com.jarvis.assistant.ui.main.MainActivity
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LaunchSmokeTest {
    @Test fun homeScreenLaunches() { ActivityScenario.launch(MainActivity::class.java).use { } }
}
