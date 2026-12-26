package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ViewDay
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassSegmentedControl
import dev.supergooey.materialglass.components.GlassSegmentedControlDefaults

private val Labels = listOf("List", "Grid", "Map", "Feed")
private val SegmentIcons = listOf(Icons.AutoMirrored.Filled.ViewList, Icons.Filled.GridView, Icons.Filled.Map, Icons.Filled.ViewDay)

private enum class SegmentContent(val label: String) { Labels("Labels"), Icons("Icons"), Both("Both") }

@Composable
fun SegmentedControlPlayground() {
    var selected by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(3) }
    var content by remember { mutableStateOf(SegmentContent.Labels) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Segmented control",
        hint = "Tap a segment, or slide across them.",
        defaultAppearance = GlassSegmentedControlDefaults.Appearance,
        defaultTintAlpha = GlassSegmentedControlDefaults.TintAlpha,
        controls = {
            ChipsControl("Segments", (2..Labels.size).toList(), count, { it.toString() }) {
                count = it
                selected = selected.coerceAtMost(it - 1)
            }
            ChipsControl("Content", SegmentContent.entries, content, { it.label }) { content = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        InlineIf(inline) {
            GlassSegmentedControl(
                selectedIndex = selected,
                onSelect = { selected = it },
                count = count,
                enabled = enabled,
                colors = GlassSegmentedControlDefaults.colors(
                    containerColor = colors.container,
                    contentColor = colors.onContainer,
                    selectedContainerColor = colors.accent,
                    selectedContentColor = colors.onAccent,
                ),
                appearance = tweaks.appearance,
                tintAlpha = tweaks.tintAlpha,
            ) { i ->
                if (content != SegmentContent.Labels) {
                    Icon(
                        SegmentIcons[i],
                        contentDescription = if (content == SegmentContent.Icons) Labels[i] else null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (content != SegmentContent.Icons) Text(Labels[i], maxLines = 1)
            }
        }
    }
}
