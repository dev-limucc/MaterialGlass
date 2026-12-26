package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassButton
import dev.supergooey.materialglass.components.GlassSnackbar
import dev.supergooey.materialglass.components.GlassSnackbarDefaults
import dev.supergooey.materialglass.components.GlassSnackbarHost
import kotlinx.coroutines.launch

/** On the open switch to look at it for as long as you like, and through a host with the button. */
@Composable
fun SnackbarPlayground() {
    var visible by remember { mutableStateOf(false) }
    var action by remember { mutableStateOf(true) }
    var long by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }
    val host = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val message = if (long) "Couldn't reach the server, so your changes are only on this phone for now." else "Note archived"

    ComponentPlayground(
        title = "Snackbar",
        hint = "Archive shows it for a few seconds; Pin keeps it.",
        defaultAppearance = GlassSnackbarDefaults.Appearance,
        defaultTintAlpha = GlassSnackbarDefaults.TintAlpha,
        alignment = StageAlignment.Bottom,
        controls = {
            SwitchControl("Pinned open", visible) { visible = it }
            SwitchControl("Action", action) { action = it }
            SwitchControl("Long message", long) { long = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val roleColors = role.colors()
        val colors = GlassSnackbarDefaults.colors(
            containerColor = roleColors.container,
            contentColor = roleColors.onContainer,
            actionContainerColor = roleColors.accent,
            actionContentColor = roleColors.onAccent,
        )
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(48.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    onClick = {
                        visible = false
                        scope.launch {
                            host.showSnackbar(message, if (action) "Undo" else null, duration = SnackbarDuration.Short)
                        }
                    },
                ) { Text("Archive") }
                GlassButton(onClick = { visible = !visible }) { Text("Pin") }
            }
            // Keeps its place while there's nothing in it, so the buttons stay put.
            Box(Modifier.heightIn(min = GlassSnackbarDefaults.MinHeight), contentAlignment = Alignment.Center) {
                GlassSnackbarHost(host, colors = colors, appearance = tweaks.appearance, tintAlpha = tweaks.tintAlpha)
                GlassSnackbar(
                    visible = visible,
                    message = message,
                    onDismiss = { visible = false },
                    actionLabel = if (action) "Undo" else null,
                    onAction = { visible = false },
                    colors = colors,
                    appearance = tweaks.appearance,
                    tintAlpha = tweaks.tintAlpha,
                )
            }
        }
    }
}
