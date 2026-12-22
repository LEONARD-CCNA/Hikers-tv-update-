package com.hikers.tvlauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeLayoutTest {
    private val pinned = listOf("youtube", "netflix", "showmax")

    @Test
    fun `pinning adds to the end and unpinning removes`() {
        assertEquals(pinned + "vlc", HomeLayout.togglePin(pinned, "vlc"))
        assertEquals(listOf("youtube", "showmax"), HomeLayout.togglePin(pinned, "netflix"))
    }

    @Test
    fun `a pinned app moves one place at a time`() {
        assertEquals(listOf("netflix", "youtube", "showmax"), HomeLayout.move(pinned, "netflix", -1))
        assertEquals(listOf("youtube", "showmax", "netflix"), HomeLayout.move(pinned, "netflix", 1))
    }

    @Test
    fun `moving stops at the ends`() {
        assertEquals(pinned, HomeLayout.move(pinned, "youtube", -1))
        assertEquals(pinned, HomeLayout.move(pinned, "showmax", 1))
        assertEquals(pinned, HomeLayout.move(pinned, "not-pinned", 1))
        assertEquals(emptyList<String>(), HomeLayout.move(emptyList(), "youtube", 1))
    }

    @Test
    fun `moving steps over apps that are no longer installed`() {
        val installed = setOf("youtube", "showmax")
        assertEquals(listOf("showmax", "netflix", "youtube"), HomeLayout.moveVisible(pinned, installed, "youtube", 1))
    }

    @Test
    fun `hiding is a toggle`() {
        assertEquals(setOf("a", "b"), HomeLayout.toggleHidden(setOf("a"), "b"))
        assertEquals(setOf("a"), HomeLayout.toggleHidden(setOf("a", "b"), "b"))
    }

    @Test
    fun `the clock waits for the next minute`() {
        assertEquals(60_000L, HomeLayout.untilNextMinute(120_000L))
        assertEquals(1L, HomeLayout.untilNextMinute(179_999L))
    }
}
