package com.hindimate.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HindiMateDestinationTest {

    @Test
    fun `top level tabs match expected four primary destinations`() {
        assertEquals(4, topLevelTabs.size)
        assertTrue(topLevelTabs.any { it.destination == HindiMateDestination.HOME })
        assertTrue(topLevelTabs.any { it.destination == HindiMateDestination.TRANSLITERATION })
        assertTrue(topLevelTabs.any { it.destination == HindiMateDestination.TRANSLATION })
        assertTrue(topLevelTabs.any { it.destination == HindiMateDestination.SETTINGS })
    }

    @Test
    fun `all destination routes are unique`() {
        val routes = HindiMateDestination.entries.map { it.route }
        assertEquals(routes.size, routes.distinct().size)
    }
}
