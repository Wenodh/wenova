package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusDelayTest {
    @Test fun onlySupportedDelayDurationsAreAccepted() {
        assertEquals(3, normalizeFocusDelaySeconds(3))
        assertEquals(5, normalizeFocusDelaySeconds(5))
        assertEquals(10, normalizeFocusDelaySeconds(10))
        assertEquals(15, normalizeFocusDelaySeconds(15))
        assertEquals(5, normalizeFocusDelaySeconds(7))
        assertEquals(5, normalizeFocusDelaySeconds(-1))
    }

    @Test fun delayOnlyAppliesWhenEnabledAndPackageIsSelected() {
        val selected = setOf("com.example.game", "com.example.social")
        assertTrue(shouldDelayAppLaunch(true, selected, "com.example.game"))
        assertFalse(shouldDelayAppLaunch(false, selected, "com.example.game"))
        assertFalse(shouldDelayAppLaunch(true, selected, "com.example.maps"))
    }
}
