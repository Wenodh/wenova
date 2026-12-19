package com.wenodh.wenova.data

import android.content.Context
import android.provider.CalendarContract
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CalendarEvent(
    val title: String,
    val beginMillis: Long,
    val endMillis: Long,
    val allDay: Boolean,
    val location: String
) {
    fun displayTime(zoneId: ZoneId = ZoneId.systemDefault(), locale: Locale = Locale.getDefault()): String {
        val start = Instant.ofEpochMilli(beginMillis).atZone(if (allDay) ZoneOffset.UTC else zoneId)
        if (allDay) {
            return "All day · " + start.format(DateTimeFormatter.ofPattern("EEE, d MMM", locale))
        }
        val end = Instant.ofEpochMilli(endMillis).atZone(zoneId)
        val day = start.format(DateTimeFormatter.ofPattern("EEE, d MMM", locale))
        val startTime = start.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        val endTime = if (start.toLocalDate() == end.toLocalDate()) {
            end.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        } else {
            end.format(DateTimeFormatter.ofPattern("EEE, d MMM · h:mm a", locale))
        }
        return "$day · $startTime – $endTime"
    }
}

object CalendarEvents {
    private const val MAX_EVENTS = 5
    private const val DAYS_AHEAD = 7L

    fun loadUpcoming(context: Context, nowMillis: Long = System.currentTimeMillis()): List<CalendarEvent> {
        val endMillis = nowMillis + DAYS_AHEAD * 24 * 60 * 60 * 1000
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .appendPath(nowMillis.toString())
            .appendPath(endMillis.toString())
            .build()
        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Events.EVENT_LOCATION
        )
        return try {
            context.contentResolver.query(
                uri,
                projection,
                "${CalendarContract.Instances.VISIBLE} = 1 AND ${CalendarContract.Instances.END} >= ?",
                arrayOf(nowMillis.toString()),
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val beginIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val endIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                val allDayIndex = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                val locationIndex = cursor.getColumnIndexOrThrow(CalendarContract.Events.EVENT_LOCATION)
                buildList {
                    while (cursor.moveToNext() && size < MAX_EVENTS) {
                        add(
                            CalendarEvent(
                                title = cursor.getString(titleIndex).orEmpty().ifBlank { "Untitled event" },
                                beginMillis = cursor.getLong(beginIndex),
                                endMillis = cursor.getLong(endIndex),
                                allDay = cursor.getInt(allDayIndex) == 1,
                                location = cursor.getString(locationIndex).orEmpty()
                            )
                        )
                    }
                }
            }.orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: IllegalArgumentException) {
            emptyList()
        }
    }
}
