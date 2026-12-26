package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import dev.supergooey.materialglass.components.GlassRadioButton
import dev.supergooey.materialglass.components.GlassRadioDefaults
import dev.supergooey.materialglass.components.GlassRadioGroup

private val Options = listOf("Small", "Medium", "Large", "Enormous")

/** The group, with its one traveling bead, or the same options as separate radio buttons. */
@Composable
fun RadioPlayground() {
    var selected by remember { mutableIntStateOf(1) }
    var grouped by remember { mutableStateOf(true) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Radio buttons",
        hint = "Tap an option, or slide over them.",
        defaultAppearance = GlassRadioDefaults.Appearance,
        defaultTintAlpha = GlassRadioDefaults.TintAlpha,
        controls = {
            SwitchControl("One bead for the group", grouped) { grouped = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val roleColors = role.colors()
        val colors = GlassRadioDefaults.colors(
            ringColor = roleColors.container,
            beadColor = roleColors.accent,
            outlineColor = roleColors.onContainer,
        )
        InlineIf(inline) {
            if (grouped) {
                GlassRadioGroup(
                    selectedIndex = selected,
                    onSelect = { selected = it },
                    count = Options.size,
                    enabled = enabled,
                    colors = colors,
                    appearance = tweaks.appearance,
                    tintAlpha = tweaks.tintAlpha,
                ) { Text(Options[it]) }
            } else {
                Column {
                    Options.forEachIndexed { i, option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassRadioButton(
                                selected = i == selected,
                                onClick = { selected = i },
                                enabled = enabled,
                                colors = colors,
                                appearance = tweaks.appearance,
                                tintAlpha = tweaks.tintAlpha,
                            )
                            Text(option, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
