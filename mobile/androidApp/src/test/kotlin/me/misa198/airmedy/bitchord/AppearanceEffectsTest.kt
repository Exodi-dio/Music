package me.misa198.airmedy.bitchord

import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceEffectsTest {
    @Test
    fun `progressive top blur requires glass and is superseded by reduced blur`() {
        for (reduce in listOf(false, true)) {
            for (glass in listOf(false, true)) {
                for (progressive in listOf(false, true)) {
                    val expected = !reduce && glass && progressive
                    assertEquals(
                        "reduce=$reduce glass=$glass progressive=$progressive",
                        expected,
                        shouldUseProgressiveTopBlur(reduce, glass, progressive),
                    )
                }
            }
        }
    }
}
