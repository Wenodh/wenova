package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherProfileCodecTest {
    private val profile = LauncherProfile(
        id = "profile-1",
        name = "Work",
        mode = LauncherMode.MINIMAL,
        themeMode = ThemeMode.DARK,
        themeStyle = ThemeStyle.LIQUID_GLASS,
        gridView = false,
        appSortMode = AppSortMode.CUSTOM,
        appOrder = listOf("com.example.mail", "com.example.calendar"),
        favoriteOrder = listOf("com.example.mail"),
        dashboardCards = listOf("day", "battery", "focus"),
        minimalIconSize = 64,
        minimalCompact = true,
        minimalShowLabels = false,
        swipeUpToApps = false,
        swipeDownToSearch = true
    )

    @Test fun profileCodecRoundTripsPresentationSettings() {
        assertEquals(listOf(profile), LauncherProfileCodec.decode(LauncherProfileCodec.encode(listOf(profile))))
    }

    @Test fun legacyProfilesDefaultToClassicThemeStyle() {
        val legacy = """[{"id":"old","name":"Old","mode":"MINIMAL","theme":"SYSTEM","grid":true,"sort":"NAME_ASC"}]"""
        assertEquals(ThemeStyle.CLASSIC, LauncherProfileCodec.decode(legacy).single().themeStyle)
    }

    @Test fun malformedProfileDataFallsBackToEmptyList() {
        assertTrue(LauncherProfileCodec.decode("not-json").isEmpty())
    }

    @Test fun codecLimitsProfilesAndSanitizesPresentationValues() {
        val profiles = (1..15).map { profile.copy(id = "id-$it", name = "Profile $it", minimalIconSize = 200) }
        val decoded = LauncherProfileCodec.decode(LauncherProfileCodec.encode(profiles))
        assertEquals(12, decoded.size)
        assertEquals(72, decoded.first().minimalIconSize)
    }
    @Test
    fun legacyFlowProfileFallsBackToMinimal() {
        val legacy = """[{"id":"legacy","name":"Old Flow","mode":"FLOW","theme":"DARK","grid":true,"sort":"NAME_ASC"}]"""
        val decoded = LauncherProfileCodec.decode(legacy)
        assertEquals(1, decoded.size)
        assertEquals(LauncherMode.MINIMAL, decoded.single().mode)
        assertEquals(ThemeStyle.CLASSIC, decoded.single().themeStyle)
    }

}
