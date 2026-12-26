package dev.supergooey.materialglass.scenes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassAssistChip
import dev.supergooey.materialglass.components.GlassBadge
import dev.supergooey.materialglass.components.GlassButton
import dev.supergooey.materialglass.components.GlassButtonDefaults
import dev.supergooey.materialglass.components.GlassButtonSize
import dev.supergooey.materialglass.components.GlassCheckbox
import dev.supergooey.materialglass.components.GlassFilterChip
import dev.supergooey.materialglass.components.GlassIconButton
import dev.supergooey.materialglass.components.GlassInputChip
import dev.supergooey.materialglass.components.GlassMenu
import dev.supergooey.materialglass.components.GlassMenuItem
import dev.supergooey.materialglass.components.GlassRadioButton
import dev.supergooey.materialglass.components.GlassRadioGroup
import dev.supergooey.materialglass.components.GlassRangeSlider
import dev.supergooey.materialglass.components.GlassSearchBar
import dev.supergooey.materialglass.components.GlassSegmentedControl
import dev.supergooey.materialglass.components.GlassSlider
import dev.supergooey.materialglass.components.GlassSnackbar
import dev.supergooey.materialglass.components.GlassStepper
import dev.supergooey.materialglass.components.GlassSwitch
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.ui.theme.ThemeSettings

private val Views = listOf("Day", "Week", "Month")

/**
 * The controls side by side, driven by one state like the rest of the lineup:
 * the switch, the checkbox, the filter chip and the menu's button all toggle
 * it. The search bar is above them and the snackbar below, over nothing.
 */
@Composable
internal fun GlassScope.ControlLineup(modifier: Modifier = Modifier) {
    var on by remember { mutableStateOf(false) }
    var view by remember { mutableIntStateOf(1) }
    var amount by remember { mutableFloatStateOf(0.4f) }
    var range by remember { mutableStateOf(0.25f..0.7f) }
    var guests by remember { mutableIntStateOf(2) }
    var searching by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val query = rememberTextFieldState()

    Box(modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            GlassSearchBar(
                expanded = searching,
                onExpandedChange = { searching = it },
                state = query,
                openDescription = "Search",
                closeDescription = "Close search",
                placeholder = "Search",
                anchor = Alignment.Start,
            ) { Icon(Icons.Filled.Search, contentDescription = null) }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassButton(onClick = {}, size = GlassButtonSize.Small) { Text("Button") }
                GlassButton(onClick = {}, size = GlassButtonSize.Small, colors = GlassButtonDefaults.accentColors()) { Text("Accent") }
                BadgedBox(badge = { GlassBadge(count = guests) }) {
                    GlassIconButton(onClick = {}, size = GlassButtonSize.Small) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications")
                    }
                }
            }
            GlassSegmentedControl(selectedIndex = view, onSelect = { view = it }, count = Views.size) { Text(Views[it]) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassFilterChip(selected = on, onSelectedChange = { on = it }) { Text("Filter") }
                GlassAssistChip(onClick = {}, leadingIcon = { Icon(Icons.Filled.Event, contentDescription = null) }) { Text("Assist") }
                GlassInputChip(selected = false, onClick = {}, onRemove = {}, removeDescription = "Remove") { Text("Input") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassRadioGroup(selectedIndex = view, onSelect = { view = it }, count = Views.size) { Text(Views[it]) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlassSwitch(checked = on, onCheckedChange = { on = it })
                    GlassCheckbox(checked = on, onCheckedChange = { on = it })
                    GlassRadioButton(selected = on, onClick = { on = true })
                }
            }
            GlassSlider(value = amount, onValueChange = { amount = it })
            GlassRangeSlider(
                value = range,
                onValueChange = { range = it },
                steps = 9,
                startDescription = "From",
                endDescription = "To",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassStepper(
                    value = guests,
                    onValueChange = { guests = it },
                    decreaseDescription = "Fewer",
                    increaseDescription = "More",
                    range = 0..120,
                )
                // Last in its row and in the column: its panel is over the rest.
                GlassMenu(
                    expanded = menu,
                    onExpandedChange = { menu = it },
                    items = listOf(
                        GlassMenuItem(if (on) "Turn off" else "Turn on", { on = !on }),
                        GlassMenuItem("Next color", ThemeSettings::nextSeed),
                        GlassMenuItem("Not now", {}, enabled = false),
                    ),
                    contentDescription = "More",
                ) { Icon(Icons.Filled.MoreVert, contentDescription = null) }
            }
        }
        GlassSnackbar(
            visible = on,
            message = "It's on",
            onDismiss = { on = false },
            actionLabel = "Undo",
            onAction = { on = false },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
    }
}
