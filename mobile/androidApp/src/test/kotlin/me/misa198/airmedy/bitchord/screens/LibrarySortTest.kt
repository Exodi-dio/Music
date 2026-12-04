package me.misa198.airmedy.bitchord.screens

import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.bitchord.model.ShelfItem
import me.misa198.airmedy.bitchord.settings.LibrarySort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LibrarySortTest {
    private val shelf = HomeShelf(
        title = "Albums",
        items = listOf(
            ShelfItem(title = "beta", subtitle = "", thumbnailUrl = null, videoId = null, browseId = "b"),
            ShelfItem(title = "Alpha", subtitle = "", thumbnailUrl = null, videoId = null, browseId = "a"),
            ShelfItem(title = "gamma", subtitle = "", thumbnailUrl = null, videoId = null, browseId = "g"),
        ),
    )

    @Test
    fun `default keeps the source order`() {
        assertSame(shelf, shelf.sortedForLibrary(LibrarySort.DEFAULT))
    }

    @Test
    fun `title choices reorder immediately in both directions`() {
        assertEquals(
            listOf("Alpha", "beta", "gamma"),
            shelf.sortedForLibrary(LibrarySort.TITLE_ASC).items.map { it.title },
        )
        assertEquals(
            listOf("gamma", "beta", "Alpha"),
            shelf.sortedForLibrary(LibrarySort.TITLE_DESC).items.map { it.title },
        )
    }
}
