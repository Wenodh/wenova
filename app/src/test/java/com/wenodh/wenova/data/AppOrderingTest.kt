package com.wenodh.wenova.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppOrderingTest {
    private val apps = listOf(
        InstalledApp("pkg.z", "Zoom"),
        InstalledApp("pkg.a", "Alpha"),
        InstalledApp("pkg.m", "Mail")
    )

    @Test fun sortsNamesAscendingAndDescending() {
        assertEquals(listOf("Alpha", "Mail", "Zoom"),
            sortInstalledApps(apps, AppSortMode.NAME_ASC, emptyList()).map { it.label })
        assertEquals(listOf("Zoom", "Mail", "Alpha"),
            sortInstalledApps(apps, AppSortMode.NAME_DESC, emptyList()).map { it.label })
    }

    @Test fun customOrderWinsAndNewAppsAreAppendedAlphabetically() {
        val ordered = sortInstalledApps(apps, AppSortMode.CUSTOM, listOf("pkg.z", "stale", "pkg.z"))
        assertEquals(listOf("Zoom", "Alpha", "Mail"), ordered.map { it.label })
    }

    @Test fun emptyCustomOrderFallsBackToAlphabetical() {
        assertEquals(listOf("Alpha", "Mail", "Zoom"),
            sortInstalledApps(apps, AppSortMode.CUSTOM, emptyList()).map { it.label })
    }
}
