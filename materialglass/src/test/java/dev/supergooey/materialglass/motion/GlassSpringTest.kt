package dev.supergooey.materialglass.motion

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TargetBasedAnimation
import androidx.compose.animation.core.VectorConverter
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class GlassSpringTest {

    /** The curve a bezier's fitted to has to be the one Compose really plays. */
    @Test
    fun `valueAt is Compose's spring`() {
        GlassMotion.springs.forEach { (name, spring) ->
            val animation = TargetBasedAnimation<Float, AnimationVector1D>(
                animationSpec = spring.copy(visibilityThreshold = 0.00001f).spec(),
                typeConverter = Float.VectorConverter,
                initialValue = 0f,
                targetValue = 1f,
            )
            for (ms in 0..800 step 7) {
                assertEquals("$name at $ms ms", animation.getValueFromNanos(ms * 1_000_000L), spring.valueAt(ms / 1000f), 0.002f)
            }
        }
    }

    @Test
    fun `beziers are as close as the docs say`() {
        GlassMotion.springs.forEach { (name, spring) ->
            val limit = if (spring.dampingRatio >= 0.55f) 0.02f else 0.055f
            assertTrue("$name is off by ${spring.bezierError}", spring.bezierError <= limit)
        }
    }

    @Test
    fun `a bezier overshoots about as far as its spring`() {
        GlassMotion.springs.forEach { (name, spring) ->
            val easing = spring.bezier.easing
            val peak = (0..1000).maxOf { easing.transform(it / 1000f) }
            assertEquals(name, spring.peak, peak, 0.03f)
        }
    }

    @Test
    fun `stiffness only changes how long it takes`() {
        val slow = GlassSpring(0.8f, 100f).bezier
        val fast = GlassSpring(0.8f, 400f).bezier
        assertEquals(slow.x1, fast.x1, 0f)
        assertEquals(slow.y2, fast.y2, 0f)
        assertEquals(slow.durationMillis / 2f, fast.durationMillis.toFloat(), 1f)
    }

    @Test
    fun `easing starts at 0, ends at 1 and follows the spring between`() {
        val spring = GlassMotion.Shove
        assertEquals(0f, spring.easing.transform(0f), 0f)
        assertEquals(1f, spring.easing.transform(1f), 0f)
        val seconds = spring.durationMillis / 1000f
        assertEquals(spring.valueAt(seconds * 0.3f), spring.easing.transform(0.3f), 1e-4f)
    }

    @Test
    fun `it has settled by its duration`() {
        GlassMotion.springs.forEach { (name, spring) ->
            for (extra in 5..500 step 5) {
                assertEquals(name, 1f, spring.valueAt((spring.durationMillis + extra) / 1000f), 0.006f)
            }
        }
    }

    @Test
    fun `css is written with dots`() {
        assertTrue(GlassMotion.Press.bezier.css.matches(Regex("""cubic-bezier\(-?[\d.]+, -?[\d.]+, -?[\d.]+, -?[\d.]+\)""")))
        assertTrue(GlassMotion.Press.cssLinear().startsWith("linear(0"))
    }

    /** The named press springs claim to be M3's. */
    @Test
    fun `press springs are Material's own`() {
        assertSame(MotionScheme.expressive().slowSpatialSpec(), GlassMotion.Press)
        assertSame(MotionScheme.expressive().fastSpatialSpec(), GlassMotion.Squish)
        assertSame(MotionScheme.standard().slowSpatialSpec(), GlassMotion.CalmPress)
        assertSame(MotionScheme.standard().fastSpatialSpec(), GlassMotion.CalmSquish)
        assertSame(MotionScheme.expressive().defaultEffectsSpec(), GlassMotion.Tint)
        assertSame(MotionScheme.expressive().fastEffectsSpec(), GlassMotion.IconSwap)
    }

    private fun assertSame(material: FiniteAnimationSpec<Float>, ours: GlassSpring) {
        material as SpringSpec<Float>
        assertEquals(material.dampingRatio, ours.dampingRatio, 0f)
        assertEquals(material.stiffness, ours.stiffness, 0f)
    }
}
