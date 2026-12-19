package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class CalendarEventTest {
    private val zone = ZoneId.of("UTC")

    @Test fun allDayEventShowsDateWithoutTime() {
        val start = ZonedDateTime.of(2026, 12, 20, 0, 0, 0, 0, zone).toInstant().toEpochMilli()
        val event = CalendarEvent("Holiday", start, start + 86_400_000, true, "")
        assertEquals("All day · Sun, 20 Dec", event.displayTime(zone))
    }

    @Test fun timedEventShowsStartAndEndTimes() {
        val start = ZonedDateTime.of(2026, 12, 20, 9, 30, 0, 0, zone).toInstant().toEpochMilli()
        val end = ZonedDateTime.of(2026, 12, 20, 10, 30, 0, 0, zone).toInstant().toEpochMilli()
        val event = CalendarEvent("Stand-up", start, end, false, "")
        assertEquals("Sun, 20 Dec · 9:30 AM – 10:30 AM", event.displayTime(zone))
    }
}
