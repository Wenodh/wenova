package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FocusSessionTest {
    @Test fun codecRoundTripsPausedAndRunningSessions() {
        val paused = FocusSession(durationMinutes = 45, remainingMillis = 1_200_000L)
        val running = FocusSession(durationMinutes = 25, endsAtMillis = 9_000_000L, remainingMillis = 1_500_000L)
        assertEquals(paused, FocusSessionCodec.decode(FocusSessionCodec.encode(paused)))
        assertEquals(running, FocusSessionCodec.decode(FocusSessionCodec.encode(running)))
    }

    @Test fun malformedDataFallsBackToDefaultSession() {
        assertEquals(FocusSession(), FocusSessionCodec.decode("broken"))
    }

    @Test fun remainingTimeUsesDeadlineWhileRunningAndStoredValueWhilePaused() {
        assertEquals(30_000L, remainingFocusMillis(
            FocusSession(durationMinutes = 25, endsAtMillis = 130_000L, remainingMillis = 1_500_000L), 100_000L
        ))
        assertEquals(400_000L, remainingFocusMillis(
            FocusSession(durationMinutes = 25, remainingMillis = 400_000L), 100_000L
        ))
    }

    @Test fun expiredRunningSessionHasNoTimeLeft() {
        assertEquals(0L, remainingFocusMillis(
            FocusSession(durationMinutes = 15, endsAtMillis = 50_000L), 50_001L
        ))
    }
}
