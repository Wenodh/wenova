package com.wenodh.wenova

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderSchedulingTest {
    @Test fun futureIncompleteReminderIsScheduled() {
        assertTrue(shouldScheduleReminder(completed = false, dueAtMillis = 2_000L, nowMillis = 1_000L))
    }

    @Test fun completedReminderIsNeverScheduled() {
        assertFalse(shouldScheduleReminder(completed = true, dueAtMillis = 2_000L, nowMillis = 1_000L))
    }

    @Test fun dueOrPastReminderIsNotScheduledAgain() {
        assertFalse(shouldScheduleReminder(completed = false, dueAtMillis = 1_000L, nowMillis = 1_000L))
        assertFalse(shouldScheduleReminder(completed = false, dueAtMillis = 500L, nowMillis = 1_000L))
    }
}
