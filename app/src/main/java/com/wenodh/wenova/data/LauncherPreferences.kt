package com.wenodh.wenova.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "wenova_preferences")
private val FavoritesKey = stringSetPreferencesKey("favorite_packages")
private val FavoriteOrderKey = stringPreferencesKey("favorite_package_order")
private val AppOrderKey = stringPreferencesKey("app_package_order")
private val AppSortModeKey = stringPreferencesKey("app_sort_mode")
private val ModeKey = stringPreferencesKey("launcher_mode")
private val ThemeModeKey = stringPreferencesKey("theme_mode")
private val ThemeStyleKey = stringPreferencesKey("theme_style")
private val OnboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
private val GridViewKey = booleanPreferencesKey("app_drawer_grid_view")
private val DashboardCardsKey = stringPreferencesKey("smart_dashboard_cards")
private val RemindersKey = stringPreferencesKey("local_reminders")
private val FocusSessionKey = stringPreferencesKey("focus_session")
private val WeatherCityKey = stringPreferencesKey("weather_city")
private val MinimalIconSizeKey = intPreferencesKey("minimal_icon_size")
private val MinimalCompactKey = booleanPreferencesKey("minimal_compact_spacing")
private val MinimalShowLabelsKey = booleanPreferencesKey("minimal_show_labels")
private val SwipeUpToAppsKey = booleanPreferencesKey("minimal_swipe_up_to_apps")
private val SwipeDownToSearchKey = booleanPreferencesKey("minimal_swipe_down_to_search")
private val ProfilesKey = stringPreferencesKey("launcher_profiles")
private val ActiveProfileKey = stringPreferencesKey("active_launcher_profile")
private val RetroNumberShortcutsKey = stringPreferencesKey("retro_number_shortcuts")
private val RetroKeySoundsKey = booleanPreferencesKey("retro_key_sounds_enabled")
private val RetroKeyHapticsKey = booleanPreferencesKey("retro_key_haptics_enabled")
private val RetroHapticIntensityKey = intPreferencesKey("retro_haptic_intensity")
private val FocusDelayEnabledKey = booleanPreferencesKey("focus_delay_enabled")
private val FocusDelaySecondsKey = intPreferencesKey("focus_delay_seconds")
private val FocusDelayPackagesKey = stringSetPreferencesKey("focus_delay_packages")
private val FocusDelayBypassKey = booleanPreferencesKey("focus_delay_allow_bypass")
val DEFAULT_DASHBOARD_CARDS = listOf("day", "battery", "favorites")
val SUPPORTED_DASHBOARD_CARDS = DEFAULT_DASHBOARD_CARDS + listOf("calendar", "reminders", "focus", "weather")

enum class LauncherMode { MINIMAL, RETRO, SMART }
enum class AppSortMode { NAME_ASC, NAME_DESC, CUSTOM }
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class ThemeStyle { CLASSIC, LIQUID_GLASS, AMOLED, CLASSIC_PIXEL, SOFT }

private fun decodeRetroShortcuts(raw: String): Map<String, String> = runCatching {
    val json = JSONObject(raw)
    (1..9).mapNotNull { n -> json.optString(n.toString()).takeIf { it.isNotBlank() }?.let { n.toString() to it } }.toMap()
}.getOrDefault(emptyMap())

class LauncherPreferences(private val context: Context) {
    suspend fun createBackup(): String {
        val prefs = context.launcherDataStore.data.first()
        val values = JSONObject()
            .put("favorites", JSONArray((prefs[FavoritesKey] ?: emptySet()).sorted()))
            .put("favoriteOrder", prefs[FavoriteOrderKey].orEmpty())
            .put("appOrder", prefs[AppOrderKey].orEmpty())
            .put("appSortMode", prefs[AppSortModeKey] ?: AppSortMode.NAME_ASC.name)
            .put("mode", prefs[ModeKey] ?: LauncherMode.MINIMAL.name)
            .put("themeMode", prefs[ThemeModeKey] ?: ThemeMode.SYSTEM.name)
            .put("themeStyle", prefs[ThemeStyleKey] ?: ThemeStyle.CLASSIC.name)
            .put("onboardingCompleted", prefs[OnboardingCompletedKey] ?: false)
            .put("gridView", prefs[GridViewKey] ?: true)
            .put("dashboardCards", prefs[DashboardCardsKey] ?: DEFAULT_DASHBOARD_CARDS.joinToString(","))
            .put("reminders", prefs[RemindersKey].orEmpty())
            .put("focusSession", prefs[FocusSessionKey] ?: FocusSessionCodec.encode(FocusSession()))
            .put("weatherCity", prefs[WeatherCityKey].orEmpty())
            .put("minimalIconSize", prefs[MinimalIconSizeKey] ?: 56)
            .put("minimalCompact", prefs[MinimalCompactKey] ?: false)
            .put("minimalShowLabels", prefs[MinimalShowLabelsKey] ?: true)
            .put("swipeUpToApps", prefs[SwipeUpToAppsKey] ?: true)
            .put("swipeDownToSearch", prefs[SwipeDownToSearchKey] ?: true)
            .put("profiles", prefs[ProfilesKey].orEmpty())
            .put("activeProfile", prefs[ActiveProfileKey].orEmpty())
            .put("retroNumberShortcuts", prefs[RetroNumberShortcutsKey].orEmpty())
            .put("retroKeySounds", prefs[RetroKeySoundsKey] ?: false)
            .put("retroKeyHaptics", prefs[RetroKeyHapticsKey] ?: true)
            .put("retroHapticIntensity", prefs[RetroHapticIntensityKey] ?: 255)
            .put("focusDelayEnabled", prefs[FocusDelayEnabledKey] ?: false)
            .put("focusDelaySeconds", prefs[FocusDelaySecondsKey] ?: 5)
            .put("focusDelayPackages", JSONArray((prefs[FocusDelayPackagesKey] ?: emptySet()).sorted()))
            .put("focusDelayAllowBypass", prefs[FocusDelayBypassKey] ?: true)
        return JSONObject()
            .put("format", "wenova-backup")
            .put("schemaVersion", 1)
            .put("createdAtMillis", System.currentTimeMillis())
            .put("preferences", values)
            .toString(2)
    }

    suspend fun restoreBackup(json: String) {
        require(json.length <= 1_000_000) { "This backup file is too large." }
        val root = JSONObject(json)
        require(root.optString("format") == "wenova-backup") { "This is not a WENOVA backup." }
        require(root.optInt("schemaVersion", -1) == 1) { "This backup version is not supported." }
        val values = root.optJSONObject("preferences") ?: error("Backup preferences are missing.")
        fun requiredString(name: String): String {
            require(values.has(name) && !values.isNull(name)) { "Backup is missing $name." }
            return values.getString(name)
        }
        fun requiredBoolean(name: String): Boolean {
            require(values.has(name)) { "Backup is missing $name." }
            return values.getBoolean(name)
        }
        fun packages(name: String): List<String> {
            val array = values.optJSONArray(name) ?: error("Backup is missing $name.")
            require(array.length() <= 500) { "Backup contains too many app entries." }
            return (0 until array.length()).map { array.getString(it) }
                .filter { it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }.distinct()
        }
        val restoredFavorites = packages("favorites").toSet()
        val favoriteOrder = requiredString("favoriteOrder").split(",")
            .filter { it in restoredFavorites }.distinct()
        val appOrder = requiredString("appOrder").split(",")
            .filter { it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }.distinct().take(500)
        val sortMode = runCatching { AppSortMode.valueOf(requiredString("appSortMode")) }
            .getOrElse { error("Invalid app sort setting.") }
        val launcherMode = runCatching { LauncherMode.valueOf(requiredString("mode")) }
            .getOrDefault(LauncherMode.MINIMAL)
        val themeMode = runCatching { ThemeMode.valueOf(requiredString("themeMode")) }
            .getOrElse { error("Invalid appearance setting.") }
        val themeStyle = runCatching { ThemeStyle.valueOf(values.optString("themeStyle", ThemeStyle.CLASSIC.name)) }
            .getOrDefault(ThemeStyle.CLASSIC)
        val cards = requiredString("dashboardCards").split(",")
            .filter { it in SUPPORTED_DASHBOARD_CARDS }.distinct()
        val reminders = ReminderCodec.decode(requiredString("reminders")).take(200)
        val focus = FocusSessionCodec.decode(requiredString("focusSession"))
        val weatherCity = requiredString("weatherCity").trim().take(80)
        val iconSize = values.getInt("minimalIconSize").coerceIn(40, 72)
        val compact = requiredBoolean("minimalCompact")
        val showLabels = requiredBoolean("minimalShowLabels")
        val swipeUp = requiredBoolean("swipeUpToApps")
        val swipeDown = requiredBoolean("swipeDownToSearch")
        val grid = requiredBoolean("gridView")
        val onboarding = requiredBoolean("onboardingCompleted")
        val focusDelayEnabled = values.optBoolean("focusDelayEnabled", false)
        val focusDelaySeconds = normalizeFocusDelaySeconds(values.optInt("focusDelaySeconds", 5))
        val focusDelayPackages = values.optJSONArray("focusDelayPackages")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                array.optString(index).takeIf { it.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }
            }.take(500).toSet()
        } ?: emptySet()
        val focusDelayAllowBypass = values.optBoolean("focusDelayAllowBypass", true)
        context.launcherDataStore.edit { prefs ->
            prefs.clear()
            prefs[FavoritesKey] = restoredFavorites
            prefs[FavoriteOrderKey] = favoriteOrder.joinToString(",")
            prefs[AppOrderKey] = appOrder.joinToString(",")
            prefs[AppSortModeKey] = sortMode.name
            prefs[ModeKey] = launcherMode.name
            prefs[ThemeModeKey] = themeMode.name
            prefs[ThemeStyleKey] = themeStyle.name
            prefs[OnboardingCompletedKey] = onboarding
            prefs[GridViewKey] = grid
            prefs[DashboardCardsKey] = cards.joinToString(",")
            prefs[RemindersKey] = ReminderCodec.encode(reminders)
            prefs[FocusSessionKey] = FocusSessionCodec.encode(focus)
            prefs[WeatherCityKey] = weatherCity
            prefs[MinimalIconSizeKey] = iconSize
            prefs[MinimalCompactKey] = compact
            prefs[MinimalShowLabelsKey] = showLabels
            prefs[SwipeUpToAppsKey] = swipeUp
            prefs[SwipeDownToSearchKey] = swipeDown
            prefs[ProfilesKey] = values.optString("profiles", "")
            prefs[RetroNumberShortcutsKey] = values.optString("retroNumberShortcuts", "")
            prefs[RetroKeySoundsKey] = values.optBoolean("retroKeySounds", false)
            prefs[RetroKeyHapticsKey] = values.optBoolean("retroKeyHaptics", true)
            prefs[RetroHapticIntensityKey] = values.optInt("retroHapticIntensity", 255).coerceIn(120, 255)
            prefs[FocusDelayEnabledKey] = focusDelayEnabled
            prefs[FocusDelaySecondsKey] = focusDelaySeconds
            prefs[FocusDelayPackagesKey] = focusDelayPackages
            prefs[FocusDelayBypassKey] = focusDelayAllowBypass
            values.optString("activeProfile").takeIf { it.isNotBlank() }?.let { prefs[ActiveProfileKey] = it }
        }
    }

    suspend fun migrateLegacyFlowMode() {
        context.launcherDataStore.edit { prefs ->
            if (prefs[ModeKey] == "FLOW") prefs[ModeKey] = LauncherMode.MINIMAL.name
            val savedProfiles = prefs[ProfilesKey].orEmpty()
            if (savedProfiles.isNotBlank()) {
                prefs[ProfilesKey] = LauncherProfileCodec.encode(LauncherProfileCodec.decode(savedProfiles))
            }
        }
    }

    val retroNumberShortcuts: Flow<Map<String, String>> = context.launcherDataStore.data.map { decodeRetroShortcuts(it[RetroNumberShortcutsKey].orEmpty()) }
    val retroKeySoundsEnabled: Flow<Boolean> = context.launcherDataStore.data.map { it[RetroKeySoundsKey] ?: false }
    val retroKeyHapticsEnabled: Flow<Boolean> = context.launcherDataStore.data.map { it[RetroKeyHapticsKey] ?: true }
    val retroHapticIntensity: Flow<Int> = context.launcherDataStore.data.map { it[RetroHapticIntensityKey]?.coerceIn(120, 255) ?: 255 }
    val focusDelayEnabled: Flow<Boolean> = context.launcherDataStore.data.map { it[FocusDelayEnabledKey] ?: false }
    val focusDelaySeconds: Flow<Int> = context.launcherDataStore.data.map { value ->
        normalizeFocusDelaySeconds(value[FocusDelaySecondsKey] ?: 5)
    }
    val focusDelayPackages: Flow<Set<String>> = context.launcherDataStore.data.map { it[FocusDelayPackagesKey] ?: emptySet() }
    val focusDelayAllowImmediateBypass: Flow<Boolean> = context.launcherDataStore.data.map { it[FocusDelayBypassKey] ?: true }
    val profiles: Flow<List<LauncherProfile>> = context.launcherDataStore.data.map {
        LauncherProfileCodec.decode(it[ProfilesKey].orEmpty())
    }
    val activeProfileId: Flow<String?> = context.launcherDataStore.data.map {
        it[ActiveProfileKey]?.takeIf(String::isNotBlank)
    }
    val favorites: Flow<Set<String>> = context.launcherDataStore.data.map {
        it[FavoritesKey] ?: emptySet()
    }
    val favoriteOrder: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        val current = prefs[FavoritesKey] ?: emptySet()
        prefs[FavoriteOrderKey].orEmpty().split(",").filter { it.isNotBlank() && it in current }.distinct()
    }
    val gridView: Flow<Boolean> = context.launcherDataStore.data.map { it[GridViewKey] ?: true }
    val appSortMode: Flow<AppSortMode> = context.launcherDataStore.data.map {
        runCatching { AppSortMode.valueOf(it[AppSortModeKey] ?: AppSortMode.NAME_ASC.name) }
            .getOrDefault(AppSortMode.NAME_ASC)
    }
    val appOrder: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        prefs[AppOrderKey].orEmpty().split(",").filter(String::isNotBlank).distinct()
    }
    val minimalIconSize: Flow<Int> = context.launcherDataStore.data.map { it[MinimalIconSizeKey] ?: 56 }
    val minimalCompact: Flow<Boolean> = context.launcherDataStore.data.map { it[MinimalCompactKey] ?: false }
    val minimalShowLabels: Flow<Boolean> = context.launcherDataStore.data.map { it[MinimalShowLabelsKey] ?: true }
    val swipeUpToApps: Flow<Boolean> = context.launcherDataStore.data.map { it[SwipeUpToAppsKey] ?: true }
    val swipeDownToSearch: Flow<Boolean> = context.launcherDataStore.data.map { it[SwipeDownToSearchKey] ?: true }
    val dashboardCards: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        if (DashboardCardsKey !in prefs) DEFAULT_DASHBOARD_CARDS
        else prefs[DashboardCardsKey].orEmpty().split(",").filter { it in SUPPORTED_DASHBOARD_CARDS }.distinct()
    }
    val reminders: Flow<List<LocalReminder>> = context.launcherDataStore.data.map { ReminderCodec.decode(it[RemindersKey].orEmpty()) }
    val focusSession: Flow<FocusSession> = context.launcherDataStore.data.map { FocusSessionCodec.decode(it[FocusSessionKey].orEmpty()) }
    val weatherCity: Flow<String> = context.launcherDataStore.data.map { it[WeatherCityKey].orEmpty() }
    val mode: Flow<LauncherMode> = context.launcherDataStore.data.map {
        runCatching { LauncherMode.valueOf(it[ModeKey] ?: LauncherMode.MINIMAL.name) }
            .getOrDefault(LauncherMode.MINIMAL)
    }
    val themeStyle: Flow<ThemeStyle> = context.launcherDataStore.data.map {
        runCatching { ThemeStyle.valueOf(it[ThemeStyleKey] ?: ThemeStyle.CLASSIC.name) }
            .getOrDefault(ThemeStyle.CLASSIC)
    }
    val themeMode: Flow<ThemeMode> = context.launcherDataStore.data.map {
        runCatching { ThemeMode.valueOf(it[ThemeModeKey] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }
    val onboardingCompleted: Flow<Boolean?> = context.launcherDataStore.data.map {
        it[OnboardingCompletedKey] ?: false
    }
    suspend fun setRetroKeySoundsEnabled(enabled: Boolean) { context.launcherDataStore.edit { it[RetroKeySoundsKey] = enabled } }
    suspend fun setRetroKeyHapticsEnabled(enabled: Boolean) { context.launcherDataStore.edit { it[RetroKeyHapticsKey] = enabled } }
    suspend fun setRetroHapticIntensity(intensity: Int) { context.launcherDataStore.edit { it[RetroHapticIntensityKey] = intensity.coerceIn(120, 255) } }

    suspend fun setRetroNumberShortcut(digit: String, packageName: String?) {
        require(digit in "123456789")
        context.launcherDataStore.edit { prefs ->
            val current = JSONObject(prefs[RetroNumberShortcutsKey].orEmpty().ifBlank { "{}" })
            if (packageName == null) current.remove(digit) else {
                require(packageName.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")))
                current.put(digit, packageName)
            }
            prefs[RetroNumberShortcutsKey] = current.toString()
        }
    }

    suspend fun saveProfile(name: String): LauncherProfile {
        val cleanName = name.trim().take(32)
        require(cleanName.isNotBlank()) { "Enter a profile name." }
        val current = context.launcherDataStore.data.first()
        val existing = LauncherProfileCodec.decode(current[ProfilesKey].orEmpty())
        require(existing.size < 12) { "You can save up to 12 profiles." }
        require(existing.none { it.name.equals(cleanName, ignoreCase = true) }) { "A profile with that name already exists." }
        val profile = LauncherProfile(
            id = java.util.UUID.randomUUID().toString(),
            name = cleanName,
            mode = runCatching { LauncherMode.valueOf(current[ModeKey] ?: LauncherMode.MINIMAL.name) }.getOrDefault(LauncherMode.MINIMAL),
            themeMode = runCatching { ThemeMode.valueOf(current[ThemeModeKey] ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM),
            themeStyle = runCatching { ThemeStyle.valueOf(current[ThemeStyleKey] ?: ThemeStyle.CLASSIC.name) }.getOrDefault(ThemeStyle.CLASSIC),
            gridView = current[GridViewKey] ?: true,
            appSortMode = runCatching { AppSortMode.valueOf(current[AppSortModeKey] ?: AppSortMode.NAME_ASC.name) }.getOrDefault(AppSortMode.NAME_ASC),
            appOrder = current[AppOrderKey].orEmpty().split(",").filter(String::isNotBlank).distinct().take(500),
            favoriteOrder = current[FavoriteOrderKey].orEmpty().split(",").filter { it.isNotBlank() && it in (current[FavoritesKey] ?: emptySet()) }.distinct(),
            dashboardCards = (current[DashboardCardsKey] ?: DEFAULT_DASHBOARD_CARDS.joinToString(",")).split(",").filter { it in SUPPORTED_DASHBOARD_CARDS }.distinct(),
            minimalIconSize = (current[MinimalIconSizeKey] ?: 56).coerceIn(40, 72),
            minimalCompact = current[MinimalCompactKey] ?: false,
            minimalShowLabels = current[MinimalShowLabelsKey] ?: true,
            swipeUpToApps = current[SwipeUpToAppsKey] ?: true,
            swipeDownToSearch = current[SwipeDownToSearchKey] ?: true
        )
        context.launcherDataStore.edit { prefs ->
            prefs[ProfilesKey] = LauncherProfileCodec.encode(existing + profile)
            prefs[ActiveProfileKey] = profile.id
        }
        return profile
    }

    suspend fun applyProfile(id: String) {
        val profile = LauncherProfileCodec.decode(context.launcherDataStore.data.first()[ProfilesKey].orEmpty())
            .firstOrNull { it.id == id } ?: error("That profile is no longer available.")
        context.launcherDataStore.edit { prefs ->
            prefs[ModeKey] = profile.mode.name
            prefs[ThemeModeKey] = profile.themeMode.name
            prefs[ThemeStyleKey] = profile.themeStyle.name
            prefs[GridViewKey] = profile.gridView
            prefs[AppSortModeKey] = profile.appSortMode.name
            prefs[AppOrderKey] = profile.appOrder.joinToString(",")
            prefs[FavoriteOrderKey] = profile.favoriteOrder.filter { it in (prefs[FavoritesKey] ?: emptySet()) }.joinToString(",")
            prefs[DashboardCardsKey] = profile.dashboardCards.joinToString(",")
            prefs[MinimalIconSizeKey] = profile.minimalIconSize
            prefs[MinimalCompactKey] = profile.minimalCompact
            prefs[MinimalShowLabelsKey] = profile.minimalShowLabels
            prefs[SwipeUpToAppsKey] = profile.swipeUpToApps
            prefs[SwipeDownToSearchKey] = profile.swipeDownToSearch
            prefs[ActiveProfileKey] = profile.id
        }
    }

    suspend fun renameProfile(id: String, name: String) {
        val cleanName = name.trim().take(32)
        require(cleanName.isNotBlank()) { "Enter a profile name." }
        context.launcherDataStore.edit { prefs ->
            val profiles = LauncherProfileCodec.decode(prefs[ProfilesKey].orEmpty())
            require(profiles.none { it.id != id && it.name.equals(cleanName, ignoreCase = true) }) {
                "A profile with that name already exists."
            }
            require(profiles.any { it.id == id }) { "That profile is no longer available." }
            prefs[ProfilesKey] = LauncherProfileCodec.encode(profiles.map {
                if (it.id == id) it.copy(name = cleanName) else it
            })
        }
    }

    suspend fun deleteProfile(id: String) {
        context.launcherDataStore.edit { prefs ->
            val remaining = LauncherProfileCodec.decode(prefs[ProfilesKey].orEmpty()).filterNot { it.id == id }
            prefs[ProfilesKey] = LauncherProfileCodec.encode(remaining)
            if (prefs[ActiveProfileKey] == id) prefs.remove(ActiveProfileKey)
        }
    }

    suspend fun toggleFavorite(packageName: String, current: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            val storedFavorites = prefs[FavoritesKey] ?: current
            val storedOrder = prefs[FavoriteOrderKey].orEmpty().split(",")
                .filter { it.isNotBlank() && it in storedFavorites }.distinct()
            val legacyOrder = storedOrder + (storedFavorites - storedOrder.toSet()).sorted()
            if (packageName in storedFavorites) {
                prefs[FavoritesKey] = storedFavorites - packageName
                prefs[FavoriteOrderKey] = legacyOrder.filterNot { it == packageName }.joinToString(",")
            } else {
                prefs[FavoritesKey] = storedFavorites + packageName
                prefs[FavoriteOrderKey] = (legacyOrder + packageName).distinct().joinToString(",")
            }
        }
    }
    suspend fun setFavoriteOrder(packageNames: List<String>) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[FavoritesKey] ?: emptySet()
            prefs[FavoriteOrderKey] = packageNames.filter { it in current }.distinct().joinToString(",")
        }
    }
    suspend fun setAppSortMode(mode: AppSortMode) {
        context.launcherDataStore.edit { it[AppSortModeKey] = mode.name }
    }
    suspend fun setAppOrder(packageNames: List<String>) {
        context.launcherDataStore.edit { it[AppOrderKey] = packageNames.distinct().joinToString(",") }
    }
    suspend fun setGridView(enabled: Boolean) {
        context.launcherDataStore.edit { it[GridViewKey] = enabled }
    }
    suspend fun setMinimalIconSize(size: Int) { context.launcherDataStore.edit { it[MinimalIconSizeKey] = size.coerceIn(40, 72) } }
    suspend fun setMinimalCompact(enabled: Boolean) { context.launcherDataStore.edit { it[MinimalCompactKey] = enabled } }
    suspend fun setMinimalShowLabels(enabled: Boolean) { context.launcherDataStore.edit { it[MinimalShowLabelsKey] = enabled } }
    suspend fun setSwipeUpToApps(enabled: Boolean) { context.launcherDataStore.edit { it[SwipeUpToAppsKey] = enabled } }
    suspend fun setSwipeDownToSearch(enabled: Boolean) { context.launcherDataStore.edit { it[SwipeDownToSearchKey] = enabled } }
    suspend fun setDashboardCards(cards: List<String>) {
        context.launcherDataStore.edit { it[DashboardCardsKey] = cards.filter { card -> card in SUPPORTED_DASHBOARD_CARDS }.distinct().joinToString(",") }
    }
    suspend fun setReminders(reminders: List<LocalReminder>) { context.launcherDataStore.edit { it[RemindersKey] = ReminderCodec.encode(reminders) } }
    suspend fun setFocusSession(session: FocusSession) { context.launcherDataStore.edit { it[FocusSessionKey] = FocusSessionCodec.encode(session) } }
    suspend fun setWeatherCity(city: String) { context.launcherDataStore.edit { it[WeatherCityKey] = city.trim().take(80) } }
    suspend fun setFocusDelayEnabled(enabled: Boolean) { context.launcherDataStore.edit { it[FocusDelayEnabledKey] = enabled } }
    suspend fun setFocusDelaySeconds(seconds: Int) {
        context.launcherDataStore.edit { it[FocusDelaySecondsKey] = normalizeFocusDelaySeconds(seconds) }
    }
    suspend fun setFocusDelayPackages(packages: Set<String>) {
        context.launcherDataStore.edit {
            it[FocusDelayPackagesKey] = packages.filter { value -> value.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+")) }.take(500).toSet()
        }
    }
    suspend fun setFocusDelayAllowImmediateBypass(enabled: Boolean) { context.launcherDataStore.edit { it[FocusDelayBypassKey] = enabled } }
    suspend fun setMode(mode: LauncherMode) {
        context.launcherDataStore.edit { it[ModeKey] = mode.name }
    }
    suspend fun setThemeMode(mode: ThemeMode) {
        context.launcherDataStore.edit { it[ThemeModeKey] = mode.name }
    }
    suspend fun setThemeStyle(style: ThemeStyle) {
        context.launcherDataStore.edit { it[ThemeStyleKey] = style.name }
    }
    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.launcherDataStore.edit { it[OnboardingCompletedKey] = completed }
    }
}
