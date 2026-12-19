package com.wenodh.wenova.data

data class InstalledApp(val packageName: String, val label: String)

fun InstalledApp.matches(query: String): Boolean =
    query.isBlank() || label.contains(query.trim(), ignoreCase = true)
