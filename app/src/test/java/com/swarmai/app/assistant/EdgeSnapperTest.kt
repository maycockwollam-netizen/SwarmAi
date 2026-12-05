package com.swarmai.app.assistant

import org.junit.Assert.assertEquals
import org.junit.Test

class EdgeSnapperTest {

    @Test
    fun `snaps to left edge when bubble center is on left half`() {
        assertEquals(12, EdgeSnapper.snapX(x = 20f, screenWidth = 360, contentWidth = 64, margin = 12))
    }

    @Test
    fun `snaps to right edge when bubble is on right half`() {
        assertEquals(284, EdgeSnapper.snapX(x = 300f, screenWidth = 360, contentWidth = 64, margin = 12))
    }

    @Test
    fun `never goes off screen when content wider than screen`() {
        assertEquals(0, EdgeSnapper.snapX(x = 40f, screenWidth = 100, contentWidth = 120, margin = 12))
    }

    @Test
    fun `exact center favors left edge`() {
        assertEquals(12, EdgeSnapper.snapX(x = 148f, screenWidth = 360, contentWidth = 64, margin = 12))
    }
}