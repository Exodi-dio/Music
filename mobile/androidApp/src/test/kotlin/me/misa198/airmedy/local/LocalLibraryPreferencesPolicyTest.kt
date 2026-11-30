package me.misa198.airmedy.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLibraryPreferencesPolicyTest {
    @Test
    fun `unavailable roots block destructive snapshot replacement`() {
        val unavailable = LocalAudioScan(emptyList(), listOf("content://revoked"), emptyList())
        val available = LocalAudioScan(emptyList(), emptyList(), listOf("one malformed document"))

        assertFalse(unavailable.canReplaceLibrary)
        assertTrue(available.canReplaceLibrary)
    }
}
