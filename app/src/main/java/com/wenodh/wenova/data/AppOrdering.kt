package com.wenodh.wenova.data

/**
 * Applies the selected app ordering. In custom mode, stale package names are
 * ignored and newly installed apps are appended alphabetically.
 */
fun sortInstalledApps(
    apps: List<InstalledApp>,
    mode: AppSortMode,
    savedOrder: List<String>
): List<InstalledApp> {
    val byPackage = apps.associateBy { it.packageName }
    return when (mode) {
        AppSortMode.NAME_ASC -> apps.sortedWith(
            compareBy<InstalledApp> { it.label.lowercase() }.thenBy { it.packageName }
        )
        AppSortMode.NAME_DESC -> apps.sortedWith(
            compareByDescending<InstalledApp> { it.label.lowercase() }.thenBy { it.packageName }
        )
        AppSortMode.CUSTOM -> {
            val saved = savedOrder.distinct().mapNotNull(byPackage::get)
            val savedPackages = saved.mapTo(mutableSetOf()) { it.packageName }
            saved + apps.filterNot { it.packageName in savedPackages }
                .sortedWith(compareBy<InstalledApp> { it.label.lowercase() }.thenBy { it.packageName })
        }
    }
}
