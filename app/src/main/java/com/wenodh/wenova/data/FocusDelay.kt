package com.wenodh.wenova.data

val FOCUS_DELAY_OPTIONS_SECONDS = listOf(3, 5, 10, 15)

fun normalizeFocusDelaySeconds(seconds: Int): Int =
    seconds.takeIf { it in FOCUS_DELAY_OPTIONS_SECONDS } ?: 5

fun shouldDelayAppLaunch(enabled: Boolean, selectedPackages: Set<String>, packageName: String): Boolean =
    enabled && packageName in selectedPackages
