package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class T9EngineTest {
    @Test fun encodesLettersUsingClassicT9Mapping() {
        assertEquals("4663", T9Engine.encode("Good"))
        assertEquals("74663", T9Engine.encode("Phone"))
        assertEquals("968", T9Engine.encode("Wen"))
    }

    @Test fun matchesPrefixOfFullLabelAndIndividualWords() {
        assertTrue(T9Engine.matches("Google Photos", "4665"))
        assertTrue(T9Engine.matches("Phone", "746"))
        assertFalse(T9Engine.matches("Google Photos", "999"))
    }

    @Test fun emptyQueryReturnsEveryItem() {
        val values = listOf("Phone", "Google Photos")
        assertEquals(values, T9Engine.filter(values, "") { it })
    }

    @Test fun ignoresPunctuationAndRejectsNonDigits() {
        assertTrue(T9Engine.matches("YouTube Music", "968"))
        assertFalse(T9Engine.matches("Phone", "74x"))
    }
}
