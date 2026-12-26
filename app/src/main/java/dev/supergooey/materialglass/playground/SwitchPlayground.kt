package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassSwitch
import dev.supergooey.materialglass.components.GlassSwitchDefaults

@Composable
fun SwitchPlayground() {
    var checked by remember { mutableStateOf(true) }
    var enabled by remember { mutableStateOf(true) }
    var icon by remember { mutableStateOf(false) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Switch",
        hint = "Tap it, or drag the bead across.",
        defaultAppearance = GlassSwitchDefaults.Appearance,
        defaultTintAlpha = GlassSwitchDefaults.TintAlpha,
        controls = {
            SwitchControl("Enabled", enabled) { enabled = it }
            SwitchControl("Icon on the bead", icon) { icon = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        InlineIf(inline) {
            GlassSwitch(
                checked = checked,
                onCheckedChange = { checked = it },
                enabled = enabled,
                colors = GlassSwitchDefaults.colors(
                    trackColor = colors.container,
                    checkedTrackColor = colors.accent,
                    thumbContentColor = colors.onAccent,
                    checkedThumbContentColor = colors.onContainer,
                ),
                appearance = tweaks.appearance,
                tintAlpha = tweaks.tintAlpha,
                thumbContent = if (icon) {
                    {
                        Icon(
                            if (checked) Icons.Filled.Check else Icons.Filled.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else {
                    null
                },
            )
        }
    }
}
