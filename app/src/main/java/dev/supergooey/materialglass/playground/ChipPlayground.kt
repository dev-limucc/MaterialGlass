package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassAssistChip
import dev.supergooey.materialglass.components.GlassChipDefaults
import dev.supergooey.materialglass.components.GlassFilterChip
import dev.supergooey.materialglass.components.GlassInputChip

private val Filters = listOf("Unread", "Starred", "With files")

/** The three kinds of chip, one row each. */
@Composable
fun ChipPlayground() {
    var filters by remember { mutableStateOf(setOf(1)) }
    val people = remember { mutableStateListOf("Ada", "Grace", "Linus") }
    var picked by remember { mutableStateOf<String?>("Ada") }
    var icons by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Chips",
        hint = "Filters toggle, the middle ones act, people can be removed.",
        defaultAppearance = GlassChipDefaults.Appearance,
        defaultTintAlpha = GlassChipDefaults.TintAlpha,
        controls = {
            SwitchControl("Icons on the filters", icons) { icons = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val roleColors = role.colors()
        val colors = GlassChipDefaults.colors(
            containerColor = roleColors.container,
            contentColor = roleColors.onContainer,
            selectedContainerColor = roleColors.accent,
            selectedContentColor = roleColors.onAccent,
        )
        InlineIf(inline) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Filters.forEachIndexed { i, filter ->
                        GlassFilterChip(
                            selected = i in filters,
                            onSelectedChange = { filters = if (it) filters + i else filters - i },
                            enabled = enabled,
                            leadingIcon = if (icons) {
                                { Icon(Icons.AutoMirrored.Filled.Label, contentDescription = null) }
                            } else {
                                null
                            },
                            colors = colors,
                            appearance = tweaks.appearance,
                            tintAlpha = tweaks.tintAlpha,
                        ) { Text(filter, maxLines = 1) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassAssistChip(
                        onClick = {},
                        enabled = enabled,
                        leadingIcon = { Icon(Icons.Filled.Event, contentDescription = null) },
                        colors = colors,
                        appearance = tweaks.appearance,
                        tintAlpha = tweaks.tintAlpha,
                    ) { Text("Add to calendar", maxLines = 1) }
                    // Brings back whoever was removed.
                    GlassAssistChip(
                        onClick = {
                            people.clear()
                            people.addAll(listOf("Ada", "Grace", "Linus"))
                        },
                        enabled = enabled,
                        colors = colors,
                        appearance = tweaks.appearance,
                        tintAlpha = tweaks.tintAlpha,
                    ) { Text("Everyone", maxLines = 1) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    people.forEach { person ->
                        GlassInputChip(
                            selected = person == picked,
                            onClick = { picked = if (picked == person) null else person },
                            onRemove = { people.remove(person) },
                            removeDescription = "Remove $person",
                            enabled = enabled,
                            colors = colors,
                            appearance = tweaks.appearance,
                            tintAlpha = tweaks.tintAlpha,
                        ) { Text(person, maxLines = 1) }
                    }
                }
            }
        }
    }
}
