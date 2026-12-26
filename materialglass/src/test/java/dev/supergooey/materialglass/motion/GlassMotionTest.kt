package dev.supergooey.materialglass.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassMotionTest {

    @Test
    fun `bell is zero at both ends and one half way`() {
        assertEquals(0f, GlassMotion.bell(0f), 0f)
        assertEquals(0f, GlassMotion.bell(1f), 0f)
        assertEquals(1f, GlassMotion.bell(0.5f), 1e-6f)
        assertEquals(GlassMotion.bell(0.2f), GlassMotion.bell(0.8f), 1e-6f)
    }

    @Test
    fun `an overshoot never blobs`() {
        assertEquals(0f, GlassMotion.bell(1.2f), 0f)
        assertEquals(0f, GlassMotion.bell(-0.1f), 0f)
    }

    @Test
    fun `phase remaps and clamps`() {
        assertEquals(0f, GlassMotion.phase(0.3f, 0.4f, 0.8f), 0f)
        assertEquals(0.5f, GlassMotion.phase(0.6f, 0.4f, 0.8f), 1e-6f)
        assertEquals(1f, GlassMotion.phase(0.9f, 0.4f, 0.8f), 0f)
    }

    @Test
    fun `a collapsing piece slides at full size before it shrinks`() {
        assertEquals(0f, GlassMotion.shrink(1f), 0f)
        assertEquals(0f, GlassMotion.shrink(1f - GlassMotion.ShrinkDelay), 1e-6f)
        assertEquals(1f, GlassMotion.shrink(0f), 0f)
    }

    @Test
    fun `an expanding piece is a bead before it widens`() {
        assertEquals(0f, GlassMotion.widen(GlassMotion.WidenDelay), 1e-6f)
        assertEquals(1f, GlassMotion.widen(1f), 0f)
    }

    @Test
    fun `content is gone early in a collapse`() {
        assertEquals(1f, GlassMotion.contentAlpha(1f), 0f)
        assertEquals(0.5f, GlassMotion.contentAlpha(0.9f), 1e-5f)
        assertEquals(0f, GlassMotion.contentAlpha(1f - GlassMotion.ContentFadeEnd), 1e-6f)
    }

    /**
     * The components used to work these out themselves, with exactly these
     * formulas. They have to give the same numbers.
     */
    @Test
    fun `the shared formulas match the ones the components had`() {
        for (i in -20..120) {
            val e = i / 100f
            val collapse = 1f - e
            assertEquals((4f * e * collapse).coerceIn(0f, 1f), GlassMotion.bell(e), 1e-6f)
            assertEquals(((collapse - 0.35f) / (1f - 0.35f)).coerceIn(0f, 1f), GlassMotion.shrink(e), 1e-6f)
            assertEquals(((e - 0.6f) / (1f - 0.6f)).coerceIn(0f, 1f), GlassMotion.widen(e), 1e-6f)
            assertEquals((1f - collapse / 0.2f).coerceIn(0f, 1f), GlassMotion.contentAlpha(e), 1e-6f)
        }
    }

    @Test
    fun `pieces leave nearest first and come back farthest first`() {
        assertEquals(listOf(0L, 40L, 80L), (0..2).map { GlassMotion.staggerDelay(it, 3, out = true) })
        assertEquals(listOf(80L, 40L, 0L), (0..2).map { GlassMotion.staggerDelay(it, 3, out = false) })
    }

    @Test
    fun `travel bounces out and not in`() {
        assertTrue(GlassMotion.travel(out = true).peak > 1f)
        assertEquals(1f, GlassMotion.travel(out = false).peak, 0f)
        assertEquals(200f, GlassMotion.travel(out = true, stiffness = 200f).stiffness, 0f)
    }
}
