package com.wenodh.wenova

/**
 * Window-width based layout tokens. LocalConfiguration.screenWidthDp follows the
 * available app window, including split-screen and resizable/foldable windows.
 */
internal fun responsiveContentPadding(widthDp: Int): Int = when {
    widthDp < 360 -> 12
    widthDp < 600 -> 16
    else -> 28
}

internal fun minimalFavoriteCellWidth(widthDp: Int): Int =
    if (widthDp < 360) 88 else 104

internal fun appGridCellWidth(widthDp: Int, compact: Boolean): Int = when {
    widthDp < 360 || compact -> 68
    widthDp >= 600 -> 88
    else -> 76
}

internal fun appGridSpacing(widthDp: Int, compact: Boolean): Int =
    if (widthDp < 360 || compact) 4 else 8

internal fun maxLauncherContentWidth(widthDp: Int): Int =
    if (widthDp >= 600) 840 else widthDp
