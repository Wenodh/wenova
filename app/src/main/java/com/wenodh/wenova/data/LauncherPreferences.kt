package com.wenodh.wenova.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "wenova_preferences")
private val FavoritesKey = stringSetPreferencesKey("favorite_packages")
private val FavoriteOrderKey = stringPreferencesKey("favorite_package_order")
private val AppOrderKey = stringPreferencesKey("app_package_order")
private val AppSortModeKey = stringPreferencesKey("app_sort_mode")
private val ModeKey = stringPreferencesKey("launcher_mode")
private val ThemeModeKey = stringPreferencesKey("theme_mode")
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
val DEFAULT_DASHBOARD_CARDS = listOf("day", "battery", "favorites")
val SUPPORTED_DASHBOARD_CARDS = DEFAULT_DASHBOARD_CARDS + listOf("calendar", "reminders", "focus", "weather")

enum class LauncherMode { MINIMAL, FLOW, RETRO, SMART }
enum class AppSortMode { NAME_ASC, NAME_DESC, CUSTOM }
enum class ThemeMode { SYSTEM, LIGHT, DARK }

class LauncherPreferences(private val context: Context) {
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
        runCatching { LauncherMode.valueOf(it[ModeKey] ?: LauncherMode.FLOW.name) }
            .getOrDefault(LauncherMode.FLOW)
    }
    val themeMode: Flow<ThemeMode> = context.launcherDataStore.data.map {
        runCatching { ThemeMode.valueOf(it[ThemeModeKey] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }
    val onboardingCompleted: Flow<Boolean?> = context.launcherDataStore.data.map {
        it[OnboardingCompletedKey] ?: false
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
    suspend fun setMode(mode: LauncherMode) {
        context.launcherDataStore.edit { it[ModeKey] = mode.name }
    }
    suspend fun setThemeMode(mode: ThemeMode) {
        context.launcherDataStore.edit { it[ThemeModeKey] = mode.name }
    }
    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.launcherDataStore.edit { it[OnboardingCompletedKey] = completed }
    }
}
