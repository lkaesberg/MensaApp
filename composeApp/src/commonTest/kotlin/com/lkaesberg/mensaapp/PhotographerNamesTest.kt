package com.lkaesberg.mensaapp

import com.lkaesberg.mensaapp.data.Locale
import com.lkaesberg.mensaapp.data.PhotographerNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhotographerNamesTest {
    @Test
    fun listsLineUp() {
        assertTrue(PhotographerNames.listsLineUp())
        assertEquals(1024, PhotographerNames.count)
    }

    @Test
    fun sameNumberSameName() {
        assertEquals("Hungriger Knödel", PhotographerNames.name(0, Locale.De))
        assertEquals("Hungry Dumpling", PhotographerNames.name(0, Locale.En))
        // Next adjective, same noun; then the next noun.
        assertEquals("Flinker Knödel", PhotographerNames.name(1, Locale.De))
        assertEquals("Hungriger Pfannkuchen", PhotographerNames.name(32, Locale.De))
        assertEquals(PhotographerNames.name(123_456_789, Locale.De), PhotographerNames.name(123_456_789, Locale.De))
    }

    @Test
    fun anyNumberGivesAName() {
        listOf(Int.MAX_VALUE, Int.MIN_VALUE, -1, 1023, 1024).forEach { seed ->
            assertTrue(PhotographerNames.name(seed, Locale.De).contains(' '))
            assertTrue(PhotographerNames.name(seed, Locale.En).contains(' '))
        }
    }
}
