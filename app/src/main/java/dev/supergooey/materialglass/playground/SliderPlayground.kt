package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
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
import dev.supergooey.materialglass.components.GlassRangeSlider
import dev.supergooey.materialglass.components.GlassSlider
import dev.supergooey.materialglass.components.GlassSliderDefaults
import kotlin.math.roundToInt

@Composable
fun SliderPlayground() {
    var value by remember { mutableFloatStateOf(40f) }
    var range by remember { mutableStateOf(20f..70f) }
    var steps by remember { mutableIntStateOf(0) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Slider",
        hint = "Hold the bead: it clears into a lens over the rail.",
        defaultAppearance = GlassSliderDefaults.ThumbAppearance,
        controls = {
            ChipsControl("Steps", listOf(0, 4, 9), steps, { if (it == 0) "None" else it.toString() }) { steps = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val roleColors = role.colors()
        val colors = GlassSliderDefaults.colors(
            activeTrackColor = roleColors.accent,
            inactiveTrackColor = roleColors.container,
            activeTickColor = roleColors.onAccent,
            inactiveTickColor = roleColors.onContainer,
        )
        InlineIf(inline) {
            Column(
                modifier = Modifier.widthIn(max = 360.dp).padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("${value.roundToInt()}", color = MaterialTheme.colorScheme.onSurface)
                GlassSlider(
                    value = value,
                    onValueChange = { value = it },
                    valueRange = 0f..100f,
                    steps = steps,
                    enabled = enabled,
                    colors = colors,
                    thumbAppearance = tweaks.appearance,
                )
                Text(
                    "${range.start.roundToInt()} to ${range.endInclusive.roundToInt()}",
                    color = MaterialTheme.colorScheme.onSurface,
                )
                GlassRangeSlider(
                    value = range,
                    onValueChange = { range = it },
                    valueRange = 0f..100f,
                    steps = steps,
                    enabled = enabled,
                    startDescription = "From",
                    endDescription = "To",
                    colors = colors,
                    thumbAppearance = tweaks.appearance,
                )
            }
        }
    }
}
