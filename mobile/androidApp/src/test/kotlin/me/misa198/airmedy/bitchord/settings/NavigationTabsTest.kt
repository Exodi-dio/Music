package me.misa198.airmedy.bitchord.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTabsTest {
    @Test
    fun `saved configuration drops unknown duplicates and repairs empty state`() {
        assertEquals(
            listOf(NavigationTabs.SEARCH, NavigationTabs.HOME),
            validatedNavigationTabs(listOf("search", "unknown", "search", "home")),
        )
        assertEquals(NavigationTabs.default, validatedNavigationTabs(listOf("unknown")))
        assertEquals(NavigationTabs.default, validatedNavigationTabs(emptyList()))
    }

    @Test
    fun `visibility preserves order and cannot hide the final destination`() {
        val initial = listOf(NavigationTabs.HOME, NavigationTabs.SEARCH)
        assertEquals(
            listOf(NavigationTabs.SEARCH),
            navigationTabVisibility(initial, NavigationTabs.HOME, visible = false),
        )
        assertEquals(
            listOf(NavigationTabs.SEARCH),
            navigationTabVisibility(listOf(NavigationTabs.SEARCH), NavigationTabs.SEARCH, visible = false),
        )
        assertEquals(
            listOf(NavigationTabs.SEARCH, NavigationTabs.RADIO),
            navigationTabVisibility(listOf(NavigationTabs.SEARCH), NavigationTabs.RADIO, visible = true),
        )
    }

    @Test
    fun `reordering is stable and bounded`() {
        val initial = NavigationTabs.default
        assertEquals(
            listOf(NavigationTabs.EXPLORE, NavigationTabs.HOME, NavigationTabs.RADIO, NavigationTabs.LIBRARY, NavigationTabs.SEARCH),
            moveNavigationTab(initial, NavigationTabs.HOME, 1),
        )
        assertEquals(initial, moveNavigationTab(initial, NavigationTabs.HOME, -99))
        assertEquals(initial, moveNavigationTab(initial, "unknown", 1))
    }
}
