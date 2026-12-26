package dev.supergooey.materialglass.scenes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassButton
import dev.supergooey.materialglass.components.GlassButtonDefaults
import dev.supergooey.materialglass.components.GlassCheckbox
import dev.supergooey.materialglass.components.GlassRadioGroup
import dev.supergooey.materialglass.components.GlassSegmentedControl
import dev.supergooey.materialglass.components.GlassSlider
import dev.supergooey.materialglass.components.GlassStepper
import dev.supergooey.materialglass.components.GlassSwitch
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.InlineGlass
import dev.supergooey.materialglass.ui.theme.SharedTheme
import kotlin.math.roundToInt

private val Sorts = listOf("Newest first", "Oldest first", "By name")

/**
 * The controls where the overlay can't go: in the rows of a settings list.
 * All the glass in the list is inline, drawn in place with a backdrop its
 * component describes; only the button floating above it is captured glass.
 */
@Composable
fun InListScene() {
    val switches = remember { mutableStateListOf(true, false, true, false, false, true) }
    val checks = remember { mutableStateListOf(true, false, false, true) }
    var sort by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(0.6f) }
    var size by remember { mutableFloatStateOf(3f) }
    var copies by remember { mutableIntStateOf(1) }
    var view by remember { mutableIntStateOf(0) }
    val bars = WindowInsets.systemBars.asPaddingValues()

    SharedTheme {
        GlassScope(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        top = bars.calculateTopPadding() + 24.dp,
                        bottom = bars.calculateBottomPadding() + 112.dp,
                    ),
                ) {
                    item {
                        Text(
                            "Settings",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 16.dp),
                        )
                    }
                    item {
                        InlineGlass {
                            GlassSegmentedControl(
                                selectedIndex = view,
                                onSelect = { view = it },
                                count = 2,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(if (it == 0) "Everyone" else "Only me") }
                        }
                    }
                    items(switches.size) { i ->
                        // The row is what's toggled, so the switch only shows it.
                        ListRow(
                            "Switch ${i + 1}",
                            Modifier.toggleable(switches[i], role = Role.Switch) { switches[i] = it },
                        ) { InlineGlass { GlassSwitch(checked = switches[i], onCheckedChange = null) } }
                    }
                    item {
                        ListRow("Volume")
                        InlineGlass { GlassSlider(value = volume, onValueChange = { volume = it }) }
                    }
                    item {
                        ListRow("Text size ${size.roundToInt()}")
                        InlineGlass { GlassSlider(value = size, onValueChange = { size = it }, valueRange = 1f..6f, steps = 4) }
                    }
                    item { ListRow("Sort") }
                    item {
                        InlineGlass {
                            GlassRadioGroup(
                                selectedIndex = sort,
                                onSelect = { sort = it },
                                count = Sorts.size,
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text(Sorts[it]) }
                        }
                    }
                    items(checks.size) { i ->
                        ListRow(
                            "Checkbox ${i + 1}",
                            Modifier.toggleable(checks[i], role = Role.Checkbox) { checks[i] = it },
                        ) { InlineGlass { GlassCheckbox(checked = checks[i], onCheckedChange = null) } }
                    }
                    item {
                        ListRow("Copies") {
                            InlineGlass {
                                GlassStepper(
                                    value = copies,
                                    onValueChange = { copies = it },
                                    decreaseDescription = "Fewer copies",
                                    increaseDescription = "More copies",
                                    range = 1..20,
                                )
                            }
                        }
                    }
                    items(12) { i -> ListRow("Row ${i + 1}") }
                }
                GlassButton(
                    onClick = {},
                    colors = GlassButtonDefaults.accentColors(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bars.calculateBottomPadding() + 24.dp),
                ) { Text("Save") }
            }
        }
    }
}

@Composable
private fun ListRow(title: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}
