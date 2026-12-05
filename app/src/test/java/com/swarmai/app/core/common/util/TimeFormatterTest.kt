package com.swarmai.app.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    private val now = 1_700_000_000_000L

    @Test
    fun `relativeTime under a minute is just now`() {
        assertEquals("vừa xong", TimeFormatter.relativeTime(now - 10_000L, now))
    }

    @Test
    fun `relativeTime minutes`() {
        assertEquals("5 phút trước", TimeFormatter.relativeTime(now - 5 * 60_000L, now))
    }

    @Test
    fun `relativeTime hours`() {
        assertEquals("2 giờ trước", TimeFormatter.relativeTime(now - 2 * 3_600_000L, now))
    }

    @Test
    fun `relativeTime yesterday`() {
        assertEquals("hôm qua", TimeFormatter.relativeTime(now - 26 * 3_600_000L, now))
    }

    @Test
    fun `greeting returns a value`() {
        assert(TimeFormatter.greeting(now).isNotBlank())
    }
}