package com.wenodh.wenova.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstalledAppTest {
    private val app = InstalledApp("com.example.calendar", "Calendar")

    @Test fun blankQueryMatchesEveryApp() {
        assertTrue(app.matches(""))
        assertTrue(app.matches("   "))
    }

    @Test fun labelSearchIgnoresCaseAndWhitespace() {
        assertTrue(app.matches("  cal "))
        assertTrue(app.matches("ENDAR"))
    }

    @Test fun packageNameCanBeSearched() {
        assertTrue(app.matches("example.calendar"))
        assertTrue(app.matches("COM.EXAMPLE"))
    }

    @Test fun unrelatedQueryDoesNotMatch() {
        assertFalse(app.matches("camera"))
    }
}
