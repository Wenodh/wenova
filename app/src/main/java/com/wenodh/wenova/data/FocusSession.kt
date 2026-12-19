package com.wenodh.wenova.data

data class FocusSession(
    val durationMinutes: Int = 25,
    val endsAtMillis: Long? = null,
    val remainingMillis: Long = durationMinutes * 60_000L
) {
    init {
        require(durationMinutes in 5..120)
        require(remainingMillis >= 0)
    }
}

fun remainingFocusMillis(session: FocusSession, nowMillis: Long): Long =
    session.endsAtMillis?.let { (it - nowMillis).coerceAtLeast(0L) }
        ?: session.remainingMillis

object FocusSessionCodec {
    fun encode(session: FocusSession): String =
        listOf(session.durationMinutes, session.endsAtMillis ?: -1L, session.remainingMillis).joinToString("|")

    fun decode(value: String): FocusSession = runCatching {
        val parts = value.split("|")
        require(parts.size == 3)
        val duration = parts[0].toInt().coerceIn(5, 120)
        val endsAt = parts[1].toLong().takeIf { it >= 0L }
        val remaining = parts[2].toLong().coerceAtLeast(0L).coerceAtMost(duration * 60_000L)
        FocusSession(durationMinutes = duration, endsAtMillis = endsAt, remainingMillis = remaining)
    }.getOrDefault(FocusSession())
}
