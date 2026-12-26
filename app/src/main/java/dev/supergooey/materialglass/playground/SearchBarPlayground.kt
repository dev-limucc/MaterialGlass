package dev.supergooey.materialglass.playground

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassSearchBar
import dev.supergooey.materialglass.components.GlassSearchBarDefaults

private enum class SearchAnchor(val label: String, val alignment: Alignment.Horizontal) {
    Start("Start", Alignment.Start),
    Center("Center", Alignment.CenterHorizontally),
    End("End", Alignment.End),
}

@Composable
fun SearchBarPlayground() {
    var expanded by remember { mutableStateOf(false) }
    var anchor by remember { mutableStateOf(SearchAnchor.End) }
    var role by remember { mutableStateOf(ColorRole.Primary) }
    val text = rememberTextFieldState()

    ComponentPlayground(
        title = "Search bar",
        hint = "Tap the button: it unrolls, and its close button buds off.",
        defaultAppearance = GlassSearchBarDefaults.Appearance,
        defaultTintAlpha = GlassSearchBarDefaults.TintAlpha,
        controls = {
            SwitchControl("Open", expanded) { expanded = it }
            ChipsControl("Button at", SearchAnchor.entries, anchor, { it.label }) { anchor = it }
            RoleControl(role) { role = it }
        },
    ) { tweaks ->
        val colors = role.colors()
        GlassSearchBar(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            state = text,
            openDescription = "Search",
            closeDescription = "Close search",
            modifier = Modifier.padding(horizontal = 24.dp).widthIn(max = 480.dp),
            placeholder = "Search notes",
            anchor = anchor.alignment,
            colors = GlassSearchBarDefaults.colors(
                containerColor = colors.container,
                contentColor = colors.onContainer,
                cursorColor = colors.accent,
                closeContainerColor = colors.accent,
                closeContentColor = colors.onAccent,
            ),
            appearance = tweaks.appearance,
            tintAlpha = tweaks.tintAlpha,
        ) { Icon(Icons.Filled.Search, contentDescription = null) }
    }
}
