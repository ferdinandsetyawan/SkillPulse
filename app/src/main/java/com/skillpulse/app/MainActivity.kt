package com.skillpulse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.ui.navigation.SkillPulseNavGraph
import com.skillpulse.app.ui.theme.SkillPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SkillPulseApp).container
        setContent {
            val isDarkMode by container.settingsRepository.isDarkMode.collectAsStateWithLifecycle()
            SkillPulseTheme(darkTheme = isDarkMode) {
                SkillPulseNavGraph(container = container)
            }
        }
    }
}
