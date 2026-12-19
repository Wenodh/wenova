package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppSearchRankingTest {
    private val apps = listOf(
        InstalledApp("com.example.musicplayer", "Music Player"),
        InstalledApp("com.example.youtube", "YouTube"),
        InstalledApp("com.example.googlephotos", "Google Photos"),
        InstalledApp("com.example.photos.editor", "Photo Editor"),
        InstalledApp("com.example.camera", "Camera")
    )

    @Test fun ranksExactThenLabelPrefixThenWordPrefixThenPackageAndSubstring() {
        val results = rankAppSearch(apps, "photo")
        assertEquals(
            listOf("Photo Editor", "Google Photos"),
            results.map { it.label }
        )
    }

    @Test fun exactLabelIsFirstAndMatchingIsCaseInsensitive() {
        val values = apps + InstalledApp("com.example.camera2", "camera")
        assertEquals("Camera", rankAppSearch(values, "CAMERA").first().label)
    }

    @Test fun packageNameCanBeSearched() {
        assertEquals(listOf("Music Player"), rankAppSearch(apps, "musicplayer").map { it.label })
    }

    @Test fun trimsQueryAndPreservesInputOrderWhenEmpty() {
        assertEquals(listOf("YouTube", "Music Player"), rankAppSearch(apps.take(2).reversed(), "  ").map { it.label })
        assertEquals(listOf("Music Player"), rankAppSearch(apps, "  music ").map { it.label })
    }

    @Test fun excludesNonMatchingApps() {
        assertEquals(emptyList<InstalledApp>(), rankAppSearch(apps, "not-installed"))
    }
}
