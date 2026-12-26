package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassCheckbox
import dev.supergooey.materialglass.components.GlassCheckboxDefaults
import dev.supergooey.materialglass.components.GlassTriStateCheckbox

private val Toppings = listOf("Olives", "Basil", "Chili")

/** A parent checkbox over three: all, none, or a dash for some. */
@Composable
fun CheckboxPlayground() {
    var checked by remember { mutableStateOf(setOf(0)) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Checkbox",
        hint = "The top one follows the others: a tick, a dash or nothing.",
        defaultAppearance = GlassCheckboxDefaults.Appearance,
        defaultTintAlpha = GlassCheckboxDefaults.TintAlpha,
        controls = {
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        val boxColors = GlassCheckboxDefaults.colors(
            containerColor = colors.container,
            checkedContainerColor = colors.accent,
            outlineColor = colors.onContainer,
            markColor = colors.onAccent,
        )
        InlineIf(inline) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassTriStateCheckbox(
                        state = when (checked.size) {
                            0 -> ToggleableState.Off
                            Toppings.size -> ToggleableState.On
                            else -> ToggleableState.Indeterminate
                        },
                        onClick = {
                            checked = if (checked.size == Toppings.size) emptySet() else Toppings.indices.toSet()
                        },
                        enabled = enabled,
                        colors = boxColors,
                        appearance = tweaks.appearance,
                        tintAlpha = tweaks.tintAlpha,
                    )
                    Text("Everything", color = MaterialTheme.colorScheme.onSurface)
                }
                Toppings.forEachIndexed { i, topping ->
                    Row(Modifier.padding(start = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassCheckbox(
                            checked = i in checked,
                            onCheckedChange = { checked = if (it) checked + i else checked - i },
                            enabled = enabled,
                            colors = boxColors,
                            appearance = tweaks.appearance,
                            tintAlpha = tweaks.tintAlpha,
                        )
                        Text(topping, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
