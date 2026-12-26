package dev.supergooey.materialglass.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import dev.supergooey.materialglass.components.GlassStepper
import dev.supergooey.materialglass.glass.GlassCorners
import dev.supergooey.materialglass.glass.GlassScope
import dev.supergooey.materialglass.motion.GlassBezier
import dev.supergooey.materialglass.motion.GlassMotion
import dev.supergooey.materialglass.motion.GlassSpring
import dev.supergooey.materialglass.ui.theme.SharedTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Names = GlassMotion.springs.keys.toList()

/**
 * Every spring in [GlassMotion] with the cubic-bezier fitted to it: both
 * curves over each other, the numbers, and a bead run by each.
 */
@Composable
fun MotionScene() {
    var index by remember { mutableIntStateOf(Names.indexOf("SelectionLeading")) }
    val name = Names[index]
    val spring = GlassMotion.springs.getValue(name)
    val bezier = remember(spring) { spring.bezier }
    val error = remember(spring) { spring.bezierError }
    val bars = WindowInsets.systemBars.asPaddingValues()

    // Out and back on the two versions of the same motion, side by side.
    val real = remember { Animatable(0f) }
    val stand = remember { Animatable(0f) }
    LaunchedEffect(name) {
        real.snapTo(0f)
        stand.snapTo(0f)
        var target = 1f
        while (true) {
            delay(500)
            coroutineScope {
                launch { real.animateTo(target, spring.spec()) }
                launch { stand.animateTo(target, bezier.spec()) }
            }
            target = 1f - target
        }
    }

    SharedTheme {
        GlassScope(Modifier.fillMaxSize()) {
            DotGrid(dotColor = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bars)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                    GlassStepper(
                        value = index + 1,
                        onValueChange = { index = it - 1 },
                        decreaseDescription = "Previous spring",
                        increaseDescription = "Next spring",
                        range = 1..Names.size,
                    )
                }
                Curves(spring, bezier, Modifier.fillMaxWidth().height(260.dp))
                Text(
                    "spring(${spring.dampingRatio}, ${spring.stiffness})\n${bezier.css}, ${bezier.durationMillis} ms\n" +
                        "furthest apart: %.1f%% of the way".format(error * 100),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Runner("Spring", { real.value }, MaterialTheme.colorScheme.primary)
                Runner("Cubic-bezier", { stand.value }, MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}

@Composable
private fun Curves(spring: GlassSpring, bezier: GlassBezier, modifier: Modifier) {
    val springColor = MaterialTheme.colorScheme.primary
    val bezierColor = MaterialTheme.colorScheme.tertiary
    val axis = MaterialTheme.colorScheme.outline
    val spans = maxOf(spring.durationMillis, bezier.durationMillis)
    Canvas(modifier.background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(24.dp)).padding(20.dp)) {
        // The end of the travel is a third of the way down, with room for the overshoot.
        fun y(value: Float) = size.height - value * size.height / 1.3f
        fun curve(at: (millis: Float) -> Float) = Path().apply {
            for (i in 0..160) {
                val f = i / 160f
                if (i == 0) moveTo(0f, y(at(0f))) else lineTo(f * size.width, y(at(f * spans)))
            }
        }
        drawLine(axis, Offset(0f, y(0f)), Offset(size.width, y(0f)))
        drawLine(axis, Offset(0f, y(1f)), Offset(size.width, y(1f)), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
        drawPath(curve { spring.valueAt(it / 1000f) }, springColor, style = Stroke(3.dp.toPx()))
        val easing = bezier.easing
        drawPath(
            curve { easing.transform((it / bezier.durationMillis).coerceIn(0f, 1f)) },
            bezierColor,
            style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
        )
    }
}

/** A glass bead [at] some fraction of the way across. */
@Composable
private fun GlassScope.Runner(label: String, at: () -> Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        // Room at the end for the overshoot.
        Layout(
            modifier = Modifier.fillMaxWidth().padding(end = 48.dp),
            content = {
                Box(
                    Modifier.size(36.dp).glass {
                        corners = GlassCorners(18.dp)
                        tint = color.copy(alpha = 0.75f)
                    },
                )
            },
        ) { (bead), constraints ->
            val placeable = bead.measure(Constraints())
            layout(constraints.maxWidth, placeable.height) {
                placeable.place(((constraints.maxWidth - placeable.width) * at()).roundToInt(), 0)
            }
        }
    }
}
