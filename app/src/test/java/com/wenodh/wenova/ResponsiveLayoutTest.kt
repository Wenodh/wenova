package com.wenodh.wenova

import org.junit.Assert.assertEquals
import org.junit.Test

class ResponsiveLayoutTest {
    @Test fun contentPaddingScalesWithAvailableWindowWidth() {
        assertEquals(12, responsiveContentPadding(320))
        assertEquals(16, responsiveContentPadding(393))
        assertEquals(28, responsiveContentPadding(840))
    }

    @Test fun appGridAdaptsToCompactAndWideWindows() {
        assertEquals(68, appGridCellWidth(320, false))
        assertEquals(76, appGridCellWidth(393, false))
        assertEquals(88, appGridCellWidth(840, false))
        assertEquals(68, appGridCellWidth(840, true))
    }

    @Test fun appGridSpacingAndMinimalTilesRemainReadable() {
        assertEquals(4, appGridSpacing(320, false))
        assertEquals(8, appGridSpacing(393, false))
        assertEquals(4, appGridSpacing(840, true))
        assertEquals(88, minimalFavoriteCellWidth(320))
        assertEquals(104, minimalFavoriteCellWidth(600))
    }

    @Test fun minimalClockShrinksForNarrowWindowsAndLargerFontScales() {
        assertEquals(68f, minimalClockFontSize(393, 1f))
        assertEquals(57.6f, minimalClockFontSize(320, 1f), 0.01f)
        assertEquals(35.37f, minimalClockFontSize(393, 2f), 0.01f)
        assertEquals(28f, minimalClockFontSize(240, 2f))
    }

    @Test fun tabletContentUsesAReadableMaximumWidth() {
        assertEquals(393, maxLauncherContentWidth(393))
        assertEquals(840, maxLauncherContentWidth(1200))
    }
}
