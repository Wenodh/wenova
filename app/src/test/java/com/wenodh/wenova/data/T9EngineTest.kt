package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class T9EngineTest {
    @Test fun encodesLettersUsingClassicT9Mapping() {
        assertEquals("4663", T9Engine.encode("Good"))
        assertEquals("74663", T9Engine.encode("Phone"))
        assertEquals("936", T9Engine.encode("Wen"))
    }

    @Test fun matchesPrefixOfFullLabelAndIndividualWords() {
        assertTrue(T9Engine.matches("Google Photos", "4664"))
        assertTrue(T9Engine.matches("Phone", "746"))
        assertFalse(T9Engine.matches("Google Photos", "999"))
    }

    @Test fun ranksFullLabelThenWordThenSubstringMatches() {
        val labels = listOf("XGoogle Photos", "My Google Photos", "Google Photos")
        assertEquals(listOf("Google Photos", "My Google Photos", "XGoogle Photos"),
            T9Engine.filter(labels, "4664") { it })
        assertEquals(0, T9Engine.score("Google Photos", "4664"))
        assertEquals(1, T9Engine.score("My Google Photos", "4664"))
        assertEquals(2, T9Engine.score("XGoogle Photos", "4664"))
    }

    @Test fun emptyQueryReturnsEveryItemInOriginalOrder() {
        val values = listOf("Phone", "Google Photos")
        assertEquals(values, T9Engine.filter(values, "") { it })
    }

    @Test fun ignoresPunctuationAndRejectsNonDigits() {
        assertTrue(T9Engine.matches("YouTube Music", "968"))
        assertFalse(T9Engine.matches("Phone", "74x"))
    }
}
