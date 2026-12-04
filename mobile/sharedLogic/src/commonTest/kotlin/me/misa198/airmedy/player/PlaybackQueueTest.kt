package me.misa198.airmedy.player

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class PlaybackQueueTest {
    @Test
    fun `replace keeping current drops old upcoming tracks without replaying current`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("old", "seed", "later"), 1))

        assertEquals(QueueTransition.Unchanged, queue.replaceKeepingCurrent(listOf("seed", "radio")))
        assertEquals(listOf("seed", "radio"), queue.snapshot().activeTrackIds)
        assertEquals("seed", queue.snapshot().currentTrackId)
    }

    @Test
    fun `restore selects first available item when saved current item is gone`() {
        val queue = PlaybackQueue()

        queue.restore(
            PlaybackQueueSnapshot(
                originalTrackIds = listOf("available"),
                activeTrackIds = listOf("available"),
                currentIndex = -1,
            ),
        )

        assertEquals("available", queue.snapshot().currentTrackId)
    }

    @Test
    fun `peek next follows repeat semantics without moving the cursor`() {
        val queue = PlaybackQueue(Random(0))
        queue.play(PlaybackRequest(listOf("one", "two")))

        assertEquals("two", queue.peekNext())
        assertEquals("one", queue.snapshot().currentTrackId)

        queue.setRepeatMode(RepeatMode.One)
        assertEquals("one", queue.peekNext())

        queue.setRepeatMode(RepeatMode.Off)
        queue.next()
        assertNull(queue.peekNext())

        queue.setRepeatMode(RepeatMode.All)
        assertEquals("one", queue.peekNext())
    }
    @Test
    fun `play uses source order and clicked start index`() {
        val queue = PlaybackQueue()

        assertEquals(QueueTransition.Play("b"), queue.play(PlaybackRequest(listOf("a", "b", "c"), 1)))
        assertEquals("b", queue.snapshot().currentTrackId)
        assertEquals(listOf("a", "b", "c"), queue.snapshot().activeTrackIds)
    }

    @Test
    fun `repeat off stops at final track while repeat all wraps`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("a", "b"), 1))
        assertEquals(QueueTransition.StopAtCurrent, queue.next())
        assertEquals("b", queue.snapshot().currentTrackId)

        queue.setRepeatMode(RepeatMode.All)
        assertEquals(QueueTransition.Play("a"), queue.next())
        assertEquals(QueueTransition.Play("b"), queue.previous())
    }

    @Test
    fun `restart returns an exhausted queue to the first active track`() {
        val queue = PlaybackQueue(Random(0))
        queue.playShuffled(PlaybackRequest(listOf("a", "b", "c")))
        val activeOrder = queue.snapshot().activeTrackIds
        queue.setRepeatMode(RepeatMode.Off)
        queue.next()
        queue.next()

        assertEquals(QueueTransition.StopAtCurrent, queue.next())
        assertEquals(QueueTransition.Play(activeOrder.first()), queue.restart())
        assertEquals(activeOrder.first(), queue.snapshot().currentTrackId)
        assertEquals(activeOrder, queue.snapshot().activeTrackIds)
        assertEquals(true, queue.snapshot().shuffle)
        assertEquals(RepeatMode.Off, queue.snapshot().repeatMode)
    }

    @Test
    fun `repeat one replays current track`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("a", "b")))
        queue.setRepeatMode(RepeatMode.One)

        assertEquals(QueueTransition.Play("a"), queue.next())
        assertEquals(QueueTransition.Play("a"), queue.previous())
    }

    @Test
    fun `enabling shuffle preserves played history and current track`() {
        val queue = PlaybackQueue(Random(1))
        queue.play(PlaybackRequest(listOf("a", "b", "c", "d"), 1))

        queue.setShuffle(true)
        val snapshot = queue.snapshot()
        assertEquals(listOf("a", "b"), snapshot.activeTrackIds.take(2))
        assertEquals("b", snapshot.currentTrackId)

        queue.setShuffle(false)
        assertEquals(listOf("a", "b", "c", "d"), queue.snapshot().activeTrackIds)
        assertEquals("b", queue.snapshot().currentTrackId)
    }

    @Test
    fun `remove current selects successor and invalid reorder is ignored`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("a", "b", "c"), 1))

        assertEquals(QueueTransition.Play("c"), queue.removeFromQueue("b"))
        queue.reorderQueue(listOf("c", "c"))
        assertEquals(listOf("a", "c"), queue.snapshot().activeTrackIds)
    }

    @Test
    fun `selecting queued track preserves playback options`() {
        val queue = PlaybackQueue(Random(1))
        queue.play(PlaybackRequest(listOf("a", "b", "c"), 1))
        queue.setShuffle(true)
        queue.setRepeatMode(RepeatMode.All)
        val activeOrder = queue.snapshot().activeTrackIds

        assertEquals(QueueTransition.Play("c"), queue.select("c"))
        assertEquals("c", queue.snapshot().currentTrackId)
        assertEquals(activeOrder, queue.snapshot().activeTrackIds)
        assertEquals(true, queue.snapshot().shuffle)
        assertEquals(RepeatMode.All, queue.snapshot().repeatMode)
        assertEquals(QueueTransition.Unchanged, queue.select("missing"))
    }

    @Test
    fun `reordering active queue keeps current track selected`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("a", "b", "c"), 1))
        queue.setRepeatMode(RepeatMode.All)

        queue.reorderQueue(listOf("c", "b", "a"))

        assertEquals(listOf("c", "b", "a"), queue.snapshot().activeTrackIds)
        assertEquals("b", queue.snapshot().currentTrackId)
        assertEquals(RepeatMode.All, queue.snapshot().repeatMode)
    }

    @Test
    fun `clear removes every queue entry and resets queue options`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("a", "b")))
        queue.setShuffle(true)
        queue.setRepeatMode(RepeatMode.All)

        assertEquals(QueueTransition.Stop, queue.clear())
        assertEquals(PlaybackQueueSnapshot(), queue.snapshot())
    }

    @Test
    fun `bulk native removals preserve shuffled order and recover current selection`() {
        val queue = PlaybackQueue(Random(1))
        queue.play(PlaybackRequest(listOf("a", "b", "c", "d"), 1))
        queue.setShuffle(true)

        listOf("b", "c").forEach(queue::removeFromQueue)
        val snapshot = queue.snapshot()

        assertEquals(listOf("a", "d"), snapshot.originalTrackIds)
        assertEquals(setOf("a", "d"), snapshot.activeTrackIds.toSet())
        assertEquals(snapshot.originalTrackIds.toSet(), snapshot.activeTrackIds.toSet())
        assertEquals(snapshot.currentTrackId, snapshot.activeTrackIds[snapshot.currentIndex])
        assertEquals(true, snapshot.shuffle)
    }

    @Test
    fun `user insertion stays ahead of context and autoplay and survives restore`() {
        val queue = PlaybackQueue()
        queue.play(
            PlaybackRequest(listOf("now", "context", "radio")),
            autoplayTrackIds = setOf("radio"),
        )
        queue.playNext("user-1")
        queue.append(listOf("user-2"))

        assertEquals(listOf("now", "user-1", "user-2", "context", "radio"), queue.snapshot().activeTrackIds)
        assertEquals(setOf("user-1", "user-2"), queue.snapshot().userTrackIds)
        assertEquals(setOf("radio"), queue.snapshot().autoplayTrackIds)

        val restored = PlaybackQueue().apply { restore(queue.snapshot()) }
        assertEquals(queue.snapshot(), restored.snapshot())
    }

    @Test
    fun `clear removes only upcoming user entries and consumption prunes played ones`() {
        val queue = PlaybackQueue()
        queue.play(
            PlaybackRequest(listOf("now", "context", "radio")),
            autoplayTrackIds = setOf("radio"),
        )
        queue.playNext("played-user")
        queue.append(listOf("upcoming-user"))
        queue.next()

        queue.clearUserQueue()
        assertEquals(listOf("now", "played-user", "context", "radio"), queue.snapshot().activeTrackIds)
        assertEquals(setOf("played-user"), queue.snapshot().userTrackIds)
        assertEquals(setOf("radio"), queue.snapshot().autoplayTrackIds)

        queue.next()
        queue.consumePlayedUserQueue()
        assertEquals(listOf("now", "context", "radio"), queue.snapshot().activeTrackIds)
        assertEquals("context", queue.snapshot().currentTrackId)
        assertEquals(emptySet<String>(), queue.snapshot().userTrackIds)
        assertEquals(setOf("radio"), queue.snapshot().autoplayTrackIds)
    }

    @Test
    fun `jumping to later user entry prunes bypassed manual entries`() {
        val queue = tieredQueue()

        assertEquals(QueueTransition.Play("user-2"), queue.select("user-2"))

        assertEquals(listOf("now", "user-2", "context", "radio"), queue.snapshot().activeTrackIds)
        assertEquals("user-2", queue.snapshot().currentTrackId)
        assertEquals(setOf("user-2"), queue.snapshot().userTrackIds)
        assertEquals(setOf("radio"), queue.snapshot().autoplayTrackIds)
    }

    @Test
    fun `jumping over user entries pins them after the selected context`() {
        val queue = tieredQueue()

        assertEquals(QueueTransition.Play("context"), queue.select("context"))

        assertEquals(listOf("now", "context", "user-1", "user-2", "radio"), queue.snapshot().activeTrackIds)
        assertEquals(1, queue.snapshot().currentIndex)
        assertEquals(setOf("user-1", "user-2"), queue.snapshot().userTrackIds)
    }

    @Test
    fun `jumping to autoplay promotes only its target and preserves user entries`() {
        val queue = tieredQueue()

        assertEquals(QueueTransition.Play("radio"), queue.select("radio"))

        assertEquals(listOf("now", "radio", "user-1", "user-2"), queue.snapshot().activeTrackIds)
        assertEquals(setOf("user-1", "user-2"), queue.snapshot().userTrackIds)
        assertEquals(emptySet<String>(), queue.snapshot().autoplayTrackIds)
    }

    @Test
    fun `history replay keeps later history behind the new playhead`() {
        val queue = PlaybackQueue()
        queue.play(PlaybackRequest(listOf("first", "second", "third", "fourth")))
        queue.next()
        queue.next()

        assertEquals(QueueTransition.Play("first"), queue.select("first"))

        assertEquals(listOf("second", "third", "first", "fourth"), queue.snapshot().activeTrackIds)
        assertEquals("first", queue.snapshot().currentTrackId)
        assertEquals(2, queue.snapshot().currentIndex)
    }

    @Test
    fun `shuffle keeps user entries pinned and sections stable through restore`() {
        val queue = PlaybackQueue(Random(4))
        queue.play(
            PlaybackRequest(listOf("now", "context-1", "context-2", "radio-1", "radio-2")),
            autoplayTrackIds = setOf("radio-1", "radio-2"),
        )
        queue.playNext(listOf("user-1", "user-2"))

        queue.setShuffle(true)
        val shuffled = queue.snapshot()
        assertEquals(listOf("user-1", "user-2"), shuffled.activeTrackIds.subList(1, 3))
        assertEquals(setOf("context-1", "context-2"), shuffled.activeTrackIds.subList(3, 5).toSet())
        assertEquals(setOf("radio-1", "radio-2"), shuffled.activeTrackIds.subList(5, 7).toSet())
        assertEquals(setOf("user-1", "user-2"), shuffled.userTrackIds)
        assertEquals(setOf("radio-1", "radio-2"), shuffled.autoplayTrackIds)

        val restored = PlaybackQueue().apply { restore(shuffled) }
        assertEquals(shuffled, restored.snapshot())
    }

    private fun tieredQueue(): PlaybackQueue = PlaybackQueue().apply {
        play(
            PlaybackRequest(listOf("now", "context", "radio")),
            autoplayTrackIds = setOf("radio"),
        )
        playNext(listOf("user-1", "user-2"))
    }
}
