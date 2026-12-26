package dev.supergooey.materialglass.playground

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.supergooey.materialglass.components.GlassMenu
import dev.supergooey.materialglass.components.GlassMenuDefaults
import dev.supergooey.materialglass.components.GlassMenuDirection
import dev.supergooey.materialglass.components.GlassMenuItem

@Composable
fun MenuPlayground() {
    var expanded by remember { mutableStateOf(false) }
    var direction by remember { mutableStateOf(GlassMenuDirection.Auto) }
    var count by remember { mutableIntStateOf(4) }
    var role by remember { mutableStateOf(ColorRole.Primary) }
    var last by remember { mutableStateOf("Nothing yet") }

    ComponentPlayground(
        title = "Menu",
        hint = "Tap an item, or slide over the panel and let go.",
        defaultAppearance = GlassMenuDefaults.Appearance,
        defaultTintAlpha = GlassMenuDefaults.PanelTintAlpha,
        controls = {
            SwitchControl("Open", expanded) { expanded = it }
            Text("Picked: $last", style = MaterialTheme.typography.bodyMedium)
            ChipsControl("Direction", GlassMenuDirection.entries, direction, { it.name }) { direction = it }
            ChipsControl("Items", (2..4).toList(), count, { it.toString() }) { count = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        GlassMenu(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            items = listOf(
                GlassMenuItem("Share", { last = "Share" }) { Icon(Icons.Filled.Share, contentDescription = null) },
                GlassMenuItem("Duplicate", { last = "Duplicate" }) { Icon(Icons.Filled.ContentCopy, contentDescription = null) },
                GlassMenuItem("Move", { last = "Move" }, enabled = false) { Icon(Icons.Filled.Folder, contentDescription = null) },
                GlassMenuItem("Delete", { last = "Delete" }) { Icon(Icons.Filled.Delete, contentDescription = null) },
            ).take(count),
            contentDescription = "More options",
            direction = direction,
            colors = GlassMenuDefaults.colors(
                buttonColor = colors.container,
                buttonContentColor = colors.onContainer,
                openButtonColor = colors.accent,
                openButtonContentColor = colors.onAccent,
                panelColor = colors.container,
                itemContentColor = colors.onContainer,
                highlightColor = colors.onContainer.copy(alpha = 0.12f),
            ),
            appearance = tweaks.appearance,
            panelTintAlpha = tweaks.tintAlpha,
        ) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
    }
}
