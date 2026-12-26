package dev.supergooey.materialglass.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PressTest {

    @Test
    fun `corners are the split button's at its sizes`() {
        val expected = mapOf(32 to 8f, 40 to 12f, 56 to 16f, 64 to 16f, 96 to 20f, 136 to 24f)
        expected.forEach { (height, corner) -> assertEquals(corner, PressShape.corner(height.dp).value, 1e-4f) }
    }

    @Test
    fun `corners go between the sizes and stop at the ends`() {
        assertEquals(10f, PressShape.corner(36.dp).value, 1e-4f)
        assertEquals(8f, PressShape.corner(12.dp).value, 0f)
        assertEquals(24f, PressShape.corner(300.dp).value, 0f)
    }

    @Test
    fun `scale grows with the press and ignores an undershoot`() {
        assertEquals(1f, PressShape.scale(0f), 0f)
        assertEquals(1.12f, PressShape.scale(1f), 1e-6f)
        assertEquals(1f, PressShape.scale(-0.2f), 0f)
        assertEquals(12f, PressShape.growth(100f), 1e-3f)
    }

    @Test
    fun `trading room never changes the total`() {
        val growth = floatArrayOf(6f, 8f, 6f)
        for (p in 0..12) for (s in -3..12) {
            val trade = pressTrade(floatArrayOf(p / 10f, 0f, 0f), floatArrayOf(s / 10f, 0f, 0f), growth)
            assertEquals(0f, trade.sizes.sum() + trade.gaps.sum(), 1e-4f)
        }
    }

    @Test
    fun `once the shove catches up the gaps are back to normal`() {
        val trade = pressTrade(floatArrayOf(0f, 1f, 0f), floatArrayOf(0f, 1f, 0f), floatArrayOf(6f, 8f, 6f))
        assertEquals(0f, trade.gaps[0], 1e-5f)
        assertEquals(8f, trade.sizes[1], 1e-5f)
        assertEquals(-4f, trade.sizes[0], 1e-5f)
        assertTrue(trade.sizes[0] == trade.sizes[2])
    }
}
