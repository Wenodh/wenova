package com.wenodh.wenova.data

data class InstalledApp(val packageName: String, val label: String)

fun InstalledApp.matches(query: String): Boolean {
    val normalized = query.trim()
    return normalized.isEmpty() ||
        label.contains(normalized, ignoreCase = true) ||
        packageName.contains(normalized, ignoreCase = true)
}
