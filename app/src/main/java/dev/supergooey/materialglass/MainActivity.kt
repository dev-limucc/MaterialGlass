package dev.supergooey.materialglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.supergooey.materialglass.scenes.LandingScreen
import dev.supergooey.materialglass.scenes.sceneContent
import dev.supergooey.materialglass.ui.theme.MaterialGlassTheme
import dev.supergooey.materialglass.ui.theme.ThemeSettings

private const val EXTRA_SCENE = "scene"
private const val EXTRA_DARK = "dark"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // `--ez dark true` starts the pages in dark.
        if (savedInstanceState == null && intent.hasExtra(EXTRA_DARK)) {
            ThemeSettings.dark = intent.getBooleanExtra(EXTRA_DARK, false)
        }
        setContent {
            MaterialGlassTheme {
                // `adb shell am start ... --es scene Photos` opens straight
                // into a prototype or component page (by its enum name),
                // skipping the landing screen.
                var current by rememberSaveable {
                    mutableStateOf(intent.getStringExtra(EXTRA_SCENE)?.takeIf { sceneContent(it) != null })
                }
                val content = current?.let(::sceneContent)
                if (content == null) {
                    LandingScreen(onOpen = { current = it })
                } else {
                    BackHandler { current = null }
                    content()
                }
            }
        }
    }
}
