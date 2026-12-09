package com.findtrack.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.findtrack.app.ui.AppNav
import com.findtrack.app.ui.theme.FindTrackTheme
import com.findtrack.app.ui.theme.PageBg
import com.findtrack.app.ui.theme.ThemeMode

/**
 * Single-activity host for the whole app. The approved design is delivered
 * as a Compose UI inside this activity.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = FindTrackApp.graph.prefs
        setContent {
            // Light / Dark / System is a stored user choice (Settings → Appearance).
            val themeKey by prefs.themeMode.collectAsStateWithLifecycle(initialValue = "SYSTEM")
            FindTrackTheme(mode = ThemeMode.fromKey(themeKey)) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PageBg
                ) {
                    AppNav()
                }
            }
        }
    }
}
