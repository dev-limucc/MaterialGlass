package dev.supergooey.materialglass.playground

import androidx.compose.runtime.Composable
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.glass.InlineGlass

/** [stage] as it is, or in [InlineGlass] as it would be in a list, to compare the two. */
@Composable
internal fun GlassScope.InlineIf(inline: Boolean, stage: @Composable GlassScope.() -> Unit) {
    if (inline) InlineGlass(stage) else stage()
}

@Composable
internal fun InlineControl(inline: Boolean, onInlineChange: (Boolean) -> Unit) {
    SwitchControl("Inline glass, as in a list", inline, onInlineChange)
}
