package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.model.QueueEntryIdentity
import org.junit.Assert.assertEquals
import org.junit.Test

class QueueEntryRemovalTest {
    @Test
    fun `selection becomes distinct native removal commands`() {
        val active = listOf("a", "b", "c")
        val entries = listOf(
            QueueEntryIdentity("a", "a", occurrence = 0),
            QueueEntryIdentity("c", "c", occurrence = 0),
            QueueEntryIdentity("a", "a", occurrence = 1),
        )

        assertEquals(listOf("a", "c"), queueTrackIdsForRemoval(active, entries))
    }

    @Test
    fun `stale selection performs no native removal`() {
        val stale = listOf(QueueEntryIdentity("missing", "missing", occurrence = 0))
        assertEquals(emptyList<String>(), queueTrackIdsForRemoval(listOf("a", "b"), stale))
        assertEquals(emptyList<String>(), queueTrackIdsForRemoval(listOf("a", "b"), emptyList()))
    }

    @Test
    fun `swipe acknowledges play next and append preferences`() {
        val calls = mutableListOf<String>()
        addSongToQueue("one", playNext = true, onPlayNext = { calls += "next:$it" }, onAppend = { calls += "append:$it" })
        addSongToQueue("two", playNext = false, onPlayNext = { calls += "next:$it" }, onAppend = { calls += "append:$it" })

        assertEquals(listOf("next:one", "append:two"), calls)
    }
}
