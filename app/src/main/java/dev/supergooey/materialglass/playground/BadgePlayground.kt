package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassBadge
import dev.supergooey.materialglass.components.GlassBadgeDefaults
import dev.supergooey.materialglass.components.GlassIconButton

@Composable
fun BadgePlayground() {
    var count by remember { mutableIntStateOf(3) }
    var visible by remember { mutableStateOf(true) }
    var role by remember { mutableStateOf(ColorRole.Primary) }

    ComponentPlayground(
        title = "Badge",
        hint = "Tap the bell for one more; the envelope hides them.",
        defaultAppearance = GlassBadgeDefaults.Appearance,
        defaultTintAlpha = GlassBadgeDefaults.TintAlpha,
        controls = {
            SwitchControl("Visible", visible) { visible = it }
            ChipsControl("Count", listOf(1, 9, 42, 99, 100), count, { it.toString() }) { count = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val roleColors = role.colors()
        val colors = GlassBadgeDefaults.colors(roleColors.accent, roleColors.onAccent)
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            BadgedBox(
                badge = {
                    GlassBadge(
                        count = count,
                        visible = visible,
                        contentDescription = "$count notifications",
                        colors = colors,
                        appearance = tweaks.appearance,
                        tintAlpha = tweaks.tintAlpha,
                    )
                },
            ) {
                GlassIconButton(onClick = { count++ }, containerColor = roleColors.container, contentColor = roleColors.onContainer) {
                    Icon(Icons.Filled.Notifications, contentDescription = "One more")
                }
            }
            BadgedBox(
                badge = {
                    GlassBadge(
                        count = null,
                        visible = visible,
                        contentDescription = "New mail",
                        colors = colors,
                        appearance = tweaks.appearance,
                        tintAlpha = tweaks.tintAlpha,
                    )
                },
            ) {
                GlassIconButton(onClick = { visible = !visible }, containerColor = roleColors.container, contentColor = roleColors.onContainer) {
                    Icon(Icons.Filled.Mail, contentDescription = "Show or hide the badges")
                }
            }
        }
    }
}
