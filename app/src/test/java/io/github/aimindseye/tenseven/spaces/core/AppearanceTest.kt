package io.github.aimindseye.tenseven.spaces.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceTest {
    @Test
    fun tenSevenIsTheDefaultAndUnknownNamesFallBackToIt() {
        assertEquals(Appearance.TenSeven, Appearance.byName(null))
        assertEquals(Appearance.TenSeven, Appearance.byName("Neon"))
        assertEquals(Appearance.Phone, Appearance.byName("Phone"))
        assertEquals(Appearance.TenSeven, Appearance.entries.first())
    }

    @Test
    fun everyLookHasItsLines() {
        Appearance.entries.forEach {
            assertTrue(it.key, it.key in SpacesText.EN)
            assertTrue(it.detailKey, it.detailKey in SpacesText.EN)
        }
    }
}
