package com.wenodh.wenova.data

data class InstalledApp(val packageName: String, val label: String)

fun InstalledApp.matches(query: String): Boolean {
    val normalized = query.trim()
    return normalized.isEmpty() ||
        label.contains(normalized, ignoreCase = true) ||
        packageName.contains(normalized, ignoreCase = true)
}


/**
 * Ranks local app-search results by intent while keeping ordering deterministic.
 * Exact label, label prefix, word prefix, package prefix, label substring,
 * then package substring. Empty queries preserve the caller's current order.
 */
fun rankAppSearch(apps: List<InstalledApp>, query: String): List<InstalledApp> {
    val term = query.trim()
    if (term.isEmpty()) return apps

    fun score(app: InstalledApp): Int? {
        val label = app.label.trim()
        val packageName = app.packageName
        return when {
            label.equals(term, ignoreCase = true) -> 0
            label.startsWith(term, ignoreCase = true) -> 1
            label.split(Regex("\\\\s+")).any { it.startsWith(term, ignoreCase = true) } -> 2
            packageName.startsWith(term, ignoreCase = true) -> 3
            label.contains(term, ignoreCase = true) -> 4
            packageName.contains(term, ignoreCase = true) -> 5
            else -> null
        }
    }

    return apps.withIndex().mapNotNull { indexed ->
        score(indexed.value)?.let { Triple(indexed.index, indexed.value, it) }
    }.sortedWith(
        compareBy<Triple<Int, InstalledApp, Int>> { it.third }
            .thenBy { it.second.label.lowercase() }
            .thenBy { it.first }
    ).map { it.second }
}
