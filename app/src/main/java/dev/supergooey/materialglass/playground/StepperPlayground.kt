package dev.supergooey.materialglass.playground

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.supergooey.materialglass.components.GlassStepper
import dev.supergooey.materialglass.components.GlassStepperDefaults

@Composable
fun StepperPlayground() {
    var value by remember { mutableIntStateOf(2) }
    var step by remember { mutableIntStateOf(1) }
    var enabled by remember { mutableStateOf(true) }
    var inline by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Stepper",
        hint = "Press a side, or hold it to keep going.",
        defaultAppearance = GlassStepperDefaults.Appearance,
        defaultTintAlpha = GlassStepperDefaults.TintAlpha,
        controls = {
            ChipsControl("Step", listOf(1, 5, 10), step, { it.toString() }) { step = it }
            SwitchControl("Enabled", enabled) { enabled = it }
            InlineControl(inline) { inline = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        InlineIf(inline) {
            GlassStepper(
                value = value,
                onValueChange = { value = it },
                decreaseDescription = "Fewer guests",
                increaseDescription = "More guests",
                range = 0..99,
                step = step,
                enabled = enabled,
                colors = GlassStepperDefaults.colors(
                    buttonColor = colors.accent,
                    buttonContentColor = colors.onAccent,
                    valueColor = colors.container,
                    valueContentColor = colors.onContainer,
                ),
                appearance = tweaks.appearance,
                tintAlpha = tweaks.tintAlpha,
            )
        }
    }
}
