package dev.supergooey.materialglass.components

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ControlMathTest {

    // --- Slider ---

    @Test
    fun `values map to fractions and back`() {
        val math = SliderMath(-50f..150f, 0)
        assertEquals(0.25f, math.fractionOf(0f), 1e-6f)
        assertEquals(0f, math.valueAt(0.25f), 1e-4f)
        assertEquals(0f, math.fractionOf(-900f), 0f)
        assertEquals(1f, math.fractionOf(900f), 0f)
    }

    @Test
    fun `the ends are exact`() {
        val math = SliderMath(0.1f..0.7f, 0)
        assertEquals(0.1f, math.valueAt(0f), 0f)
        assertEquals(0.7f, math.valueAt(1f), 0f)
        assertEquals(0.7f, math.valueAt(1.4f), 0f)
    }

    @Test
    fun `an empty range doesn't divide by zero`() {
        assertEquals(0f, SliderMath(3f..3f, 0).fractionOf(3f), 0f)
    }

    @Test
    fun `steps snap to the nearest stop`() {
        val math = SliderMath(0f..100f, 3)
        assertArrayEquals(floatArrayOf(0f, 0.25f, 0.5f, 0.75f, 1f), math.ticks, 1e-6f)
        assertEquals(0.25f, math.snap(0.3f), 1e-6f)
        assertEquals(0.5f, math.snap(0.38f), 1e-6f)
        assertEquals(1f, math.snap(2f), 0f)
        assertEquals(0.25f, math.keyStep, 1e-6f)
    }

    @Test
    fun `every stop survives a trip through its value`() {
        val math = SliderMath(1f..6f, 4)
        math.ticks.forEach { assertEquals(it, math.snap(math.fractionOf(math.valueAt(it))), 1e-6f) }
    }

    @Test
    fun `without steps nothing snaps`() {
        val math = SliderMath(0f..1f, 0)
        assertEquals(0.337f, math.snap(0.337f), 0f)
        assertEquals(0, math.ticks.size)
    }

    @Test
    fun `the nearest thumb is grabbed`() {
        val thumbs = floatArrayOf(0.2f, 0.8f)
        assertEquals(0, SliderMath.nearest(0.4f, thumbs))
        assertEquals(1, SliderMath.nearest(0.6f, thumbs))
        assertEquals(0, SliderMath.nearest(0.9f, floatArrayOf(0.1f)))
    }

    @Test
    fun `thumbs on one spot are told apart by side`() {
        val together = floatArrayOf(0.5f, 0.5f)
        assertEquals(1, SliderMath.nearest(0.6f, together))
        assertEquals(0, SliderMath.nearest(0.4f, together))
    }

    // --- Segments ---

    @Test
    fun `segments are hit by position`() {
        fun at(x: Float) = segmentAt(x, width = 308f, padding = 4f, count = 3, current = -1)
        assertEquals(0, at(5f))
        assertEquals(0, at(103f))
        assertEquals(1, at(105f))
        assertEquals(2, at(300f))
    }

    @Test
    fun `a touch on the padding takes the nearest segment`() {
        assertEquals(0, segmentAt(1f, 308f, 4f, 3, current = -1))
        assertEquals(2, segmentAt(307f, 308f, 4f, 3, current = -1))
    }

    @Test
    fun `sliding off an end keeps the segment`() {
        assertEquals(2, segmentAt(900f, 308f, 4f, 3, current = 2))
        assertEquals(0, segmentAt(-50f, 308f, 4f, 3, current = 0))
        assertEquals(1, segmentAt(900f, 308f, 4f, 3, current = 1))
    }

    @Test
    fun `nothing to hit is no segment`() {
        assertEquals(-1, segmentAt(10f, 308f, 4f, 0, current = -1))
        assertEquals(-1, segmentAt(3f, 6f, 4f, 3, current = -1))
    }

    // --- Checkbox ---

    @Test
    fun `the mark draws from its start`() {
        assertTrue(MarkShape.points(dash = 0f, drawn = 0f).isEmpty())
        assertEquals(3, MarkShape.points(dash = 0f, drawn = 1f).size)
        val part = MarkShape.points(dash = 0f, drawn = 0.1f)
        assertEquals(2, part.size)
        assertEquals(MarkShape.points(0f, 1f).first(), part.first())
    }

    @Test
    fun `what's drawn is as long as it should be`() {
        fun length(points: List<Offset>) = points.zipWithNext { a, b -> (b - a).getDistance() }.sum()
        val whole = length(MarkShape.points(0f, 1f))
        for (i in 1..10) assertEquals(whole * i / 10f, length(MarkShape.points(0f, i / 10f)), 1e-4f)
    }

    @Test
    fun `a dash is level`() {
        assertEquals(1, MarkShape.points(dash = 1f, drawn = 1f).map { it.y }.toSet().size)
    }

    // --- The rest ---

    @Test
    fun `unroll waits, then keeps the overshoot`() {
        assertEquals(0f, unroll(0.3f, 0.4f), 0f)
        assertEquals(0.5f, unroll(0.7f, 0.4f), 1e-6f)
        assertTrue(unroll(1.06f, 0.4f) > 1f)
    }

    @Test
    fun `a bead between rows is between their centers`() {
        val centers = floatArrayOf(24f, 72f, 140f)
        assertEquals(48f, centers.at(0.5f), 1e-4f)
        assertEquals(106f, centers.at(1.5f), 1e-4f)
        // Past the last row by the bounce, at the last row's pace.
        assertEquals(146.8f, centers.at(2.1f), 1e-3f)
        assertEquals(10f, floatArrayOf(10f).at(0.7f), 0f)
        assertEquals(0f, floatArrayOf().at(1f), 0f)
    }

    @Test
    fun `stepping stops at the ends and can't overflow`() {
        assertEquals(9, stepped(8, 5, 0..9))
        assertEquals(0, stepped(3, -5, 0..9))
        assertEquals(Int.MAX_VALUE, stepped(Int.MAX_VALUE, 1, 0..Int.MAX_VALUE))
    }

    @Test
    fun `badges stop counting`() {
        assertEquals("99", badgeLabel(99, 99))
        assertEquals("99+", badgeLabel(100, 99))
    }
}
