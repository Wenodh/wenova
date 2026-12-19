package com.wenodh.wenova.data

import org.json.JSONArray
import org.json.JSONObject

data class LauncherProfile(
    val id: String,
    val name: String,
    val mode: LauncherMode,
    val themeMode: ThemeMode,
    val themeStyle: ThemeStyle = ThemeStyle.CLASSIC,
    val gridView: Boolean,
    val appSortMode: AppSortMode,
    val appOrder: List<String>,
    val favoriteOrder: List<String>,
    val dashboardCards: List<String>,
    val minimalIconSize: Int,
    val minimalCompact: Boolean,
    val minimalShowLabels: Boolean,
    val swipeUpToApps: Boolean,
    val swipeDownToSearch: Boolean
)

object LauncherProfileCodec {
    fun encode(profiles: List<LauncherProfile>): String = JSONArray().apply {
        profiles.take(12).forEach { profile ->
            put(JSONObject()
                .put("id", profile.id)
                .put("name", profile.name.take(32))
                .put("mode", profile.mode.name)
                .put("theme", profile.themeMode.name)
                .put("themeStyle", profile.themeStyle.name)
                .put("grid", profile.gridView)
                .put("sort", profile.appSortMode.name)
                .put("appOrder", JSONArray(profile.appOrder.take(500)))
                .put("favoriteOrder", JSONArray(profile.favoriteOrder.take(500)))
                .put("cards", JSONArray(profile.dashboardCards.filter { it in SUPPORTED_DASHBOARD_CARDS }))
                .put("iconSize", profile.minimalIconSize.coerceIn(40, 72))
                .put("compact", profile.minimalCompact)
                .put("labels", profile.minimalShowLabels)
                .put("swipeUp", profile.swipeUpToApps)
                .put("swipeDown", profile.swipeDownToSearch))
        }
    }.toString()

    fun decode(json: String): List<LauncherProfile> = runCatching {
        val array = JSONArray(json)
        (0 until array.length()).mapNotNull { index ->
            runCatching {
                val item = array.getJSONObject(index)
                fun strings(key: String, limit: Int = 500) =
                    item.optJSONArray(key)?.let { values ->
                        (0 until minOf(values.length(), limit)).map { values.getString(it) }
                    }.orEmpty()
                val id = item.getString("id").take(64)
                val name = item.getString("name").trim().take(32)
                if (id.isBlank() || name.isBlank()) return@runCatching null
                LauncherProfile(
                    id = id,
                    name = name,
                    mode = runCatching { LauncherMode.valueOf(item.getString("mode")) }.getOrDefault(LauncherMode.MINIMAL),
                    themeMode = ThemeMode.valueOf(item.getString("theme")),
                    themeStyle = runCatching { ThemeStyle.valueOf(item.optString("themeStyle", ThemeStyle.CLASSIC.name)) }.getOrDefault(ThemeStyle.CLASSIC),
                    gridView = item.optBoolean("grid", true),
                    appSortMode = AppSortMode.valueOf(item.getString("sort")),
                    appOrder = strings("appOrder").filter { it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }.distinct(),
                    favoriteOrder = strings("favoriteOrder").filter { it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }.distinct(),
                    dashboardCards = strings("cards", 20).filter { it in SUPPORTED_DASHBOARD_CARDS }.distinct(),
                    minimalIconSize = item.optInt("iconSize", 56).coerceIn(40, 72),
                    minimalCompact = item.optBoolean("compact", false),
                    minimalShowLabels = item.optBoolean("labels", true),
                    swipeUpToApps = item.optBoolean("swipeUp", true),
                    swipeDownToSearch = item.optBoolean("swipeDown", true)
                )
            }.getOrNull()
        }.distinctBy { it.id }.take(12)
    }.getOrDefault(emptyList())
}
