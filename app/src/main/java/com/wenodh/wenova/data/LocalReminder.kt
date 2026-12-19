package com.wenodh.wenova.data

import java.util.Base64
import java.util.UUID

data class LocalReminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dueAtMillis: Long,
    val completed: Boolean = false
)

object ReminderCodec {
    fun encode(reminders: List<LocalReminder>): String = reminders.joinToString("\n") { reminder ->
        val title = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(reminder.title.toByteArray(Charsets.UTF_8))
        listOf(reminder.id, title, reminder.dueAtMillis.toString(), reminder.completed.toString()).joinToString("|")
    }

    fun decode(value: String): List<LocalReminder> = value.lineSequence().mapNotNull { line ->
        runCatching {
            val parts = line.split("|")
            require(parts.size == 4)
            LocalReminder(
                id = parts[0],
                title = String(Base64.getUrlDecoder().decode(parts[1]), Charsets.UTF_8),
                dueAtMillis = parts[2].toLong(),
                completed = parts[3].toBooleanStrict()
            )
        }.getOrNull()
    }.toList().distinctBy(LocalReminder::id)
}
