package com.wenodh.wenova.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore by preferencesDataStore(name = "wenova_preferences")
private val FavoritesKey = stringSetPreferencesKey("favorite_packages")
private val FavoriteOrderKey = stringPreferencesKey("favorite_package_order")
private val ModeKey = stringPreferencesKey("launcher_mode")
private val GridViewKey = booleanPreferencesKey("app_drawer_grid_view")
private val DashboardCardsKey = stringPreferencesKey("smart_dashboard_cards")
val DEFAULT_DASHBOARD_CARDS = listOf("day", "battery", "favorites")

enum class LauncherMode { MINIMAL, FLOW, RETRO, SMART }

class LauncherPreferences(private val context: Context) {
    val favorites: Flow<Set<String>> = context.launcherDataStore.data.map {
        it[FavoritesKey] ?: emptySet()
    }
    val favoriteOrder: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        val current = prefs[FavoritesKey] ?: emptySet()
        prefs[FavoriteOrderKey].orEmpty().split(",").filter { it.isNotBlank() && it in current }.distinct()
    }
    val gridView: Flow<Boolean> = context.launcherDataStore.data.map { it[GridViewKey] ?: true }
    val dashboardCards: Flow<List<String>> = context.launcherDataStore.data.map { prefs ->
        if (DashboardCardsKey !in prefs) DEFAULT_DASHBOARD_CARDS
        else prefs[DashboardCardsKey].orEmpty().split(",").filter { it in DEFAULT_DASHBOARD_CARDS }.distinct()
    }
    val mode: Flow<LauncherMode> = context.launcherDataStore.data.map {
        runCatching { LauncherMode.valueOf(it[ModeKey] ?: LauncherMode.FLOW.name) }
            .getOrDefault(LauncherMode.FLOW)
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
    suspend fun setGridView(enabled: Boolean) {
        context.launcherDataStore.edit { it[GridViewKey] = enabled }
    }
    suspend fun setDashboardCards(cards: List<String>) {
        context.launcherDataStore.edit { it[DashboardCardsKey] = cards.filter { card -> card in DEFAULT_DASHBOARD_CARDS }.distinct().joinToString(",") }
    }
    suspend fun setMode(mode: LauncherMode) {
        context.launcherDataStore.edit { it[ModeKey] = mode.name }
    }
}
