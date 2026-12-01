package me.misa198.airmedy.local

import org.junit.Assert.assertEquals
import org.junit.Test

class LocalImageCropTest {
    @Test
    fun `default crop centers the requested aspect ratio`() {
        assertEquals(
            LocalImageCropRect(left = 500, top = 0, width = 1000, height = 1000),
            localImageCropRect(2000, 1000, 1f, LocalImageCrop()),
        )
        assertEquals(
            LocalImageCropRect(left = 0, top = 24, width = 2000, height = 952),
            localImageCropRect(2000, 1000, 21f / 10f, LocalImageCrop()),
        )
    }

    @Test
    fun `pan reaches but never passes source edges`() {
        val left = localImageCropRect(2000, 1000, 1f, LocalImageCrop(offsetX = 1f))
        val right = localImageCropRect(2000, 1000, 1f, LocalImageCrop(offsetX = -1f))
        assertEquals(0, left.left)
        assertEquals(1000, right.left)
        assertEquals(1000, left.width)
        assertEquals(1000, right.width)
    }

    @Test
    fun `zoom shrinks the crop around the selected position`() {
        val crop = localImageCropRect(2000, 1000, 1f, LocalImageCrop(zoom = 2f, offsetX = 1f))
        assertEquals(LocalImageCropRect(left = 0, top = 250, width = 500, height = 500), crop)
    }
}
