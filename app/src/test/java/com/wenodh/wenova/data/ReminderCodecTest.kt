package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderCodecTest {
    @Test fun roundTripsTitlesWithSeparatorsAndUnicode() {
        val reminders = listOf(
            LocalReminder(id = "one", title = "Pay rent | ₹", dueAtMillis = 123456L),
            LocalReminder(id = "two", title = "Call family 📞", dueAtMillis = 987654L, completed = true)
        )
        assertEquals(reminders, ReminderCodec.decode(ReminderCodec.encode(reminders)))
    }

    @Test fun ignoresMalformedRowsAndDuplicateIds() {
        val valid = ReminderCodec.encode(listOf(LocalReminder(id = "same", title = "Task", dueAtMillis = 1L)))
        val decoded = ReminderCodec.decode("$valid\ninvalid\n$valid")
        assertEquals(1, decoded.size)
        assertEquals("Task", decoded.single().title)
    }

    @Test fun emptyValueDecodesToEmptyList() {
        assertTrue(ReminderCodec.decode("").isEmpty())
    }
}
