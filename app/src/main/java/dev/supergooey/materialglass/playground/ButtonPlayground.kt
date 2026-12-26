package dev.supergooey.materialglass.playground

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.supergooey.materialglass.components.GlassButton
import dev.supergooey.materialglass.components.GlassButtonDefaults
import dev.supergooey.materialglass.components.GlassButtonSize

@Composable
fun ButtonPlayground() {
    var size by remember { mutableStateOf(GlassButtonSize.Medium) }
    var icon by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Button",
        hint = "Press it: it squishes and grows in place.",
        defaultAppearance = GlassButtonDefaults.appearance(size),
        defaultTintAlpha = GlassButtonDefaults.TintAlpha,
        controls = {
            ChipsControl("Size", GlassButtonSize.entries, size, { it.label }) { size = it }
            SwitchControl("Icon", icon) { icon = it }
            SwitchControl("Accent", accent) { accent = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        InlineIf(inline) {
            GlassButton(
                onClick = {},
                size = size,
                enabled = enabled,
                colors = GlassButtonDefaults.colors(
                    containerColor = if (accent) colors.accent else colors.container,
                    contentColor = if (accent) colors.onAccent else colors.onContainer,
                ),
                tintAlpha = tweaks.tintAlpha,
                appearance = tweaks.appearance,
                icon = if (icon) {
                    { Icon(Icons.Filled.Bolt, contentDescription = null) }
                } else {
                    null
                },
            ) { Text("Charge") }
        }
    }
}
