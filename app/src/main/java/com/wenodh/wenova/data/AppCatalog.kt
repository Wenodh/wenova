package com.wenodh.wenova.data

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

class AppCatalog(private val packageManager: PackageManager) {
    @Suppress("DEPRECATION")
    fun load(): List<InstalledApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            packageManager.queryIntentActivities(intent, 0)
        }
        return activities.mapNotNull { info ->
            val activityInfo = info.activityInfo ?: return@mapNotNull null
            val label = info.loadLabel(packageManager)?.toString()?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            InstalledApp(activityInfo.packageName, label)
        }.distinctBy(InstalledApp::packageName).sortedBy { it.label.lowercase() }
    }
}
