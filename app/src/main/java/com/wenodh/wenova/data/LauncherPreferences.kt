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
private val ModeKey = stringPreferencesKey("launcher_mode")
private val GridViewKey = booleanPreferencesKey("app_drawer_grid_view")

enum class LauncherMode { MINIMAL, FLOW, RETRO, SMART }

class LauncherPreferences(private val context: Context) {
    val favorites: Flow<Set<String>> = context.launcherDataStore.data.map {
        it[FavoritesKey] ?: emptySet()
    }
    val gridView: Flow<Boolean> = context.launcherDataStore.data.map { it[GridViewKey] ?: true }
    val mode: Flow<LauncherMode> = context.launcherDataStore.data.map {
        runCatching { LauncherMode.valueOf(it[ModeKey] ?: LauncherMode.FLOW.name) }
            .getOrDefault(LauncherMode.FLOW)
    }
    suspend fun toggleFavorite(packageName: String, current: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[FavoritesKey] = if (packageName in current) current - packageName else current + packageName
        }
    }
    suspend fun setGridView(enabled: Boolean) {
        context.launcherDataStore.edit { it[GridViewKey] = enabled }
    }
    suspend fun setMode(mode: LauncherMode) {
        context.launcherDataStore.edit { it[ModeKey] = mode.name }
    }
}
