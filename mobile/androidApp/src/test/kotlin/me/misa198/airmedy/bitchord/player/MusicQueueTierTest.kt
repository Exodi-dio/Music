package me.misa198.airmedy.bitchord.player

import me.misa198.airmedy.bitchord.model.QueueTier
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicQueueTierTest {
    @Test
    fun `persisted user and autoplay identities project independently`() {
        assertEquals(QueueTier.USER_QUEUE, musicQueueTier("user", setOf("user"), setOf("radio")))
        assertEquals(QueueTier.AUTOPLAY, musicQueueTier("radio", setOf("user"), setOf("radio")))
        assertEquals(QueueTier.CONTEXT, musicQueueTier("album", setOf("user"), setOf("radio")))
    }

    @Test
    fun `user identity wins if a legacy snapshot contains both markers`() {
        assertEquals(QueueTier.USER_QUEUE, musicQueueTier("same", setOf("same"), setOf("same")))
    }
}
