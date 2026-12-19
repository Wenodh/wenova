package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class T9EngineTest {
    @Test fun encodesLettersUsingClassicT9Mapping() {
        assertEquals("4663", T9Engine.encode("Home"))
        assertEquals("74663", T9Engine.encode("Phone"))
        assertEquals("968", T9Engine.encode("You"))
    }

    @Test fun encodesWordsWithZeroSeparators() {
        assertEquals("46630277", T9Engine.encodeWords("Home Apps"))
        assertEquals("9683068742", T9Engine.encodeWords("You Music"))
    }

    @Test fun matchesExactFullNameAndPrefixes() {
        assertEquals(0, T9Engine.score("Home", "4663"))
        assertEquals(1, T9Engine.score("Homescreen", "4663"))
        assertEquals(2, T9Engine.score("My Home", "4663"))
        assertTrue(T9Engine.matches("Google Photos", "4664"))
        assertTrue(T9Engine.matches("Phone", "746"))
        assertFalse(T9Engine.matches("Google Photos", "999"))
    }

    @Test fun ranksExactThenPrefixThenWordThenPartialMatches() {
        val labels = listOf("XGoogle Photos", "My Google Photos", "Google Photos", "Google")
        assertEquals(listOf("Google", "Google Photos", "My Google Photos", "XGoogle Photos"),
            T9Engine.filter(labels, "4664") { it })
    }

    @Test fun supportsZeroAsWordSeparator() {
        assertTrue(T9Engine.matches("Home Apps", "466302"))
        assertFalse(T9Engine.matches("Home Apps", "466300"))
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
